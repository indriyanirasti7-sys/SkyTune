package com.rasti.skytune.widget

import com.rasti.skytune.data.model.Song

object WidgetState {
    // Data dummy yang akan muncul di widget
    var currentSong: Song? = Song(
        id = "w1",
        title = "Rumah Ke Rumah",
        artist = "Hindia",
        album = "Menari Dengan Bayangan",
        coverUrl = "https://picsum.photos/200",
        previewUrl = null,
        trackUrl = null
    )
    var senderName: String = "Budi"
}