package com.rasti.skytune.friend

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import com.rasti.skytune.ui.components.PixelAvatar
import com.rasti.skytune.ui.components.PixelIconButtonWithBadge
import com.rasti.skytune.ui.components.PixelGlyph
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rasti.skytune.ui.components.PixelColors
import com.rasti.skytune.ui.components.PixelThemeProvider
import kotlin.math.floor
import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import com.rasti.skytune.R
import kotlin.math.roundToInt

enum class SkyTab(@StringRes val labelRes: Int) {
    BERANDA(R.string.tab_beranda),
    CARI(R.string.tab_cari),
    KOTAK(R.string.tab_kotak),
    TEMAN(R.string.tab_teman),
}

@Composable
fun FriendsRoute(
    onSendToFriend: (Friend) -> Unit,
    modifier: Modifier = Modifier,
    onProfileClick: () -> Unit = {},
    onTabSelected: (SkyTab) -> Unit = {},
    unreadNotificationsCount: Int = 0,
    onNotificationClick: () -> Unit = {},
    onLongClickNotification: (() -> Unit)? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    viewModel: FriendsViewModel = viewModel(factory = FriendsViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    FriendsScreen(
        state = state,
        onInputChange = viewModel::onInputChange,
        onLookupUser = viewModel::onLookupUser,
        onSendRequest = viewModel::onSendRequest,
        onDismissLookup = viewModel::dismissLookup,
        onAddFriend = viewModel::onAddFriend,
        onCopyCode = {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val title = context.getString(R.string.invite_code_label)
            clipboard?.setPrimaryClip(ClipData.newPlainText(title, state.myInviteCode))
            Toast.makeText(context, context.getString(R.string.invite_code_copied), Toast.LENGTH_SHORT).show()
        },
        onAccept = viewModel::onAccept,
        onDecline = viewModel::onDecline,
        onCancelRequest = viewModel::onCancelRequest,
        onFriendClick = viewModel::onFriendClick,
        onDismissDetail = viewModel::onDismissDetail,
        onSendToFriend = onSendToFriend,
        onTogglePlaySong = viewModel::onTogglePlaySong,
        onRequestRemove = viewModel::onRequestRemove,
        onConfirmRemove = viewModel::onConfirmRemove,
        onProfileClick = onProfileClick,
        onTabSelected = onTabSelected,
        unreadNotificationsCount = unreadNotificationsCount,
        onNotificationClick = onNotificationClick,
        onLongClickNotification = onLongClickNotification,
        darkTheme = darkTheme,
        modifier = modifier,
        relationStatusOf = viewModel::relationStatus,
    )
}

@Composable
fun FriendsScreen(
    state: FriendsUiState,
    onInputChange: (String) -> Unit,
    onAddFriend: () -> Unit,
    onLookupUser: () -> Unit = {},
    onSendRequest: (Friend) -> Unit = {},
    onDismissLookup: () -> Unit = {},
    onCopyCode: () -> Unit,
    onAccept: (FriendRequest) -> Unit,
    onDecline: (FriendRequest) -> Unit,
    onCancelRequest: (FriendRequest) -> Unit,
    onFriendClick: (Friend) -> Unit,
    onDismissDetail: () -> Unit,
    onSendToFriend: (Friend) -> Unit,
    onRequestRemove: () -> Unit,
    onConfirmRemove: () -> Unit,
    modifier: Modifier = Modifier,
    onTogglePlaySong: (SharedSong) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onTabSelected: (SkyTab) -> Unit = {},
    unreadNotificationsCount: Int = 0,
    onNotificationClick: () -> Unit = {},
    onLongClickNotification: (() -> Unit)? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    relationStatusOf: (Friend) -> RelationStatus = { RelationStatus.NONE },
) {
    PixelThemeProvider(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalFriendPal provides if (darkTheme) DarkFriendPal else LightFriendPal) {
            val p = LocalFriendPal.current

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(p.bg),
            ) {
                FriendsTopBar(
                    tag = stringResource(R.string.tag_friends),
                    onProfileClick = onProfileClick,
                    unreadNotificationsCount = unreadNotificationsCount,
                    onNotificationClick = onNotificationClick,
                    onLongClickNotification = onLongClickNotification,
                )

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item(key = "add") {
                        AddFriendCard(
                            input = state.input,
                            message = state.inputMessage,
                            isAdding = state.isAdding,
                            myUsername = state.myUsername,
                            myInviteCode = state.myInviteCode,
                            onInputChange = onInputChange,
                            onAdd = onAddFriend,
                            onCopyCode = onCopyCode,
                        )
                    }

                    if (state.incoming.isNotEmpty()) {
                        item(key = "incoming-header") {
                            FriendSectionLabel(stringResource(R.string.incoming_invitations), FriendGlyph.BELL) {
                                CleanBadge(
                                    text = "${state.incoming.size} ${stringResource(R.string.badge_new)}",
                                    color = PixelColors.Coral,
                                    contentColor = PixelColors.Ink,
                                    rotation = 2f,
                                )
                            }
                        }
                        items(state.incoming, key = { "in-${it.id}" }) { request ->
                            IncomingRequestCard(
                                request = request,
                                onAccept = { onAccept(request) },
                                onDecline = { onDecline(request) },
                            )
                        }
                    }

                    item(key = "friends-header") {
                        FriendSectionLabel(stringResource(R.string.your_friends), FriendGlyph.GROUP) {
                            Text(
                                text = "${state.friends.size} ${stringResource(R.string.stat_friends).uppercase()}",
                                style = FriendType.labelSm,
                                color = if (p.dark) PixelColors.Coral else PixelColors.Red,
                            )
                        }
                    }

                    if (state.friends.isEmpty()) {
                        item(key = "friends-empty") {
                            EmptyFriendsState(
                                title = stringResource(R.string.no_friends),
                                message = stringResource(R.string.no_friends_subtitle),
                            )
                        }
                    } else {
                        items(state.friends, key = { "friend-${it.friend.id}" }) { item ->
                            FriendCard(
                                item = item,
                                onClick = { onFriendClick(item.friend) },
                            )
                        }
                    }

                    if (state.outgoing.isNotEmpty()) {
                        item(key = "outgoing-header") {
                            FriendSectionLabel(stringResource(R.string.waiting_confirmation), FriendGlyph.CLOCK) {
                                Text(
                                    text = "${state.outgoing.size} ${stringResource(R.string.stat_sent).uppercase()}",
                                    style = FriendType.labelSm,
                                    color = p.muted,
                                )
                            }
                        }
                        items(state.outgoing, key = { "out-${it.id}" }) { request ->
                            OutgoingRequestCard(
                                request = request,
                                onCancel = { onCancelRequest(request) },
                            )
                        }
                    }
                }

                FriendsBottomBar(
                    selected = SkyTab.TEMAN,
                    onSelect = onTabSelected,
                )
            }

            state.detail?.let { detail ->
                FriendDetailDialog(
                    detail = detail,
                    onDismiss = onDismissDetail,
                    onSend = {
                        onDismissDetail()
                        onSendToFriend(detail.friend)
                    },
                    onTogglePlaySong = onTogglePlaySong,
                    onRequestRemove = onRequestRemove,
                    onConfirmRemove = onConfirmRemove,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Public wrapper — allows HomeScreen (different package) to show the same
//  FriendDetailDialog without duplicating it.
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun FriendDetailDialogFromHome(
    detail: FriendDetailState,
    darkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme(),
    onDismiss: () -> Unit,
    onSendToFriend: (Friend) -> Unit,
    onTogglePlaySong: (SharedSong) -> Unit,
    onRequestRemove: () -> Unit,
    onConfirmRemove: () -> Unit,
) {
    PixelThemeProvider(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalFriendPal provides if (darkTheme) DarkFriendPal else LightFriendPal) {
            FriendDetailDialog(
                detail           = detail,
                onDismiss        = onDismiss,
                onSend           = { onSendToFriend(detail.friend) },
                onTogglePlaySong = onTogglePlaySong,
                onRequestRemove  = onRequestRemove,
                onConfirmRemove  = onConfirmRemove,
            )
        }
    }
}

// =====================================================================
//  BAGIAN HALAMAN TEMAN
// =====================================================================

@Composable
private fun AddFriendCard(
    input: String,
    message: InputMessage?,
    isAdding: Boolean,
    myUsername: String,
    myInviteCode: String,
    onInputChange: (String) -> Unit,
    onAdd: () -> Unit,
    onCopyCode: () -> Unit,
) {
    val p = LocalFriendPal.current
    val focus = LocalFocusManager.current

    FriendCardShell(color = PixelColors.Mint) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FriendPxIcon(FriendGlyph.PLUS, tint = PixelColors.Ink, iconSize = 18.dp)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.add_friend), style = FriendType.head, color = PixelColors.Ink)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.add_friend_hint),
            style = FriendType.bodySm,
            color = PixelColors.Ink.copy(alpha = 0.85f),
        )
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FriendSearchField(
                value = input,
                onValueChange = onInputChange,
                placeholder = stringResource(R.string.add_friend_placeholder),
                modifier = Modifier.weight(1f),
                onDone = {
                    focus.clearFocus()
                    onAdd()
                },
            )
            FriendActionButton(
                onClick = {
                    focus.clearFocus()
                    onAdd()
                },
                modifier = Modifier.width(108.dp),
                color = PixelColors.Peach,
                enabled = !isAdding,
            ) {
                FriendBtnContent(
                    glyph = if (isAdding) null else FriendGlyph.PLUS,
                    text = if (isAdding) "..." else stringResource(R.string.btn_add),
                    tint = PixelColors.Ink,
                )
            }
        }

        if (message != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = message.text,
                style = FriendType.labelMd,
                color = if (message.isError) PixelColors.Red else PixelColors.MintInk,
            )
        }

        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(PixelColors.Ink.copy(alpha = 0.18f)),
        )
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.your_invite_code), style = FriendType.labelSm, color = PixelColors.Ink.copy(alpha = 0.7f))
                Spacer(Modifier.height(2.dp))
                Text(myInviteCode, style = FriendType.head, color = PixelColors.Ink)
                Text("@$myUsername", style = FriendType.bodySm, color = PixelColors.Ink.copy(alpha = 0.8f))
            }
            FriendActionButton(
                onClick = onCopyCode,
                modifier = Modifier.width(108.dp),
                color = p.card,
            ) {
                FriendBtnContent(FriendGlyph.COPY, stringResource(R.string.btn_copy), p.ink)
            }
        }
    }
}

