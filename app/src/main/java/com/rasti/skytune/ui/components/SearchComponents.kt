package com.rasti.skytune.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.ui.res.stringResource
import com.rasti.skytune.R
import com.rasti.skytune.ui.theme.*

/* ============================================================
   1. NEO BRUTALIST BOX
   ============================================================ */
@Composable
fun NeoBox(
    modifier: Modifier = Modifier,
    background: Color = Color.White,
    borderColor: Color = InkText,
    borderWidth: androidx.compose.ui.unit.Dp = 2.dp,
    shadowOffset: androidx.compose.ui.unit.Dp = 3.dp,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier) {
        // Shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .background(borderColor, shape)
        )
        // Content
        Box(
            modifier = Modifier
                .border(borderWidth, borderColor, shape)
                .background(background, shape)
        ) {
            content()
        }
    }
}

/* ============================================================
   2. TOP BAR
   ============================================================ */
@Composable
fun CoveTopBar(
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CreamBackground.copy(alpha = 0.95f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "COVE",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = InkText
            )
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .rotate(-3f)
                    .background(TertiaryYellow, RoundedCornerShape(4.dp))
                    .border(1.dp, InkText, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = stringResource(R.string.tag_search),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    ),
                    color = InkText
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                IconButton(
                    onClick = onNotificationClick,
                    modifier = Modifier
                        .size(44.dp)
                        .border(2.dp, InkText, RoundedCornerShape(12.dp))
                        .background(Color.White, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = stringResource(R.string.notification_title),
                        tint = InkText
                    )
                }
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = (-6).dp, y = 6.dp)
                        .background(PrimaryCoral, CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                )
            }

            Spacer(Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .border(2.dp, InkText, CircleShape)
                    .clip(CircleShape)
                    .clickable { onProfileClick() }
                    .background(CardSurfaceLight)
            )
        }
    }
}

/* ============================================================
   3. SEARCH BAR
   ============================================================ */
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    NeoBox(
        modifier = modifier.fillMaxWidth(),
        background = Color.White,
        shadowOffset = 3.dp,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = InkText,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(10.dp))

            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkText),
                cursorBrush = SolidColor(InkText),
                decorationBox = { innerTextField ->
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceVariant
                        )
                    }
                    innerTextField()
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp)
            )

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier
                        .size(28.dp)
                        .background(CardSurfaceLight, RoundedCornerShape(8.dp))
                        .border(1.dp, InkText, RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.desc_clear),
                        tint = InkText,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/* ============================================================
   4. RECENT SEARCH
   ============================================================ */
@Composable
fun RecentSearchSection(
    items: List<String>,
    onItemClick: (String) -> Unit,
    onClearAll: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = OnSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.recent_searched),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = OnSurfaceVariant
                )
            }
            Text(
                text = stringResource(R.string.clear_all),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryCoral,
                modifier = Modifier.clickable { onClearAll() }
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { text ->
                NeoBox(
                    background = Color.White,
                    shadowOffset = 2.dp,
                    shape = RoundedCornerShape(8.dp),
                    borderWidth = 1.5.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { onItemClick(text) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = if (text.contains("-")) Icons.Default.MusicNote else Icons.Default.Person,
                            contentDescription = null,
                            tint = if (text.contains("-")) TertiaryYellow else SecondaryBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelMedium,
                            color = InkText
                        )
                    }
                }
            }
        }
    }
}

/* ============================================================
   5. MOOD SECTION
   ============================================================ */
data class MoodItem(
    val emoji: String,
    @androidx.annotation.StringRes val labelRes: Int,
    val query: String,
    val background: Color,
    val textColor: Color = InkText,
    val rotation: Float
)

@Composable
fun MoodSection(
    onMoodSelected: (String) -> Unit
) {
    val moods = listOf(
        MoodItem("🌧️", R.string.mood_galau, "Galau", MoodGalau, Color(0xFF000B62), -2f),
        MoodItem("⚡", R.string.mood_semangat, "Semangat", MoodSemangat, InkText, 2.5f),
        MoodItem("💌", R.string.mood_kangen, "Kangen", MoodKangen, InkText, -3f),
        MoodItem("☕", R.string.mood_santai, "Santai", MoodSantai, Color(0xFF0E3B23), 1.5f),
        MoodItem("📼", R.string.mood_nostalgia, "Nostalgia", MoodNostalgia, Color(0xFF410002), -2f)
    )

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = OnSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.select_circle_mood),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = OnSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .rotate(2.5f)
                    .background(Color.White, RoundedCornerShape(4.dp))
                    .border(1.dp, InkText, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = stringResource(R.string.mood_count_format, moods.size),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkText
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            moods.forEach { mood ->
                val displayLabel = stringResource(mood.labelRes)
                MoodChip(
                    emoji = mood.emoji,
                    label = displayLabel,
                    background = mood.background,
                    textColor = mood.textColor,
                    rotation = mood.rotation,
                    onClick = { onMoodSelected(displayLabel) }
                )
            }
        }
    }
}

