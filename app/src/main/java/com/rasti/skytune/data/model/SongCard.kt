package com.rasti.skytune.data.model

data class SongCard(
    val id: String,
    val song: Song,
    val senderName: String,
    val message: String,
    val timeAgo: String,
    val isUnread: Boolean = true
)