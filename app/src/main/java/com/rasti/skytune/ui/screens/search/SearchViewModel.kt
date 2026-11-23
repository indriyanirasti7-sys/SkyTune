package com.rasti.skytune.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rasti.skytune.data.model.Song
import com.rasti.skytune.data.repository.MusicRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SearchUiState {
    object Idle : SearchUiState
    object Loading : SearchUiState
    data class Success(val songs: List<Song>) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

class SearchViewModel(private val repository: MusicRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun searchSongs(query: String) {
        if (query.isBlank()) {
            _uiState.value = SearchUiState.Idle
            return
        }

        // Debounce 400ms (sesuai instruksi)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            _uiState.value = SearchUiState.Loading
            val result = repository.searchSongs(query)
            result.onSuccess { songs ->
                if (songs.isEmpty()) {
                    _uiState.value = SearchUiState.Error("Lagu tidak ditemukan.")
                } else {
                    _uiState.value = SearchUiState.Success(songs)
                }
            }.onFailure {
                _uiState.value = SearchUiState.Error("Gagal memuat data. Periksa koneksi internet.")
            }
        }
    }
}