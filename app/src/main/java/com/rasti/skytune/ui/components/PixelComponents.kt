package com.rasti.skytune.ui.components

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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import java.io.File
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import com.rasti.skytune.R
import kotlin.math.floor
import kotlin.math.roundToInt

enum class SkyPixelTab(@StringRes val labelRes: Int) {
    BERANDA(R.string.tab_beranda),
    CARI(R.string.tab_cari),
    KOTAK(R.string.tab_kotak),
    TEMAN(R.string.tab_teman),
}

enum class PixelGlyph(val rows: List<String>) {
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
    BELL(
        listOf("...XX...", "..XXXX..", "..XXXX..", ".XXXXXX.", ".XXXXXX.", "XXXXXXXX", "...XX...", "........"),
    ),
    BACK(
        listOf("....X...", "...XX...", "..X.X...", "XXXXXXXX", "..X.X...", "...XX...", "....X...", "........"),
    ),
}

object PixelColors {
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

class PixelPalette(
    val bg: Color,
    val card: Color,
    val cardAlt: Color,
    val ink: Color,
    val muted: Color,
    val outline: Color,
    val shadow: Color,
    val dark: Boolean,
)

val LightPixelPalette = PixelPalette(
    bg = PixelColors.Cream,
    card = Color.White,
    cardAlt = Color(0xFFF5E7D3),
    ink = PixelColors.Ink,
    muted = Color(0xFF594F48),
    outline = PixelColors.Ink,
    shadow = PixelColors.Ink,
    dark = false,
)

val DarkPixelPalette = PixelPalette(
    bg = PixelColors.Ink,
    card = Color(0xFF231F2E),
    cardAlt = Color(0xFF2E2940),
    ink = PixelColors.Cream,
    muted = Color(0xFFCFC3B3),
    outline = PixelColors.Cream,
    shadow = Color(0xFF3A3450),
    dark = true,
)

val LocalPixelPalette = staticCompositionLocalOf { LightPixelPalette }

object PixelType {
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

@Composable
fun PixelThemeProvider(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalPixelPalette provides if (darkTheme) DarkPixelPalette else LightPixelPalette,
        content = content,
    )
}

class SteppedShape(private val step: Dp = 3.dp) : Shape {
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

fun Modifier.pixelShadow(color: Color, shape: Shape, offset: Dp): Modifier =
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
fun PixelTopBar(
    tag: String,
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    unreadNotificationsCount: Int = 0,
    onLongClickNotification: (() -> Unit)? = null,
) {
    val p = LocalPixelPalette.current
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
                PixelMascotCat(cell = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("SKYTUNE", style = PixelType.headL, color = p.ink, maxLines = 1)
                Spacer(Modifier.width(10.dp))
                PixelTag(tag, PixelColors.Yellow, rotation = -3f)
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
                    onLongClick = onLongClickNotification
                )
                PixelIconButton(PixelGlyph.PERSON, stringResource(R.string.settings_title), onClick = onProfileClick)
            }
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(p.outline))
    }
}

@Composable
fun PixelBottomBar(
    selected: SkyPixelTab,
    onSelect: (SkyPixelTab) -> Unit,
    kotakHasBadge: Boolean = false,
) {
    val p = LocalPixelPalette.current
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
            SkyPixelTab.entries.forEach { tab ->
                PixelBottomTabItem(
                    tab = tab,
                    isSelected = tab == selected,
                    hasBadge = tab == SkyPixelTab.KOTAK && kotakHasBadge,
                    onClick = { onSelect(tab) },
                )
            }
        }
    }
}

