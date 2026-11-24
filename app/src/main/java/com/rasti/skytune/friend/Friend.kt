package com.rasti.skytune.friend


data class Friend(
    val id: String,
    val username: String,
    val displayName: String,
    val avatarSeed: Int,
)

/** Undangan pertemanan. [user] adalah orang di seberang (pengirim atau penerima). */
data class FriendRequest(
    val id: String,
    val user: Friend,
)

/** Satu lagu yang pernah dibagikan antara kamu dan seorang teman. */
data class SharedSong(
    val id: String,
    val title: String,
    val artist: String,
    val sentByMe: Boolean,
    val message: String?,
    val timestampMillis: Long,
    val previewUrl: String? = null,
)

/** Label waktu relatif dalam bahasa Indonesia, mis. "5 mnt lalu", "Kemarin". */
fun relativeTimeLabel(
    timestampMillis: Long,
    nowMillis: Long = System.currentTimeMillis(),
): String {
    val diff = (nowMillis - timestampMillis).coerceAtLeast(0L)
    val minutes = diff / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
        minutes < 1L -> "Baru saja"
        minutes < 60L -> "$minutes mnt lalu"
        hours < 24L -> "$hours jam lalu"
        days == 1L -> "Kemarin"
        else -> "$days hari lalu"
    }
}
