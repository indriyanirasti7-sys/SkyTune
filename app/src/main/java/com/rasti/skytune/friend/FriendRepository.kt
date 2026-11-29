package com.rasti.skytune.friend

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.rasti.skytune.auth.AuthRepository
import com.rasti.skytune.dataStore
import com.rasti.skytune.data.model.Song
import com.rasti.skytune.notification.NotificationRepository
import com.rasti.skytune.notification.NotificationType
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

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
    /** Cek apakah username ada tanpa mengirim undangan. */
    suspend fun lookupUser(usernameOrCode: String): Result<Friend>
    suspend fun acceptRequest(requestId: String)
    suspend fun declineRequest(requestId: String)
    suspend fun cancelRequest(requestId: String)
    suspend fun removeFriend(friendId: String)
    suspend fun sharedHistory(friendId: String): List<SharedSong>
    val historyMap: StateFlow<Map<String, List<SharedSong>>>
    suspend fun sendSong(friendId: String, song: Song, message: String?): Result<Unit>
    suspend fun simulateIncomingSong()
    suspend fun simulateIncomingRequest()
}

@Serializable
data class FriendDataState(
    val isInitialized: Boolean = false,
    val friends: List<Friend> = emptyList(),
    val incomingRequests: List<FriendRequest> = emptyList(),
    val outgoingRequests: List<FriendRequest> = emptyList(),
    val history: Map<String, List<SharedSong>> = emptyMap(),
)

