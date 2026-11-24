package com.rasti.skytune

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rasti.skytune.di.AppContainer
import com.rasti.skytune.friend.FriendsRoute
import com.rasti.skytune.friend.InMemoryFriendRepository
import com.rasti.skytune.friend.SkyTab
import com.rasti.skytune.ui.screens.home.HomeScreen
import com.rasti.skytune.ui.screens.inbox.InboxScreen
import com.rasti.skytune.ui.screens.search.SearchScreen
import com.rasti.skytune.ui.screens.settings.SettingsScreen
import com.rasti.skytune.ui.theme.LocalDarkTheme
import com.rasti.skytune.ui.theme.SkyTuneTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.launch
import java.util.Locale

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "skytune_settings")

object SettingsPrefs {
    val LANGUAGE_KEY = stringPreferencesKey("language")
    val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
    val DISPLAY_NAME_KEY = stringPreferencesKey("profile_display_name")
    val USERNAME_KEY = stringPreferencesKey("profile_username")
}

class MainActivity : ComponentActivity() {
    private lateinit var appContainer: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appContainer = AppContainer()
        enableEdgeToEdge()

        val initialPrefs = runBlocking { applicationContext.dataStore.data.first() }
        val savedLang = initialPrefs[SettingsPrefs.LANGUAGE_KEY] ?: "id"
        val savedThemeMode = initialPrefs[SettingsPrefs.THEME_MODE_KEY] ?: "system"
        val savedDisplayName = initialPrefs[SettingsPrefs.DISPLAY_NAME_KEY] ?: "Rasti"
        val savedUsername = initialPrefs[SettingsPrefs.USERNAME_KEY] ?: "kamu"

        setContent {
            val friendRepo = remember { InMemoryFriendRepository.shared }
            val friendsList by friendRepo.friends.collectAsState()

            val languageFlow = remember {
                applicationContext.dataStore.data.map { it[SettingsPrefs.LANGUAGE_KEY] ?: "id" }
            }
            val themeModeFlow = remember {
                applicationContext.dataStore.data.map { it[SettingsPrefs.THEME_MODE_KEY] ?: "system" }
            }
            val displayNameFlow = remember {
                applicationContext.dataStore.data.map { it[SettingsPrefs.DISPLAY_NAME_KEY] ?: "Rasti" }
            }
            val usernameFlow = remember {
                applicationContext.dataStore.data.map { it[SettingsPrefs.USERNAME_KEY] ?: "kamu" }
            }

            val language by languageFlow.collectAsState(initial = savedLang)
            val themeMode by themeModeFlow.collectAsState(initial = savedThemeMode)
            val displayName by displayNameFlow.collectAsState(initial = savedDisplayName)
            val username by usernameFlow.collectAsState(initial = savedUsername)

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
                    applicationContext.dataStore.edit { prefs ->
                        prefs[SettingsPrefs.DISPLAY_NAME_KEY] = newName
                        prefs[SettingsPrefs.USERNAME_KEY] = newUsername
                    }
                }
            }

            val systemDark = isSystemInDarkTheme()
            val resolvedDarkTheme = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> systemDark
            }

            val localizedContext = remember(language) {
                val locale = Locale.forLanguageTag(language)
                val config = Configuration(resources.configuration).apply {
                    setLocale(locale)
                }
                createConfigurationContext(config)
            }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalDarkTheme provides resolvedDarkTheme
            ) {
                SkyTuneTheme(darkTheme = resolvedDarkTheme) {
                    var currentScreen by rememberSaveable { mutableStateOf("beranda") }
                    var sourceScreen by rememberSaveable { mutableStateOf("beranda") }

                    BackHandler(enabled = true) {
                        if (currentScreen == "pengaturan") {
                            currentScreen = sourceScreen
                        } else if (currentScreen != "beranda") {
                            currentScreen = "beranda"
                        } else {
                            finish()
                        }
                    }

                    Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
                        when (currentScreen) {
                            "beranda" -> {
                                HomeScreen(
                                    onNavigateToCari = { currentScreen = "cari" },
                                    onNavigateToKotak = { currentScreen = "kotak" },
                                    onNavigateToTeman = { currentScreen = "teman" },
                                    onProfileClick = {
                                        sourceScreen = currentScreen
                                        currentScreen = "pengaturan"
                                    },
                                    displayName = displayName,
                                    darkTheme = resolvedDarkTheme
                                )
                            }

                            "cari" -> {
                                SearchScreen(
                                    appContainer = appContainer,
                                    onNavigateToBeranda = { currentScreen = "beranda" },
                                    onNavigateToKotak = { currentScreen = "kotak" },
                                    onNavigateToTeman = { currentScreen = "teman" },
                                    onProfileClick = {
                                        sourceScreen = currentScreen
                                        currentScreen = "pengaturan"
                                    },
                                    darkTheme = resolvedDarkTheme
                                )
                            }

                            "kotak" -> {
                                InboxScreen(
                                    onNavigateToBeranda = { currentScreen = "beranda" },
                                    onNavigateToCari = { currentScreen = "cari" },
                                    onNavigateToTeman = { currentScreen = "teman" },
                                    onProfileClick = {
                                        sourceScreen = currentScreen
                                        currentScreen = "pengaturan"
                                    },
                                    darkTheme = resolvedDarkTheme
                                )
                            }

                            "teman" -> {
                                FriendsRoute(
                                    onSendToFriend = { friend ->
                                        Toast.makeText(
                                            this@MainActivity,
                                            getString(R.string.select_song_to_send, friend.displayName),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        currentScreen = "cari"
                                    },
                                    onTabSelected = { tab ->
                                        currentScreen = when (tab) {
                                            SkyTab.BERANDA -> "beranda"
                                            SkyTab.CARI -> "cari"
                                            SkyTab.KOTAK -> "kotak"
                                            SkyTab.TEMAN -> "teman"
                                        }
                                    },
                                    onProfileClick = {
                                        sourceScreen = currentScreen
                                        currentScreen = "pengaturan"
                                    },
                                    darkTheme = resolvedDarkTheme
                                )
                            }

                            "pengaturan" -> {
                                SettingsScreen(
                                    language = language,
                                    onLanguageChange = onLanguageChange,
                                    themeMode = themeMode,
                                    onThemeModeChange = onThemeModeChange,
                                    displayName = displayName,
                                    username = username,
                                    onProfileUpdate = onProfileUpdate,
                                    friendsCount = friendsList.size,
                                    sentSongsCount = friendRepo.sentSongsCount,
                                    receivedSongsCount = friendRepo.receivedSongsCount,
                                    inviteCode = friendRepo.myInviteCode,
                                    onBackClick = { currentScreen = sourceScreen },
                                    darkTheme = resolvedDarkTheme
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
