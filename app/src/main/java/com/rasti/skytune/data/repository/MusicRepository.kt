package com.rasti.skytune.data.repository

import com.rasti.skytune.data.model.Song
import com.rasti.skytune.data.remote.ItunesApi
import com.rasti.skytune.data.remote.ItunesTrackDto

class MusicRepository(private val api: ItunesApi) {

    suspend fun searchSongs(query: String): Result<List<Song>> {
        if (query.isBlank()) return Result.success(emptyList())
        return try {
            val response = api.searchSongs(term = query)
            val songs = response.results.map { it.toSong() }
            Result.success(songs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        /** Singleton set by AppContainer so HomeViewModel can access it without DI framework. */
        lateinit var shared: MusicRepository
    }
}

fun ItunesTrackDto.toSong(): Song {
    // iTunes mengembalikan artwork 100x100; ganti ke 600x600 untuk kualitas lebih baik
    val coverUrl = artworkUrl100?.replace("100x100", "600x600") ?: ""

    return Song(
        id = trackId.toString(),
        title = trackName,
        artist = artistName,
        album = collectionName ?: "Single",
        coverUrl = coverUrl,
        previewUrl = previewUrl,
        trackUrl = trackViewUrl
    )
}
