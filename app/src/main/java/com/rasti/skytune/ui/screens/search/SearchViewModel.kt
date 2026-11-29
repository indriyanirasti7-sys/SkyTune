package com.rasti.skytune.ui.screens.search

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rasti.skytune.data.model.Song
import com.rasti.skytune.data.repository.MusicRepository
import com.rasti.skytune.dataStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

sealed interface SearchUiState {
    object Idle : SearchUiState
    object Loading : SearchUiState
    data class Success(val songs: List<Song>) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

private val RECENT_KEY = stringPreferencesKey("recent_searches_v1")
private const val MAX_RECENT = 10
private const val SEPARATOR = "||"

class SearchViewModel(
    private val repository: MusicRepository,
    private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    // Recent searches — persisted in DataStore
    private val _recentSearches = MutableStateFlow<List<String>>(emptyList())
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    private var searchJob: Job? = null

    init {
        // Load saved recent searches on startup
        viewModelScope.launch {
            val saved = context.dataStore.data
                .map { prefs -> prefs[RECENT_KEY] ?: "" }
                .first()
            _recentSearches.value = if (saved.isBlank()) emptyList()
            else saved.split(SEPARATOR).filter { it.isNotBlank() }
        }
    }

    fun searchSongs(query: String) {
        if (query.isBlank()) {
            searchJob?.cancel()
            _uiState.value = SearchUiState.Idle
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400) // debounce

            _uiState.value = SearchUiState.Loading

            val result = repository.searchSongs(query)
            result.onSuccess { songs ->
                _uiState.value = SearchUiState.Success(songs)
            }.onFailure { exception ->
                _uiState.value = SearchUiState.Error(
                    exception.localizedMessage ?: "Failed to load data. Check your connection."
                )
            }
        }
    }

    /** Call when user confirms a search (presses Search on keyboard or taps a result). */
    fun addToRecent(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        val current = _recentSearches.value.toMutableList()
        current.remove(trimmed)        // remove duplicate
        current.add(0, trimmed)        // add to top
        val capped = current.take(MAX_RECENT)
        _recentSearches.value = capped
        viewModelScope.launch { persist(capped) }
    }

    fun clearAllRecent() {
        _recentSearches.value = emptyList()
        viewModelScope.launch { persist(emptyList()) }
    }

    private suspend fun persist(list: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[RECENT_KEY] = list.joinToString(SEPARATOR)
        }
    }

    companion object {
        fun factory(repository: MusicRepository, context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    SearchViewModel(repository, context) as T
            }
    }
}
