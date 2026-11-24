package com.rasti.skytune.ui.screens.home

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
import androidx.compose.runtime.State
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rasti.skytune.ui.components.PixelAvatar
import kotlin.math.floor
import kotlin.math.roundToInt

private enum class HomeTab(val label: String) {
    BERANDA("Beranda"),
    CARI("Cari"),
    KOTAK("Kotak"),
    TEMAN("Teman"),
}

@Composable
fun HomeScreen(
    onNavigateToCari: () -> Unit = {},
    onNavigateToKotak: () -> Unit = {},
    onNavigateToTeman: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    displayName: String = "Rasti",
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    CompositionLocalProvider(LocalHomePal provides if (darkTheme) DarkHomePal else LightHomePal) {
        MaterialTheme(colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()) {
            val p = LocalHomePal.current
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(p.bg)
            ) {
                HomePxTopBar(
                    tag = "HOME",
                    onProfileClick = onProfileClick,
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Spacer(Modifier.height(0.dp))

                    HomeGreetingCard(displayName = displayName)

                    HomeQuickActions(
                        onCariClick = onNavigateToCari,
                        onKirimClick = onNavigateToTeman,
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeSectionHeader(
                            title = "Sirkel Lagi Dengerin",
                            glyph = HomeGlyph.GROUP,
                            actionText = "Lihat Semua",
                            onActionClick = onNavigateToTeman,
                        )
                        HomeFriendActivityRow()
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeSectionHeader(
                            title = "Lagu Populer Minggu Ini",
                            glyph = HomeGlyph.NOTE,
                            actionText = "Lainnya",
                            onActionClick = onNavigateToCari,
                        )
                        HomePopularSongsColumn(onPlayOrOpen = onNavigateToCari)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeSectionHeader(
                            title = "Mood Hari Ini",
                            glyph = HomeGlyph.SPARK,
                        )
                        HomeMoodCard(onLihatClick = onNavigateToCari)
                    }

                    Spacer(Modifier.height(12.dp))
                }

                HomePxBottomBar(
                    selected = HomeTab.BERANDA,
                    onSelect = { tab ->
                        when (tab) {
                            HomeTab.BERANDA -> Unit
                            HomeTab.CARI -> onNavigateToCari()
                            HomeTab.KOTAK -> onNavigateToKotak()
                            HomeTab.TEMAN -> onNavigateToTeman()
                        }
                    },
                )
            }
        }
    }
}

/* ============================================================
   TOP BAR & BOTTOM BAR PIXEL
   ============================================================ */
@Composable
private fun HomePxTopBar(tag: String, onProfileClick: () -> Unit) {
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
                HomePxIconButton(HomeGlyph.BELL, "Notifikasi", onClick = {})
                HomePxIconButton(HomeGlyph.PERSON, "Profil dan pengaturan", onClick = onProfileClick)
            }
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(p.outline))
    }
}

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
                HomeBottomTabItem(
                    tab = tab,
                    isSelected = tab == selected,
                    onClick = { onSelect(tab) },
                )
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
        HomeTab.CARI -> HomeGlyph.SEARCH
        HomeTab.KOTAK -> HomeGlyph.MAIL
        HomeTab.TEMAN -> HomeGlyph.GROUP
    }
    Column(
        modifier = Modifier
            .offset(y = if (isSelected) (-4).dp else 0.dp)
            .width(68.dp)
            .height(56.dp)
            .then(
                if (isSelected) {
                    Modifier
                        .homePixelShadow(p.shadow, shape, 3.dp)
                        .background(HomePalette.Yellow, shape)
                        .border(2.dp, p.outline, shape)
                } else {
                    Modifier
                }
            )
            .clickable(role = Role.Tab, onClickLabel = tab.label, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val tint = if (isSelected) HomePalette.Ink else p.muted
        HomePxIcon(glyph, tint = tint, iconSize = 24.dp)
        Spacer(Modifier.height(2.dp))
        Text(tab.label, style = HomeType.labelSm, color = tint, maxLines = 1)
    }
}

/* ============================================================
   BAGIAN BERANDA PIXEL
   ============================================================ */
@Composable
private fun HomeGreetingCard(displayName: String) {
    val p = LocalHomePal.current
    val shape = remember { HomeSteppedShape(2.dp) }
    HomePxCard(color = p.card) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hai, $displayName",
                    style = HomeType.head,
                    color = p.ink,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Mau dengerin apa bareng sirkel hari ini?",
                    style = HomeType.bodySm,
                    color = p.muted,
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .homePixelShadow(p.shadow, shape, 2.dp)
                    .background(HomePalette.Yellow, shape)
                    .border(2.dp, p.outline, shape),
                contentAlignment = Alignment.Center,
            ) {
                HomePxIcon(HomeGlyph.HEADPHONE, tint = HomePalette.Ink, iconSize = 28.dp)
            }
        }
    }
}

