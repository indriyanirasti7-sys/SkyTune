package com.rasti.skytune.di

import android.content.Context
import com.rasti.skytune.auth.AuthRepository
import com.rasti.skytune.auth.FirebaseAuthRepository
import com.rasti.skytune.BuildConfig
import com.rasti.skytune.data.remote.ItunesApi
import com.rasti.skytune.data.repository.LikedSongsRepository
import com.rasti.skytune.data.repository.MusicRepository
import com.rasti.skytune.data.repository.PersistentLikedSongsRepository
import com.rasti.skytune.friend.FirebaseFriendRepository
import com.rasti.skytune.friend.FriendRepository
import com.rasti.skytune.notification.NotificationRepository
import com.rasti.skytune.notification.PersistentNotificationRepository
import com.rasti.skytune.notification.RtdbNotificationListener
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
                    else HttpLoggingInterceptor.Level.NONE
        })
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://itunes.apple.com/")
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val itunesApi: ItunesApi = retrofit.create(ItunesApi::class.java)

    val musicRepository: MusicRepository           = MusicRepository(itunesApi)
    val notificationRepository: NotificationRepository =
        PersistentNotificationRepository(context)

    // ── MINIMAL MODE: Local only, no Firebase complications ──────────────────
    val authRepository: AuthRepository             = FirebaseAuthRepository(context)
    val friendRepository: FriendRepository         = com.rasti.skytune.friend.PersistentFriendRepository(
        context, 
        null,  // Don't pass notification repository to avoid initialization issues
        authRepository
    )
    val likedSongsRepository: LikedSongsRepository = PersistentLikedSongsRepository(context)

    /** DISABLED: Real-time listener temporarily to avoid crash */
    val rtdbNotificationListener: RtdbNotificationListener? = null
        // RtdbNotificationListener(notificationRepository)

    init {
        com.rasti.skytune.friend.PersistentFriendRepository.shared = 
            friendRepository as com.rasti.skytune.friend.PersistentFriendRepository
        PersistentNotificationRepository.shared  =
            notificationRepository as PersistentNotificationRepository
        PersistentLikedSongsRepository.shared    =
            likedSongsRepository as PersistentLikedSongsRepository
        FirebaseAuthRepository.shared            = authRepository as FirebaseAuthRepository
        MusicRepository.shared                   = musicRepository
    }
}