@Composable
fun MoodChip(
    emoji: String,
    label: String,
    background: Color,
    textColor: Color,
    rotation: Float,
    onClick: () -> Unit
) {
    NeoBox(
        background = background,
        shadowOffset = 3.dp,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .rotate(rotation)
                .clickable { onClick() }
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(text = emoji, fontSize = 16.sp)
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = textColor
            )
        }
    }
}

/* ============================================================
   6. SONG RESULT CARD
   ============================================================ */
data class SongUi(
    val id: String,
    val title: String,
    val artist: String,
    val duration: String,
    val coverUrl: String,
    val badge: String? = null,
    val badgeColor: Color = SecondaryContainer,
    val isFav: Boolean = false
)

@Composable
fun SongResultCard(
    song: SongUi,
    onPreview: () -> Unit,
    onKirim: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }
    var isSent by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        NeoBox(
            background = Color.White,
            shadowOffset = 3.dp,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Album Art
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .border(1.5.dp, InkText, RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        AsyncImage(
                            model = song.coverUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .background(InkText)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "HQ",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TertiaryYellow
                            )
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = Outline,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = song.duration,
                                style = MaterialTheme.typography.labelSmall,
                                color = Outline
                            )
                            if (song.badge != null) {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .background(song.badgeColor, RoundedCornerShape(4.dp))
                                        .border(1.dp, InkText, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = song.badge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = InkText
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Action buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CreamBackground.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .border(1.dp, InkText.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // PREVIEW
                    OutlinedButton(
                        onClick = {
                            isPlaying = !isPlaying
                            onPreview()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, InkText),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = InkText
                        ),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isPlaying) "STOP" else "PREVIEW",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    // KIRIM
                    Button(
                        onClick = {
                            isSent = true
                            onKirim()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, InkText),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSent) Mint else PrimaryContainer,
                            contentColor = if (isSent) Color(0xFF0E3B23) else Color(0xFF410002)
                        ),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = if (isSent) Icons.Default.Check else Icons.Default.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isSent) "TERKIRIM!" else "KIRIM",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // FAV badge
        if (song.isFav) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-10).dp)
                    .rotate(3f)
                    .background(InkText, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = TertiaryYellow,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "FAV",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

/* ============================================================
   7. RESULTS SECTION
   ============================================================ */
@Composable
fun ResultsSection(
    songs: List<SongUi>,
    onPreview: (SongUi) -> Unit,
    onKirim: (SongUi) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.QueueMusic,
                    contentDescription = null,
                    tint = OnSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.top_results),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = OnSurfaceVariant
                )
            }
            Text(
                text = stringResource(R.string.songs_found_count, songs.size),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = PrimaryCoral
            )
        }

        Spacer(Modifier.height(12.dp))

        songs.forEach { song ->
            SongResultCard(
                song = song,
                onPreview = { onPreview(song) },
                onKirim = { onKirim(song) }
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

/* ============================================================
   8. TIP BANNER
   ============================================================ */
@Composable
fun TipBanner(
    onDismiss: () -> Unit
) {
    NeoBox(
        background = TertiaryYellow,
        shadowOffset = 3.dp,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .border(1.dp, InkText, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = InkText,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.tip_listen_together),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkText
                )
                Text(
                    text = stringResource(R.string.tip_listen_together_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkText.copy(alpha = 0.9f)
                )
            }

            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.close),
                    tint = InkText
                )
            }
        }
    }
}

/* ============================================================
   9. BOTTOM NAVIGATION
   ============================================================ */
@Composable
fun CoveBottomBar(
    selected: String,
    onBeranda: () -> Unit,
    onCari: () -> Unit,
    onKotak: () -> Unit,
    onTeman: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CreamBackground.copy(alpha = 0.95f))
            .border(width = 1.dp, color = InkText.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavItem(
            icon = Icons.Outlined.MusicNote,
            label = stringResource(R.string.tab_beranda),
            selected = selected == "beranda",
            onClick = onBeranda
        )
        BottomNavItem(
            icon = Icons.Outlined.Search,
            label = stringResource(R.string.tab_cari),
            selected = selected == "cari",
            onClick = onCari
        )
        BottomNavItem(
            icon = Icons.Outlined.Email,
            label = stringResource(R.string.tab_kotak),
            selected = selected == "kotak",
            onClick = onKotak,
            showBadge = true
        )
        BottomNavItem(
            icon = Icons.Outlined.Group,
            label = stringResource(R.string.tab_teman),
            selected = selected == "teman",
            onClick = onTeman
        )
    }
}

@Composable
private fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    showBadge: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (selected) {
                    Modifier
                        .offset(y = (-4).dp)
                        .border(2.dp, InkText, RoundedCornerShape(12.dp))
                        .background(TertiaryYellow, RoundedCornerShape(12.dp))
                } else Modifier
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) InkText else OnSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            if (showBadge) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .background(PrimaryCoral, CircleShape)
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) InkText else OnSurfaceVariant
        )
    }
}