@Composable
private fun IncomingRequestCard(
    request: FriendRequest,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
) {
    FriendCardShell(color = PixelColors.Yellow) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PixelAvatar( seed = request.user.avatarSeed, avatarSize = 48.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = request.user.displayName,
                    style = FriendType.title,
                    color = PixelColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text("@${request.user.username}", style = FriendType.bodySm, color = PixelColors.Ink.copy(alpha = 0.8f))
                Text(stringResource(R.string.wants_to_be_friends), style = FriendType.bodySm, color = PixelColors.Ink)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FriendActionButton(onClick = onAccept, modifier = Modifier.weight(1f), color = PixelColors.Mint) {
                FriendBtnContent(FriendGlyph.CHECK, stringResource(R.string.accept).uppercase(), PixelColors.Ink)
            }
            FriendActionButton(onClick = onDecline, modifier = Modifier.weight(1f), color = PixelColors.PeachSoft) {
                FriendBtnContent(FriendGlyph.CLOSE, stringResource(R.string.decline).uppercase(), PixelColors.Ink)
            }
        }
    }
}

@Composable
private fun FriendCard(item: FriendItem, onClick: () -> Unit) {
    val p = LocalFriendPal.current
    FriendCardShell(
        onClick = onClick,
        onClickLabel = "Lihat ${item.friend.displayName}",
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PixelAvatar(seed = item.friend.avatarSeed, avatarSize = 52.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.friend.displayName,
                    style = FriendType.title,
                    color = p.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text("@${item.friend.username}", style = FriendType.bodySm, color = p.muted)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (item.sharedCount == 0) {
                        stringResource(R.string.no_songs_shared)
                    } else {
                        "${item.sharedCount} ${stringResource(R.string.shared_songs)}"
                    },
                    style = FriendType.labelSm,
                    color = p.muted,
                )
            }
            Spacer(Modifier.width(8.dp))
            CleanBadge(
                text = stringResource(R.string.btn_view).uppercase(),
                color = PixelColors.Lavender,
                contentColor = PixelColors.LavenderInk,
                rotation = -1.5f,
            )
        }
    }
}

