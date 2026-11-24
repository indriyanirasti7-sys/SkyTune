package com.rasti.skytune.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface AudiusApi {
    // Endpoint pencarian lagu di Audius
    @GET("v1/tracks/search")
    suspend fun searchSongs(
        @Query("query") query: String,
        @Query("app_name") appName: String = "SkyTune", // Wajib untuk Audius
        @Query("limit") limit: Int = 25
    ): AudiusResponse
}