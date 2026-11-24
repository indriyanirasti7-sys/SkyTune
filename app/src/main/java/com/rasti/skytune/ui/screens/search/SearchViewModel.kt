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
        // Jika kotak pencarian kosong, kembalikan ke Idle
        if (query.isBlank()) {
            searchJob?.cancel()
            _uiState.value = SearchUiState.Idle
            return
        }

        // Batalkan pencarian sebelumnya jika pengguna mengetik lagi
        searchJob?.cancel()

        searchJob = viewModelScope.launch {
            // Debounce 400ms
            delay(400)

            _uiState.value = SearchUiState.Loading

            val result = repository.searchSongs(query)

            result.onSuccess { songs ->
                // PERBAIKAN: Jika kosong, tetap kirim Success (list kosong),
                // jangan kirim Error.
                _uiState.value = SearchUiState.Success(songs)
            }.onFailure { exception ->
                _uiState.value = SearchUiState.Error(
                    exception.localizedMessage ?: "Gagal memuat data. Periksa koneksi internet."
                )
            }
        }
    }
}