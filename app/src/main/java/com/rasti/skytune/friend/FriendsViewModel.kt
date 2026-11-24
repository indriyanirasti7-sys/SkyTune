package com.rasti.skytune.friend

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FriendItem(
    val friend: Friend,
    val sharedCount: Int,
)

data class InputMessage(
    val text: String,
    val isError: Boolean,
)

data class FriendDetailState(
    val friend: Friend,
    val history: List<SharedSong> = emptyList(),
    val isLoading: Boolean = true,
    val confirmRemove: Boolean = false,
    val playingSongId: String? = null,
)

data class FriendsUiState(
    val myUsername: String = "",
    val myInviteCode: String = "",
    val friends: List<FriendItem> = emptyList(),
    val incoming: List<FriendRequest> = emptyList(),
    val outgoing: List<FriendRequest> = emptyList(),
    val input: String = "",
    val inputMessage: InputMessage? = null,
    val isAdding: Boolean = false,
    val detail: FriendDetailState? = null,
)

class FriendsViewModel(
    private val repository: FriendRepository,
) : ViewModel() {

    private var mediaPlayer: MediaPlayer? = null

    private val _state = MutableStateFlow(
        FriendsUiState(
            myUsername = repository.myUsername,
            myInviteCode = repository.myInviteCode,
        ),
    )
    val state: StateFlow<FriendsUiState> = _state.asStateFlow()

    private val _events = Channel<String>(Channel.BUFFERED)

    /** Pesan singkat sekali tampil (ditampilkan sebagai Toast oleh layar). */
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.friends,
                repository.incomingRequests,
                repository.outgoingRequests,
            ) { friends, incoming, outgoing -> Triple(friends, incoming, outgoing) }
                .collect { (friends, incoming, outgoing) ->
                    val items = friends.map { friend ->
                        FriendItem(friend, repository.sharedHistory(friend.id).size)
                    }
                    _state.update {
                        it.copy(friends = items, incoming = incoming, outgoing = outgoing)
                    }
                }
        }
    }

    fun onInputChange(value: String) {
        _state.update { it.copy(input = value, inputMessage = null) }
    }

    fun onAddFriend() {
        val current = _state.value
        if (current.isAdding) return
        viewModelScope.launch {
            _state.update { it.copy(isAdding = true, inputMessage = null) }
            repository.sendRequest(current.input).fold(
                onSuccess = { friend ->
                    _state.update {
                        it.copy(
                            isAdding = false,
                            input = "",
                            inputMessage = InputMessage(
                                "Undangan terkirim ke @${friend.username}. Tunggu dia menerima ya.",
                                isError = false,
                            ),
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            isAdding = false,
                            inputMessage = InputMessage(
                                error.message ?: "Gagal mengirim undangan.",
                                isError = true,
                            ),
                        )
                    }
                },
            )
        }
    }

    fun onAccept(request: FriendRequest) {
        viewModelScope.launch {
            repository.acceptRequest(request.id)
            _events.trySend("Sekarang kamu berteman dengan ${request.user.displayName}")
        }
    }

    fun onDecline(request: FriendRequest) {
        viewModelScope.launch {
            repository.declineRequest(request.id)
            _events.trySend("Undangan dari ${request.user.displayName} ditolak")
        }
    }

    fun onCancelRequest(request: FriendRequest) {
        viewModelScope.launch {
            repository.cancelRequest(request.id)
            _events.trySend("Undangan ke ${request.user.displayName} dibatalkan")
        }
    }

    fun onFriendClick(friend: Friend) {
        stopPlayer()
        _state.update { it.copy(detail = FriendDetailState(friend)) }
        viewModelScope.launch {
            val history = repository.sharedHistory(friend.id)
            _state.update { state ->
                val detail = state.detail
                if (detail != null && detail.friend.id == friend.id) {
                    state.copy(detail = detail.copy(history = history, isLoading = false))
                } else {
                    state
                }
            }
        }
    }

    fun onDismissDetail() {
        stopPlayer()
        _state.update { it.copy(detail = null) }
    }

    fun onTogglePlaySong(item: SharedSong) {
        val rawPreviewUrl: String? = item.previewUrl
        val safeUrl = rawPreviewUrl?.trim().orEmpty()
        if (safeUrl.isEmpty()) {
            _events.trySend("Preview audio untuk \"${item.title}\" belum tersedia")
            return
        }

        val currentPlayingId = _state.value.detail?.playingSongId
        if (currentPlayingId == item.id) {
            stopPlayer()
            return
        }

        stopPlayer()
        updatePlayingSongId(item.id)

        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build(),
                )
                setDataSource(safeUrl)
                setOnCompletionListener {
                    updatePlayingSongId(null)
                }
                setOnErrorListener { _, _, _ ->
                    updatePlayingSongId(null)
                    _events.trySend("Gagal memutar audio")
                    true
                }
                prepareAsync()
                setOnPreparedListener { it.start() }
            }
        } catch (_: Exception) {
            updatePlayingSongId(null)
            _events.trySend("URL audio tidak valid")
        }
    }

    fun onRequestRemove() {
        _state.update { state ->
            val detail = state.detail
            if (detail == null) state else state.copy(detail = detail.copy(confirmRemove = true))
        }
    }

    fun onConfirmRemove() {
        val detail = _state.value.detail ?: return
        stopPlayer()
        viewModelScope.launch {
            repository.removeFriend(detail.friend.id)
            _state.update { it.copy(detail = null) }
            _events.trySend("${detail.friend.displayName} dihapus dari daftar temanmu")
        }
    }

    private fun updatePlayingSongId(songId: String?) {
        _state.update { state ->
            val currentDetail = state.detail ?: return@update state
            state.copy(detail = currentDetail.copy(playingSongId = songId))
        }
    }

    private fun stopPlayer() {
        mediaPlayer?.run {
            try {
                if (isPlaying) stop()
            } catch (_: IllegalStateException) {
            }
            reset()
            release()
        }
        mediaPlayer = null
        updatePlayingSongId(null)
    }

    override fun onCleared() {
        stopPlayer()
        super.onCleared()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { FriendsViewModel(InMemoryFriendRepository.shared) }
        }
    }
}