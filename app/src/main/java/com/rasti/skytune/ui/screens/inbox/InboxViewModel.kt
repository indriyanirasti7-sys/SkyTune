package com.rasti.skytune.ui.screens.inbox


import androidx.lifecycle.ViewModel
import com.rasti.skytune.data.model.Song
import com.rasti.skytune.data.model.SongCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InboxViewModel : ViewModel() {
    // Data Dummy untuk simulasi
    private val _inboxItems = MutableStateFlow(
        listOf(
            SongCard(
                id = "1",
                song = Song(
                    id = "t1",
                    title = "Rumah Ke Rumah",
                    artist = "Hindia",
                    album = "Menari Dengan Bayangan",
                    coverUrl = "https://picsum.photos/200", // Gambar placeholder
                    previewUrl = null,
                    trackUrl = null
                ),
                senderName = "Budi",
                message = "Lagu ini inget kamu banget!",
                timeAgo = "5m lalu",
                isUnread = true
            ),
            SongCard(
                id = "2",
                song = Song(
                    id = "t2",
                    title = "Secukupnya",
                    artist = "Hindia",
                    album = "Menari Dengan Bayangan",
                    coverUrl = "https://picsum.photos/201",
                    previewUrl = null,
                    trackUrl = null
                ),
                senderName = "Sari",
                message = "Dengerin ini biar semangat!",
                timeAgo = "2j lalu",
                isUnread = false
            )
        )
    )
    val inboxItems: StateFlow<List<SongCard>> = _inboxItems.asStateFlow()

    fun markAsRead(id: String) {
        _inboxItems.value = _inboxItems.value.map {
            if (it.id == id) it.copy(isUnread = false) else it
        }
    }
}