package com.example.model

enum class WaveTheme(
    val id: String,
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val defaultChatTextHex: String,
    val defaultPickerHex: String
) {
    PINK("pink", "Hồng Neon", 0xFFFF2E88, 0xFFC084FC, "#ff85b8", "#ff2e88"),
    CYAN("cyan", "Xanh Cyan", 0xFF00F5D4, 0xFF38BDF8, "#67e8f9", "#00f5d4"),
    RAINBOW("rainbow", "Cầu vồng", 0xFFC084FC, 0xFF00F5D4, "#d8b4fe", "#c084fc"),
    WHITE("white", "Trắng sáng", 0xFFF8FAFC, 0xFFCBD5E1, "#f8fafc", "#ffffff");

    companion object {
        fun fromId(id: String?): WaveTheme = entries.find { it.id == id } ?: PINK
    }
}

enum class RepeatMode {
    OFF, ALL, ONE;

    fun next(): RepeatMode = when (this) {
        OFF -> ALL
        ALL -> ONE
        ONE -> OFF
    }
}

enum class AudioSourceMode {
    ONLINE, OFFLINE
}

enum class RightViewMode {
    PLAYLIST, CHAT, GAME
}

enum class CaroTab {
    PLAY_ONLINE, LEADERBOARD
}

data class CaroPoint(
    val r: Int,
    val c: Int
)

data class CaroInvite(
    val gameId: String,
    val fromId: String,
    val fromName: String,
    val fromAvatar: String,
    val createdAt: Long
)

data class CaroLeaderboardEntry(
    val userId: String,
    val name: String,
    val avatar: String,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val points: Int
)

data class CaroGameRemote(
    val gameId: String,
    val hostId: String,
    val hostName: String,
    val hostAvatar: String,
    val guestId: String,
    val guestName: String,
    val guestAvatar: String,
    val status: String,
    val boardEncoded: String,
    val currentTurn: String,
    val lastRow: Int,
    val lastCol: Int,
    val winner: String,
    val xWins: Int,
    val oWins: Int,
    val draws: Int,
    val turnStartedAt: Long,
    val updatedAt: Long
)

object CaroLogic {
    const val SIZE = 15
    const val TURN_SEC = 10

    fun emptyBoard(): List<Char> = List(SIZE * SIZE) { '0' }

    fun encodeBoard(board: List<Char>): String {
        val sb = StringBuilder(SIZE * SIZE)
        for (i in 0 until SIZE * SIZE) {
            val ch = board.getOrNull(i) ?: '0'
            sb.append(if (ch == 'X' || ch == 'O') ch else '0')
        }
        return sb.toString()
    }

    fun decodeBoard(encoded: String?): List<Char> {
        return List(SIZE * SIZE) { idx ->
            val ch = encoded?.getOrNull(idx)
            if (ch == 'X' || ch == 'O') ch else '0'
        }
    }

    fun checkWinner(board: List<Char>, lastRow: Int, lastCol: Int): List<CaroPoint>? {
        if (lastRow !in 0 until SIZE || lastCol !in 0 until SIZE) return null
        val p = board.getOrNull(lastRow * SIZE + lastCol) ?: return null
        if (p != 'X' && p != 'O') return null
        val dirs = arrayOf(
            intArrayOf(0, 1),
            intArrayOf(1, 0),
            intArrayOf(1, 1),
            intArrayOf(1, -1)
        )
        for (dir in dirs) {
            val dr = dir[0]
            val dc = dir[1]
            val line = ArrayDeque<CaroPoint>()
            line.addLast(CaroPoint(lastRow, lastCol))
            var r = lastRow + dr
            var c = lastCol + dc
            while (r in 0 until SIZE && c in 0 until SIZE && board[r * SIZE + c] == p) {
                line.addLast(CaroPoint(r, c))
                r += dr
                c += dc
            }
            r = lastRow - dr
            c = lastCol - dc
            while (r in 0 until SIZE && c in 0 until SIZE && board[r * SIZE + c] == p) {
                line.addFirst(CaroPoint(r, c))
                r -= dr
                c -= dc
            }
            if (line.size >= 5) return line.toList()
        }
        return null
    }
}