@Composable
private fun HomeQuickActions(
    onCariClick: () -> Unit,
    onKirimClick: () -> Unit,
) {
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
            Text("CARI LAGU", style = HomeType.label, color = HomePalette.LavenderInk, maxLines = 1)
        }

        HomePxButton(
            onClick = onKirimClick,
            modifier = Modifier.weight(1f),
            color = HomePalette.Peach,
        ) {
            HomePxIcon(HomeGlyph.SEND, tint = HomePalette.Ink, iconSize = 18.dp)
            Spacer(Modifier.width(6.dp))
            Text("KIRIM LAGU", style = HomeType.label, color = HomePalette.Ink, maxLines = 1)
        }
    }
}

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
            Text(
                text = actionText.uppercase(),
                style = HomeType.labelSm,
                color = if (p.dark) HomePalette.Coral else HomePalette.Red,
                modifier = Modifier.clickable(role = Role.Button, onClick = onActionClick),
            )
        }
    }
}

private data class FriendSongPreview(
    val name: String,
    val song: String,
    val seed: Int,
)

@Composable
private fun HomeFriendActivityRow() {
    val p = LocalHomePal.current
    val friends = remember {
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
        friends.forEach { friend ->
            HomePxCard(
                modifier = Modifier.width(136.dp),
                color = p.card,
                contentPadding = PaddingValues(10.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PixelAvatar(seed = friend.seed, avatarSize = 48.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = friend.name,
                        style = HomeType.titleSm,
                        color = p.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = friend.song,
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

private data class PopularSongItem(
    val title: String,
    val artist: String,
    val duration: String,
)

@Composable
private fun HomePopularSongsColumn(onPlayOrOpen: () -> Unit) {
    val p = LocalHomePal.current
    val rankShape = remember { HomeSteppedShape(2.dp) }
    val songs = remember {
        listOf(
            PopularSongItem("Untungnya, Hidup Harus Tetap Berjalan", "Bernadya", "03:42"),
            PopularSongItem("Gala Bunga Matahari", "Sal Priadi", "04:15"),
            PopularSongItem("Secukupnya", "Hindia", "03:28"),
            PopularSongItem("Nina", "Feast", "04:01"),
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        songs.forEachIndexed { index, item ->
            HomePxCard(
                color = p.card,
                contentPadding = PaddingValues(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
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
                            text = "${index + 1}",
                            style = HomeType.labelSm,
                            color = HomePalette.Ink,
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = HomeType.titleSm,
                            color = p.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${item.artist} · ${item.duration}",
                            style = HomeType.bodySm,
                            color = p.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    HomePxIconButton(
                        glyph = HomeGlyph.PLAY,
                        description = "Putar ${item.title}",
                        onClick = onPlayOrOpen,
                    )
                }
            }
        }
    }
}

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
                Text(
                    text = "Mood Galau",
                    style = HomeType.head,
                    color = HomePalette.Ink,
                )
                Text(
                    text = "Cocok buat yang lagi butuh teman curhat lewat lagu",
                    style = HomeType.bodySm,
                    color = HomePalette.Ink.copy(alpha = 0.8f),
                )
            }
            Spacer(Modifier.width(8.dp))
            HomePxButton(
                onClick = onLihatClick,
                modifier = Modifier.width(84.dp),
                color = HomePalette.Yellow,
            ) {
                Text("LIHAT", style = HomeType.label, color = HomePalette.Ink, maxLines = 1)
            }
        }
    }
}

/* ============================================================
   KOMPONEN PIXEL KHUSUS BERANDA (PRIVATE)
   ============================================================ */
private class HomeSteppedShape(private val step: Dp = 3.dp) : Shape {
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

private fun Modifier.homePixelShadow(color: Color, shape: Shape, offset: Dp): Modifier =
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
private fun HomePxCard(
    modifier: Modifier = Modifier,
    color: Color = LocalHomePal.current.card,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = LocalHomePal.current
    val shape = remember { HomeSteppedShape(3.dp) }
    Column(
        modifier = modifier
            .padding(end = 4.dp, bottom = 4.dp)
            .homePixelShadow(p.shadow, shape, 4.dp)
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
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .heightIn(min = 48.dp)
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
private fun HomePxTag(
    text: String,
    color: Color,
    contentColor: Color = HomePalette.Ink,
    rotation: Float = 0f,
) {
    val p = LocalHomePal.current
    Box(
        Modifier
            .rotate(rotation)
            .background(color)
            .border(1.dp, p.outline)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(text, style = HomeType.labelSm, color = contentColor, maxLines = 1)
    }
}

@Composable
private fun HomePxIconButton(glyph: HomeGlyph, description: String, onClick: () -> Unit) {
    val p = LocalHomePal.current
    val shape = remember { HomeSteppedShape(3.dp) }
    Box(
        modifier = Modifier
            .padding(end = 2.dp, bottom = 2.dp)
            .size(44.dp)
            .homePixelShadow(p.shadow, shape, 2.dp)
            .background(p.card, shape)
            .border(2.dp, p.outline, shape)
            .semantics { contentDescription = description }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        HomePxIcon(glyph, tint = p.ink, iconSize = 22.dp)
    }
}

private enum class HomeGlyph(val rows: List<String>) {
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
    SEND(
        listOf("....X...", ".....X..", "......X.", "XXXXXXXX", "......X.", ".....X..", "....X...", "........"),
    ),
    BELL(
        listOf("...XX...", "..XXXX..", "..XXXX..", ".XXXXXX.", ".XXXXXX.", "XXXXXXXX", "...XX...", "........"),
    ),
    PLAY(
        listOf(".XX.....", ".XXXX...", ".XXXXXX.", ".XXXXXXX", ".XXXXXX.", ".XXXX...", ".XX.....", "........"),
    ),
    HEADPHONE(
        listOf("..XXXX..", ".X....X.", "X......X", "XX....XX", "XX....XX", "XX....XX", ".X....X.", "........"),
    ),
    SPARK(
        listOf("...XX...", "...XX...", "XXXXXXXX", "XXXXXXXX", "...XX...", "...XX...", "..X..X..", ".X....X."),
    ),
}

@Composable
private fun HomePxIcon(glyph: HomeGlyph, tint: Color, iconSize: Dp) {
    Canvas(Modifier.size(iconSize)) {
        val cell = floor(minOf(size.width, size.height) / 8f).coerceAtLeast(1f)
        val origin = Offset((size.width - cell * 8) / 2f, (size.height - cell * 8) / 2f)
        homeDrawGrid(glyph.rows, origin, cell) { ch -> if (ch == 'X') tint else null }
    }
}

private fun DrawScope.homeDrawGrid(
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

private val HomeCatSprite = listOf(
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

private val HomeCatPalette = mapOf(
    'K' to Color(0xFF1D1A25),
    'W' to Color.White,
    'Y' to Color(0xFFFDE25B),
    'R' to Color(0xFFFF6B5E),
    'B' to Color(0xFF394BD3),
)

@Composable
private fun rememberHomeBob(): State<Boolean> {
    val transition = rememberInfiniteTransition(label = "homeMascotBob")
    val value = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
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

private object HomePalette {
    val Ink = Color(0xFF17141F)
    val Cream = Color(0xFFFFF4E3)
    val Coral = Color(0xFFFF6B5E)
    val Peach = Color(0xFFF8A66B)
    val Yellow = Color(0xFFFDE25B)
    val Blue = Color(0xFF394BD3)
    val Mint = Color(0xFFC8F5DC)
    val MintInk = Color(0xFF0E3B23)
    val Lavender = Color(0xFFDFE0FF)
    val LavenderInk = Color(0xFF000B62)
    val Red = Color(0xFFAE3029)
}

private val HomeAvatarColors = listOf(
    HomePalette.Coral,
    HomePalette.Peach,
    HomePalette.Blue,
    HomePalette.Yellow,
    HomePalette.Mint,
    HomePalette.Lavender,
)

private class HomePal(
    val bg: Color,
    val card: Color,
    val cardAlt: Color,
    val ink: Color,
    val muted: Color,
    val outline: Color,
    val shadow: Color,
    val dark: Boolean,
)

private val LightHomePal = HomePal(
    bg = HomePalette.Cream,
    card = Color.White,
    cardAlt = Color(0xFFF5E7D3),
    ink = HomePalette.Ink,
    muted = Color(0xFF594F48),
    outline = HomePalette.Ink,
    shadow = HomePalette.Ink,
    dark = false,
)

private val DarkHomePal = HomePal(
    bg = HomePalette.Ink,
    card = Color(0xFF231F2E),
    cardAlt = Color(0xFF2E2940),
    ink = HomePalette.Cream,
    muted = Color(0xFFCFC3B3),
    outline = HomePalette.Cream,
    shadow = Color(0xFF3A3450),
    dark = true,
)

private val LocalHomePal = staticCompositionLocalOf { LightHomePal }

private object HomeType {
    private val Mono = FontFamily.Monospace
    val headL = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp)
    val head = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 23.sp)
    val titleSm = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp)
    val bodySm = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)
    val label = TextStyle(
        fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 13.sp,
        lineHeight = 18.sp, letterSpacing = 0.5.sp,
    )
    val labelSm = TextStyle(
        fontWeight = FontWeight.Bold, fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.5.sp,
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun HomeScreenLightPreview() {
    HomeScreen(darkTheme = false)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun HomeScreenDarkPreview() {
    HomeScreen(darkTheme = true)
}