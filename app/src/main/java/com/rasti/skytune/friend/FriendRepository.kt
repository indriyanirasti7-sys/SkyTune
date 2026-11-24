package com.rasti.skytune.friend


import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Kesalahan yang pesannya aman ditampilkan langsung ke pengguna. */
class FriendException(message: String) : Exception(message)

interface FriendRepository {
    val myUsername: String
    val myInviteCode: String
    val friends: StateFlow<List<Friend>>
    val incomingRequests: StateFlow<List<FriendRequest>>
    val outgoingRequests: StateFlow<List<FriendRequest>>
    val sentSongsCount: Int
    val receivedSongsCount: Int

    /** Kirim undangan lewat username (boleh diawali @) atau kode undangan. */
    suspend fun sendRequest(input: String): Result<Friend>
    suspend fun acceptRequest(requestId: String)
    suspend fun declineRequest(requestId: String)
    suspend fun cancelRequest(requestId: String)
    suspend fun removeFriend(friendId: String)
    suspend fun sharedHistory(friendId: String): List<SharedSong>
}

/**
 * Data contoh di memori, supaya halaman Teman bisa dicoba tanpa server.
 * Nanti ganti dengan implementasi Firebase / backend, cukup implement [FriendRepository].
 */
class InMemoryFriendRepository : FriendRepository {

    private class Account(val user: Friend, val inviteCode: String)

    private class HistorySeed(
        val title: String,
        val artist: String,
        val sentByMe: Boolean,
        val message: String?,
        val minutesAgo: Long,
        val previewUrl: String? = null,
    )

    override val myUsername: String = "kamu"
    override val myInviteCode: String = "SKY-ME01"
    override val sentSongsCount: Int = 14
    override val receivedSongsCount: Int = 21

    private val budi = Friend("u1", "budi.s", "Budi Santoso", 11)
    private val sari = Friend("u2", "sarii", "Sari Wulandari", 22)
    private val rina = Friend("u3", "rinaaa", "Rina Pratiwi", 33)
    private val dimas = Friend("u4", "dimas_k", "Dimas Kurniawan", 44)
    private val ayu = Friend("u5", "ayu.mp3", "Ayu Lestari", 55)
    private val fajar = Friend("u6", "fajar.w", "Fajar Wijaya", 66)
    private val maya = Friend("u7", "mayaa", "Maya Putri", 77)

    /** "Direktori pengguna" tiruan untuk mencari lewat username atau kode. */
    private val directory = listOf(
        Account(budi, "SKY-BD01"),
        Account(sari, "SKY-SR02"),
        Account(rina, "SKY-RN03"),
        Account(dimas, "SKY-DM04"),
        Account(ayu, "SKY-AY05"),
        Account(fajar, "SKY-FJ06"),
        Account(maya, "SKY-MY07"),
    )

    private val history: Map<String, List<HistorySeed>> = mapOf(
        "u1" to listOf(
            HistorySeed("Hati-Hati di Jalan", "Tulus", false, "lagu ini inget kamu", 5),
            HistorySeed("Secukupnya", "Hindia", true, "buat nemenin lembur", 180),
            HistorySeed("Dan", "Sheila On 7", false, null, 60 * 26),
        ),
        "u2" to listOf(
            HistorySeed("Gala Bunga Matahari", "Sal Priadi", true, "dengerin deh", 60 * 50),
            HistorySeed("Komang", "Raim Laode", false, "kangen", 60 * 24 * 4),
        ),
        "u3" to listOf(
            HistorySeed("Blinding Lights", "The Weeknd", false, "semangat!", 60 * 3),
        ),
    )

    private val _friends = MutableStateFlow(listOf(budi, sari, rina))
    private val _incoming = MutableStateFlow(
        listOf(FriendRequest("in-1", dimas), FriendRequest("in-2", ayu)),
    )
    private val _outgoing = MutableStateFlow<List<FriendRequest>>(emptyList())
    private var outgoingCounter = 0

    override val friends: StateFlow<List<Friend>> = _friends.asStateFlow()
    override val incomingRequests: StateFlow<List<FriendRequest>> = _incoming.asStateFlow()
    override val outgoingRequests: StateFlow<List<FriendRequest>> = _outgoing.asStateFlow()

    override suspend fun sendRequest(input: String): Result<Friend> {
        delay(300) // meniru jeda jaringan
        val key = input.trim().removePrefix("@").lowercase()
        if (key.isEmpty()) {
            return Result.failure(FriendException("Isi username atau kode undangan dulu."))
        }
        if (key == myUsername || key == myInviteCode.lowercase()) {
            return Result.failure(FriendException("Itu akunmu sendiri."))
        }
        val target = directory.firstOrNull {
            it.user.username.lowercase() == key || it.inviteCode.lowercase() == key
        }?.user
            ?: return Result.failure(
                FriendException("Pengguna tidak ditemukan. Periksa username atau kodenya."),
            )
        if (_friends.value.any { it.id == target.id }) {
            return Result.failure(FriendException("Kamu sudah berteman dengan ${target.displayName}."))
        }
        if (_outgoing.value.any { it.user.id == target.id }) {
            return Result.failure(FriendException("Undangan ke @${target.username} sudah dikirim."))
        }
        if (_incoming.value.any { it.user.id == target.id }) {
            return Result.failure(
                FriendException("${target.displayName} sudah mengundangmu. Cek bagian Undangan Masuk."),
            )
        }
        outgoingCounter++
        _outgoing.update { it + FriendRequest("out-$outgoingCounter", target) }
        return Result.success(target)
    }

    override suspend fun acceptRequest(requestId: String) {
        val request = _incoming.value.firstOrNull { it.id == requestId } ?: return
        _incoming.update { list -> list.filterNot { it.id == requestId } }
        _friends.update { list ->
            if (list.any { it.id == request.user.id }) list else list + request.user
        }
    }

    override suspend fun declineRequest(requestId: String) {
        _incoming.update { list -> list.filterNot { it.id == requestId } }
    }

    override suspend fun cancelRequest(requestId: String) {
        _outgoing.update { list -> list.filterNot { it.id == requestId } }
    }

    override suspend fun removeFriend(friendId: String) {
        _friends.update { list -> list.filterNot { it.id == friendId } }
    }

    override suspend fun sharedHistory(friendId: String): List<SharedSong> {
        val now = System.currentTimeMillis()
        return (history[friendId] ?: emptyList()).mapIndexed { index, seed ->
            SharedSong(
                id = "$friendId-$index",
                title = seed.title,
                artist = seed.artist,
                sentByMe = seed.sentByMe,
                message = seed.message,
                timestampMillis = now - seed.minutesAgo * 60_000L,
                previewUrl = seed.previewUrl,
            )
        }
    }

    companion object {
        val shared: InMemoryFriendRepository by lazy { InMemoryFriendRepository() }
    }
}