@Composable
private fun OutgoingRequestCard(request: FriendRequest, onCancel: () -> Unit) {
    val p = LocalFriendPal.current
    FriendCardShell(contentPadding = PaddingValues(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PixelAvatar(seed = request.user.avatarSeed, avatarSize = 42.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = request.user.displayName,
                    style = FriendType.titleSm,
                    color = p.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text("@${request.user.username}", style = FriendType.bodySm, color = p.muted)
            }
            Spacer(Modifier.width(8.dp))
            FriendActionButton(onClick = onCancel, modifier = Modifier.width(96.dp), color = PixelColors.PeachSoft) {
                FriendBtnContent(null, stringResource(R.string.btn_cancel).uppercase(), PixelColors.Ink)
            }
        }
    }
}

@Composable
private fun EmptyFriendsState(title: String, message: String) {
    val p = LocalFriendPal.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FriendMascotDuo(cell = 3.dp)
        Text(title, style = FriendType.head, color = p.ink, textAlign = TextAlign.Center)
        Text(message, style = FriendType.body, color = p.muted, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun FriendDetailDialog(
    detail: FriendDetailState,
    onDismiss: () -> Unit,
    onSend: () -> Unit,
    onTogglePlaySong: (SharedSong) -> Unit,
    onRequestRemove: () -> Unit,
    onConfirmRemove: () -> Unit,
) {
    val p = LocalFriendPal.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        FriendCardShell(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .heightIn(max = 580.dp),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PixelAvatar(seed = detail.friend.avatarSeed, avatarSize = 60.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = detail.friend.displayName,
                        style = FriendType.head,
                        color = p.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text("@${detail.friend.username}", style = FriendType.bodySm, color = p.muted)
                }
                FriendIconBtn(FriendGlyph.CLOSE, stringResource(R.string.close), onDismiss)
            }

            Spacer(Modifier.height(12.dp))
            FriendSectionLabel(stringResource(R.string.shared_songs), FriendGlyph.NOTE) {
                Text(
                    text = "${detail.history.size} SONGS",
                    style = FriendType.labelSm,
                    color = if (p.dark) PixelColors.Coral else PixelColors.Red,
                )
            }
            Spacer(Modifier.height(6.dp))

            when {
                detail.isLoading -> Text("...", style = FriendType.body, color = p.muted)
                detail.history.isEmpty() -> Text(
                    text = stringResource(R.string.no_songs_shared),
                    style = FriendType.body,
                    color = p.muted,
                )
                else -> LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(detail.history, key = { it.id }) { song ->
                        SharedSongRow(
                            song = song,
                            isPlaying = detail.playingSongId == song.id,
                            onTogglePlay = { onTogglePlaySong(song) },
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FriendActionButton(onClick = onSend, modifier = Modifier.weight(1f), color = PixelColors.Peach) {
                    FriendBtnContent(FriendGlyph.SEND, stringResource(R.string.send_song), PixelColors.Ink)
                }
                if (detail.confirmRemove) {
                    FriendActionButton(onClick = onConfirmRemove, modifier = Modifier.weight(1f), color = PixelColors.Coral) {
                        FriendBtnContent(FriendGlyph.CHECK, stringResource(R.string.btn_confirm).uppercase(), PixelColors.Ink)
                    }
                } else {
                    FriendActionButton(onClick = onRequestRemove, modifier = Modifier.weight(1f), color = p.card) {
                        FriendBtnContent(null, stringResource(R.string.remove_friend).uppercase(), p.ink)
                    }
                }
            }
        }
    }
}

@Composable
private fun SharedSongRow(
    song: SharedSong,
    isPlaying: Boolean = false,
    onTogglePlay: () -> Unit = {},
) {
    val p = LocalFriendPal.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTogglePlay)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(contentAlignment = Alignment.Center) {
            FriendCoverBlock(seed = song.title.hashCode(), blockSize = 44.dp)
            if (isPlaying) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(PixelColors.Coral.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center,
                ) {
                    FriendPxIcon(glyph = FriendGlyph.NOTE, tint = Color.White, iconSize = 20.dp)
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = FriendType.titleSm,
                color = if (isPlaying) PixelColors.Coral else p.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = song.artist,
                style = FriendType.bodySm,
                color = p.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!song.message.isNullOrBlank()) {
                Text(
                    text = "“${song.message}”",
                    style = FriendType.bodySm,
                    color = p.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            if (isPlaying) {
                CleanBadge("PUTAR...", PixelColors.Coral, PixelColors.Ink)
            } else if (song.sentByMe) {
                CleanBadge("KAMU", PixelColors.Lavender, PixelColors.LavenderInk)
            } else {
                CleanBadge("DITERIMA", PixelColors.Mint, PixelColors.MintInk)
            }
            Spacer(Modifier.height(4.dp))
            Text(relativeTimeLabel(song.timestampMillis), style = FriendType.labelSm, color = p.muted)
        }
    }
}

// =====================================================================
//  BAR & KOMPONEN PIXEL KHUSUS LAYAR TEMAN
// =====================================================================

@Composable
private fun FriendsTopBar(
    tag: String,
    onProfileClick: () -> Unit,
    unreadNotificationsCount: Int = 0,
    onNotificationClick: () -> Unit = {},
    onLongClickNotification: (() -> Unit)? = null,
) {
    val p = LocalFriendPal.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(p.bg),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FriendMascotCat(cell = 2.dp)
                Text(
                    text = "SKYTUNE",
                    style = FriendType.headL,
                    color = p.ink,
                    maxLines = 1,
                    softWrap = false,
                )
                CleanBadge(
                    text = tag,
                    color = PixelColors.Yellow,
                    contentColor = PixelColors.Ink,
                    rotation = -2f,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PixelIconButtonWithBadge(
                    glyph = PixelGlyph.BELL,
                    description = "Notifikasi",
                    badgeCount = unreadNotificationsCount,
                    onClick = onNotificationClick,
                    onLongClick = onLongClickNotification
                )
                FriendIconBtn(FriendGlyph.PERSON, "Profil dan pengaturan", onClick = onProfileClick)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(p.outline),
        )
    }
}

@Composable
private fun FriendsBottomBar(selected: SkyTab, onSelect: (SkyTab) -> Unit) {
    val p = LocalFriendPal.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(p.bg),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(p.outline),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(80.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SkyTab.entries.forEach { tab ->
                FriendsBottomTabItem(
                    tab = tab,
                    isSelected = tab == selected,
                    onClick = { onSelect(tab) },
                )
            }
        }
    }
}

