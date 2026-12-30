package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.AiDifficulty
import com.example.chess.BoardState
import com.example.chess.BotCatalog
import com.example.chess.BotCategory
import com.example.chess.ChessAiAndAnalyzer
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.CoachMood
import com.example.chess.CoachPack
import com.example.chess.GameStatus
import com.example.chess.MoveClassification
import com.example.chess.OnlineEloOutcome
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.AppPreferences
import com.example.data.LarpStylePack
import com.example.ui.ChessFeedback
import com.example.ui.LarpStrings
import com.example.ui.SfxType
import com.example.ui.components.AvatarImage
import com.example.ui.components.ChessBoardView
import com.example.ui.components.GameResultBanner
import com.example.ui.components.resultReasonText
import com.example.ui.components.BoxStickerPop
import com.example.ui.components.CoachReactionBar
import com.example.ui.components.LiemEmojiButton
import com.example.ui.components.LiemVictory
import com.example.ui.components.RankTitleChip
import com.example.ui.theme.BlunderRed
import com.example.ui.theme.BrilliantTeal
import com.example.ui.theme.ChampGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LocalGameScreen(
    strings: LarpStrings,
    prefs: AppPreferences,
    playerName: String,
    vsAi: Boolean,
    difficultyIdx: Int,
    botId: String = "level_6",
    timeControlSec: Int,
    playerIsWhite: Boolean,
    timeControlKey: String,
    feedback: ChessFeedback,
    activeStylePack: LarpStylePack = prefs.activeStylePack,
    allowCustomSounds: Boolean = false,
    onSelectCoachId: (String) -> Unit = {},
    onSetCoachEnabled: (Boolean) -> Unit = {},
    onBack: () -> Unit,
    onAnalyzeGame: (movesSan: List<String>, whiteName: String, blackName: String) -> Unit,
    isLadder: Boolean = false,
    onGameFinished: (
        mode: String,
        whiteName: String,
        blackName: String,
        result: String,
        timeControlLabel: String,
        timeControlKey: String,
        outcomeForUser: Int,
        movesSan: String,
        finalFen: String,
        onEloSettled: (OnlineEloOutcome) -> Unit
    ) -> Unit
) {
    BackHandler(onBack = onBack)

    val bot = remember(botId) { BotCatalog.findBot(botId) }
    val coach = remember(prefs.selectedCoachId, prefs.ladderCoachId, isLadder) {
        if (isLadder) CoachPack.find(prefs.ladderCoachId) else BotCatalog.findCoach(prefs.selectedCoachId)
    }
    val userAvatarRes = remember(prefs.selectedAvatarId) { BotCatalog.findAvatarRes(prefs.selectedAvatarId) }
    val userColor = if (playerIsWhite) PieceColor.WHITE else PieceColor.BLACK
    val botDisplayLabel = "${bot.displayName} (${bot.elo})"
    val whiteLabel = if (vsAi) { if (playerIsWhite) playerName else botDisplayLabel } else strings.white
    val blackLabel = if (vsAi) { if (playerIsWhite) botDisplayLabel else playerName } else strings.black
    val tcLabel = if (timeControlSec <= 0) strings.unlimited else "${timeControlSec / 60} min"

    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf(ChessEngine.initialState()) }
    val historyStates = remember { mutableStateListOf<BoardState>() }
    val movesUci = remember { mutableStateListOf<String>() }
    val movesSan = remember { mutableStateListOf<String>() }
    var selectedSq by remember { mutableStateOf<Square?>(null) }
    var legalTargets by remember { mutableStateOf<Set<Square>>(emptySet()) }
    var lastMove by remember { mutableStateOf<Pair<Square, Square>?>(null) }
    var flipped by remember { mutableStateOf(vsAi && !playerIsWhite) }
    var pendingPromoMoves by remember { mutableStateOf<List<ChessMove>?>(null) }
    var status by remember { mutableStateOf(GameStatus.ACTIVE) }
    var resignedBy by remember { mutableStateOf<PieceColor?>(null) }
    var savedOnce by remember { mutableStateOf(false) }
    var hintMove by remember { mutableStateOf<Pair<Square, Square>?>(null) }
    var aiThinking by remember { mutableStateOf(false) }
    var premove by remember { mutableStateOf<Pair<Square, Square>?>(null) }
    var premoveSelectedSq by remember { mutableStateOf<Square?>(null) }
    var sticker by remember { mutableStateOf<Int?>(null) }
    var rankedOutcome by remember { mutableStateOf<OnlineEloOutcome?>(null) }

    var whiteClockMs by remember { mutableLongStateOf(if (timeControlSec > 0) timeControlSec * 1000L else -1L) }
    var blackClockMs by remember { mutableLongStateOf(if (timeControlSec > 0) timeControlSec * 1000L else -1L) }
    var timedOutColor by remember { mutableStateOf<PieceColor?>(null) }
    var whiteTenSecWarned by remember { mutableStateOf(false) }
    var blackTenSecWarned by remember { mutableStateOf(false) }
    var coachMood by remember { mutableStateOf(CoachMood.NEUTRAL) }
    var coachLine by remember(coach.id, strings.isVi) {
        mutableStateOf(BotCatalog.coachLineFor(coach, CoachMood.NEUTRAL, strings.isVi))
    }

    LaunchedEffect(Unit) {
        feedback.playEffect(SfxType.GAME_START, prefs.soundEnabled)
    }

    val isGameOver = status.isGameOver || resignedBy != null || timedOutColor != null
    val isUserTurn = !vsAi || state.turn == userColor

    fun finishIfOver(newStatus: GameStatus, resigner: PieceColor? = null, timeout: PieceColor? = null) {
        if (savedOnce) return
        val over = newStatus.isGameOver || resigner != null || timeout != null
        if (!over) return
        savedOnce = true
        val resultStr = when {
            resigner == PieceColor.WHITE || timeout == PieceColor.WHITE || newStatus == GameStatus.CHECKMATE_BLACK_WINS -> "0-1"
            resigner == PieceColor.BLACK || timeout == PieceColor.BLACK || newStatus == GameStatus.CHECKMATE_WHITE_WINS -> "1-0"
            else -> "1/2-1/2"
        }
        val outcome = when {
            resultStr == "1/2-1/2" -> 0
            (resultStr == "1-0" && playerIsWhite) || (resultStr == "0-1" && !playerIsWhite) -> 1
            else -> -1
        }
        val useWittyWin = activeStylePack == LarpStylePack.WITTY_ALIEN && prefs.wittySoundEnabled
        if (outcome == 1) {
            feedback.playWin(
                soundEnabled = prefs.soundEnabled,
                vibrationEnabled = prefs.vibrationEnabled,
                customWinSoundPath = if (allowCustomSounds) prefs.customWinSoundPath else "",
                useWittyAlienWin = useWittyWin
            )
        } else {
            val endSfx = if (outcome == -1) SfxType.GAME_LOSE else SfxType.GAME_DRAW
            feedback.playEffect(endSfx, prefs.soundEnabled, prefs.vibrationEnabled)
        }
        coachMood = when (outcome) {
            1 -> CoachMood.VICTORY
            -1 -> CoachMood.DEFEAT
            else -> CoachMood.ENCOURAGING
        }
        // A ladder draw gets the "come back stronger" lines rather than a comment on a move.
        coachLine = BotCatalog.coachLineFor(coach, if (isLadder && outcome == 0) CoachMood.DEFEAT else coachMood, strings.isVi)
        onGameFinished(
            if (!vsAi) "PASS_AND_PLAY" else if (isLadder) "Ladder (${bot.displayName})" else "Practice (${bot.displayName})",
            whiteLabel,
            blackLabel,
            resultStr,
            tcLabel,
            timeControlKey,
            outcome,
            movesSan.joinToString(" "),
            ChessEngine.toFen(state)
        ) { settled ->
            rankedOutcome = settled
        }
    }

    fun executeMove(move: ChessMove, isOpponentMove: Boolean = false) {
        val before = state
        val san = ChessEngine.toSan(before, move)
        historyStates.add(before)
        val next = ChessEngine.applyMove(before, move)
        val nextStatus = ChessEngine.gameStatus(next)
        state = next
        movesUci.add(move.toUci())
        movesSan.add(san)
        lastMove = move.from to move.to
        selectedSq = null
        legalTargets = emptySet()
        hintMove = null
        status = nextStatus
        val useWittyMove = !isOpponentMove && activeStylePack == LarpStylePack.WITTY_ALIEN && prefs.wittySoundEnabled
        val useLevyMove = !isOpponentMove && activeStylePack == LarpStylePack.LEVY_ROZMAN && prefs.levySoundEnabled
        feedback.playMove(
            prefs.soundEnabled,
            prefs.vibrationEnabled,
            isCapture = move.isCapture,
            isCheck = nextStatus == GameStatus.CHECK || nextStatus == GameStatus.CHECKMATE_WHITE_WINS || nextStatus == GameStatus.CHECKMATE_BLACK_WINS,
            isCastle = move.isCastleKingSide || move.isCastleQueenSide,
            isPromotion = move.promotion != null,
            isOpponent = isOpponentMove,
            customMoveSoundPath = if (!isOpponentMove && allowCustomSounds) prefs.customMoveSoundPath else "",
            useWittyAlienMove = useWittyMove,
            useLevyMove = useLevyMove
        )
        if (!nextStatus.isGameOver && !isOpponentMove && prefs.coachEnabled) {
            when (if (isLadder) LarpStylePack.NONE else activeStylePack) {
                LarpStylePack.WITTY_ALIEN -> {
                    coachMood = CoachMood.BRILLIANT
                    coachLine = BotCatalog.coachLineFor(coach, CoachMood.BRILLIANT, strings.isVi)
                }
                LarpStylePack.BOBBY_FISCHER -> {
                    coachMood = CoachMood.SAD
                    coachLine = BotCatalog.coachLineFor(coach, CoachMood.SAD, strings.isVi)
                }
                LarpStylePack.LEVY_ROZMAN -> {
                    coachMood = CoachMood.TRICKY
                    coachLine = BotCatalog.coachLineFor(coach, CoachMood.TRICKY, strings.isVi)
                }
                LarpStylePack.HIKARU_NAKAMURA -> {
                    coachMood = CoachMood.BRILLIANT
                    coachLine = if (strings.isVi) "Nhanh & chuẩn! Đúng chất Hikaru." else "Fast and sharp! Pure Hikaru energy."
                }
                LarpStylePack.MAGNUS_CARLSEN -> {
                    coachMood = CoachMood.HAPPY
                    coachLine = if (strings.isVi) "Chơi. Suy nghĩ. Chiến thắng." else "Play. Think. Win."
                }
                LarpStylePack.LE_QUANG_LIEM, LarpStylePack.NONE -> {
                    coachMood = CoachMood.THINKING
                    scope.launch {
                        val (cls, bestSan) = withContext(Dispatchers.Default) {
                            ChessAiAndAnalyzer.evaluateSingleMove(before, move)
                        }
                        if (!isGameOver) {
                            val mood = BotCatalog.moodForClassification(cls)
                            coachMood = mood
                            coachLine = BotCatalog.coachLineFor(coach, mood, strings.isVi, bestSan)
                            if (cls == MoveClassification.BRILLIANT) {
                                feedback.playEffect(SfxType.BRILLIANT, prefs.soundEnabled, prefs.vibrationEnabled)
                            }
                        }
                    }
                }
            }
        }
        finishIfOver(nextStatus)
    }

    // Clock ticker
    LaunchedEffect(state.turn, isGameOver, timeControlSec) {
        if (timeControlSec <= 0 || isGameOver) return@LaunchedEffect
        while (!isGameOver) {
            delay(250)
            if (state.turn == PieceColor.WHITE) {
                whiteClockMs = (whiteClockMs - 250).coerceAtLeast(0L)
                if (whiteClockMs in 1..10_000L && !whiteTenSecWarned) {
                    whiteTenSecWarned = true
                    feedback.playEffect(SfxType.TEN_SECONDS, prefs.soundEnabled)
                }
                if (whiteClockMs == 0L) {
                    timedOutColor = PieceColor.WHITE
                    finishIfOver(status, timeout = PieceColor.WHITE)
                    break
                }
            } else {
                blackClockMs = (blackClockMs - 250).coerceAtLeast(0L)
                if (blackClockMs in 1..10_000L && !blackTenSecWarned) {
                    blackTenSecWarned = true
                    feedback.playEffect(SfxType.TEN_SECONDS, prefs.soundEnabled)
                }
                if (blackClockMs == 0L) {
                    timedOutColor = PieceColor.BLACK
                    finishIfOver(status, timeout = PieceColor.BLACK)
                    break
                }
            }
        }
    }

    // Auto-execute queued premove once it becomes the player's turn
    LaunchedEffect(state, isUserTurn, isGameOver) {
        if (isGameOver) {
            premove = null
            premoveSelectedSq = null
            return@LaunchedEffect
        }
        val pm = premove
        if (isUserTurn && pm != null) {
            premove = null
            premoveSelectedSq = null
            val candidates = ChessEngine.generateLegalMovesForSquare(state, pm.first).filter { it.to == pm.second }
            val chosen = candidates.firstOrNull { it.promotion == PieceType.QUEEN } ?: candidates.firstOrNull()
            if (chosen != null) {
                executeMove(chosen, isOpponentMove = false)
            }
        }
    }

    // AI move trigger
    LaunchedEffect(state, vsAi, isGameOver) {
        if (vsAi && !isGameOver && state.turn != userColor) {
            aiThinking = true
            val position = state
            val earlier = historyStates.toList()
            val botClockMs = if (userColor == PieceColor.WHITE) blackClockMs else whiteClockMs
            val startedAt = System.nanoTime()
            val botMove = withContext(Dispatchers.Default) {
                ChessAiAndAnalyzer.pickBestMoveForBot(position, bot, earlier, botClockMs)
            }
            // A short pause when the answer is instant, so it does not land on top of your own move.
            delay((350L - (System.nanoTime() - startedAt) / 1_000_000L).coerceAtLeast(0L))
            aiThinking = false
            if (botMove != null && !isGameOver) {
                executeMove(botMove, isOpponentMove = true)
            }
        }
    }

    val (capByWhite, capByBlack) = remember(movesUci.size) {
        ChessEngine.capturedPieces(movesUci.toList())
    }
    val matAdv = remember(state) { ChessEngine.materialAdvantage(state) }

    val topIsBlack = !flipped
    val topName = if (topIsBlack) blackLabel else whiteLabel
    val bottomName = if (topIsBlack) whiteLabel else blackLabel
    val topClock = if (topIsBlack) blackClockMs else whiteClockMs
    val bottomClock = if (topIsBlack) whiteClockMs else blackClockMs
    val topActive = !isGameOver && state.turn == if (topIsBlack) PieceColor.BLACK else PieceColor.WHITE
    val bottomActive = !isGameOver && state.turn == if (topIsBlack) PieceColor.WHITE else PieceColor.BLACK
    val topCaps = if (topIsBlack) capByBlack else capByWhite
    val bottomCaps = if (topIsBlack) capByWhite else capByBlack
    val topAdv = if (topIsBlack) (-matAdv).coerceAtLeast(0) else matAdv.coerceAtLeast(0)
    val bottomAdv = if (topIsBlack) matAdv.coerceAtLeast(0) else (-matAdv).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("local_game_screen"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (vsAi) {
                    RankTitleChip(badge = bot.rankBadge())
                }
                Text(
                    text = if (vsAi) "${bot.displayName} • ${bot.elo}"
                    else strings.passAndPlay,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
            }
            if (activeStylePack == LarpStylePack.LE_QUANG_LIEM) {
                LiemEmojiButton { sticker = it }
            }
            if (!prefs.coachEnabled) {
                TextButton(onClick = { onSetCoachEnabled(true) }) {
                    Text(if (strings.isVi) "HLV" else "Coach", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (aiThinking) {
                Text(
                    text = if (strings.isVi) "Đang nghĩ..." else "Thinking...",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Live Coach Reaction Strip
        if (prefs.coachEnabled) {
            CoachReactionBar(
                coach = coach,
                mood = coachMood,
                message = coachLine,
                isVi = strings.isVi,
                compact = true,
                onSwitchCoach = {
                    val list = if (isLadder) CoachPack.coaches else BotCatalog.coaches
                    val next = list[(list.indexOfFirst { it.id == coach.id } + 1) % list.size]
                    onSelectCoachId(next.id)
                    feedback.playEffect(SfxType.CLICK, prefs.soundEnabled)
                    coachLine = BotCatalog.coachLineFor(next, coachMood, strings.isVi)
                },
                onHideCoach = { onSetCoachEnabled(false) }
            )
        }

        // Top Player Bar
        val topAvatar = when {
            vsAi && (topIsBlack == playerIsWhite) -> bot.avatarRes
            !vsAi -> null
            else -> userAvatarRes
        }
        val bottomAvatar = when {
            vsAi && (topIsBlack == playerIsWhite) -> userAvatarRes
            !vsAi -> null
            else -> bot.avatarRes
        }
        PlayerStrip(
            name = topName,
            clockMs = topClock,
            isActive = topActive,
            capturedGlyphs = topCaps.take(8).joinToString("") { it.unicodeGlyph() },
            advantage = topAdv,
            avatarRes = topAvatar,
            roundedAvatar = vsAi && topAvatar == bot.avatarRes && bot.category == BotCategory.ENGINE
        )

        // Interactive Chess Board
        val packBadgePair = lastMove?.let { (_, toSq) ->
            when (activeStylePack) {
                LarpStylePack.WITTY_ALIEN -> toSq to "!!"
                LarpStylePack.BOBBY_FISCHER -> toSq to "??"
                LarpStylePack.LEVY_ROZMAN -> toSq to "Tricky?"
                LarpStylePack.HIKARU_NAKAMURA -> toSq to "!!"
                LarpStylePack.MAGNUS_CARLSEN -> toSq to "!"
                LarpStylePack.LE_QUANG_LIEM -> toSq to "★"
                LarpStylePack.NONE -> null
            }
        }
        val packBadgeColor = when (activeStylePack) {
            LarpStylePack.WITTY_ALIEN -> BrilliantTeal
            LarpStylePack.BOBBY_FISCHER -> BlunderRed
            LarpStylePack.LEVY_ROZMAN -> Color(0xFFF4C430)
            LarpStylePack.HIKARU_NAKAMURA -> Color(0xFFA855F7)
            LarpStylePack.MAGNUS_CARLSEN -> Color(0xFFE8B949)
            LarpStylePack.LE_QUANG_LIEM -> Color(0xFFD71920)
            LarpStylePack.NONE -> null
        }
        val packPieceVariant = when (activeStylePack) {
            LarpStylePack.WITTY_ALIEN -> prefs.wittyPieceStyle
            LarpStylePack.LEVY_ROZMAN -> prefs.levyPieceStyle
            LarpStylePack.BOBBY_FISCHER -> prefs.fischerPieceStyle
            LarpStylePack.HIKARU_NAKAMURA -> prefs.hikaruPieceStyle
            LarpStylePack.MAGNUS_CARLSEN -> prefs.magnusPieceStyle
            LarpStylePack.LE_QUANG_LIEM, LarpStylePack.NONE -> 0
        }
        Box {
        ChessBoardView(
            state = state,
            boardTheme = prefs.boardTheme,
            pieceStyle = prefs.pieceStyle,
            flipped = flipped,
            selectedSquare = if (isUserTurn) selectedSq else premoveSelectedSq,
            legalTargets = if (isUserTurn) legalTargets else emptySet(),
            lastMove = hintMove ?: lastMove,
            showLegalHints = prefs.showLegalMoves,
            customMoveBadge = packBadgePair,
            customMoveBadgeColor = packBadgeColor,
            interactive = !isGameOver,
            activeStylePack = activeStylePack,
            packPieceVariant = packPieceVariant,
            premove = premove,
            onSquareClick = { sq ->
                if (!isUserTurn) {
                    // Premove queueing during opponent turn
                    val existing = premove
                    if (existing != null && (existing.first == sq || existing.second == sq) && premoveSelectedSq == null) {
                        premove = null
                        return@ChessBoardView
                    }
                    val pSel = premoveSelectedSq
                    if (pSel != null) {
                        val targetPiece = state.pieceAt(sq)
                        if (sq == pSel) {
                            premoveSelectedSq = null
                        } else if (targetPiece != null && targetPiece.color == userColor) {
                            premoveSelectedSq = sq
                        } else {
                            premove = pSel to sq
                            premoveSelectedSq = null
                            feedback.playEffect(SfxType.PREMOVE, prefs.soundEnabled, prefs.vibrationEnabled)
                        }
                        return@ChessBoardView
                    }
                    val clicked = state.pieceAt(sq)
                    if (clicked != null && clicked.color == userColor) {
                        premoveSelectedSq = sq
                    } else {
                        premove = null
                        premoveSelectedSq = null
                    }
                    return@ChessBoardView
                }
                val sel = selectedSq
                if (sel != null) {
                    val candidates = ChessEngine.generateLegalMovesForSquare(state, sel).filter { it.to == sq }
                    if (candidates.isNotEmpty()) {
                        if (candidates.size > 1 && candidates.first().promotion != null) {
                            pendingPromoMoves = candidates
                        } else {
                            executeMove(candidates.first())
                        }
                        return@ChessBoardView
                    }
                }
                val clickedPiece = state.pieceAt(sq)
                if (clickedPiece != null && clickedPiece.color == state.turn) {
                    selectedSq = sq
                    legalTargets = ChessEngine.generateLegalMovesForSquare(state, sq).map { it.to }.toSet()
                } else {
                    selectedSq = null
                    legalTargets = emptySet()
                }
            }
        )
        if (premove != null && !isGameOver) {
            Text(
                text = if (strings.isVi) "Đã đặt trước: ${premove!!.first.toAlgebraic()} → ${premove!!.second.toAlgebraic()} (chạm để hủy)"
                else "Premove queued: ${premove!!.first.toAlgebraic()} → ${premove!!.second.toAlgebraic()} (tap square to cancel)",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF59E0B),
                modifier = Modifier.clickable { premove = null; premoveSelectedSq = null }.padding(horizontal = 4.dp)
            )
        }

        val winner = when {
            resignedBy != null -> resignedBy!!.opposite()
            timedOutColor != null -> timedOutColor!!.opposite()
            status == GameStatus.CHECKMATE_WHITE_WINS -> PieceColor.WHITE
            status == GameStatus.CHECKMATE_BLACK_WINS -> PieceColor.BLACK
            else -> null
        }
        // The LQL pack celebrates a checkmate win over a bot in its own way.
        var celebrated = false
        if (activeStylePack == LarpStylePack.LE_QUANG_LIEM) {
            sticker?.let { BoxStickerPop(it, { sticker = null }, Modifier.align(Alignment.Center)) }
            val won = (status == GameStatus.CHECKMATE_WHITE_WINS && playerIsWhite) ||
                (status == GameStatus.CHECKMATE_BLACK_WINS && !playerIsWhite)
            if (vsAi && won) {
                LiemVictory(Modifier.matchParentSize())
                celebrated = true
            }
        }
        if (isGameOver && !celebrated) {
            val reason = when {
                resignedBy != null -> "RESIGNATION"
                timedOutColor != null -> "TIMEOUT"
                else -> status.name
            }
            GameResultBanner(
                outcome = when {
                    winner == null -> 0
                    !vsAi || winner == userColor -> 1
                    else -> -1
                },
                title = when {
                    winner == null -> strings.draw
                    vsAi -> if (winner == userColor) strings.youWin else strings.youLose
                    else -> {
                        val name = if (winner == PieceColor.WHITE) strings.white else strings.black
                        if (strings.isVi) "$name thắng" else "$name wins"
                    }
                },
                detail = resultReasonText(reason, strings.isVi),
                modifier = Modifier.matchParentSize()
            )
        }
        }

        // Bottom Player Bar
        PlayerStrip(
            name = bottomName,
            clockMs = bottomClock,
            isActive = bottomActive,
            capturedGlyphs = bottomCaps.take(8).joinToString("") { it.unicodeGlyph() },
            advantage = bottomAdv,
            avatarRes = bottomAvatar,
            roundedAvatar = vsAi && bottomAvatar == bot.avatarRes && bot.category == BotCategory.ENGINE
        )

        // Move Strip
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().height(38.dp)
        ) {
            if (movesSan.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
                    Text(
                        text = if (strings.isVi) "Chạm quân cờ để bắt đầu!" else "Tap a piece to make the first move!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyRow(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(movesSan) { idx, san ->
                        val prefix = if (idx % 2 == 0) "${idx / 2 + 1}. " else ""
                        Text(
                            text = "$prefix$san",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 13.sp,
                            fontWeight = if (idx == movesSan.lastIndex) FontWeight.Bold else FontWeight.Normal,
                            color = if (idx == movesSan.lastIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Result Banner when finished
        if (isGameOver) {
            val resultTitle = when {
                resignedBy != null -> if (resignedBy == userColor) strings.youLose else strings.youWin
                timedOutColor != null -> if (timedOutColor == userColor) strings.youLose else strings.youWin
                status == GameStatus.CHECKMATE_WHITE_WINS -> if (playerIsWhite || !vsAi) "${strings.checkmate} ${strings.white}" else strings.youLose
                status == GameStatus.CHECKMATE_BLACK_WINS -> if (!playerIsWhite || !vsAi) "${strings.checkmate} ${strings.black}" else strings.youLose
                status == GameStatus.STALEMATE -> strings.stalemate
                else -> strings.draw
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(resultTitle, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    rankedOutcome?.let { eloRes ->
                        val positive = eloRes.delta >= 0
                        val deltaColor = if (positive) NeonGreen else BlunderRed
                        val deltaStr = if (positive) "+${eloRes.delta}" else "${eloRes.delta}"
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = deltaColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, deltaColor.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth().testTag("ranked_bot_elo_banner")
                        ) {
                            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (strings.isVi) "Elo Xếp hạng: ${eloRes.oldElo} → ${eloRes.newElo}"
                                        else "Ranked Elo: ${eloRes.oldElo} → ${eloRes.newElo}",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = deltaStr,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = deltaColor
                                    )
                                }
                                if (eloRes.newlyUnlockedTitle != null) {
                                    Text(
                                        text = if (strings.isVi) "Mở khóa danh hiệu mới: ${eloRes.newlyUnlockedTitle}!"
                                        else "Unlocked new title: ${eloRes.newlyUnlockedTitle}!",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = ChampGold
                                    )
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onAnalyzeGame(movesSan.toList(), whiteLabel, blackLabel) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrilliantTeal, contentColor = Color(0xFF041C19)),
                            modifier = Modifier.weight(1f).testTag("analyze_finished_game_button")
                        ) {
                            Icon(Icons.Rounded.BarChart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.analyzeGame, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                state = ChessEngine.initialState()
                                historyStates.clear()
                                movesUci.clear()
                                movesSan.clear()
                                selectedSq = null
                                legalTargets = emptySet()
                                lastMove = null
                                hintMove = null
                                status = GameStatus.ACTIVE
                                resignedBy = null
                                timedOutColor = null
                                savedOnce = false
                                premove = null
                                premoveSelectedSq = null
                                rankedOutcome = null
                                whiteClockMs = if (timeControlSec > 0) timeControlSec * 1000L else -1L
                                blackClockMs = if (timeControlSec > 0) timeControlSec * 1000L else -1L
                                whiteTenSecWarned = false
                                blackTenSecWarned = false
                                coachMood = CoachMood.NEUTRAL
                                coachLine = BotCatalog.coachLineFor(coach, CoachMood.NEUTRAL, strings.isVi)
                                feedback.playEffect(SfxType.GAME_START, prefs.soundEnabled)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.newGame, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Controls Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GameActionBtn(Icons.AutoMirrored.Rounded.Undo, strings.undo, Modifier.weight(1f)) {
                    val steps = if (vsAi && historyStates.size >= 2) 2 else 1
                    repeat(minOf(steps, historyStates.size)) {
                        state = historyStates.removeAt(historyStates.lastIndex)
                        if (movesUci.isNotEmpty()) movesUci.removeAt(movesUci.lastIndex)
                        if (movesSan.isNotEmpty()) movesSan.removeAt(movesSan.lastIndex)
                    }
                    selectedSq = null
                    legalTargets = emptySet()
                    lastMove = null
                    hintMove = null
                    status = ChessEngine.gameStatus(state)
                }
                GameActionBtn(Icons.Rounded.Lightbulb, strings.hint, Modifier.weight(1f)) {
                    scope.launch {
                        val (best, _) = withContext(Dispatchers.Default) {
                            ChessAiAndAnalyzer.findBestMoveAndEval(state)
                        }
                        if (best != null) hintMove = best.from to best.to
                    }
                }
                GameActionBtn(Icons.Rounded.SwapVert, strings.flipBoard, Modifier.weight(1f)) {
                    flipped = !flipped
                }
                GameActionBtn(Icons.Rounded.Flag, strings.resign, Modifier.weight(1f), tint = BlunderRed) {
                    resignedBy = state.turn
                    finishIfOver(status, resigner = state.turn)
                }
            }
        }
    }

    pendingPromoMoves?.let { promos ->
        AlertDialog(
            onDismissRequest = { pendingPromoMoves = null },
            title = { Text(if (strings.isVi) "Chọn quân phong cấp" else "Choose Promotion") },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    promos.forEach { move ->
                        val type = move.promotion ?: PieceType.QUEEN
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f).clickable {
                                pendingPromoMoves = null
                                executeMove(move)
                            }
                        ) {
                            Box(Modifier.padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = type.symbol.toString(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { pendingPromoMoves = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun PlayerStrip(
    name: String,
    clockMs: Long,
    isActive: Boolean,
    capturedGlyphs: String,
    advantage: Int,
    avatarRes: Int? = null,
    roundedAvatar: Boolean = false,
    modifier: Modifier = Modifier,
    pictureB64: String = ""
) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, if (isActive) accent else MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (pictureB64.isNotBlank()) {
                com.example.ui.components.ProfileAvatar(name, pictureB64, size = 38.dp)
                Spacer(Modifier.width(10.dp))
            } else if (avatarRes != null) {
                AvatarImage(
                    resId = avatarRes,
                    contentDescription = name,
                    size = 38.dp,
                    borderColor = if (isActive) accent else MaterialTheme.colorScheme.outline,
                    borderWidth = if (isActive) 2.dp else 1.dp,
                    shape = if (roundedAvatar) RoundedCornerShape(10.dp) else androidx.compose.foundation.shape.CircleShape
                )
                Spacer(Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                if (capturedGlyphs.isNotEmpty() || advantage > 0) {
                    Text(
                        text = buildString {
                            append(capturedGlyphs)
                            if (advantage > 0) append(" +$advantage")
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (clockMs >= 0L) {
                val totalSec = (clockMs / 1000L).toInt()
                val m = totalSec / 60
                val s = totalSec % 60
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isActive) accent else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "%02d:%02d".format(m, s),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GameActionBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.height(54.dp).clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            Text(label, fontSize = 11.sp, color = tint, maxLines = 1)
        }
    }
}