data class SongItem(
    val id: String,
    val title: String,
    val fullTitle: String,
    val artist: String,
    val duration: String,
    val durationMs: Long,
    val isSoundCloud: Boolean,
    val scIndex: Int = 0,
    val offlineUri: String? = null,
    val isLoadedMeta: Boolean = false
)

data class SavedOfflineTrack(
    val uriString: String,
    val name: String,
    val durationMs: Long
)

enum class ChatRoom(val id: String, val tabLabel: String, val title: String) {
    TRA_CHANH("tra-chanh", "🍋 Trà Chanh", "Quán Trà Chanh"),
    CHILL_MUSIC("chill-music", "🎧 Chill & Nhạc", "Chill & Nghe Nhạc"),
    YAHOO_360("yahoo-360", "✨ Yahoo! 360°", "Blog Yahoo! 360°");

    companion object {
        val visibleRooms: List<ChatRoom> = listOf(CHILL_MUSIC)
        fun fromId(id: String): ChatRoom = entries.find { it.id == id } ?: CHILL_MUSIC
    }
}

enum class UserRole(val raw: String) {
    USER("user"), MOD("mod"), ADMIN("admin");

    companion object {
        fun fromRaw(raw: String?): UserRole = entries.find { it.raw == raw } ?: USER
    }
}

data class ChatUser(
    val id: String,
    val name: String,
    val status: String,
    val avatar: String,
    val role: UserRole = UserRole.USER,
    val muted: Boolean = false,
    val lastSeen: Long = System.currentTimeMillis()
)

enum class ChatMessageType(val raw: String) {
    TEXT("text"),
    SYSTEM("system"),
    BUZZ("buzz"),
    PM("pm"),
    IMAGE("image");

    companion object {
        fun fromRaw(raw: String?): ChatMessageType = entries.find { it.raw == raw } ?: TEXT
    }
}

data class ChatMessage(
    val id: String,
    val type: ChatMessageType,
    val senderId: String = "",
    val senderName: String = "",
    val role: UserRole = UserRole.USER,
    val toId: String? = null,
    val toName: String? = null,
    val text: String = "",
    val imgUrl: String? = null,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val colorHex: String = "#ff85b8",
    val ts: Long = System.currentTimeMillis()
)

data class ModAction(
    val id: String,
    val action: String, // "kick", "mute", "mod"
    val targetId: String,
    val targetName: String
)

data class TextFormatting(
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val colorHex: String = "#ff85b8",
    val userPickedColor: Boolean = false
)

object TextFormatUtils {
    private val URL_REGEX = Regex("""https?://\S+""", RegexOption.IGNORE_CASE)
    private val HASHTAG_REGEX = Regex("""#\S+""")
    private val REMIX_BRACKET_REGEX = Regex("""\[\s*.*?remix.*?\s*]""", RegexOption.IGNORE_CASE)
    private val FULL_HD_REGEX = Regex("""\(\s*full\s*hd\s*\)""", RegexOption.IGNORE_CASE)
    private val MULTI_SPACE_REGEX = Regex("""\s+""")

    fun cleanSongTitle(rawTitle: String?): String {
        if (rawTitle.isNullOrBlank()) return ""
        val cleaned = rawTitle
            .replace(URL_REGEX, "")
            .replace(HASHTAG_REGEX, "")
            .substringBefore("//")
            .substringBefore("|")
            .replace(REMIX_BRACKET_REGEX, "")
            .replace(FULL_HD_REGEX, "")
            .replace(MULTI_SPACE_REGEX, " ")
            .trim()
        return (cleaned.ifEmpty { rawTitle }).uppercase()
    }

    fun formatMs(ms: Long): String {
        if (ms <= 0L) return "--:--"
        val totalSec = ms / 1000L
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        return "%02d:%02d".format(mins, secs)
    }

    fun formatClockTime(ts: Long): String {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = ts }
        val h = cal.get(java.util.Calendar.HOUR_OF_DAY)
        val m = cal.get(java.util.Calendar.MINUTE)
        return "%02d:%02d".format(h, m)
    }
}
