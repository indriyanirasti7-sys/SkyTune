package com.rasti.skytune.di

import com.rasti.skytune.BuildConfig
import com.rasti.skytune.data.remote.AudiusApi
import com.rasti.skytune.data.repository.MusicRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer {
    private val json = Json { ignoreUnknownKeys = true }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        })
        .build()

    // 1. Ubah Base URL ke Audius Discovery Provider
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://discoveryprovider.audius.co/") // <-- AUDIUS API
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    // 2. Ubah Interface API
    private val audiusApi: AudiusApi = retrofit.create(AudiusApi::class.java)

    // 3. Masukkan ke Repository
    val musicRepository: MusicRepository = MusicRepository(audiusApi)
}