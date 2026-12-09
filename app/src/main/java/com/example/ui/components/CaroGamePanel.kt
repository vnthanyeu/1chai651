package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CaroInvite
import com.example.model.CaroLogic
import com.example.model.CaroPoint
import com.example.model.CaroTab
import com.example.model.ChatMessageType
import com.example.model.ChatUser
import com.example.ui.theme.BorderGlass
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanSoft
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPinkSoft
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.SurfaceDeep
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextMuted
import com.example.viewmodel.CaroUiState
import com.example.viewmodel.ChatUiState
import kotlin.math.floor
import kotlin.math.min

private val UrgentRed = Color(0xFFF43F5E)
private val UrgentPink = Color(0xFFFDA4AF)
private val AmberGold = Color(0xFFFBBF24)

@Composable
fun CaroGamePanel(
    caroState: CaroUiState,
    chatState: ChatUiState,
    onSelectTab: (CaroTab) -> Unit,
    onToggleZoom: () -> Unit,
    onLeaveGame: () -> Unit,
    onResetRound: () -> Unit,
    onBoardTap: (Int, Int) -> Unit,
    onChallengeUser: (ChatUser) -> Unit,
    onRefreshLeaderboard: () -> Unit,
    onSendMiniChat: (String) -> Boolean,
    onOpenFullChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    var miniInput by remember { mutableStateOf("") }
    val isPlayingActive = caroState.gameId != null && caroState.status == "playing" && caroState.winner.isEmpty()
    val isUrgent = isPlayingActive && caroState.turnSecondsLeft <= 3

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xF00F1524))
            .border(1.dp, NeonPurple.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Header + Status Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.caro_title),
                style = MaterialTheme.typography.titleSmall,
                color = TextMain,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold
            )
            CaroStatusPill(caroState = caroState, isPlayingActive = isPlayingActive, isUrgent = isUrgent)
        }

        // Tabs: Play Online / Leaderboard
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CaroTabButton(
                label = stringResource(R.string.caro_tab_play),
                selected = caroState.activeTab == CaroTab.PLAY_ONLINE,
                selectedColor = NeonPink,
                testTag = "caro_tab_play",
                onClick = { onSelectTab(CaroTab.PLAY_ONLINE) },
                modifier = Modifier.weight(1f)
            )
            CaroTabButton(
                label = stringResource(R.string.caro_tab_leaderboard),
                selected = caroState.activeTab == CaroTab.LEADERBOARD,
                selectedColor = AmberGold,
                testTag = "caro_tab_leaderboard",
                onClick = { onSelectTab(CaroTab.LEADERBOARD) },
                modifier = Modifier.weight(1f)
            )
        }

        // Score & Quick Actions Row (Play Online Tab)
        if (caroState.activeTab == CaroTab.PLAY_ONLINE) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScoreBadge(
                    text = "${caroState.xAvatar} ${caroState.xName}: ${caroState.xWins}",
                    textColor = NeonPinkSoft,
                    bgColor = NeonPink.copy(alpha = 0.14f),
                    borderColor = NeonPink.copy(alpha = 0.42f)
                )
                ScoreBadge(
                    text = "Hòa: ${caroState.draws}",
                    textColor = TextMuted,
                    bgColor = TextMuted.copy(alpha = 0.12f),
                    borderColor = TextMuted.copy(alpha = 0.35f)
                )
                ScoreBadge(
                    text = "${caroState.oAvatar} ${caroState.oName}: ${caroState.oWins}",
                    textColor = Color(0xFF5EEAD4),
                    bgColor = NeonCyan.copy(alpha = 0.14f),
                    borderColor = NeonCyan.copy(alpha = 0.42f)
                )

                MiniActionButton(
                    label = if (caroState.isZoomed) "Thu vừa" else "Phóng to",
                    active = caroState.isZoomed,
                    isPink = false,
                    testTag = "caro_zoom_button",
                    onClick = onToggleZoom
                )

                if (caroState.gameId != null) {
                    MiniActionButton(
                        label = "Đổi",
                        active = false,
                        isPink = false,
                        testTag = "caro_leave_button",
                        onClick = onLeaveGame
                    )
                    MiniActionButton(
                        label = "Ván mới",
                        active = false,
                        isPink = true,
                        testTag = "caro_reset_button",
                        onClick = onResetRound
                    )
                }
            }

            // 10s Turn Countdown Bar
            if (isPlayingActive) {
                val fraction = (caroState.turnSecondsLeft.toFloat() / CaroLogic.TURN_SEC.toFloat()).coerceIn(0f, 1f)
                val barColor = when {
                    isUrgent -> UrgentRed
                    caroState.currentTurn == caroState.mySide -> NeonPink
                    else -> NeonCyan
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .clip(RoundedCornerShape(99.dp))
                            .background(barColor)
                    )
                }
            }
        }

        // Split Body: Board / Leaderboard on Left + Online Players Sidebar on Right
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = 180.dp)
        ) {
            val sidebarWidth = if (maxWidth >= 460.dp) 124.dp else 98.dp
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (caroState.activeTab == CaroTab.PLAY_ONLINE) {
                        CaroBoardPane(
                            board = caroState.board,
                            lastRow = caroState.lastRow,
                            lastCol = caroState.lastCol,
                            winningLine = caroState.winningLine,
                            isZoomed = caroState.isZoomed,
                            onCellTap = onBoardTap,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CaroLeaderboardPane(
                            entries = caroState.leaderboard,
                            myUserId = chatState.myUser.id,
                            onlineUsers = chatState.onlineUsers,
                            isLoading = caroState.isLoadingLeaderboard,
                            onRefresh = onRefreshLeaderboard,
                            onInviteUser = onChallengeUser,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Right Players Sidebar
                CaroPlayersSidebar(
                    onlineUsers = chatState.onlineUsers,
                    myId = chatState.myUser.id,
                    caroState = caroState,
                    onChallenge = onChallengeUser,
                    modifier = Modifier
                        .width(sidebarWidth)
                        .fillMaxHeight()
                )
            }
        }

        // Synced Bottom Mini-Chat Strip
        val visibleMessages = remember(chatState.roomMessages, chatState.currentRoom, chatState.myUser.id) {
            chatState.roomMessages[chatState.currentRoom].orEmpty().filter { m ->
                m.type != ChatMessageType.PM ||
                    m.toId == chatState.myUser.id ||
                    m.senderId == chatState.myUser.id
            }
        }
        val lastMsg = visibleMessages.lastOrNull()
        val lastPreview = when {
            lastMsg == null -> "💬 ${chatState.currentRoom.title} (${chatState.onlineUsers.size} online)"
            lastMsg.type == ChatMessageType.SYSTEM -> lastMsg.text
            lastMsg.type == ChatMessageType.BUZZ -> "🔔 ${lastMsg.senderName} đã gửi BUZZ!"
            !lastMsg.imgUrl.isNullOrBlank() -> "${lastMsg.senderName}: [Hình ảnh]"
            else -> "${lastMsg.senderName}: ${lastMsg.text}"
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceDeep)
                .border(1.dp, BorderGlass, RoundedCornerShape(10.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = lastPreview,
                fontSize = 11.sp,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (miniInput.isEmpty()) {
                        Text(
                            text = "💬 Nhắn nhanh vào phòng...",
                            fontSize = 11.5.sp,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = miniInput,
                        onValueChange = { if (it.length <= 200) miniInput = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            color = TextMain,
                            fontSize = 12.sp
                        ),
                        cursorBrush = SolidColor(NeonPink),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (onSendMiniChat(miniInput)) miniInput = ""
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("caro_mini_chat_input")
                    )
                }

                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.verticalGradient(listOf(NeonPink, Color(0xFFDB2777))))
                        .clickable {
                            if (onSendMiniChat(miniInput)) miniInput = ""
                        }
                        .padding(horizontal = 11.dp)
                        .testTag("caro_mini_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.send_message),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(NeonCyan.copy(alpha = 0.14f))
                        .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenFullChat)
                        .padding(horizontal = 9.dp)
                        .testTag("caro_open_chat_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Chat ›",
                        color = NeonCyanSoft,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CaroStatusPill(
    caroState: CaroUiState,
    isPlayingActive: Boolean,
    isUrgent: Boolean
) {
    val label: String
    val textColor: Color
    val bgColor: Color
    val borderColor: Color

    when {
        caroState.activeTab == CaroTab.LEADERBOARD -> {
            label = "${caroState.leaderboard.size} cao thủ"
            textColor = AmberGold
            bgColor = AmberGold.copy(alpha = 0.14f)
            borderColor = AmberGold.copy(alpha = 0.45f)
        }
        caroState.gameId == null -> {
            label = "Chọn đối thủ"
            textColor = TextMuted
            bgColor = Color.White.copy(alpha = 0.06f)
            borderColor = BorderGlass
        }
        caroState.status == "waiting" -> {
            label = "Chờ ${caroState.oName}..."
            textColor = NeonCyanSoft
            bgColor = NeonCyan.copy(alpha = 0.12f)
            borderColor = NeonCyan.copy(alpha = 0.4f)
        }
        caroState.status == "declined" -> {
            label = "Đối thủ từ chối"
            textColor = UrgentPink
            bgColor = UrgentRed.copy(alpha = 0.18f)
            borderColor = UrgentRed.copy(alpha = 0.5f)
        }
        caroState.winner == "X" -> {
            label = "${caroState.xName} (X) Thắng!"
            textColor = NeonPinkSoft
            bgColor = NeonPink.copy(alpha = 0.16f)
            borderColor = NeonPink.copy(alpha = 0.65f)
        }
        caroState.winner == "O" -> {
            label = "${caroState.oName} (O) Thắng!"
            textColor = Color(0xFF5EEAD4)
            bgColor = NeonCyan.copy(alpha = 0.16f)
            borderColor = NeonCyan.copy(alpha = 0.65f)
        }
        caroState.winner == "DRAW" -> {
            label = "Hòa!"
            textColor = AmberGold
            bgColor = AmberGold.copy(alpha = 0.16f)
            borderColor = AmberGold.copy(alpha = 0.5f)
        }
        else -> {
            label = if (caroState.currentTurn == caroState.mySide) {
                "Lượt bạn (${caroState.mySide}) • ${caroState.turnSecondsLeft}s"
            } else {
                "Đối thủ (${caroState.currentTurn}) • ${caroState.turnSecondsLeft}s"
            }
            when {
                isPlayingActive && isUrgent -> {
                    textColor = UrgentPink
                    bgColor = UrgentRed.copy(alpha = 0.24f)
                    borderColor = UrgentRed
                }
                caroState.currentTurn == "X" -> {
                    textColor = NeonPinkSoft
                    bgColor = NeonPink.copy(alpha = 0.16f)
                    borderColor = NeonPink.copy(alpha = 0.65f)
                }
                else -> {
                    textColor = Color(0xFF5EEAD4)
                    bgColor = NeonCyan.copy(alpha = 0.16f)
                    borderColor = NeonCyan.copy(alpha = 0.65f)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(99.dp))
            .padding(horizontal = 9.dp, vertical = 3.dp)
            .testTag("caro_status_pill")
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CaroTabButton(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) selectedColor.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f))
            .border(
                width = 1.dp,
                color = if (selected) selectedColor.copy(alpha = 0.7f) else BorderGlass,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) selectedColor else TextMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun ScoreBadge(
    text: String,
    textColor: Color,
    bgColor: Color,
    borderColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(7.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun MiniActionButton(
    label: String,
    active: Boolean,
    isPink: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val bg = when {
        active -> NeonPurple.copy(alpha = 0.25f)
        isPink -> NeonPink.copy(alpha = 0.18f)
        else -> Color.White.copy(alpha = 0.07f)
    }
    val border = when {
        active -> NeonPurple
        isPink -> NeonPink.copy(alpha = 0.6f)
        else -> BorderGlass
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (active || isPink) Color.White else TextMain,
            maxLines = 1
        )
    }
}

@Composable
private fun CaroBoardPane(
    board: List<Char>,
    lastRow: Int,
    lastCol: Int,
    winningLine: List<CaroPoint>,
    isZoomed: Boolean,
    onCellTap: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xA6070B14))
            .border(1.dp, BorderGlass, RoundedCornerShape(10.dp))
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        val fitSide: Dp = minOf(maxWidth, maxHeight).coerceAtLeast(150.dp)
        val boardSide: Dp = if (isZoomed) maxOf(380.dp, fitSide * 1.65f) else fitSide

        if (isZoomed) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(rememberScrollState())
                    .verticalScroll(rememberScrollState())
            ) {
                CaroBoardCanvas(
                    board = board,
                    lastRow = lastRow,
                    lastCol = lastCol,
                    winningLine = winningLine,
                    side = boardSide,
                    onCellTap = onCellTap
                )
            }
        } else {
            CaroBoardCanvas(
                board = board,
                lastRow = lastRow,
                lastCol = lastCol,
                winningLine = winningLine,
                side = boardSide,
                onCellTap = onCellTap
            )
        }
    }
}

@Composable
private fun CaroBoardCanvas(
    board: List<Char>,
    lastRow: Int,
    lastCol: Int,
    winningLine: List<CaroPoint>,
    side: Dp,
    onCellTap: (Int, Int) -> Unit
) {
    val density = LocalDensity.current
    val sidePx = with(density) { side.toPx() }
    val winningSet = remember(winningLine) { winningLine.map { it.r * CaroLogic.SIZE + it.c }.toSet() }

    Canvas(
        modifier = Modifier
            .size(side)
            .pointerInput(sidePx) {
                detectTapGestures { offset ->
                    val cell = sidePx / CaroLogic.SIZE.toFloat()
                    if (cell > 0f) {
                        val col = floor(offset.x / cell).toInt().coerceIn(0, CaroLogic.SIZE - 1)
                        val row = floor(offset.y / cell).toInt().coerceIn(0, CaroLogic.SIZE - 1)
                        onCellTap(row, col)
                    }
                }
            }
            .testTag("caro_board_canvas")
    ) {
        val boardSize = min(size.width, size.height)
        val cell = boardSize / CaroLogic.SIZE.toFloat()

        // Grid lines
        val gridColor = Color.White.copy(alpha = 0.14f)
        for (i in 0..CaroLogic.SIZE) {
            val pos = i * cell
            drawLine(gridColor, Offset(pos, 0f), Offset(pos, boardSize), strokeWidth = 1f)
            drawLine(gridColor, Offset(0f, pos), Offset(boardSize, pos), strokeWidth = 1f)
        }

        // Star points at (3, 7, 11)
        val starIndices = intArrayOf(3, 7, 11)
        val starColor = Color.White.copy(alpha = 0.24f)
        for (sr in starIndices) {
            for (sc in starIndices) {
                drawCircle(
                    color = starColor,
                    radius = (cell * 0.11f).coerceAtLeast(2f),
                    center = Offset((sc + 0.5f) * cell, (sr + 0.5f) * cell)
                )
            }
        }

        // Last move highlight
        if (lastRow in 0 until CaroLogic.SIZE && lastCol in 0 until CaroLogic.SIZE) {
            drawRect(
                color = AmberGold.copy(alpha = 0.16f),
                topLeft = Offset(lastCol * cell, lastRow * cell),
                size = Size(cell, cell)
            )
            drawRect(
                color = AmberGold.copy(alpha = 0.65f),
                topLeft = Offset(lastCol * cell, lastRow * cell),
                size = Size(cell, cell),
                style = Stroke(width = 1.5f)
            )
        }

        // Winning cells highlight
        for (ptIdx in winningSet) {
            val wr = ptIdx / CaroLogic.SIZE
            val wc = ptIdx % CaroLogic.SIZE
            drawRect(
                color = AmberGold.copy(alpha = 0.24f),
                topLeft = Offset(wc * cell, wr * cell),
                size = Size(cell, cell)
            )
        }

        // Draw X and O pieces
        val pad = cell * 0.23f
        val strokeWidth = (cell * 0.14f).coerceIn(2.2f, 5.5f)
        for (r in 0 until CaroLogic.SIZE) {
            for (c in 0 until CaroLogic.SIZE) {
                val piece = board.getOrNull(r * CaroLogic.SIZE + c) ?: '0'
                if (piece == 'X') {
                    val left = c * cell + pad
                    val right = (c + 1) * cell - pad
                    val top = r * cell + pad
                    val bottom = (r + 1) * cell - pad
                    drawLine(
                        color = NeonPink,
                        start = Offset(left, top),
                        end = Offset(right, bottom),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = NeonPink,
                        start = Offset(right, top),
                        end = Offset(left, bottom),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                } else if (piece == 'O') {
                    val radius = (cell / 2f) - pad
                    if (radius > 0f) {
                        drawCircle(
                            color = NeonCyan,
                            radius = radius,
                            center = Offset((c + 0.5f) * cell, (r + 0.5f) * cell),
                            style = Stroke(width = strokeWidth)
                        )
                    }
                }
            }
        }

        // Strike line across winning 5+
        if (winningLine.size >= 2) {
            val first = winningLine.first()
            val last = winningLine.last()
            drawLine(
                color = AmberGold,
                start = Offset((first.c + 0.5f) * cell, (first.r + 0.5f) * cell),
                end = Offset((last.c + 0.5f) * cell, (last.r + 0.5f) * cell),
                strokeWidth = 3.5f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun CaroLeaderboardPane(
    entries: List<com.example.model.CaroLeaderboardEntry>,
    myUserId: String,
    onlineUsers: List<ChatUser>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onInviteUser: (ChatUser) -> Unit,
    modifier: Modifier = Modifier
) {
    val onlineMap = remember(onlineUsers) { onlineUsers.associateBy { it.id } }
    val myIndex = entries.indexOfFirst { it.userId == myUserId }
    val myEntry = if (myIndex >= 0) entries[myIndex] else null

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xA6070B14))
            .border(1.dp, BorderGlass, RoundedCornerShape(10.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bảng Xếp Hạng Đấu Online",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AmberGold
                )
                Text(
                    text = "Thắng +3đ • Hòa +1đ • Thua 0đ",
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }
            MiniActionButton(
                label = if (isLoading) "..." else "🔄 Làm mới",
                active = false,
                isPink = false,
                testTag = "caro_refresh_lb_button",
                onClick = onRefresh
            )
        }

        // My Rank Summary Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(NeonPink.copy(alpha = 0.12f))
                .border(1.dp, NeonPink.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (myEntry != null) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hạng của bạn: #${myIndex + 1}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                    Text(
                        text = "${myEntry.avatar} ${myEntry.name} • ${myEntry.wins}T-${myEntry.draws}H-${myEntry.losses}B",
                        fontSize = 10.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${myEntry.points}đ",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AmberGold
                )
            } else {
                Text(
                    text = "Hạng của bạn: Chưa xếp hạng (đấu 1 ván Online để ghi danh!)",
                    fontSize = 10.5.sp,
                    color = TextMuted
                )
            }
        }

        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isLoading) "Đang tải bảng xếp hạng..." else "Chưa có dữ liệu xếp hạng.",
                    fontSize = 11.5.sp,
                    color = TextMuted
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(entries, key = { _, e -> e.userId }) { idx, entry ->
                    val rank = idx + 1
                    val medal = when (rank) {
                        1 -> "🥇"
                        2 -> "🥈"
                        3 -> "🥉"
                        else -> "#$rank"
                    }
                    val isMe = entry.userId == myUserId
                    val onlineTarget = onlineMap[entry.userId]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isMe) NeonPink.copy(alpha = 0.14f)
                                else Color.White.copy(alpha = 0.04f)
                            )
                            .border(
                                1.dp,
                                when {
                                    isMe -> NeonPink.copy(alpha = 0.6f)
                                    rank == 1 -> AmberGold.copy(alpha = 0.65f)
                                    else -> BorderGlass
                                },
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = medal,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmberGold,
                            modifier = Modifier.width(26.dp)
                        )
                        Text(text = entry.avatar, fontSize = 14.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isMe) "${entry.name} (Bạn)" else entry.name,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isMe) NeonPinkSoft else TextMain,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${entry.wins}T • ${entry.draws}H • ${entry.losses}B",
                                fontSize = 9.5.sp,
                                color = TextMuted
                            )
                        }
                        if (onlineTarget != null && !isMe) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF0891B2))
                                    .clickable { onInviteUser(onlineTarget) }
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "Mời",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Text(
                            text = "${entry.points}đ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmberGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CaroPlayersSidebar(
    onlineUsers: List<ChatUser>,
    myId: String,
    caroState: CaroUiState,
    onChallenge: (ChatUser) -> Unit,
    modifier: Modifier = Modifier
) {
    val players = remember(onlineUsers, myId) {
        onlineUsers.sortedWith(
            compareBy<ChatUser>(
                { it.id != myId },
                { it.name.lowercase() }
            )
        )
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xCC0E1525))
            .border(1.dp, BorderGlass, RoundedCornerShape(10.dp))
            .testTag("caro_players_sidebar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.05f))
                .padding(horizontal = 7.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Người chơi",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextMain,
                maxLines = 1
            )
            Text(
                text = players.size.toString(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = OnlineGreen
            )
        }
        HorizontalDivider(color = BorderGlass, thickness = 1.dp)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(4.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            items(players, key = { it.id }) { u ->
                val isMe = u.id == myId
                val isOpp = !isMe && caroState.gameId != null && caroState.status != "declined" &&
                    ((caroState.mySide == "X" && caroState.oName == u.name) ||
                        (caroState.mySide == "O" && caroState.xName == u.name))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(
                            width = 1.dp,
                            color = when {
                                isMe -> NeonPink.copy(alpha = 0.45f)
                                isOpp -> NeonCyan.copy(alpha = 0.65f)
                                else -> BorderGlass
                            },
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 5.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(OnlineGreen)
                    )
                    Text(
                        text = u.name,
                        fontSize = 10.5.sp,
                        fontWeight = if (isMe) FontWeight.Bold else FontWeight.Medium,
                        color = if (isMe) NeonPinkSoft else TextMain,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    when {
                        isMe -> {
                            Text(
                                text = "Bạn",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonPinkSoft
                            )
                        }
                        isOpp -> {
                            Text(
                                text = if (caroState.status == "waiting") "Chờ" else "Đấu",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5EEAD4)
                            )
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color(0xFF0891B2))
                                    .clickable { onChallenge(u) }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .testTag("caro_invite_user_${u.id}")
                            ) {
                                Text(
                                    text = "Mời",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CaroInviteDialog(
    invite: CaroInvite,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDecline,
        containerColor = SurfaceElevated,
        titleContentColor = TextMain,
        textContentColor = TextMain,
        title = {
            Text(
                text = stringResource(R.string.caro_invite_title),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = "${invite.fromAvatar.ifBlank { "🎧" }} ${invite.fromName} đang mời bạn vào bàn Cờ Caro 15×15 (10s/lượt). Tham gia ngay?",
                fontSize = 13.sp,
                color = TextMain
            )
        },
        confirmButton = {
            TextButton(
                onClick = onAccept,
                colors = ButtonDefaults.textButtonColors(contentColor = NeonCyan)
            ) {
                Text(
                    text = stringResource(R.string.caro_accept),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDecline,
                colors = ButtonDefaults.textButtonColors(contentColor = TextMuted)
            ) {
                Text(stringResource(R.string.caro_decline))
            }
        }
    )
}
