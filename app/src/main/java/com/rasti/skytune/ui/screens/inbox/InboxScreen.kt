package com.rasti.skytune.ui.screens.inbox

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rasti.skytune.R
import com.rasti.skytune.data.model.SongCard
import com.rasti.skytune.ui.components.LocalPixelPalette
import com.rasti.skytune.ui.components.PixelCard
import com.rasti.skytune.ui.components.PixelColors
import com.rasti.skytune.ui.components.PixelCoverBox
import com.rasti.skytune.ui.components.PixelTag
import com.rasti.skytune.ui.components.PixelThemeProvider
import com.rasti.skytune.ui.components.PixelTopBar
import com.rasti.skytune.ui.components.PixelBottomBar
import com.rasti.skytune.ui.components.PixelType
import com.rasti.skytune.ui.components.SkyPixelTab

@Composable
fun InboxScreen(
    onNavigateToBeranda: () -> Unit = {},
    onNavigateToCari: () -> Unit = {},
    onNavigateToTeman: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    unreadNotificationsCount: Int = 0,
    onNotificationClick: () -> Unit = {},
    onLongClickNotification: (() -> Unit)? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val viewModel: InboxViewModel = viewModel()
    val inboxItems by viewModel.inboxItems.collectAsState()
    val unreadCount = inboxItems.count { it.isUnread }
    val newBadgeText = stringResource(R.string.badge_new)

    PixelThemeProvider(darkTheme = darkTheme) {
        val p = LocalPixelPalette.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(p.bg)
        ) {
            PixelTopBar(
                tag = stringResource(R.string.tag_inbox),
                onProfileClick = onProfileClick,
                unreadNotificationsCount = unreadNotificationsCount,
                onNotificationClick = onNotificationClick,
                onLongClickNotification = onLongClickNotification,
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "inbox-header") {
                    PixelCard(color = p.card) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.inbox_title),
                                    style = PixelType.head,
                                    color = p.ink,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.inbox_subtitle),
                                    style = PixelType.bodySm,
                                    color = p.muted,
                                )
                            }
                            if (unreadCount > 0) {
                                Spacer(Modifier.width(8.dp))
                                PixelTag(
                                    text = "$unreadCount $newBadgeText",
                                    color = PixelColors.Coral,
                                    contentColor = PixelColors.Ink,
                                    rotation = 2.5f,
                                )
                            }
                        }
                    }
                }

                items(
                    items = inboxItems,
                    key = { it.id },
                ) { card ->
                    InboxPixelCard(
                        card = card,
                        onClick = { viewModel.markAsRead(card.id) },
                        newBadgeText = newBadgeText,
                    )
                }
            }

            PixelBottomBar(
                selected = SkyPixelTab.KOTAK,
                onSelect = { tab ->
                    when (tab) {
                        SkyPixelTab.BERANDA -> onNavigateToBeranda()
                        SkyPixelTab.CARI -> onNavigateToCari()
                        SkyPixelTab.KOTAK -> Unit
                        SkyPixelTab.TEMAN -> onNavigateToTeman()
                    }
                },
                kotakHasBadge = unreadCount > 0,
            )
        }
    }
}

@Composable
fun InboxPixelCard(
    card: SongCard,
    onClick: () -> Unit,
    newBadgeText: String,
) {
    val p = LocalPixelPalette.current
    PixelCard(
        color = if (card.isUnread) p.card else p.cardAlt,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            PixelCoverBox(
                coverUrl = card.song.coverUrl,
                contentDescription = card.song.title,
                boxSize = 64.dp,
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = card.song.title,
                        style = PixelType.title,
                        color = p.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (card.isUnread) {
                        Spacer(Modifier.width(8.dp))
                        PixelTag(
                            text = newBadgeText,
                            color = PixelColors.Coral,
                            contentColor = PixelColors.Ink,
                            rotation = -4f,
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))

                Text(
                    text = "${card.song.artist} · Dari ${card.senderName}",
                    style = PixelType.bodySm,
                    color = p.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "\"${card.message}\"",
                    style = PixelType.bodySm,
                    color = p.ink,
                )
            }

Spacer(Modifier.width(8.dp))

            Text(
                text = card.timeAgo,
                style = PixelType.labelSm,
                color = p.muted,
                maxLines = 1,
            )
        }
    }
}