@Composable
private fun FriendsBottomTabItem(tab: SkyTab, isSelected: Boolean, onClick: () -> Unit) {
    val p = LocalFriendPal.current
    val shape = remember { FriendSteppedShape(3.dp) }
    val glyph = when (tab) {
        SkyTab.BERANDA -> FriendGlyph.NOTE
        SkyTab.CARI -> FriendGlyph.SEARCH
        SkyTab.KOTAK -> FriendGlyph.MAIL
        SkyTab.TEMAN -> FriendGlyph.GROUP
    }
    val label = stringResource(tab.labelRes)
    Column(
        modifier = Modifier
            .offset(y = if (isSelected) (-3).dp else 0.dp)
            .width(72.dp)
            .height(56.dp)
            .then(
                if (isSelected) {
                    Modifier
                        .friendPixelShadow(p.shadow, shape, 3.dp)
                        .background(PixelColors.Yellow, shape)
                        .border(2.dp, p.outline, shape)
                } else {
                    Modifier
                },
            )
            .clickable(role = Role.Tab, onClickLabel = label, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val tint = if (isSelected) PixelColors.Ink else p.muted
        FriendPxIcon(glyph, tint = tint, iconSize = 22.dp)
        Spacer(Modifier.height(2.dp))
        Text(label, style = FriendType.labelSm, color = tint, maxLines = 1, softWrap = false)
    }
}

private class FriendSteppedShape(private val step: Dp = 3.dp) : Shape {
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

private fun Modifier.friendPixelShadow(color: Color, shape: Shape, offset: Dp): Modifier =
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
private fun FriendCardShell(
    modifier: Modifier = Modifier,
    color: Color = LocalFriendPal.current.card,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = LocalFriendPal.current
    val shape = remember { FriendSteppedShape(3.dp) }
    Column(
        modifier = modifier
            .padding(end = 4.dp, bottom = 4.dp)
            .friendPixelShadow(p.shadow, shape, 4.dp)
            .background(color, shape)
            .border(3.dp, p.outline, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClickLabel = onClickLabel, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(contentPadding),
        content = content,
    )
}

@Composable
private fun FriendActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = PixelColors.Peach,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val p = LocalFriendPal.current
    val shape = remember { FriendSteppedShape(3.dp) }
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val depth = 3.dp
    val shift = if (pressed && enabled) depth else 0.dp

    Box(modifier.padding(end = depth, bottom = depth)) {
        Row(
            modifier = Modifier
                .offset(x = shift, y = shift)
                .fillMaxWidth()
                .friendPixelShadow(p.shadow, shape, depth - shift)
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
private fun RowScope.FriendBtnContent(glyph: FriendGlyph?, text: String, tint: Color) {
    if (glyph != null) {
        FriendPxIcon(glyph, tint = tint, iconSize = 18.dp)
        Spacer(Modifier.width(6.dp))
    }
    Text(text, style = FriendType.label, color = tint, maxLines = 1, softWrap = false)
}

@Composable
private fun CleanBadge(
    text: String,
    color: Color,
    contentColor: Color = PixelColors.Ink,
    rotation: Float = 0f,
) {
    val p = LocalFriendPal.current
    Box(
        modifier = Modifier
            .rotate(rotation)
            .background(color)
            .border(1.5.dp, p.outline)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = FriendType.labelSm,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun FriendSectionLabel(
    text: String,
    glyph: FriendGlyph,
    trailing: @Composable () -> Unit = {},
) {
    val p = LocalFriendPal.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FriendPxIcon(glyph, tint = p.muted, iconSize = 14.dp)
            Spacer(Modifier.width(6.dp))
            Text(text.uppercase(), style = FriendType.labelSm, color = p.muted)
        }
        trailing()
    }
}

@Composable
private fun FriendIconBtn(glyph: FriendGlyph, description: String, onClick: () -> Unit) {
    val p = LocalFriendPal.current
    val shape = remember { FriendSteppedShape(3.dp) }
    Box(
        modifier = Modifier
            .padding(end = 2.dp, bottom = 2.dp)
            .size(44.dp)
            .friendPixelShadow(p.shadow, shape, 2.dp)
            .background(p.card, shape)
            .border(2.dp, p.outline, shape)
            .semantics { contentDescription = description }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        FriendPxIcon(glyph, tint = p.ink, iconSize = 22.dp)
    }
}

@Composable
private fun FriendSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onDone: () -> Unit = {},
) {
    val p = LocalFriendPal.current
    val shape = remember { FriendSteppedShape(3.dp) }
    Box(
        modifier = modifier
            .padding(end = 3.dp, bottom = 3.dp)
            .friendPixelShadow(p.shadow, shape, 3.dp)
            .background(p.card, shape)
            .border(2.dp, p.outline, shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FriendPxIcon(FriendGlyph.PERSON, tint = p.ink, iconSize = 18.dp)
            Spacer(Modifier.width(8.dp))
            Box(Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = FriendType.bodySm,
                        color = p.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = FriendType.bodySm.copy(color = p.ink),
                    cursorBrush = SolidColor(p.ink),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onDone() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (value.isNotEmpty()) {
                Spacer(Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Bersihkan",
                            onClick = { onValueChange("") },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    FriendPxIcon(FriendGlyph.CLOSE, tint = p.ink, iconSize = 14.dp)
                }
            }
        }
    }
}

private val FriendAvatarPalette = listOf(
    PixelColors.Coral,
    PixelColors.Peach,
    PixelColors.Blue,
    PixelColors.Yellow,
    PixelColors.Mint,
    PixelColors.Lavender,
)

@Composable
private fun FriendCoverBlock(seed: Int, blockSize: Dp) {
    val p = LocalFriendPal.current
    val shape = remember { FriendSteppedShape(2.dp) }
    val bg = FriendAvatarPalette[safeMod(seed, FriendAvatarPalette.size)]
    Box(
        modifier = Modifier
            .size(blockSize)
            .background(bg, shape)
            .border(2.dp, p.outline, shape),
        contentAlignment = Alignment.Center,
    ) {
        FriendPxIcon(
            glyph = FriendGlyph.NOTE,
            tint = if (bg == PixelColors.Blue) PixelColors.Cream else PixelColors.Ink,
            iconSize = blockSize / 2,
        )
    }
}

private fun safeMod(value: Int, size: Int): Int {
    if (size <= 0) return 0
    val rem = value % size
    return if (rem < 0) rem + size else rem
}

private fun friendAvatarPattern(seed: Int): List<String> {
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

private enum class FriendGlyph(val rows: List<String>) {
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
    PLUS(
        listOf("...XX...", "...XX...", "...XX...", "XXXXXXXX", "XXXXXXXX", "...XX...", "...XX...", "...XX..."),
    ),
    CHECK(
        listOf("........", "......XX", ".....XX.", "XX..XX..", ".XXXX...", "..XX....", "........", "........"),
    ),
    CLOSE(
        listOf("X......X", ".X....X.", "..X..X..", "...XX...", "...XX...", "..X..X..", ".X....X.", "X......X"),
    ),
    COPY(
        listOf("XXXXX...", "X...X...", "X.XXXXX.", "X.X...X.", "XXX...X.", "..X...X.", "..XXXXX.", "........"),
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
}

@Composable
private fun FriendPxIcon(glyph: FriendGlyph, tint: Color, iconSize: Dp) {
    Canvas(Modifier.size(iconSize)) {
        val cell = floor(minOf(size.width, size.height) / 8f).coerceAtLeast(1f)
        val origin = Offset((size.width - cell * 8) / 2f, (size.height - cell * 8) / 2f)
        drawFriendGrid(glyph.rows, origin, cell) { ch -> if (ch == 'X') tint else null }
    }
}

private fun DrawScope.drawFriendGrid(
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

private val FriendCatSprite = listOf(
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

private val FriendCatPalette = mapOf(
    'K' to Color(0xFF1D1A25),
    'W' to Color.White,
    'Y' to Color(0xFFFDE25B),
    'R' to Color(0xFFFF6B5E),
    'B' to Color(0xFF394BD3),
)

private val FriendDogSprite = listOf(
    "....RRRRRRRR....",
    "...RRRRRRRRRR...",
    "..DCCCCCCCCCCD..",
    "..DCCCCCCCCCCD..",
    "..DCKCCCCCCKCD..",
    "..DCCCWWWWCCCD..",
    "...CCWWKKWWCC...",
    "...CCWWWRWWCC...",
    "....BBBBBBBB....",
    "..CCCCCYYCCCCC.D",
    "..CCCCCCCCCCCCDD",
    "..CCCCCCCCCCCC..",
    "..CCCCCCCCCCCC..",
    "..CCC......CCC..",
    "..WWW......WWW..",
)

private val FriendDogPalette = mapOf(
    'C' to Color(0xFFE0C641),
    'D' to Color(0xFF6D5E00),
    'W' to Color.White,
    'K' to Color(0xFF1D1A25),
    'R' to Color(0xFFFF6B5E),
    'B' to Color(0xFF394BD3),
    'Y' to Color(0xFFFDE25B),
)

@Composable
private fun rememberFriendBob(): State<Boolean> {
    val transition = rememberInfiniteTransition(label = "friendMascotBob")
    val value = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
        label = "friendMascotBobValue",
    )
    return remember { derivedStateOf { value.value > 0.5f } }
}

@Composable
private fun FriendMascotCat(cell: Dp) {
    val up = rememberFriendBob()
    Canvas(Modifier.size(width = cell * 16, height = cell * 16)) {
        val px = cell.toPx().roundToInt().coerceAtLeast(1).toFloat()
        val dy = if (up.value) -px else 0f
        drawFriendGrid(FriendCatSprite, Offset(0f, px + dy), px) { ch -> FriendCatPalette[ch] }
    }
}

@Composable
private fun FriendMascotDuo(cell: Dp) {
    val up = rememberFriendBob()
    Canvas(Modifier.size(width = cell * 34, height = cell * 16)) {
        val px = cell.toPx().roundToInt().coerceAtLeast(1).toFloat()
        val catDy = if (up.value) -px else 0f
        val dogDy = if (up.value) 0f else -px
        drawFriendGrid(FriendCatSprite, Offset(0f, px + catDy), px) { ch -> FriendCatPalette[ch] }
        drawFriendGrid(FriendDogSprite, Offset(18 * px, px + dogDy), px) { ch -> FriendDogPalette[ch] }
    }
}

private class FriendPal(
    val bg: Color,
    val card: Color,
    val cardAlt: Color,
    val ink: Color,
    val muted: Color,
    val outline: Color,
    val shadow: Color,
    val dark: Boolean,
)

private val LightFriendPal = FriendPal(
    bg = PixelColors.Cream,
    card = Color.White,
    cardAlt = Color(0xFFF5E7D3),
    ink = PixelColors.Ink,
    muted = Color(0xFF594F48),
    outline = PixelColors.Ink,
    shadow = PixelColors.Ink,
    dark = false,
)

private val DarkFriendPal = FriendPal(
    bg = PixelColors.Ink,
    card = Color(0xFF231F2E),
    cardAlt = Color(0xFF2E2940),
    ink = PixelColors.Cream,
    muted = Color(0xFFCFC3B3),
    outline = PixelColors.Cream,
    shadow = Color(0xFF3A3450),
    dark = true,
)

private val LocalFriendPal = staticCompositionLocalOf { LightFriendPal }

private object FriendType {
    private val Mono = FontFamily.Monospace
    val headL = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp)
    val head = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 23.sp)
    val title = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp)
    val titleSm = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp)
    val body = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp)
    val bodySm = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)
    val label = TextStyle(
        fontFamily = Mono,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.5.sp,
    )
    val labelMd = TextStyle(fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp)
    val labelSm = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
    )
}

// =====================================================================
//  PREVIEW
// =====================================================================

private val PreviewState = FriendsUiState(
    myUsername = "kamu",
    myInviteCode = "SKY-ME01",
    friends = listOf(
        FriendItem(Friend("u1", "budi.s", "Budi Santoso", 11), 3),
        FriendItem(Friend("u2", "sarii", "Sari Wulandari", 22), 2),
        FriendItem(Friend("u3", "rinaaa", "Rina Pratiwi", 33), 0),
    ),
    incoming = listOf(
        FriendRequest("in-1", Friend("u4", "dimas_k", "Dimas Kurniawan", 44)),
        FriendRequest("in-2", Friend("u5", "ayump3", "Ayu Lestari", 55)),
    ),
    outgoing = listOf(FriendRequest("out-1", Friend("u6", "fajar.w", "Fajar Wijaya", 66))),
    inputMessage = InputMessage("Undangan terkirim ke @fajar.w. Tunggu dia menerima ya.", false),
)

@Composable
private fun PreviewHost(darkTheme: Boolean) {
    FriendsScreen(
        state = PreviewState,
        onInputChange = {},
        onAddFriend = {},
        onCopyCode = {},
        onAccept = {},
        onDecline = {},
        onCancelRequest = {},
        onFriendClick = {},
        onDismissDetail = {},
        onSendToFriend = {},
        onRequestRemove = {},
        onConfirmRemove = {},
        darkTheme = darkTheme,
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun FriendsScreenLightPreview() = PreviewHost(darkTheme = false)

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun FriendsScreenDarkPreview() = PreviewHost(darkTheme = true)