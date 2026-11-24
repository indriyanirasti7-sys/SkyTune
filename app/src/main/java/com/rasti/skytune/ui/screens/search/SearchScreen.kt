package com.rasti.skytune.ui.screens.search

import android.widget.Toast
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.rasti.skytune.data.model.Song
import com.rasti.skytune.di.AppContainer
import kotlinx.coroutines.delay
import kotlin.math.floor
import kotlin.math.roundToInt

private enum class SearchTab(val label: String) {
    BERANDA("Beranda"),
    CARI("Cari"),
    KOTAK("Kotak"),
    TEMAN("Teman"),
}

private data class RecentQueryItem(
    val label: String,
    val isArtist: Boolean = false,
)

private data class MoodOption(
    val name: String,
    val glyph: SearchGlyph,
    val containerColor: Color,
    val contentColor: Color,
    val rotationDeg: Float,
)

@Composable
fun SearchScreen(
    appContainer: AppContainer,
    onSongClick: (Song) -> Unit = {},
    onNavigateToBeranda: () -> Unit = {},
    onNavigateToKotak: () -> Unit = {},
    onNavigateToTeman: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val viewModel: SearchViewModel = viewModel(
        key = "SearchViewModel",
        factory = remember(appContainer) {
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SearchViewModel(appContainer.musicRepository) as T
                }
            }
        }
    )

    val uiState by viewModel.uiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf<String?>(null) }
    var playingSongId by remember { mutableStateOf<String?>(null) }
    var sentSongId by remember { mutableStateOf<String?>(null) }
    var showTipBanner by remember { mutableStateOf(true) }

    val context = LocalContext.current
    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    playingSongId = null
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                playingSongId = null
                Toast.makeText(context, "Gagal memutar audio: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.stop()
            player.release()
        }
    }

    var recentSearches by remember {
        mutableStateOf(
            listOf(
                RecentQueryItem("Hindia - Rumah Ke Rumah", isArtist = false),
                RecentQueryItem("Bernadya", isArtist = true),
                RecentQueryItem("Sal Priadi", isArtist = true),
            )
        )
    }

    val moods = remember {
        listOf(
            MoodOption("Galau", SearchGlyph.RAIN, SearchPalette.Lavender, SearchPalette.LavenderInk, -2f),
            MoodOption("Semangat", SearchGlyph.BOLT, SearchPalette.Yellow, SearchPalette.Ink, 2.5f),
            MoodOption("Kangen", SearchGlyph.MAIL, SearchPalette.Coral, SearchPalette.Ink, -3f),
            MoodOption("Santai", SearchGlyph.CUP, SearchPalette.Mint, SearchPalette.MintInk, 1.5f),
            MoodOption("Nostalgia", SearchGlyph.TAPE, SearchPalette.PeachSoft, SearchPalette.PeachInk, -2f),
        )
    }

    LaunchedEffect(sentSongId) {
        if (sentSongId != null) {
            delay(1500)
            sentSongId = null
        }
    }

    CompositionLocalProvider(LocalSearchPal provides if (darkTheme) DarkSearchPal else LightSearchPal) {
        MaterialTheme(colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()) {
            val p = LocalSearchPal.current
            val focus = LocalFocusManager.current

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(p.bg)
            ) {
                SearchPxTopBar(
                    tag = "CARI",
                    onProfileClick = onProfileClick,
                )

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item(key = "search-input") {
                        SearchPxTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                viewModel.searchSongs(it)
                            },
                            placeholder = "Ketik judul lagu atau artis...",
                            onClear = {
                                searchQuery = ""
                                selectedMood = null
                                viewModel.searchSongs("")
                            },
                            onDone = {
                                focus.clearFocus()
                                viewModel.searchSongs(searchQuery)
                            },
                        )
                    }

                    item(key = "recent-searches") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SearchPxIcon(SearchGlyph.CLOCK, tint = p.muted, iconSize = 14.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "TERAKHIR DICARI",
                                        style = SearchType.labelSm,
                                        color = p.muted,
                                    )
                                }

                                if (recentSearches.isNotEmpty()) {
                                    Text(
                                        text = "HAPUS SEMUA",
                                        style = SearchType.labelSm,
                                        color = if (p.dark) SearchPalette.Coral else SearchPalette.Red,
                                        modifier = Modifier.clickable(role = Role.Button) {
                                            recentSearches = emptyList()
                                        },
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                recentSearches.forEach { item ->
                                    val shape = remember { SearchSteppedShape(2.dp) }
                                    Row(
                                        modifier = Modifier
                                            .padding(end = 2.dp, bottom = 2.dp)
                                            .searchPixelShadow(p.shadow, shape, 2.dp)
                                            .background(p.card, shape)
                                            .border(2.dp, p.outline, shape)
                                            .clickable(role = Role.Button) {
                                                searchQuery = item.label
                                                viewModel.searchSongs(item.label)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        SearchPxIcon(
                                            glyph = if (item.isArtist) SearchGlyph.PERSON else SearchGlyph.NOTE,
                                            tint = if (item.isArtist) SearchPalette.Blue else SearchPalette.Yellow,
                                            iconSize = 14.dp,
                                        )
                                        Text(
                                            text = item.label,
                                            style = SearchType.labelMd,
                                            color = p.ink,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "mood-sirkel") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SearchPxIcon(SearchGlyph.BOLT, tint = p.muted, iconSize = 14.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "PILIH MOOD SIRKEL",
                                        style = SearchType.labelSm,
                                        color = p.muted,
                                    )
                                }
                                SearchPxTag(
                                    text = "${moods.size} MOOD",
                                    color = p.card,
                                    contentColor = p.ink,
                                    rotation = 2.5f,
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                moods.forEach { mood ->
                                    val isSelected = selectedMood == mood.name
                                    val shape = remember { SearchSteppedShape(3.dp) }
                                    Row(
                                        modifier = Modifier
                                            .rotate(if (isSelected) 0f else mood.rotationDeg)
                                            .padding(end = 3.dp, bottom = 3.dp)
                                            .searchPixelShadow(p.shadow, shape, 3.dp)
                                            .background(mood.containerColor, shape)
                                            .border(
                                                width = if (isSelected) 3.dp else 2.dp,
                                                color = p.outline,
                                                shape = shape,
                                            )
                                            .clickable(role = Role.Button) {
                                                if (isSelected) {
                                                    selectedMood = null
                                                    searchQuery = ""
                                                    viewModel.searchSongs("")
                                                } else {
                                                    selectedMood = mood.name
                                                    searchQuery = mood.name
                                                    viewModel.searchSongs(mood.name)
                                                }
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        SearchPxIcon(
                                            glyph = mood.glyph,
                                            tint = mood.contentColor,
                                            iconSize = 16.dp,
                                        )
                                        Text(
                                            text = mood.name,
                                            style = SearchType.label,
                                            color = mood.contentColor,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    when (val state = uiState) {
                        is SearchUiState.Idle -> {
                            item(key = "state-idle") {
                                SearchPxCard(color = p.card) {
                                    Text(
                                        text = "Cari Lagu Favoritmu",
                                        style = SearchType.head,
                                        color = p.ink,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Ketik judul lagu, nama artis, atau pilih salah satu kata kunci di atas untuk mulai mencari lewat iTunes.",
                                        style = SearchType.bodySm,
                                        color = p.muted,
                                    )
                                }
                            }
                        }

                        is SearchUiState.Loading -> {
                            item(key = "state-loading") {
                                SearchPxCard(color = p.card) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            color = p.ink,
                                            strokeWidth = 2.5.dp,
                                        )
                                        Text(
                                            text = "Mencari lagu...",
                                            style = SearchType.label,
                                            color = p.ink,
                                        )
                                    }
                                }
                            }
                        }

                        is SearchUiState.Error -> {
                            item(key = "state-error") {
                                SearchPxCard(color = SearchPalette.PeachSoft) {
                                    Text(
                                        text = "Oops!",
                                        style = SearchType.head,
                                        color = SearchPalette.PeachInk,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = state.message,
                                        style = SearchType.bodySm,
                                        color = SearchPalette.PeachInk,
                                    )
                                }
                            }
                        }

                        is SearchUiState.Success -> {
                            if (state.songs.isEmpty()) {
                                item(key = "state-empty") {
                                    SearchPxCard(color = p.card) {
                                        Text(
                                            text = "Lagu tidak ditemukan. Coba kata kunci lain.",
                                            modifier = Modifier.fillMaxWidth(),
                                            textAlign = TextAlign.Center,
                                            style = SearchType.bodySm,
                                            color = p.muted,
                                        )
                                    }
                                }
                            } else {
                                item(key = "results-header") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            SearchPxIcon(SearchGlyph.NOTE, tint = p.muted, iconSize = 14.dp)
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "HASIL TERATAS",
                                                style = SearchType.labelSm,
                                                color = p.muted,
                                            )
                                        }
                                        Text(
                                            text = "${state.songs.size} DITEMUKAN",
                                            style = SearchType.labelSm,
                                            color = if (p.dark) SearchPalette.Coral else SearchPalette.Red,
                                        )
                                    }
                                }

                                items(
                                    items = state.songs,
                                    key = { song -> "${song.id}_${song.title}" },
                                ) { song ->
                                    val songKey = "${song.id}_${song.title}"
                                    val isPlaying = playingSongId == songKey
                                    val isSent = sentSongId == songKey
                                    val coverShape = remember { SearchSteppedShape(2.dp) }

                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        SearchPxCard(
                                            color = p.card,
                                            onClick = { onSongClick(song) },
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                verticalAlignment = Alignment.Top,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(64.dp)
                                                        .searchPixelShadow(p.shadow, coverShape, 2.dp)
                                                        .background(p.cardAlt, coverShape)
                                                        .border(2.dp, p.outline, coverShape),
                                                ) {
                                                    AsyncImage(
                                                        model = song.coverUrl,
                                                        contentDescription = song.title,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize(),
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.BottomEnd)
                                                            .background(SearchPalette.Ink)
                                                            .padding(horizontal = 4.dp, vertical = 1.dp),
                                                    ) {
                                                        Text(
                                                            text = "HQ",
                                                            style = SearchType.labelSm,
                                                            color = SearchPalette.Yellow,
                                                        )
                                                    }
                                                }

                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                                ) {
                                                    Text(
                                                        text = song.title,
                                                        style = SearchType.title,
                                                        color = p.ink,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    Text(
                                                        text = song.artist,
                                                        style = SearchType.bodySm,
                                                        color = p.muted,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    Row(
                                                        modifier = Modifier.padding(top = 2.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                        ) {
                                                            SearchPxIcon(
                                                                glyph = SearchGlyph.CLOCK,
                                                                tint = p.muted,
                                                                iconSize = 12.dp,
                                                            )
                                                            Text(
                                                                text = "00:30",
                                                                style = SearchType.labelSm,
                                                                color = p.muted,
                                                            )
                                                        }

                                                        SearchPxTag(
                                                            text = "30s PREVIEW",
                                                            color = SearchPalette.Lavender,
                                                            contentColor = SearchPalette.LavenderInk,
                                                            rotation = -1f,
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(Modifier.height(12.dp))

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(p.cardAlt)
                                                    .border(2.dp, p.outline)
                                                    .padding(6.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                SearchPxButton(
                                                    onClick = {
                                                        if (isPlaying) {
                                                            player.stop()
                                                            player.clearMediaItems()
                                                            playingSongId = null
                                                        } else {
                                                            val audioUrl = song.previewUrl
                                                            if (audioUrl.isNullOrBlank()) {
                                                                Toast.makeText(context, "Audio preview tidak tersedia", Toast.LENGTH_SHORT).show()
                                                            } else {
                                                                playingSongId = songKey
                                                                player.stop()
                                                                player.clearMediaItems()
                                                                player.setMediaItem(MediaItem.fromUri(audioUrl))
                                                                player.prepare()
                                                                player.play()
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    color = p.card,
                                                ) {
                                                    SearchPxIcon(
                                                        glyph = if (isPlaying) SearchGlyph.PAUSE else SearchGlyph.PLAY,
                                                        tint = p.ink,
                                                        iconSize = 16.dp,
                                                    )
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isPlaying) "STOP" else "PREVIEW",
                                                        style = SearchType.label,
                                                        color = p.ink,
                                                        maxLines = 1,
                                                    )
                                                }

                                                SearchPxButton(
                                                    onClick = {
                                                        sentSongId = songKey
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    color = SearchPalette.Peach,
                                                ) {
                                                    SearchPxIcon(
                                                        glyph = SearchGlyph.SEND,
                                                        tint = SearchPalette.Ink,
                                                        iconSize = 16.dp,
                                                    )
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isSent) "TERKIRIM!" else "KIRIM",
                                                        style = SearchType.label,
                                                        color = SearchPalette.Ink,
                                                        maxLines = 1,
                                                    )
                                                }
                                            }
                                        }

                                        if (song.title.contains("Secukupnya", ignoreCase = true)) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = (-4).dp, y = (-6).dp),
                                            ) {
                                                SearchPxTag(
                                                    text = "FAV",
                                                    color = SearchPalette.Yellow,
                                                    contentColor = SearchPalette.Ink,
                                                    rotation = 3f,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (showTipBanner) {
                        item(key = "tip-banner") {
                            val badgeShape = remember { SearchSteppedShape(2.dp) }
                            SearchPxCard(color = SearchPalette.Yellow) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(SearchPalette.Ink, badgeShape)
                                            .border(2.dp, SearchPalette.Ink, badgeShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        SearchPxIcon(
                                            glyph = SearchGlyph.BOLT,
                                            tint = SearchPalette.Yellow,
                                            iconSize = 18.dp,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Tip Dengerin Bareng",
                                            style = SearchType.titleSm,
                                            color = SearchPalette.Ink,
                                        )
                                        Text(
                                            text = "Kamu bisa potong 30 detik bagian reff paling berkesan sebelum dikirim ke sirkel!",
                                            style = SearchType.bodySm,
                                            color = SearchPalette.Ink.copy(alpha = 0.85f),
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clickable(
                                                role = Role.Button,
                                                onClickLabel = "Tutup tip",
                                                onClick = { showTipBanner = false },
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        SearchPxIcon(
                                            glyph = SearchGlyph.CLOSE,
                                            tint = SearchPalette.Ink,
                                            iconSize = 14.dp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SearchPxBottomBar(
                    selected = SearchTab.CARI,
                    onSelect = { tab ->
                        when (tab) {
                            SearchTab.BERANDA -> {
                                player.stop()
                                onNavigateToBeranda()
                            }
                            SearchTab.CARI -> Unit
                            SearchTab.KOTAK -> {
                                player.stop()
                                onNavigateToKotak()
                            }
                            SearchTab.TEMAN -> {
                                player.stop()
                                onNavigateToTeman()
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SearchPxTopBar(tag: String, onProfileClick: () -> Unit) {
    val p = LocalSearchPal.current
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
                SearchMascotCat(cell = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("SKYTUNE", style = SearchType.headL, color = p.ink, maxLines = 1)
                Spacer(Modifier.width(10.dp))
                SearchPxTag(tag, SearchPalette.Yellow, rotation = -3f)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SearchPxIconButton(SearchGlyph.BELL, "Notifikasi", onClick = {})
                SearchPxIconButton(SearchGlyph.PERSON, "Profil dan pengaturan", onClick = onProfileClick)
            }
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(p.outline))
    }
}

@Composable
private fun SearchPxBottomBar(selected: SearchTab, onSelect: (SearchTab) -> Unit) {
    val p = LocalSearchPal.current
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
            SearchTab.entries.forEach { tab ->
                SearchBottomTabItem(
                    tab = tab,
                    isSelected = tab == selected,
                    onClick = { onSelect(tab) },
                )
            }
        }
    }
}

@Composable
private fun SearchBottomTabItem(tab: SearchTab, isSelected: Boolean, onClick: () -> Unit) {
    val p = LocalSearchPal.current
    val shape = remember { SearchSteppedShape(3.dp) }
    val glyph = when (tab) {
        SearchTab.BERANDA -> SearchGlyph.NOTE
        SearchTab.CARI -> SearchGlyph.SEARCH
        SearchTab.KOTAK -> SearchGlyph.MAIL
        SearchTab.TEMAN -> SearchGlyph.GROUP
    }
    Column(
        modifier = Modifier
            .offset(y = if (isSelected) (-4).dp else 0.dp)
            .width(68.dp)
            .height(56.dp)
            .then(
                if (isSelected) {
                    Modifier
                        .searchPixelShadow(p.shadow, shape, 3.dp)
                        .background(SearchPalette.Yellow, shape)
                        .border(2.dp, p.outline, shape)
                } else {
                    Modifier
                }
            )
            .clickable(role = Role.Tab, onClickLabel = tab.label, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val tint = if (isSelected) SearchPalette.Ink else p.muted
        SearchPxIcon(glyph, tint = tint, iconSize = 24.dp)
        Spacer(Modifier.height(2.dp))
        Text(tab.label, style = SearchType.labelSm, color = tint, maxLines = 1)
    }
}

private class SearchSteppedShape(private val step: Dp = 3.dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val s = with(density) { step.toPx() }.coerceAtMost(minOf(size.width, size.height) / 4f)
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(s, 0f)
            lineTo(w - s, 0f)
            lineTo(w - s, s)
            lineTo(w, s)
            lineTo(w, h - s)
            lineTo(w - s, h - s)
            lineTo(w - s, h)
            lineTo(s, h)
            lineTo(s, h - s)
            lineTo(0f, h - s)
            lineTo(0f, s)
            lineTo(s, s)
            close()
        }
        return Outline.Generic(path)
    }
}

private fun Modifier.searchPixelShadow(color: Color, shape: Shape, offset: Dp): Modifier =
    if (offset <= 0.dp) {
        this
    } else {
        this.drawBehind {
            val outline = shape.createOutline(size, layoutDirection, this)
            val o = offset.toPx()
            translate(left = o, top = o) { drawOutline(outline, color) }
        }
    }

@Composable
private fun SearchPxCard(
    modifier: Modifier = Modifier,
    color: Color = LocalSearchPal.current.card,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = LocalSearchPal.current
    val shape = remember { SearchSteppedShape(3.dp) }
    Column(
        modifier = modifier
            .padding(end = 4.dp, bottom = 4.dp)
            .searchPixelShadow(p.shadow, shape, 4.dp)
            .background(color, shape)
            .border(3.dp, p.outline, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(contentPadding),
        content = content,
    )
}

@Composable
private fun SearchPxButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = SearchPalette.Peach,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val p = LocalSearchPal.current
    val shape = remember { SearchSteppedShape(3.dp) }
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val depth = 3.dp
    val shift = if (pressed && enabled) depth else 0.dp
    Box(modifier.padding(end = depth, bottom = depth)) {
        Row(
            modifier = Modifier
                .offset(x = shift, y = shift)
                .fillMaxWidth()
                .searchPixelShadow(p.shadow, shape, depth - shift)
                .background(if (enabled) color else p.cardAlt, shape)
                .border(2.dp, p.outline, shape)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .heightIn(min = 42.dp)
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
private fun SearchPxTag(
    text: String,
    color: Color,
    contentColor: Color = SearchPalette.Ink,
    rotation: Float = 0f,
) {
    val p = LocalSearchPal.current
    Box(
        Modifier
            .rotate(rotation)
            .background(color)
            .border(1.dp, p.outline)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(text, style = SearchType.labelSm, color = contentColor, maxLines = 1)
    }
}

@Composable
private fun SearchPxIconButton(glyph: SearchGlyph, description: String, onClick: () -> Unit) {
    val p = LocalSearchPal.current
    val shape = remember { SearchSteppedShape(3.dp) }
    Box(
        modifier = Modifier
            .padding(end = 2.dp, bottom = 2.dp)
            .size(44.dp)
            .searchPixelShadow(p.shadow, shape, 2.dp)
            .background(p.card, shape)
            .border(2.dp, p.outline, shape)
            .semantics { contentDescription = description }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        SearchPxIcon(glyph, tint = p.ink, iconSize = 22.dp)
    }
}

@Composable
private fun SearchPxTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    onDone: () -> Unit = {},
) {
    val p = LocalSearchPal.current
    val shape = remember { SearchSteppedShape(3.dp) }
    val clearShape = remember { SearchSteppedShape(2.dp) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = 3.dp, bottom = 3.dp)
            .searchPixelShadow(p.shadow, shape, 3.dp)
            .background(p.card, shape)
            .border(2.dp, p.outline, shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SearchPxIcon(SearchGlyph.SEARCH, tint = p.ink, iconSize = 20.dp)
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(placeholder, style = SearchType.bodySm, color = p.muted, maxLines = 1)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = SearchType.body.copy(color = p.ink),
                    cursorBrush = SolidColor(p.ink),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onDone() }, onDone = { onDone() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(p.cardAlt, clearShape)
                    .border(2.dp, p.outline, clearShape)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Bersihkan pencarian",
                        onClick = onClear,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                SearchPxIcon(SearchGlyph.CLOSE, tint = p.ink, iconSize = 14.dp)
            }
        }
    }
}

private enum class SearchGlyph(val rows: List<String>) {
    NOTE(
        listOf("...XXXX.", "...XXXX.", "...X..X.", "...X....", "...X....", "XXXX....", "XXXX....", "........"),
    ),
    SEARCH(
        listOf(".XXXXX..", "X.....X.", "X.....X.", "X.....X.", ".XXXXX..", ".....XX.", "......XX", "........"),
    ),
    MAIL(
        listOf("XXXXXXXX", "XX....XX", "X.X..X.X", "X..XX..X", "X......X", "X......X", "XXXXXXXX", "........"),
    ),
    GROUP(
        listOf(".XX..XX.", ".XX..XX.", "........", ".XXXXXX.", "XXXXXXXX", "XXXXXXXX", "XXXXXXXX", "........"),
    ),
    PERSON(
        listOf("..XXXX..", "..XXXX..", "..XXXX..", "........", ".XXXXXX.", "XXXXXXXX", "XXXXXXXX", "........"),
    ),
    CLOSE(
        listOf("X......X", ".X....X.", "..X..X..", "...XX...", "...XX...", "..X..X..", ".X....X.", "X......X"),
    ),
    SEND(
        listOf("....X...", ".....X..", "......X.", "XXXXXXXX", "......X.", ".....X..", "....X...", "........"),
    ),
    BELL(
        listOf("...XX...", "..XXXX..", "..XXXX..", ".XXXXXX.", ".XXXXXX.", "XXXXXXXX", "...XX...", "........"),
    ),
    CLOCK(
        listOf(".XXXXXX.", "X......X", "X..X...X", "X..X...X", "X..XXX.X", "X......X", ".XXXXXX.", "........"),
    ),
    PLAY(
        listOf(".XX.....", ".XXXX...", ".XXXXXX.", ".XXXXXXX", ".XXXXXX.", ".XXXX...", ".XX.....", "........"),
    ),
    PAUSE(
        listOf(".XX..XX.", ".XX..XX.", ".XX..XX.", ".XX..XX.", ".XX..XX.", ".XX..XX.", ".XX..XX.", "........"),
    ),
    BOLT(
        listOf("....XX..", "...XXX..", "..XXXX..", ".XXXXXXX", "....XXX.", "...XXX..", "..XXX...", ".XX....."),
    ),
    RAIN(
        listOf("..XXXX..", ".XXXXXX.", "XXXXXXXX", ".X.X.X.X", "X.X.X.X.", ".X.X.X..", "........", "........"),
    ),
    CUP(
        listOf("..X..X..", "........", "XXXXXXX.", "XXXXXXX.", "XXXXXXX.", ".XXXXX..", "..XXX...", "........"),
    ),
    TAPE(
        listOf("XXXXXXXX", "X......X", "X.XXXX.X", "X.X..X.X", "X.XXXX.X", "X......X", "XXXXXXXX", "........"),
    ),
}

@Composable
private fun SearchPxIcon(glyph: SearchGlyph, tint: Color, iconSize: Dp) {
    Canvas(Modifier.size(iconSize)) {
        val cell = floor(minOf(size.width, size.height) / 8f).coerceAtLeast(1f)
        val origin = Offset((size.width - cell * 8) / 2f, (size.height - cell * 8) / 2f)
        searchDrawGrid(glyph.rows, origin, cell) { ch -> if (ch == 'X') tint else null }
    }
}

private fun DrawScope.searchDrawGrid(
    rows: List<String>,
    origin: Offset,
    cell: Float,
    colorOf: (Char) -> Color?,
) {
    rows.forEachIndexed { y, row ->
        row.forEachIndexed { x, ch ->
            val color = colorOf(ch) ?: return@forEachIndexed
            drawRect(color, Offset(origin.x + x * cell, origin.y + y * cell), Size(cell, cell))
        }
    }
}

private val SearchCatSprite = listOf(
    "..KK........KK..",
    ".KRKK......KKRK.",
    ".BRRRRRRRRRRRRB.",
    "BKKKKKKKKKKKKKKB",
    "BKYYKKKKKKKKYYKB",
    "BKKKWWWWWWWWKKKB",
    "BKKKWWWRRWWWKKKB",
    ".KKKWWWWWWWWKKK.",
    "..KKKKWWWWKKKK..",
    "..BBBBBBBBBBBB..",
    "..KKKWWWWWWKKK.K",
    "..KKKWWWWWWKKKKK",
    "..KKKKKKKKKKKK..",
    "..KKK......KKK..",
    "..WWW......WWW..",
)

private val SearchCatPalette = mapOf(
    'K' to Color(0xFF1D1A25),
    'W' to Color.White,
    'Y' to Color(0xFFFDE25B),
    'R' to Color(0xFFFF6B5E),
    'B' to Color(0xFF394BD3),
)

@Composable
private fun rememberSearchBob(): State<Boolean> {
    val transition = rememberInfiniteTransition(label = "searchMascotBob")
    val value = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
        label = "searchMascotBobValue",
    )
    return remember { derivedStateOf { value.value > 0.5f } }
}

@Composable
private fun SearchMascotCat(cell: Dp) {
    val up = rememberSearchBob()
    Canvas(Modifier.size(width = cell * 16, height = cell * 16)) {
        val px = cell.toPx().roundToInt().coerceAtLeast(1).toFloat()
        val dy = if (up.value) -px else 0f
        searchDrawGrid(SearchCatSprite, Offset(0f, px + dy), px) { ch -> SearchCatPalette[ch] }
    }
}

private object SearchPalette {
    val Ink = Color(0xFF17141F)
    val Cream = Color(0xFFFFF4E3)
    val Coral = Color(0xFFFF6B5E)
    val Peach = Color(0xFFF8A66B)
    val PeachSoft = Color(0xFFFFDAD6)
    val PeachInk = Color(0xFF410002)
    val Yellow = Color(0xFFFDE25B)
    val Blue = Color(0xFF394BD3)
    val Mint = Color(0xFFC8F5DC)
    val MintInk = Color(0xFF0E3B23)
    val Lavender = Color(0xFFDFE0FF)
    val LavenderInk = Color(0xFF000B62)
    val Red = Color(0xFFAE3029)
}

private class SearchPal(
    val bg: Color,
    val card: Color,
    val cardAlt: Color,
    val ink: Color,
    val muted: Color,
    val outline: Color,
    val shadow: Color,
    val dark: Boolean,
)

private val LightSearchPal = SearchPal(
    bg = SearchPalette.Cream,
    card = Color.White,
    cardAlt = Color(0xFFF5E7D3),
    ink = SearchPalette.Ink,
    muted = Color(0xFF594F48),
    outline = SearchPalette.Ink,
    shadow = SearchPalette.Ink,
    dark = false,
)

private val DarkSearchPal = SearchPal(
    bg = SearchPalette.Ink,
    card = Color(0xFF231F2E),
    cardAlt = Color(0xFF2E2940),
    ink = SearchPalette.Cream,
    muted = Color(0xFFCFC3B3),
    outline = SearchPalette.Cream,
    shadow = Color(0xFF3A3450),
    dark = true,
)

private val LocalSearchPal = staticCompositionLocalOf { LightSearchPal }

private object SearchType {
    private val Mono = FontFamily.Monospace
    val headL = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp)
    val head = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 23.sp)
    val title = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp)
    val titleSm = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp)
    val body = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp)
    val bodySm = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)
    val label = TextStyle(
        fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 13.sp,
        lineHeight = 18.sp, letterSpacing = 0.5.sp,
    )
    val labelMd = TextStyle(fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp)
    val labelSm = TextStyle(
        fontWeight = FontWeight.Bold, fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.5.sp,
    )
}