class PersistentFriendRepository(
    context: Context,
    private val notificationRepository: NotificationRepository? = null,
    private val authRepository: AuthRepository? = null,
) : FriendRepository {

    override val myUsername: String = "kamu"
    // myInviteCode is read from authRepository at runtime; fallback for tests/previews
    override val myInviteCode: String
        get() = _myInviteCodeFlow.value

    override val sentSongsCount: Int = 14
    override val receivedSongsCount: Int = 21

    private val _myInviteCodeFlow = MutableStateFlow("SKY-ME01")

    private val dataStore = context.dataStore
    private val json = Json { ignoreUnknownKeys = true }
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // ── Rate-limit keys for invite code attempts ──────────────────────────────
    private val ATTEMPTS_KEY = intPreferencesKey("invite_code_attempts")
    private val LOCKOUT_KEY  = longPreferencesKey("invite_code_lockout_until")
    private val MAX_ATTEMPTS = 5
    private val LOCKOUT_MS   = 60_000L // 1 minute

    private val budi = Friend("u1", "budi.s", "Budi Santoso", 11)
    private val sari = Friend("u2", "sarii", "Sari Wulandari", 22)
    private val rina = Friend("u3", "rinaaa", "Rina Pratiwi", 33)
    private val dimas = Friend("u4", "dimas_k", "Dimas Kurniawan", 44)
    private val ayu = Friend("u5", "ayu.mp3", "Ayu Lestari", 55)
    private val fajar = Friend("u6", "fajar.w", "Fajar Wijaya", 66)
    private val maya = Friend("u7", "mayaa", "Maya Putri", 77)

    private val directory = listOf(
        budi to "SKY-BD01",
        sari to "SKY-SR02",
        rina to "SKY-RN03",
        dimas to "SKY-DM04",
        ayu to "SKY-AY05",
        fajar to "SKY-FJ06",
        maya to "SKY-MY07",
    )

    private val defaultHistory = mapOf(
        "u1" to listOf(
            SharedSong("u1-0", "Hati-Hati di Jalan", "Tulus", false, "lagu ini inget kamu", System.currentTimeMillis() - 300_000L),
            SharedSong("u1-1", "Secukupnya", "Hindia", true, "buat nemenin lembur", System.currentTimeMillis() - 10_800_000L),
        ),
        "u2" to listOf(
            SharedSong("u2-0", "Gala Bunga Matahari", "Sal Priadi", true, "dengerin deh", System.currentTimeMillis() - 3_000_000_000L),
        ),
    )

    private val _friends = MutableStateFlow<List<Friend>>(emptyList())
    override val friends: StateFlow<List<Friend>> = _friends.asStateFlow()

    private val _incoming = MutableStateFlow<List<FriendRequest>>(emptyList())
    override val incomingRequests: StateFlow<List<FriendRequest>> = _incoming.asStateFlow()

    private val _outgoing = MutableStateFlow<List<FriendRequest>>(emptyList())
    override val outgoingRequests: StateFlow<List<FriendRequest>> = _outgoing.asStateFlow()

    private val _historyMap = MutableStateFlow<Map<String, List<SharedSong>>>(emptyMap())
    override val historyMap: StateFlow<Map<String, List<SharedSong>>> = _historyMap.asStateFlow()

    override suspend fun sendSong(friendId: String, song: Song, message: String?): Result<Unit> {
        val newSong = SharedSong(
            id = "sent-${System.currentTimeMillis()}-${(100..999).random()}",
            title = song.title,
            artist = song.artist,
            sentByMe = true,
            message = message?.trim()?.takeIf { it.isNotEmpty() },
            timestampMillis = System.currentTimeMillis(),
            previewUrl = song.previewUrl,
        )
        val currentHistory = _historyMap.value.toMutableMap()
        val list = currentHistory[friendId] ?: emptyList()
        currentHistory[friendId] = listOf(newSong) + list
        updateState { it.copy(history = currentHistory) }
        return Result.success(Unit)
    }

    init {
        scope.launch {
            dataStore.data.collect { prefs ->
                val jsonStr = prefs[STATE_KEY]
                val state = if (!jsonStr.isNullOrBlank()) {
                    try {
                        json.decodeFromString<FriendDataState>(jsonStr)
                    } catch (e: Exception) {
                        null
                    }
                } else {
                    null
                }

                if (state == null || !state.isInitialized) {
                    val initialState = FriendDataState(
                        isInitialized = true,
                        friends = listOf(budi, sari, rina),
                        incomingRequests = listOf(FriendRequest("in-1", dimas), FriendRequest("in-2", ayu)),
                        outgoingRequests = emptyList(),
                        history = defaultHistory
                    )
                    saveState(initialState)
                } else {
                    _friends.value = state.friends
                    _incoming.value = state.incomingRequests
                    _outgoing.value = state.outgoingRequests
                    _historyMap.value = state.history
                }
            }
        }
    }

    private suspend fun saveState(state: FriendDataState) {
        val jsonStr = json.encodeToString(state)
        dataStore.edit { prefs ->
            prefs[STATE_KEY] = jsonStr
        }
    }

    private suspend fun updateState(transform: (FriendDataState) -> FriendDataState) {
        val current = FriendDataState(
            isInitialized = true,
            friends = _friends.value,
            incomingRequests = _incoming.value,
            outgoingRequests = _outgoing.value,
            history = _historyMap.value
        )
        val updated = transform(current)
        _friends.value = updated.friends
        _incoming.value = updated.incomingRequests
        _outgoing.value = updated.outgoingRequests
        _historyMap.value = updated.history
        saveState(updated)
    }

    override suspend fun lookupUser(usernameOrCode: String): Result<Friend> {
        delay(300)
        val key = usernameOrCode.trim().removePrefix("@").lowercase()
        if (key.isEmpty()) return Result.failure(FriendException("Enter a username or invite code."))
        if (key == myUsername.lowercase()) return Result.failure(FriendException("That's your own account."))
        val target = directory.firstOrNull {
            it.first.username.lowercase() == key || it.second.lowercase() == key
        }?.first ?: return Result.failure(FriendException("User not found. Check the username or code."))
        return Result.success(target)
    }

    override suspend fun sendRequest(input: String): Result<Friend> {
        delay(300)
        val key = input.trim().removePrefix("@").lowercase()
        if (key.isEmpty()) {
            return Result.failure(FriendException("Enter a username or invite code first."))
        }
        if (key == myUsername || key == myInviteCode.lowercase()) {
            return Result.failure(FriendException("That's your own account."))
        }
        val target = directory.firstOrNull {
            it.first.username.lowercase() == key || it.second.lowercase() == key
        }?.first
            ?: return Result.failure(FriendException("User not found. Check the username or code."))

        if (_friends.value.any { it.id == target.id }) {
            return Result.failure(FriendException("You are already friends with ${target.displayName}."))
        }
        if (_outgoing.value.any { it.user.id == target.id }) {
            return Result.failure(FriendException("Request to @${target.username} already sent."))
        }
        if (_incoming.value.any { it.user.id == target.id }) {
            return Result.failure(FriendException("${target.displayName} already sent you a request."))
        }

        val newReq = FriendRequest("out-${System.currentTimeMillis()}", target)
        updateState { it.copy(outgoingRequests = it.outgoingRequests + newReq) }

        // Simulate outgoing request acceptance after 6 seconds (Firebase placeholder simulation)
        scope.launch {
            delay(6000L)
            simulateOutgoingAccepted(target)
        }

        return Result.success(target)
    }

    private suspend fun simulateOutgoingAccepted(target: Friend) {
        if (_outgoing.value.any { it.user.id == target.id }) {
            updateState {
                it.copy(
                    outgoingRequests = it.outgoingRequests.filterNot { req -> req.user.id == target.id },
                    friends = if (it.friends.any { f -> f.id == target.id }) it.friends else it.friends + target
                )
            }
            notificationRepository?.addNotification(
                title = "Undangan Diterima",
                message = "Undanganmu diterima oleh ${target.displayName}",
                type = NotificationType.REQUEST_ACCEPTED,
                targetId = target.id
            )
        }
    }

    override suspend fun acceptRequest(requestId: String) {
        val req = _incoming.value.firstOrNull { it.id == requestId } ?: return
        updateState {
            it.copy(
                incomingRequests = it.incomingRequests.filterNot { r -> r.id == requestId },
                friends = if (it.friends.any { f -> f.id == req.user.id }) it.friends else it.friends + req.user
            )
        }
    }

    override suspend fun declineRequest(requestId: String) {
        updateState {
            it.copy(incomingRequests = it.incomingRequests.filterNot { r -> r.id == requestId })
        }
    }

    override suspend fun cancelRequest(requestId: String) {
        updateState {
            it.copy(outgoingRequests = it.outgoingRequests.filterNot { r -> r.id == requestId })
        }
    }

    override suspend fun removeFriend(friendId: String) {
        updateState {
            it.copy(friends = it.friends.filterNot { f -> f.id == friendId })
        }
    }

    override suspend fun sharedHistory(friendId: String): List<SharedSong> {
        return _historyMap.value[friendId] ?: emptyList()
    }

    override suspend fun simulateIncomingSong() {
        val activeFriends = _friends.value
        val sender = if (activeFriends.isNotEmpty()) activeFriends.random() else budi
        val songTitles = listOf("Hati-Hati di Jalan" to "Tulus", "Secukupnya" to "Hindia", "Komang" to "Raim Laode", "Gala Bunga Matahari" to "Sal Priadi")
        val (title, artist) = songTitles.random()
        val newSong = SharedSong(
            id = "sim-${System.currentTimeMillis()}",
            title = title,
            artist = artist,
            sentByMe = false,
            message = "Coba dengerin lagu ini!",
            timestampMillis = System.currentTimeMillis()
        )
        val currentHistory = _historyMap.value.toMutableMap()
        val list = currentHistory[sender.id] ?: emptyList()
        currentHistory[sender.id] = listOf(newSong) + list
        updateState { it.copy(history = currentHistory) }

        notificationRepository?.addNotification(
            title = "Lagu Baru dari ${sender.displayName}",
            message = "${sender.displayName} mengirimimu lagu \"$title\"",
            type = NotificationType.SONG_SENT,
            targetId = sender.id
        )
    }

    override suspend fun simulateIncomingRequest() {
        val candidates = listOf(fajar, maya, rina)
        val target = candidates.random()
        if (_friends.value.any { it.id == target.id } || _incoming.value.any { it.user.id == target.id }) return
        val newReq = FriendRequest("in-sim-${System.currentTimeMillis()}", target)
        updateState { it.copy(incomingRequests = it.incomingRequests + newReq) }

        notificationRepository?.addNotification(
            title = "Permintaan Pertemanan",
            message = "${target.displayName} ingin berteman denganmu",
            type = NotificationType.FRIEND_REQUEST,
            targetId = target.id
        )
    }

    companion object {
        private val STATE_KEY = stringPreferencesKey("persistent_friend_repo_state_json")
        lateinit var shared: FriendRepository
    }
}
