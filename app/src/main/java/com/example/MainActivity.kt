package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.RightViewMode
import com.example.ui.components.BottomTicker
import com.example.ui.components.CaroGamePanel
import com.example.ui.components.CaroInviteDialog
import com.example.ui.components.ChatPanel
import com.example.ui.components.CompactMiniPlayerBar
import com.example.ui.components.PlayerPanel
import com.example.ui.components.PlaylistPanel
import com.example.ui.components.SocialFooter
import com.example.ui.components.SourceActionPills
import com.example.ui.theme.BgAuraPurple
import com.example.ui.theme.BgDark
import com.example.ui.theme.BgDeep
import com.example.ui.theme.BorderGlass
import com.example.ui.theme.CardGlass
import com.example.ui.theme.Chai65Theme
import com.example.ui.theme.NeonPink
import com.example.ui.theme.TextMain
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Chai65Theme {
                Chai65RootScreen()
            }
        }
    }
}

@Composable
fun Chai65RootScreen(viewModel: MainViewModel = viewModel()) {
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val chatState by viewModel.chatState.collectAsStateWithLifecycle()
    val caroState by viewModel.caroState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.onOfflineFilesPicked(uris)
        }
    }

    if (playerState.rightViewMode != RightViewMode.PLAYLIST) {
        BackHandler { viewModel.closeChatView() }
    }

    val openExternalUrl: (String) -> Unit = { url ->
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }.onFailure {
            viewModel.showToast("Không thể mở liên kết")
        }
    }

    val shareApp: () -> Unit = {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.share_title))
            putExtra(Intent.EXTRA_TEXT, context.getString(R.string.share_text))
        }
        context.startActivity(
            Intent.createChooser(shareIntent, context.getString(R.string.social_share))
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(BgAuraPurple, BgDark, BgDeep),
                    center = Offset(200f, 300f),
                    radius = 1600f
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            val isWide = maxWidth >= 720.dp
            val isMobileSecondary = !isWide && playerState.rightViewMode != RightViewMode.PLAYLIST

            Column(
                modifier = Modifier
                    .widthIn(max = 980.dp)
                    .fillMaxWidth()
                    .then(
                        when {
                            isMobileSecondary -> Modifier.fillMaxSize()
                            isWide -> Modifier
                            else -> Modifier.verticalScroll(rememberScrollState())
                        }
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val cardShape = RoundedCornerShape(if (isMobileSecondary) 20.dp else 26.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isMobileSecondary) Modifier.weight(1f) else Modifier)
                        .shadow(24.dp, cardShape)
                        .clip(cardShape)
                        .background(CardGlass)
                        .border(1.dp, BorderGlass, cardShape)
                        .padding(
                            when {
                                isWide -> 24.dp
                                isMobileSecondary -> 10.dp
                                else -> 16.dp
                            }
                        )
                ) {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            PlayerPanel(
                                state = playerState,
                                vinylSize = 232.dp,
                                onSelectOnline = viewModel::selectOnlineMode,
                                onClickOffline = {
                                    viewModel.onOfflineButtonClicked {
                                        audioPickerLauncher.launch(arrayOf("audio/*"))
                                    }
                                },
                                onToggleChat = viewModel::toggleChatView,
                                onToggleGame = viewModel::toggleGameView,
                                onClearOfflineConfirmed = viewModel::clearSavedOfflineTracks,
                                onSelectWaveTheme = viewModel::selectWaveTheme,
                                onToggleShuffle = viewModel::toggleShuffle,
                                onPrevious = viewModel::playPrevious,
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onNext = viewModel::playNext,
                                onCycleRepeat = viewModel::cycleRepeatMode,
                                onSeekRatio = viewModel::seekToRatio,
                                modifier = Modifier.weight(1f)
                            )

                            val isSecondaryWide = playerState.rightViewMode != RightViewMode.PLAYLIST
                            Column(
                                modifier = Modifier
                                    .weight(1.25f)
                                    .heightIn(
                                        min = if (isSecondaryWide) 480.dp else 440.dp,
                                        max = if (isSecondaryWide) 640.dp else 600.dp
                                    ),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                when (playerState.rightViewMode) {
                                    RightViewMode.CHAT -> {
                                        ChatPanel(
                                            chatState = chatState,
                                            waveTheme = playerState.waveTheme,
                                            modeStatusText = playerState.modeStatusText,
                                            onSwitchRoom = viewModel::switchRoom,
                                            onSendMessage = viewModel::sendTextMessage,
                                            onSendImageUrl = viewModel::sendImageMessage,
                                            onSendBuzz = viewModel::sendBuzz,
                                            onToggleBold = viewModel::toggleBold,
                                            onToggleItalic = viewModel::toggleItalic,
                                            onToggleUnderline = viewModel::toggleUnderline,
                                            onPickColor = viewModel::pickChatColor,
                                            onToggleEmojiBox = viewModel::toggleEmojiBox,
                                            onToggleMembersDrawer = viewModel::toggleMembersDrawer,
                                            onSetSoundEnabled = viewModel::setSoundEnabled,
                                            onClearChat = viewModel::clearCurrentRoomChat,
                                            onStartPm = viewModel::startPm,
                                            onExitPm = viewModel::exitPm,
                                            onSaveProfile = viewModel::saveProfile,
                                            onModAction = viewModel::performModAction,
                                            onChallengeCaro = viewModel::challengeUserToCaro,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    RightViewMode.GAME -> {
                                        CaroGamePanel(
                                            caroState = caroState,
                                            chatState = chatState,
                                            onSelectTab = viewModel::selectCaroTab,
                                            onToggleZoom = viewModel::toggleCaroZoom,
                                            onLeaveGame = viewModel::leaveCaroGame,
                                            onResetRound = viewModel::resetCaroRound,
                                            onBoardTap = viewModel::makeCaroMove,
                                            onChallengeUser = viewModel::challengeUserToCaro,
                                            onRefreshLeaderboard = viewModel::refreshCaroLeaderboard,
                                            onSendMiniChat = viewModel::sendQuickChatMessage,
                                            onOpenFullChat = viewModel::openChatView,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    RightViewMode.PLAYLIST -> {
                                        PlaylistPanel(
                                            state = playerState,
                                            onSelectSong = viewModel::selectSong,
                                            onRetryOnline = viewModel::retrySoundCloudLoad,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                SocialFooter(
                                    onShare = shareApp,
                                    onOpenFacebook = { openExternalUrl("https://web.facebook.com/qtksnb") },
                                    onOpenTikTok = { openExternalUrl("https://www.tiktok.com/@1chai65") },
                                    onOpenZalo = { openExternalUrl("https://zalo.me/0987196074") }
                                )
                            }
                        }
                    } else if (isMobileSecondary) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SourceActionPills(
                                state = playerState,
                                onSelectOnline = viewModel::selectOnlineMode,
                                onClickOffline = {
                                    viewModel.onOfflineButtonClicked {
                                        audioPickerLauncher.launch(arrayOf("audio/*"))
                                    }
                                },
                                onToggleChat = viewModel::toggleChatView,
                                onToggleGame = viewModel::toggleGameView,
                                onClearOfflineConfirmed = viewModel::clearSavedOfflineTracks
                            )

                            CompactMiniPlayerBar(
                                state = playerState,
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onNext = viewModel::playNext,
                                onReturnToPlayer = viewModel::closeChatView
                            )

                            if (playerState.rightViewMode == RightViewMode.GAME) {
                                CaroGamePanel(
                                    caroState = caroState,
                                    chatState = chatState,
                                    onSelectTab = viewModel::selectCaroTab,
                                    onToggleZoom = viewModel::toggleCaroZoom,
                                    onLeaveGame = viewModel::leaveCaroGame,
                                    onResetRound = viewModel::resetCaroRound,
                                    onBoardTap = viewModel::makeCaroMove,
                                    onChallengeUser = viewModel::challengeUserToCaro,
                                    onRefreshLeaderboard = viewModel::refreshCaroLeaderboard,
                                    onSendMiniChat = viewModel::sendQuickChatMessage,
                                    onOpenFullChat = viewModel::openChatView,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                ChatPanel(
                                    chatState = chatState,
                                    waveTheme = playerState.waveTheme,
                                    modeStatusText = playerState.modeStatusText,
                                    onSwitchRoom = viewModel::switchRoom,
                                    onSendMessage = viewModel::sendTextMessage,
                                    onSendImageUrl = viewModel::sendImageMessage,
                                    onSendBuzz = viewModel::sendBuzz,
                                    onToggleBold = viewModel::toggleBold,
                                    onToggleItalic = viewModel::toggleItalic,
                                    onToggleUnderline = viewModel::toggleUnderline,
                                    onPickColor = viewModel::pickChatColor,
                                    onToggleEmojiBox = viewModel::toggleEmojiBox,
                                    onToggleMembersDrawer = viewModel::toggleMembersDrawer,
                                    onSetSoundEnabled = viewModel::setSoundEnabled,
                                    onClearChat = viewModel::clearCurrentRoomChat,
                                    onStartPm = viewModel::startPm,
                                    onExitPm = viewModel::exitPm,
                                    onSaveProfile = viewModel::saveProfile,
                                    onModAction = viewModel::performModAction,
                                    onChallengeCaro = viewModel::challengeUserToCaro,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            PlayerPanel(
                                state = playerState,
                                vinylSize = 192.dp,
                                onSelectOnline = viewModel::selectOnlineMode,
                                onClickOffline = {
                                    viewModel.onOfflineButtonClicked {
                                        audioPickerLauncher.launch(arrayOf("audio/*"))
                                    }
                                },
                                onToggleChat = viewModel::toggleChatView,
                                onToggleGame = viewModel::toggleGameView,
                                onClearOfflineConfirmed = viewModel::clearSavedOfflineTracks,
                                onSelectWaveTheme = viewModel::selectWaveTheme,
                                onToggleShuffle = viewModel::toggleShuffle,
                                onPrevious = viewModel::playPrevious,
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onNext = viewModel::playNext,
                                onCycleRepeat = viewModel::cycleRepeatMode,
                                onSeekRatio = viewModel::seekToRatio
                            )

                            PlaylistPanel(
                                state = playerState,
                                onSelectSong = viewModel::selectSong,
                                onRetryOnline = viewModel::retrySoundCloudLoad,
                                modifier = Modifier.heightIn(max = 320.dp)
                            )

                            SocialFooter(
                                onShare = shareApp,
                                onOpenFacebook = { openExternalUrl("https://web.facebook.com/qtksnb") },
                                onOpenTikTok = { openExternalUrl("https://www.tiktok.com/@1chai65") },
                                onOpenZalo = { openExternalUrl("https://zalo.me/0987196074") }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (isMobileSecondary) 6.dp else 10.dp))
                BottomTicker()
            }
        }

        // Incoming Caro Invite Modal
        caroState.pendingInvite?.let { invite ->
            CaroInviteDialog(
                invite = invite,
                onAccept = viewModel::acceptCaroInvite,
                onDecline = viewModel::declineCaroInvite
            )
        }

        // Toast Overlay
        AnimatedVisibility(
            visible = playerState.toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            playerState.toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .shadow(16.dp, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xF00F172A))
                        .border(1.dp, NeonPink, RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMain
                    )
                }
            }
        }
    }
}
