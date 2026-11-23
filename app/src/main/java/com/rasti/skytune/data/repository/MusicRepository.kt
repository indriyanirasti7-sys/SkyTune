package com.rasti.skytune.data.repository

import com.rasti.skytune.data.model.Song
import com.rasti.skytune.data.remote.ItunesApi
import com.rasti.skytune.data.remote.ItunesSongDto

class MusicRepository(private val api: ItunesApi) {

    suspend fun searchSongs(query: String): Result<List<Song>> {
        return try {
            val response = api.searchSongs(term = query)
            val songs = response.results.map { it.toSong() }
            Result.success(songs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

// Fungsi pembantu untuk mengubah data iTunes ke Model Aplikasi kita
fun ItunesSongDto.toSong(): Song {
    // Ganti resolusi gambar 100x100 menjadi 600x600
    val highResCover = artworkUrl100?.replace("100x100", "600x600") ?: ""

    return Song(
        id = trackId.toString(),
        title = trackName ?: "Unknown Title",
        artist = artistName ?: "Unknown Artist",
        album = collectionName ?: "Unknown Album",
        coverUrl = highResCover,
        previewUrl = previewUrl,
        trackUrl = trackViewUrl
    )
}