@Composable
private fun PixelBottomTabItem(
    tab: SkyPixelTab,
    isSelected: Boolean,
    hasBadge: Boolean,
    onClick: () -> Unit,
) {
    val p = LocalPixelPalette.current
    val shape = remember { SteppedShape(3.dp) }
    val glyph = when (tab) {
        SkyPixelTab.BERANDA -> PixelGlyph.NOTE
        SkyPixelTab.CARI -> PixelGlyph.SEARCH
        SkyPixelTab.KOTAK -> PixelGlyph.MAIL
        SkyPixelTab.TEMAN -> PixelGlyph.GROUP
    }
    val labelText = stringResource(tab.labelRes)
    Column(
        modifier = Modifier
            .offset(y = if (isSelected) (-4).dp else 0.dp)
            .width(68.dp)
            .height(56.dp)
            .then(
                if (isSelected) {
                    Modifier
                        .pixelShadow(p.shadow, shape, 3.dp)
                        .background(PixelColors.Yellow, shape)
                        .border(2.dp, p.outline, shape)
                } else {
                    Modifier
                }
            )
            .clickable(role = Role.Tab, onClickLabel = labelText, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val tint = if (isSelected) PixelColors.Ink else p.muted
        Box {
            PixelIcon(glyph, tint = tint, iconSize = 24.dp)
            if (hasBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-2).dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(PixelColors.Coral)
                        .border(1.dp, p.outline, CircleShape),
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(labelText, style = PixelType.labelSm, color = tint, maxLines = 1)
    }
}

@Composable
fun PixelCard(
    modifier: Modifier = Modifier,
    color: Color = LocalPixelPalette.current.card,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = LocalPixelPalette.current
    val shape = remember { SteppedShape(3.dp) }
    Column(
        modifier = modifier
            .padding(end = 4.dp, bottom = 4.dp)
            .pixelShadow(p.shadow, shape, 4.dp)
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
fun PixelButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = PixelColors.Peach,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val p = LocalPixelPalette.current
    val shape = remember { SteppedShape(3.dp) }
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val depth = 3.dp
    val shift = if (pressed && enabled) depth else 0.dp
    Box(modifier.padding(end = depth, bottom = depth)) {
        Row(
            modifier = Modifier
                .offset(x = shift, y = shift)
                .fillMaxWidth()
                .pixelShadow(p.shadow, shape, depth - shift)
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
fun PixelTag(
    text: String,
    color: Color,
    contentColor: Color = PixelColors.Ink,
    rotation: Float = 0f,
) {
    val p = LocalPixelPalette.current
    Box(
        Modifier
            .rotate(rotation)
            .background(color)
            .border(1.dp, p.outline)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(text, style = PixelType.labelSm, color = contentColor, maxLines = 1)
    }
}

@Composable
fun PixelIconButton(
    glyph: PixelGlyph,
    description: String,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    val p = LocalPixelPalette.current
    val shape = remember { SteppedShape(3.dp) }
    Box(
        modifier = Modifier
            .padding(end = 2.dp, bottom = 2.dp)
            .size(44.dp)
            .pixelShadow(p.shadow, shape, 2.dp)
            .background(p.card, shape)
            .border(2.dp, p.outline, shape)
            .semantics { contentDescription = description }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { onLongClick?.invoke() }
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        PixelIcon(glyph, tint = p.ink, iconSize = 22.dp)
    }
}

@Composable
fun PixelIconButtonWithBadge(
    glyph: PixelGlyph,
    description: String,
    badgeCount: Int,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    Box {
        PixelIconButton(
            glyph = glyph,
            description = description,
            onClick = onClick,
            onLongClick = onLongClick
        )
        if (badgeCount > 0) {
            val badgeText = if (badgeCount > 9) "9+" else badgeCount.toString()
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .background(PixelColors.Coral, SteppedShape(1.dp))
                    .border(1.dp, PixelColors.Ink, SteppedShape(1.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeText,
                    style = PixelType.labelSm.copy(fontSize = 9.sp),
                    color = PixelColors.Cream
                )
            }
        }
    }
}

@Composable
fun PixelCoverBox(
    coverUrl: String?,
    contentDescription: String,
    boxSize: Dp = 64.dp,
) {
    val p = LocalPixelPalette.current
    val shape = remember { SteppedShape(2.dp) }
    Box(
        modifier = Modifier
            .size(boxSize)
            .pixelShadow(p.shadow, shape, 2.dp)
            .background(p.cardAlt, shape)
            .border(2.dp, p.outline, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (!coverUrl.isNullOrBlank()) {
            AsyncImage(
                model = coverUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        } else {
            PixelIcon(PixelGlyph.NOTE, tint = p.ink, iconSize = boxSize / 2)
        }
    }
}

@Composable
fun PixelIcon(glyph: PixelGlyph, tint: Color, iconSize: Dp) {
    Canvas(Modifier.size(iconSize)) {
        val cell = floor(minOf(size.width, size.height) / 8f).coerceAtLeast(1f)
        val origin = Offset((size.width - cell * 8) / 2f, (size.height - cell * 8) / 2f)
        drawPixelGrid(glyph.rows, origin, cell) { ch -> if (ch == 'X') tint else null }
    }
}

fun DrawScope.drawPixelGrid(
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

private val PixelCatSprite = listOf(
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

private val PixelCatPalette = mapOf(
    'K' to Color(0xFF1D1A25),
    'W' to Color.White,
    'Y' to Color(0xFFFDE25B),
    'R' to Color(0xFFFF6B5E),
    'B' to Color(0xFF394BD3),
)

@Composable
private fun rememberPixelBob(): State<Boolean> {
    val transition = rememberInfiniteTransition(label = "pixelMascotBob")
    val value = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
        label = "pixelMascotBobValue",
    )
    return remember { derivedStateOf { value.value > 0.5f } }
}

@Composable
fun PixelMascotCat(cell: Dp) {
    val up = rememberPixelBob()
    Canvas(Modifier.size(width = cell * 16, height = cell * 16)) {
        val px = cell.toPx().roundToInt().coerceAtLeast(1).toFloat()
        val dy = if (up.value) -px else 0f
        drawPixelGrid(PixelCatSprite, Offset(0f, px + dy), px) { ch -> PixelCatPalette[ch] }
    }
}

val FriendAvatarPalette = listOf(
    PixelColors.Coral,
    PixelColors.Peach,
    PixelColors.Blue,
    PixelColors.Yellow,
    PixelColors.Mint,
    PixelColors.Lavender,
)

fun safeMod(value: Int, size: Int): Int {
    if (size <= 0) return 0
    val rem = value % size
    return if (rem < 0) rem + size else rem
}

fun friendAvatarPattern(seed: Int): List<String> {
    var state = seed.toLong() * 6364136223846793005L + 1442695040888963407L
    fun next(): Int {
        state = state * 6364136223846793005L + 1442695040888963407L
        return ((state ushr 33) and 0x7fffffffL).toInt()
    }
    return List(8) {
        val half = CharArray(4) { if (next() % 100 < 52) 'X' else '.' }.concatToString()
        half + half.reversed()
    }
}

@Composable
fun PixelAvatar(
    seed: Int,
    avatarSize: Dp,
    modifier: Modifier = Modifier,
) {
    val p = LocalPixelPalette.current
    val shape = remember { SteppedShape(2.dp) }
    val bg = FriendAvatarPalette[safeMod(seed, FriendAvatarPalette.size)]
    val fg = if (bg == PixelColors.Blue) PixelColors.Cream else PixelColors.Ink
    val pattern = remember(seed) { friendAvatarPattern(seed) }

    Box(
        modifier = modifier
            .padding(end = 2.dp, bottom = 2.dp)
            .size(avatarSize - 2.dp)
            .pixelShadow(p.shadow, shape, 2.dp)
            .background(bg, shape)
            .border(2.dp, p.outline, shape)
            .padding(5.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val px = avatarSize.toPx()
            val cell = floor(px / 8f).coerceAtLeast(1f)
            val origin = Offset((size.width - cell * 8) / 2f, (size.height - cell * 8) / 2f)
            drawAvatarGrid(pattern, origin, cell) { ch -> if (ch == 'X') fg else null }
        }
    }
}

private fun DrawScope.drawAvatarGrid(
    pattern: List<String>,
    origin: Offset,
    cell: Float,
    colorFor: (Char) -> Color?,
) {
    for (r in pattern.indices) {
        val rowStr = pattern[r]
        for (c in rowStr.indices) {
            val color = colorFor(rowStr[c])
            if (color != null) {
                drawRect(
                    color = color,
                    topLeft = Offset(origin.x + c * cell, origin.y + r * cell),
                    size = Size(cell, cell),
                )
            }
        }
    }
}