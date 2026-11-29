package com.rasti.skytune.ui.screens.home

import androidx.annotation.StringRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rasti.skytune.R
import com.rasti.skytune.data.model.Song
import com.rasti.skytune.friend.Friend
import com.rasti.skytune.friend.FriendDetailDialogFromHome
import com.rasti.skytune.friend.FriendRepository
import com.rasti.skytune.friend.FriendsViewModel
import com.rasti.skytune.ui.components.PixelAvatar
import com.rasti.skytune.ui.components.PixelGlyph
import com.rasti.skytune.ui.components.PixelIconButtonWithBadge
import kotlin.math.floor
import kotlin.math.roundToInt

// ─────────────────────────────────────────────────────────────────────────────
//  Bottom tab enum
// ─────────────────────────────────────────────────────────────────────────────
private enum class HomeTab(@StringRes val labelRes: Int) {
    BERANDA(R.string.tab_beranda),
    CARI(R.string.tab_cari),
    KOTAK(R.string.tab_kotak),
    TEMAN(R.string.tab_teman),
}

// ─────────────────────────────────────────────────────────────────────────────
//  HomeScreen
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun HomeScreen(
    friendRepository: FriendRepository? = null,
    musicRepository: com.rasti.skytune.data.repository.MusicRepository? = null,
    onNavigateToCari: () -> Unit = {},
    onNavigateToKotak: () -> Unit = {},
    onNavigateToTeman: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onFriendClick: (Friend) -> Unit = {},
    onSongClick: (Song) -> Unit = {},
    onMiniPlayerClick: () -> Unit = {},
    username: String = "",
    displayName: String = "",
    unreadNotificationsCount: Int = 0,
    onNotificationClick: () -> Unit = {},
    onLongClickNotification: (() -> Unit)? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val vm: HomeViewModel = viewModel(
        factory = remember(friendRepository, musicRepository) {
            val fr = friendRepository
                ?: com.rasti.skytune.friend.PersistentFriendRepository.shared
            val mr = musicRepository
                ?: com.rasti.skytune.data.repository.MusicRepository.shared
            HomeViewModel.factory(fr, mr)
        }
    )
    val state by vm.state.collectAsState()

    // FriendsViewModel to handle friend detail dialog — reuse existing logic
    val friendsVm: com.rasti.skytune.friend.FriendsViewModel = viewModel(
        factory = com.rasti.skytune.friend.FriendsViewModel.Factory
    )
    val friendsState by friendsVm.state.collectAsState()

    // Refresh greeting when app comes back to foreground
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) vm.refreshGreeting()
        }
        lifecycle.addObserver(obs)
        onDispose { lifecycle.removeObserver(obs) }
    }

    // Stop preview when leaving screen
    DisposableEffect(Unit) { onDispose { vm.stopPopularPreview() } }

    CompositionLocalProvider(LocalHomePal provides if (darkTheme) DarkHomePal else LightHomePal) {
        MaterialTheme(colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()) {
            val p = LocalHomePal.current

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(p.bg),
            ) {
                HomePxTopBar(
                    tag = stringResource(R.string.tag_home),
                    onProfileClick = onProfileClick,
                    unreadNotificationsCount = unreadNotificationsCount,
                    onNotificationClick = onNotificationClick,
                    onLongClickNotification = onLongClickNotification,
                )

                // Scrollable content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Spacer(Modifier.height(0.dp))

                    // ── Greeting card ───────────────────────────────────────
                    HomeGreetingCard(
                        greeting = state.greeting,
                        name = username.ifBlank { displayName.ifBlank { "there" } },
                        onHeadphoneClick = {
                            // "Coming soon" — headphone opens last/random song
                            // For now navigate to Search so user can pick a song
                            onNavigateToCari()
                        },
                    )

                    // ── Quick actions ───────────────────────────────────────
                    HomeQuickActions(
                        onCariClick = onNavigateToCari,
                        onKirimClick = onNavigateToTeman,
                    )

                    // ── Circle is Listening ─────────────────────────────────
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeSectionHeader(
                            title = stringResource(R.string.section_circle_listening),
                            glyph = HomeGlyph.GROUP,
                            actionText = stringResource(R.string.btn_see_all),
                            onActionClick = onNavigateToTeman,
                        )
                        HomeFriendActivityRow(
                            friends = state.friends,
                            // Opens FriendDetailDialog in-place, not navigate away
                            onFriendClick = friendsVm::onFriendClick,
                        )
                    }

                    // ── Popular Songs ───────────────────────────────────────
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeSectionHeader(
                            title = stringResource(R.string.section_popular_songs),
                            glyph = HomeGlyph.NOTE,
                            actionText = stringResource(R.string.btn_others),
                            onActionClick = onNavigateToCari,
                        )
                        HomePopularSongsColumn(
                            songs = state.popularSongs,
                            status = state.popularStatus,
                            playingId = state.playingPopularId,
                            positionMs = state.popularPositionMs,
                            durationMs = state.popularDurationMs,
                            onTogglePlay = vm::togglePopularPreview,
                            onRetry = vm::retryLoadPopular,
                            onRowClick = { song ->
                                val domainSong = Song(
                                    id = song.id,
                                    title = song.title,
                                    artist = song.artist,
                                    album = "Popular",
                                    coverUrl = song.coverUrl,
                                    previewUrl = song.previewUrl,
                                    trackUrl = null,
                                )
                                vm.stopPopularPreview()
                                onSongClick(domainSong)
                            },
                        )
                    }

                    // ── Mood card ───────────────────────────────────────────
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeSectionHeader(
                            title = stringResource(R.string.section_mood_today),
                            glyph = HomeGlyph.SPARK,
                        )
                        HomeMoodCard(onLihatClick = onNavigateToCari)
                    }

                    Spacer(Modifier.height(12.dp))
                }

                // ── Mini player ─────────────────────────────────────────────
                val mini = state.miniPlayer
                if (mini.song != null) {
                    HomeMiniPlayer(
                        song = mini.song,
                        isPlaying = mini.isPlaying,
                        onClick = onMiniPlayerClick,
                    )
                }

                HomePxBottomBar(
                    selected = HomeTab.BERANDA,
                    onSelect = { tab ->
                        when (tab) {
                            HomeTab.BERANDA -> Unit
                            HomeTab.CARI    -> onNavigateToCari()
                            HomeTab.KOTAK   -> onNavigateToKotak()
                            HomeTab.TEMAN   -> onNavigateToTeman()
                        }
                    },
                )
            }

            // ── Friend detail dialog from Circle is Listening ───────────────
            friendsState.detail?.let { detail ->
                com.rasti.skytune.friend.FriendDetailDialogFromHome(
                    detail           = detail,
                    darkTheme        = darkTheme,
                    onDismiss        = friendsVm::onDismissDetail,
                    onSendToFriend   = { friend ->
                        friendsVm.onDismissDetail()
                        // Navigate to Search in send-mode — caller handles via onFriendClick
                        onFriendClick(friend)
                    },
                    onTogglePlaySong = friendsVm::onTogglePlaySong,
                    onRequestRemove  = friendsVm::onRequestRemove,
                    onConfirmRemove  = friendsVm::onConfirmRemove,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Top bar
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun HomePxTopBar(
    tag: String,
    onProfileClick: () -> Unit,
    unreadNotificationsCount: Int = 0,
    onNotificationClick: () -> Unit = {},
    onLongClickNotification: (() -> Unit)? = null,
) {
    val p = LocalHomePal.current
    Column(Modifier.fillMaxWidth().background(p.bg)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HomeMascotCat(cell = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("SKYTUNE", style = HomeType.headL, color = p.ink, maxLines = 1)
                Spacer(Modifier.width(10.dp))
                HomePxTag(tag, HomePalette.Yellow, rotation = -3f)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PixelIconButtonWithBadge(
                    glyph = PixelGlyph.BELL,
                    description = stringResource(R.string.notification_title),
                    badgeCount = unreadNotificationsCount,
                    onClick = onNotificationClick,
                    onLongClick = onLongClickNotification,
                )
                HomePxIconButton(
                    glyph = HomeGlyph.PERSON,
                    description = stringResource(R.string.settings_title),
                    onClick = onProfileClick,
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(p.outline))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Bottom bar
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun HomePxBottomBar(selected: HomeTab, onSelect: (HomeTab) -> Unit) {
    val p = LocalHomePal.current
    Column(Modifier.fillMaxWidth().background(p.bg)) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(p.outline))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(80.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomeTab.entries.forEach { tab ->
                HomeBottomTabItem(tab = tab, isSelected = tab == selected, onClick = { onSelect(tab) })
            }
        }
    }
}

@Composable
private fun HomeBottomTabItem(tab: HomeTab, isSelected: Boolean, onClick: () -> Unit) {
    val p = LocalHomePal.current
    val shape = remember { HomeSteppedShape(3.dp) }
    val glyph = when (tab) {
        HomeTab.BERANDA -> HomeGlyph.NOTE
        HomeTab.CARI    -> HomeGlyph.SEARCH
        HomeTab.KOTAK   -> HomeGlyph.MAIL
        HomeTab.TEMAN   -> HomeGlyph.GROUP
    }
    val labelText = stringResource(tab.labelRes)
    Column(
        modifier = Modifier
            .offset(y = if (isSelected) (-4).dp else 0.dp)
            .width(68.dp)
            .height(56.dp)
            .then(
                if (isSelected) Modifier
                    .homePixelShadow(p.shadow, shape, 3.dp)
                    .background(HomePalette.Yellow, shape)
                    .border(2.dp, p.outline, shape)
                else Modifier
            )
            .clickable(role = Role.Tab, onClickLabel = labelText, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val tint = if (isSelected) HomePalette.Ink else p.muted
        HomePxIcon(glyph, tint = tint, iconSize = 24.dp)
        Spacer(Modifier.height(2.dp))
        Text(labelText, style = HomeType.labelSm, color = tint, maxLines = 1)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Greeting card
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun HomeGreetingCard(greeting: String, name: String, onHeadphoneClick: () -> Unit) {
    val p = LocalHomePal.current
    val shape = remember { HomeSteppedShape(2.dp) }
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    HomePxCard(color = p.card) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row {
                    Text(
                        text = "$greeting, ",
                        style = HomeType.head,
                        color = p.ink,
                        maxLines = 1,
                    )
                    Text(
                        text = name,
                        style = HomeType.head,
                        color = p.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = HomeType.bodySm,
                    color = p.muted,
                )
            }
            Spacer(Modifier.width(12.dp))
            // Headphone button — pressed effect
            Box(
                modifier = Modifier
                    .offset(if (pressed) 2.dp else 0.dp, if (pressed) 2.dp else 0.dp)
                    .size(56.dp)
                    .homePixelShadow(p.shadow, shape, if (pressed) 0.dp else 2.dp)
                    .background(HomePalette.Yellow, shape)
                    .border(2.dp, p.outline, shape)
                    .clickable(interactionSource = src, indication = null, role = Role.Button, onClick = onHeadphoneClick),
                contentAlignment = Alignment.Center,
            ) {
                HomePxIcon(HomeGlyph.HEADPHONE, tint = HomePalette.Ink, iconSize = 28.dp)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Quick action buttons
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun HomeQuickActions(onCariClick: () -> Unit, onKirimClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HomePxButton(
            onClick = onCariClick,
            modifier = Modifier.weight(1f),
            color = HomePalette.Lavender,
        ) {
            HomePxIcon(HomeGlyph.SEARCH, tint = HomePalette.LavenderInk, iconSize = 18.dp)
            Spacer(Modifier.width(6.dp))
            Text(
                stringResource(R.string.btn_search_songs).uppercase(),
                style = HomeType.label,
                color = HomePalette.LavenderInk,
                maxLines = 1,
            )
        }
        HomePxButton(
            onClick = onKirimClick,
            modifier = Modifier.weight(1f),
            color = HomePalette.Peach,
        ) {
            HomePxIcon(HomeGlyph.SEND, tint = HomePalette.Ink, iconSize = 18.dp)
            Spacer(Modifier.width(6.dp))
            Text(
                stringResource(R.string.btn_send_music).uppercase(),
                style = HomeType.label,
                color = HomePalette.Ink,
                maxLines = 1,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Section header
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun HomeSectionHeader(
    title: String,
    glyph: HomeGlyph,
    actionText: String? = null,
    onActionClick: () -> Unit = {},
) {
    val p = LocalHomePal.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HomePxIcon(glyph, tint = p.muted, iconSize = 14.dp)
            Spacer(Modifier.width(6.dp))
            Text(title.uppercase(), style = HomeType.labelSm, color = p.muted)
        }
        if (actionText != null) {
            val src = remember { MutableInteractionSource() }
            val pressed by src.collectIsPressedAsState()
            Text(
                text = actionText.uppercase(),
                style = HomeType.labelSm,
                color = if (p.dark) HomePalette.Coral else HomePalette.Red,
                modifier = Modifier
                    .offset(if (pressed) 1.dp else 0.dp, if (pressed) 1.dp else 0.dp)
                    .heightIn(min = 44.dp)
                    .clickable(interactionSource = src, indication = null, role = Role.Button, onClick = onActionClick)
                    .padding(vertical = 10.dp),
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Circle is Listening row
// ─────────────────────────────────────────────────────────────────────────────
private data class FriendSongPreview(val name: String, val song: String, val seed: Int)

@Composable
private fun HomeFriendActivityRow(
    friends: List<Friend>,
    onFriendClick: (Friend) -> Unit,
) {
    val p = LocalHomePal.current

    // Fallback dummy list when no real friends yet
    val dummyFriends = remember {
        listOf(
            FriendSongPreview("Ayu", "Hindia - Secukupnya", 11),
            FriendSongPreview("Bima", "Bernadya - Untungnya", 22),
            FriendSongPreview("Citra", "Sal Priadi - Gala", 33),
            FriendSongPreview("Dika", "Feast - Nina", 44),
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (friends.isEmpty()) {
            // Dummy cards
            dummyFriends.forEach { dummy ->
                HomePxCard(
                    modifier = Modifier.width(136.dp),
                    color = p.card,
                    contentPadding = PaddingValues(10.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PixelAvatar(seed = dummy.seed, avatarSize = 48.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(dummy.name, style = HomeType.titleSm, color = p.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(dummy.song, style = HomeType.bodySm, color = p.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        } else {
            friends.take(8).forEach { friend ->
                HomePxCard(
                    modifier = Modifier.width(136.dp),
                    color = p.card,
                    contentPadding = PaddingValues(10.dp),
                    onClick = { onFriendClick(friend) },
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PixelAvatar(seed = friend.avatarSeed, avatarSize = 48.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = friend.displayName,
                            style = HomeType.titleSm,
                            color = p.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        
                        // Show username
                        Text(
                            text = "@${friend.username}",
                            style = HomeType.bodySm,
                            color = p.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Popular Songs column
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun HomePopularSongsColumn(
    songs: List<PopularSongData>,
    status: PopularSongsStatus,
    playingId: String?,
    positionMs: Long,
    durationMs: Long,
    onTogglePlay: (PopularSongData) -> Unit,
    onRetry: () -> Unit,
    onRowClick: (PopularSongData) -> Unit,
) {
    val p = LocalHomePal.current
    val rankShape = remember { HomeSteppedShape(2.dp) }

    // Loading skeleton
    if (status == PopularSongsStatus.LOADING && songs.isEmpty()) {
        val skeletonColor = p.cardAlt
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(4) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(end = 4.dp, bottom = 4.dp)
                        .background(skeletonColor, HomeSteppedShape(3.dp))
                        .border(2.dp, p.outline, HomeSteppedShape(3.dp)),
                )
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        songs.forEachIndexed { index, item ->
            val isPlaying = playingId == item.id
            val rowBg     = if (isPlaying) HomePalette.Yellow.copy(alpha = 0.18f) else p.card
            val rowBorder = if (isPlaying) HomePalette.Yellow else p.outline

            // ── extract strings BEFORE entering non-@Composable lambdas ──
            val playDesc  = stringResource(R.string.play_song, item.title)
            val stopDesc  = stringResource(R.string.btn_stop)
            val btnDesc   = if (isPlaying) stopDesc else playDesc

            HomePxCard(
                color = rowBg,
                contentPadding = PaddingValues(10.dp),
                onClick = { onRowClick(item) },
                borderColor = rowBorder,
                borderWidth = if (isPlaying) 3.dp else 2.dp,
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Rank badge
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    if (index < 3) HomePalette.Yellow else p.cardAlt,
                                    rankShape,
                                )
                                .border(2.dp, p.outline, rankShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text  = "${index + 1}",
                                style = HomeType.labelSm,
                                color = HomePalette.Ink,
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text     = item.title,
                                style    = HomeType.titleSm,
                                color    = p.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text     = "${item.artist} · ${item.duration}",
                                style    = HomeType.bodySm,
                                color    = p.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))

                        // Play / Pause button — 44×44 dp, pressed effect
                        val btnSrc     = remember { MutableInteractionSource() }
                        val btnPressed by btnSrc.collectIsPressedAsState()
                        val btnShape   = remember { HomeSteppedShape(2.dp) }
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = if (btnPressed) 2.dp else 0.dp,
                                    y = if (btnPressed) 2.dp else 0.dp,
                                )
                                .size(44.dp)
                                .homePixelShadow(
                                    p.shadow, btnShape,
                                    if (btnPressed) 0.dp else 2.dp,
                                )
                                .background(
                                    if (isPlaying) HomePalette.Yellow else p.card,
                                    btnShape,
                                )
                                .border(2.dp, p.outline, btnShape)
                                // ✅ FIX: use pre-extracted string, not stringResource inside semantics
                                .semantics { contentDescription = btnDesc }
                                .clickable(
                                    interactionSource = btnSrc,
                                    indication        = null,
                                    role              = Role.Button,
                                    onClick           = { onTogglePlay(item) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            HomePxIcon(
                                glyph    = if (isPlaying) HomeGlyph.PAUSE else HomeGlyph.PLAY,
                                tint     = p.ink,
                                iconSize = 22.dp,
                            )
                        }
                    }

                    // Thin progress bar while playing
                    if (isPlaying) {
                        Spacer(Modifier.height(6.dp))
                        val fraction = if (durationMs > 0)
                            (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
                        else 0f
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .background(p.muted.copy(alpha = 0.2f))
                                .border(1.dp, p.muted.copy(alpha = 0.3f)),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(fraction.coerceAtLeast(0.01f))
                                    .fillMaxSize()
                                    .background(HomePalette.Yellow),
                            )
                        }
                    }
                }
            }
        }

        // Error / retry banner (shown when fetch failed but we have fallback data)
        if (status == PopularSongsStatus.ERROR) {
            val retryShape = remember { HomeSteppedShape(3.dp) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .homePixelShadow(p.shadow, retryShape, 3.dp)
                    .background(HomePalette.PeachSoft, retryShape)
                    .border(2.dp, p.outline, retryShape)
                    .clickable(role = Role.Button, onClick = onRetry)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text  = stringResource(R.string.error_load_data),
                    style = HomeType.bodySm,
                    color = HomePalette.PeachInk,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text  = stringResource(R.string.player_retry),
                    style = HomeType.label,
                    color = HomePalette.PeachInk,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Mood card
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun HomeMoodCard(onLihatClick: () -> Unit) {
    HomePxCard(color = HomePalette.Mint) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomePxIcon(HomeGlyph.SPARK, tint = HomePalette.MintInk, iconSize = 24.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.home_mood_title), style = HomeType.head, color = HomePalette.Ink)
                Text(stringResource(R.string.home_mood_desc), style = HomeType.bodySm, color = HomePalette.Ink.copy(alpha = 0.8f))
            }
            Spacer(Modifier.width(8.dp))
            HomePxButton(onClick = onLihatClick, modifier = Modifier.width(84.dp), color = HomePalette.Yellow) {
                Text(stringResource(R.string.btn_see), style = HomeType.label, color = HomePalette.Ink, maxLines = 1)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Mini player
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun HomeMiniPlayer(
    song: Song,
    isPlaying: Boolean,
    onClick: () -> Unit,
) {
    val p = LocalHomePal.current
    val shape = remember { HomeSteppedShape(0.dp) }
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(HomePalette.Yellow)
            .border(width = 2.dp, color = p.outline)
            .clickable(interactionSource = src, indication = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HomePxIcon(HomeGlyph.NOTE, tint = HomePalette.Ink, iconSize = 20.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(song.title, style = HomeType.titleSm, color = HomePalette.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.artist, style = HomeType.bodySm, color = HomePalette.Ink.copy(alpha = 0.75f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            HomePxIcon(if (isPlaying) HomeGlyph.PAUSE else HomeGlyph.PLAY, tint = HomePalette.Ink, iconSize = 24.dp)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Reusable private components
// ─────────────────────────────────────────────────────────────────────────────
private class HomeSteppedShape(private val step: Dp = 3.dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val s = with(density) { step.toPx() }.coerceAtMost(minOf(size.width, size.height) / 4f)
        val w = size.width; val h = size.height
        return Outline.Generic(Path().apply {
            moveTo(s, 0f); lineTo(w - s, 0f); lineTo(w - s, s); lineTo(w, s)
            lineTo(w, h - s); lineTo(w - s, h - s); lineTo(w - s, h); lineTo(s, h)
            lineTo(s, h - s); lineTo(0f, h - s); lineTo(0f, s); lineTo(s, s); close()
        })
    }
}

private fun Modifier.homePixelShadow(color: Color, shape: Shape, offset: Dp): Modifier =
    if (offset <= 0.dp) this
    else drawBehind {
        val outline = shape.createOutline(size, layoutDirection, this)
        val o = offset.toPx()
        translate(left = o, top = o) { drawOutline(outline, color) }
    }

@Composable
private fun HomePxCard(
    modifier: Modifier = Modifier,
    color: Color = LocalHomePal.current.card,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    borderColor: Color = LocalHomePal.current.outline,
    borderWidth: Dp = 2.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = LocalHomePal.current
    val shape = remember { HomeSteppedShape(3.dp) }
    Column(
        modifier = modifier
            .padding(end = 4.dp, bottom = 4.dp)
            .homePixelShadow(p.shadow, shape, 4.dp)
            .background(color, shape)
            .border(borderWidth, borderColor, shape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content,
    )
}

@Composable
private fun HomePxButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = HomePalette.Peach,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val p = LocalHomePal.current
    val shape = remember { HomeSteppedShape(3.dp) }
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val depth = 3.dp
    val shift = if (pressed && enabled) depth else 0.dp
    Box(modifier.padding(end = depth, bottom = depth)) {
        Row(
            modifier = Modifier
                .offset(x = shift, y = shift)
                .fillMaxWidth()
                .homePixelShadow(p.shadow, shape, depth - shift)
                .background(if (enabled) color else p.cardAlt, shape)
                .border(2.dp, p.outline, shape)
                .clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
                .heightIn(min = 48.dp)
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
private fun HomePxTag(text: String, color: Color, contentColor: Color = HomePalette.Ink, rotation: Float = 0f) {
    val p = LocalHomePal.current
    Box(Modifier.rotate(rotation).background(color).border(1.dp, p.outline).padding(horizontal = 6.dp, vertical = 2.dp)) {
        Text(text, style = HomeType.labelSm, color = contentColor, maxLines = 1)
    }
}

@Composable
private fun HomePxIconButton(glyph: HomeGlyph, description: String, onClick: () -> Unit) {
    val p = LocalHomePal.current
    val shape = remember { HomeSteppedShape(3.dp) }
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    Box(
        modifier = Modifier
            .offset(if (pressed) 2.dp else 0.dp, if (pressed) 2.dp else 0.dp)
            .padding(end = 2.dp, bottom = 2.dp)
            .size(44.dp)
            .homePixelShadow(p.shadow, shape, if (pressed) 0.dp else 2.dp)
            .background(p.card, shape)
            .border(2.dp, p.outline, shape)
            .semantics { contentDescription = description }
            .clickable(interactionSource = src, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        HomePxIcon(glyph, tint = p.ink, iconSize = 22.dp)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Glyphs, palette, typography, theme
// ─────────────────────────────────────────────────────────────────────────────
private enum class HomeGlyph(val rows: List<String>) {
    NOTE(   listOf("...XXXX.", "...XXXX.", "...X..X.", "...X....", "...X....", "XXXX....", "XXXX....", "........")),
    SEARCH( listOf(".XXXXX..", "X.....X.", "X.....X.", "X.....X.", ".XXXXX..", ".....XX.", "......XX", "........")),
    MAIL(   listOf("XXXXXXXX", "XX....XX", "X.X..X.X", "X..XX..X", "X......X", "X......X", "XXXXXXXX", "........")),
    GROUP(  listOf(".XX..XX.", ".XX..XX.", "........", ".XXXXXX.", "XXXXXXXX", "XXXXXXXX", "XXXXXXXX", "........")),
    PERSON( listOf("..XXXX..", "..XXXX..", "..XXXX..", "........", ".XXXXXX.", "XXXXXXXX", "XXXXXXXX", "........")),
    SEND(   listOf("....X...", ".....X..", "......X.", "XXXXXXXX", "......X.", ".....X..", "....X...", "........")),
    PLAY(   listOf(".XX.....", ".XXXX...", ".XXXXXX.", ".XXXXXXX", ".XXXXXX.", ".XXXX...", ".XX.....", "........")),
    PAUSE(  listOf(".XX..XX.", ".XX..XX.", ".XX..XX.", ".XX..XX.", ".XX..XX.", ".XX..XX.", ".XX..XX.", "........")),
    HEADPHONE(listOf("..XXXX..", ".X....X.", "X......X", "XX....XX", "XX....XX", "XX....XX", ".X....X.", "........")),
    SPARK(  listOf("...XX...", "...XX...", "XXXXXXXX", "XXXXXXXX", "...XX...", "...XX...", "..X..X..", ".X....X.")),
}

@Composable
private fun HomePxIcon(glyph: HomeGlyph, tint: Color, iconSize: Dp) {
    Canvas(Modifier.size(iconSize)) {
        val cell = floor(minOf(size.width, size.height) / 8f).coerceAtLeast(1f)
        val origin = Offset((size.width - cell * 8) / 2f, (size.height - cell * 8) / 2f)
        homeDrawGrid(glyph.rows, origin, cell) { ch -> if (ch == 'X') tint else null }
    }
}

private fun DrawScope.homeDrawGrid(rows: List<String>, origin: Offset, cell: Float, colorOf: (Char) -> Color?) {
    rows.forEachIndexed { y, row ->
        row.forEachIndexed { x, ch ->
            val color = colorOf(ch) ?: return@forEachIndexed
            drawRect(color, Offset(origin.x + x * cell, origin.y + y * cell), Size(cell, cell))
        }
    }
}

// Cat mascot
private val HomeCatSprite = listOf(
    "..KK........KK..", ".KRKK......KKRK.", ".BRRRRRRRRRRRRB.", "BKKKKKKKKKKKKKKB",
    "BKYYKKKKKKKKYYKB", "BKKKWWWWWWWWKKKB", "BKKKWWWRRWWWKKKB", ".KKKWWWWWWWWKKK.",
    "..KKKKWWWWKKKK..", "..BBBBBBBBBBBB..", "..KKKWWWWWWKKK.K", "..KKKWWWWWWKKKKK",
    "..KKKKKKKKKKKK..", "..KKK......KKK..", "..WWW......WWW..",
)
private val HomeCatPalette = mapOf(
    'K' to Color(0xFF1D1A25), 'W' to Color.White, 'Y' to Color(0xFFFDE25B),
    'R' to Color(0xFFFF6B5E), 'B' to Color(0xFF394BD3),
)

@Composable
private fun rememberHomeBob(): State<Boolean> {
    val transition = rememberInfiniteTransition(label = "homeMascotBob")
    val value = transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
        label = "homeMascotBobValue",
    )
    return remember { derivedStateOf { value.value > 0.5f } }
}

@Composable
private fun HomeMascotCat(cell: Dp) {
    val up = rememberHomeBob()
    Canvas(Modifier.size(width = cell * 16, height = cell * 16)) {
        val px = cell.toPx().roundToInt().coerceAtLeast(1).toFloat()
        val dy = if (up.value) -px else 0f
        homeDrawGrid(HomeCatSprite, Offset(0f, px + dy), px) { ch -> HomeCatPalette[ch] }
    }
}

// Palette & theme
private object HomePalette {
    val Ink = Color(0xFF17141F); val Cream = Color(0xFFFFF4E3); val Coral = Color(0xFFFF6B5E)
    val Peach = Color(0xFFF8A66B); val PeachSoft = Color(0xFFFFDAD6); val PeachInk = Color(0xFF410002)
    val Yellow = Color(0xFFFDE25B); val Blue = Color(0xFF394BD3)
    val Mint = Color(0xFFC8F5DC); val MintInk = Color(0xFF0E3B23)
    val Lavender = Color(0xFFDFE0FF); val LavenderInk = Color(0xFF000B62); val Red = Color(0xFFAE3029)
}

private class HomePal(
    val bg: Color, val card: Color, val cardAlt: Color,
    val ink: Color, val muted: Color, val outline: Color, val shadow: Color, val dark: Boolean,
)

private val LightHomePal = HomePal(
    bg = HomePalette.Cream, card = Color.White, cardAlt = Color(0xFFF5E7D3),
    ink = HomePalette.Ink, muted = Color(0xFF594F48), outline = HomePalette.Ink, shadow = HomePalette.Ink, dark = false,
)
private val DarkHomePal = HomePal(
    bg = HomePalette.Ink, card = Color(0xFF231F2E), cardAlt = Color(0xFF2E2940),
    ink = HomePalette.Cream, muted = Color(0xFFCFC3B3), outline = HomePalette.Cream, shadow = Color(0xFF3A3450), dark = true,
)
private val LocalHomePal = staticCompositionLocalOf { LightHomePal }

private object HomeType {
    private val Mono = FontFamily.Monospace
    val headL  = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Bold,   fontSize = 20.sp, lineHeight = 26.sp)
    val head   = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Bold,   fontSize = 17.sp, lineHeight = 23.sp)
    val title  = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Bold,   fontSize = 16.sp, lineHeight = 22.sp)
    val titleSm= TextStyle(fontFamily = Mono, fontWeight = FontWeight.Bold,   fontSize = 14.sp, lineHeight = 20.sp)
    val bodySm = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)
    val label  = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Bold,   fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.5.sp)
    val labelSm= TextStyle(fontFamily = Mono, fontWeight = FontWeight.Bold,   fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.5.sp)
}
