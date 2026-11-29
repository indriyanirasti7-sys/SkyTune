package com.rasti.skytune

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rasti.skytune.di.AppContainer
import com.rasti.skytune.friend.FriendsRoute
import com.rasti.skytune.friend.SkyTab
import com.rasti.skytune.notification.NotificationType
import com.rasti.skytune.notification.createNotificationChannel
import com.rasti.skytune.ui.screens.home.HomeScreen
import com.rasti.skytune.ui.screens.inbox.InboxScreen
import com.rasti.skytune.ui.screens.notification.NotificationScreen
import com.rasti.skytune.ui.screens.search.SearchScreen
import com.rasti.skytune.ui.screens.settings.SettingsScreen
import com.rasti.skytune.ui.screens.liked.LikedSongsScreen
import com.rasti.skytune.ui.screens.player.PlayerScreen
import com.rasti.skytune.ui.screens.login.LoginScreen
import com.rasti.skytune.ui.screens.login.ChooseUsernameScreen
import com.rasti.skytune.friend.Friend
import com.rasti.skytune.data.model.Song
import com.rasti.skytune.ui.theme.LocalDarkTheme
import com.rasti.skytune.ui.theme.SkyTuneTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.launch
import java.util.Locale

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "skytune_settings")

object SettingsPrefs {
    val LANGUAGE_KEY     = stringPreferencesKey("language")
    val THEME_MODE_KEY   = stringPreferencesKey("theme_mode")
    val DISPLAY_NAME_KEY = stringPreferencesKey("profile_display_name")
    val USERNAME_KEY     = stringPreferencesKey("profile_username")
}

// ─── Screen identifiers ───────────────────────────────────────────────────────
private const val SCREEN_LOGIN          = "login"
private const val SCREEN_CHOOSE_USER    = "pilih_username"
private const val SCREEN_BERANDA        = "beranda"
private const val SCREEN_CARI           = "cari"
private const val SCREEN_KOTAK          = "kotak"
private const val SCREEN_TEMAN          = "teman"
private const val SCREEN_PEMUTAR        = "pemutar"
private const val SCREEN_PENGATURAN     = "pengaturan"
private const val SCREEN_LIKED          = "liked_songs"
private const val SCREEN_NOTIFIKASI     = "notifikasi"

/** Screens that are "root" tabs — back from them exits the app. */
private val ROOT_SCREENS = setOf(SCREEN_BERANDA, SCREEN_CARI, SCREEN_KOTAK, SCREEN_TEMAN)

class MainActivity : ComponentActivity() {
    private lateinit var appContainer: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appContainer = AppContainer(applicationContext)
        enableEdgeToEdge()

