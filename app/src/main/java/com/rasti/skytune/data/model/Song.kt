package com.rasti.skytune.data.model

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val coverUrl: String,
    val previewUrl: String?,
    val trackUrl: String?
)