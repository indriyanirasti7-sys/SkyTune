package com.rasti.skytune.data.repository

import com.rasti.skytune.data.model.Song
import com.rasti.skytune.data.remote.AudiusApi
import com.rasti.skytune.data.remote.AudiusTrackDto

class MusicRepository(private val api: AudiusApi) {

    suspend fun searchSongs(query: String): Result<List<Song>> {
        return try {
            val response = api.searchSongs(query = query)
            val songs = response.data?.map { it.toSong() } ?: emptyList()
            Result.success(songs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

// Mapper dari Audius DTO ke Model Song Aplikasi kita
fun AudiusTrackDto.toSong(): Song {
    // Ambil gambar resolusi tinggi (480x480), jika tidak ada pakai 150x150
    val coverUrl = artwork?.cover480 ?: artwork?.cover150 ?: ""

    // URL Streaming Audio (ExoPlayer akan otomatis memutar ini)
    val streamUrl = stream?.url?.takeIf { it.isNotBlank() }
        ?: "https://api.audius.co/v1/tracks/$id/stream?app_name=SkyTune"

    return Song(
        id = id,
        title = title,
        artist = user?.name ?: "Unknown Artist",
        album = "Audius Single", // Audius tidak selalu punya nama album
        coverUrl = coverUrl,
        previewUrl = streamUrl, // Kita masukkan URL streaming ke previewUrl
        trackUrl = "https://audius.co/track/$id" // Link web Audius
    )
}