        createNotificationChannel(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                registerForActivityResult(ActivityResultContracts.RequestPermission()) {}
                    .launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val initialPrefs   = runBlocking { applicationContext.dataStore.data.first() }
        val savedLang      = initialPrefs[SettingsPrefs.LANGUAGE_KEY]  ?: "id"
        val savedThemeMode = initialPrefs[SettingsPrefs.THEME_MODE_KEY] ?: "system"

        val initialUser = runBlocking { appContainer.authRepository.getUser() }
        val startScreen = if (initialUser != null) SCREEN_BERANDA else SCREEN_LOGIN

        setContent {
            val authRepo   = remember { appContainer.authRepository }
            val friendRepo = remember { appContainer.friendRepository }
            val notifRepo  = remember { appContainer.notificationRepository }
            val likedRepo  = remember { appContainer.likedSongsRepository }

            val authUser         by authRepo.currentUser.collectAsState(initial = initialUser)
            val friendsList      by friendRepo.friends.collectAsState()
            val unreadCount      by notifRepo.unreadCount.collectAsState()
            val notificationsList by notifRepo.notifications.collectAsState()
            val likedCount       by likedRepo.likedSongs.collectAsState()

            val languageFlow  = remember { applicationContext.dataStore.data.map { it[SettingsPrefs.LANGUAGE_KEY]  ?: "id" } }
            val themeModeFlow = remember { applicationContext.dataStore.data.map { it[SettingsPrefs.THEME_MODE_KEY] ?: "system" } }

            val language  by languageFlow.collectAsState(initial = savedLang)
            val themeMode by themeModeFlow.collectAsState(initial = savedThemeMode)

            val coroutineScope = rememberCoroutineScope()

            val onLanguageChange: (String) -> Unit = { newLang ->
                coroutineScope.launch {
                    applicationContext.dataStore.edit { it[SettingsPrefs.LANGUAGE_KEY] = newLang }
                }
            }
            val onThemeModeChange: (String) -> Unit = { newMode ->
                coroutineScope.launch {
                    applicationContext.dataStore.edit { it[SettingsPrefs.THEME_MODE_KEY] = newMode }
                }
            }
            val onProfileUpdate: (String, String) -> Unit = { newName, newUsername ->
                coroutineScope.launch {
                    authRepo.updateDisplayName(newName)
                    authRepo.updateUsername(newUsername)
                    applicationContext.dataStore.edit { prefs ->
                        prefs[SettingsPrefs.DISPLAY_NAME_KEY] = newName
                        prefs[SettingsPrefs.USERNAME_KEY]     = newUsername
                    }
                }
            }

            val systemDark        = isSystemInDarkTheme()
            val resolvedDarkTheme = when (themeMode) {
                "dark"  -> true
                "light" -> false
                else    -> systemDark
            }

            val localizedContext = remember(language) {
                val locale = Locale.forLanguageTag(language)
                Locale.setDefault(locale)
                val config = Configuration(resources.configuration).apply { setLocale(locale) }
                @Suppress("DEPRECATION")
                resources.updateConfiguration(config, resources.displayMetrics)
                createConfigurationContext(config)
            }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                androidx.compose.ui.platform.LocalConfiguration provides localizedContext.resources.configuration,
                LocalDarkTheme provides resolvedDarkTheme,
            ) {
                SkyTuneTheme(darkTheme = resolvedDarkTheme) {

                    // ── Back-stack ────────────────────────────────────────────
                    // A simple list used as a stack. The last element is the current screen.
                    // rememberSaveable with a custom saver keeps it across recomposition.
                    var backStack by rememberSaveable {
                        mutableStateOf(listOf(startScreen))
                    }

                    val currentScreen = backStack.last()

                    /** Push a new screen onto the stack (no-op if already on top). */
                    fun push(screen: String) {
                        if (backStack.last() == screen) return
                        backStack = backStack + screen
                    }

                    /**
                     * Pop one screen off the stack.
                     * If nothing left to pop → returns to [SCREEN_BERANDA] or exits.
                     */
                    fun pop() {
                        when {
                            backStack.size > 1 -> backStack = backStack.dropLast(1)
                            currentScreen in ROOT_SCREENS -> finish()
                            else -> { backStack = listOf(SCREEN_BERANDA) }
                        }
                    }

                    /**
                     * Replace the entire stack (used for tab switches and logout).
                     */
                    fun replaceStack(vararg screens: String) {
                        backStack = screens.toList()
                    }

                    var selectedSong   by remember { mutableStateOf<Song?>(null) }
                    var sendModeTarget by remember { mutableStateOf<Friend?>(null) }
                    var suggestedUsername by remember { mutableStateOf("") }

                    // Auth-driven redirect — if logged out externally, clear stack → login
                    if (authUser == null &&
                        currentScreen !in setOf(SCREEN_LOGIN, SCREEN_CHOOSE_USER)) {
                        backStack = listOf(SCREEN_LOGIN)
                    }

                    val onNotificationClick: () -> Unit = { push(SCREEN_NOTIFIKASI) }

                    val onLongClickNotification: (() -> Unit)? = if (BuildConfig.DEBUG) {
                        {
                            coroutineScope.launch {
                                if ((0..1).random() == 0) friendRepo.simulateIncomingSong()
                                else friendRepo.simulateIncomingRequest()
                                Toast.makeText(this@MainActivity, "Simulasi notifikasi masuk", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else null

                    // Android system back button / gesture
                    BackHandler(enabled = true) {
                        when {
                            // On login screens, back = exit app
                            currentScreen in setOf(SCREEN_LOGIN, SCREEN_CHOOSE_USER) -> finish()

                            // Cancel send-mode while on search
                            currentScreen == SCREEN_CARI && sendModeTarget != null -> {
                                sendModeTarget = null
                                pop()
                            }

                            // Everything else: just pop
                            else -> pop()
                        }
                    }

                    Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
                        when (currentScreen) {

                            // ── Auth ──────────────────────────────────────────
                            SCREEN_LOGIN -> {
                                LoginScreen(
                                    authRepository       = authRepo,
                                    onLoginSuccess       = { replaceStack(SCREEN_BERANDA) },
                                    onNavigateToRegister = { /* TODO */ },
                                    onNeedsUsername      = {
                                        suggestedUsername = authUser?.username ?: ""
                                        push(SCREEN_CHOOSE_USER)
                                    },
                                    darkTheme = resolvedDarkTheme,
                                )
                            }

                            SCREEN_CHOOSE_USER -> {
                                ChooseUsernameScreen(
                                    authRepository    = authRepo,
                                    suggestedUsername = suggestedUsername,
                                    onDone            = { replaceStack(SCREEN_BERANDA) },
                                    darkTheme         = resolvedDarkTheme,
                                )
                            }

                            // ── Root tabs ─────────────────────────────────────
                            SCREEN_BERANDA -> {
                                HomeScreen(
                                    friendRepository         = friendRepo,
                                    musicRepository          = appContainer.musicRepository,
                                    onNavigateToCari         = { replaceStack(SCREEN_CARI) },
                                    onNavigateToKotak        = { replaceStack(SCREEN_KOTAK) },
                                    onNavigateToTeman        = { replaceStack(SCREEN_TEMAN) },
                                    onProfileClick           = { push(SCREEN_PENGATURAN) },
                                    onFriendClick            = { friend ->
                                        // Called when "Send song" tapped inside FriendDetailDialog
                                        // opened from Circle is Listening
                                        sendModeTarget = friend
                                        push(SCREEN_CARI)
                                    },
                                    onSongClick              = { song ->
                                        selectedSong = song
                                        push(SCREEN_PEMUTAR)
                                    },
                                    onMiniPlayerClick        = {
                                        if (selectedSong != null) push(SCREEN_PEMUTAR)
                                    },
                                    username                 = authUser?.username ?: "",
                                    displayName              = authUser?.displayName ?: "",
                                    unreadNotificationsCount = unreadCount,
                                    onNotificationClick      = onNotificationClick,
                                    onLongClickNotification  = onLongClickNotification,
                                    darkTheme                = resolvedDarkTheme,
                                )
                            }

                            SCREEN_CARI -> {
                                SearchScreen(
                                    appContainer     = appContainer,
                                    sendModeTarget   = sendModeTarget,
                                    onSongClick      = { song ->
                                        selectedSong = song
                                        push(SCREEN_PEMUTAR)
                                    },
                                    onNavigateToBeranda = {
                                        sendModeTarget = null
                                        replaceStack(SCREEN_BERANDA)
                                    },
                                    onNavigateToKotak = {
                                        sendModeTarget = null
                                        replaceStack(SCREEN_KOTAK)
                                    },
                                    onNavigateToTeman = {
                                        sendModeTarget = null
                                        replaceStack(SCREEN_TEMAN)
                                    },
                                    onProfileClick   = { push(SCREEN_PENGATURAN) },
                                    onCancelSendMode = {
                                        sendModeTarget = null
                                        pop()
                                    },
                                    unreadNotificationsCount = unreadCount,
                                    onNotificationClick      = onNotificationClick,
                                    onLongClickNotification  = onLongClickNotification,
                                    darkTheme                = resolvedDarkTheme,
                                )
                            }

                            SCREEN_KOTAK -> {
                                InboxScreen(
                                    onNavigateToBeranda = { replaceStack(SCREEN_BERANDA) },
                                    onNavigateToCari    = { replaceStack(SCREEN_CARI) },
                                    onNavigateToTeman   = { replaceStack(SCREEN_TEMAN) },
                                    onProfileClick      = { push(SCREEN_PENGATURAN) },
                                    unreadNotificationsCount = unreadCount,
                                    onNotificationClick      = onNotificationClick,
                                    onLongClickNotification  = onLongClickNotification,
                                    darkTheme                = resolvedDarkTheme,
                                )
                            }

                            SCREEN_TEMAN -> {
                                FriendsRoute(
                                    onSendToFriend = { friend ->
                                        sendModeTarget = friend
                                        push(SCREEN_CARI)
                                    },
                                    onTabSelected = { tab ->
                                        val dest = when (tab) {
                                            SkyTab.BERANDA -> SCREEN_BERANDA
                                            SkyTab.CARI    -> SCREEN_CARI
                                            SkyTab.KOTAK   -> SCREEN_KOTAK
                                            SkyTab.TEMAN   -> SCREEN_TEMAN
                                        }
                                        replaceStack(dest)
                                    },
                                    onProfileClick           = { push(SCREEN_PENGATURAN) },
                                    unreadNotificationsCount = unreadCount,
                                    onNotificationClick      = onNotificationClick,
                                    onLongClickNotification  = onLongClickNotification,
                                    darkTheme                = resolvedDarkTheme,
                                )
                            }

                            // ── Overlay screens ───────────────────────────────
                            SCREEN_PEMUTAR -> {
                                val song = selectedSong
                                if (song == null) {
                                    pop()
                                } else {
                                    PlayerScreen(
                                        song         = song,
                                        targetFriend = sendModeTarget,
                                        darkTheme    = resolvedDarkTheme,
                                        // Back goes to whichever screen pushed the player
                                        onBack       = { pop() },
                                        onSentToFriends = { names ->
                                            Toast.makeText(
                                                this@MainActivity,
                                                getString(R.string.toast_sent_to_friend, names),
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                            sendModeTarget = null
                                            replaceStack(SCREEN_TEMAN)
                                        },
                                    )
                                }
                            }

                            SCREEN_PENGATURAN -> {
                                SettingsScreen(
                                    language          = language,
                                    onLanguageChange  = onLanguageChange,
                                    themeMode         = themeMode,
                                    onThemeModeChange = onThemeModeChange,
                                    authUser          = authUser,
                                    authRepository    = authRepo,
                                    onProfileUpdate   = onProfileUpdate,
                                    friendsCount      = friendsList.size,
                                    sentSongsCount    = friendRepo.sentSongsCount,
                                    receivedSongsCount = friendRepo.receivedSongsCount,
                                    inviteCode        = authUser?.inviteCode ?: friendRepo.myInviteCode,
                                    // Back = pop → returns to whatever opened Settings
                                    onBackClick       = { pop() },
                                    onLikedSongsClick = { push(SCREEN_LIKED) },
                                    likedSongsCount   = likedCount.size,
                                    // Logout: clear entire stack → Login
                                    onLoggedOut       = { replaceStack(SCREEN_LOGIN) },
                                    darkTheme         = resolvedDarkTheme,
                                )
                            }

                            SCREEN_LIKED -> {
                                LikedSongsScreen(
                                    likedRepo      = likedRepo,
                                    // Back from Liked Songs → Settings (which pushed it)
                                    onBackClick    = { pop() },
                                    onSongClick    = { song ->
                                        selectedSong = song
                                        push(SCREEN_PEMUTAR)
                                    },
                                    onExploreMusic = { push(SCREEN_CARI) },
                                    darkTheme      = resolvedDarkTheme,
                                )
                            }

                            SCREEN_NOTIFIKASI -> {
                                NotificationScreen(
                                    notifications       = notificationsList,
                                    onNotificationClick = { notif ->
                                        coroutineScope.launch { notifRepo.markAsRead(notif.id) }
                                        val dest = when (notif.type) {
                                            NotificationType.SONG_SENT -> SCREEN_KOTAK
                                            NotificationType.FRIEND_REQUEST,
                                            NotificationType.REQUEST_ACCEPTED -> SCREEN_TEMAN
                                        }
                                        // Pop notification screen, then navigate to destination
                                        pop()
                                        replaceStack(dest)
                                    },
                                    onMarkAllRead = {
                                        coroutineScope.launch { notifRepo.markAllAsRead() }
                                    },
                                    onClearAll = {
                                        coroutineScope.launch { notifRepo.clearAll() }
                                    },
                                    // Back = pop → returns to screen that opened notifications
                                    onBackClick = { pop() },
                                    darkTheme   = resolvedDarkTheme,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
