package com.example.ui.screens

import com.example.chess.EloRanks
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.BotCatalog
import com.example.chess.ChessEngine
import com.example.chess.EloRatingSystem
import com.example.chess.GameStatus
import com.example.chess.OnlineEloOutcome
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.AppPreferences
import com.example.data.FirestoreRepository
import com.example.data.LarpStylePack
import com.example.data.OnlineMatch
import com.example.ui.ChessFeedback
import com.example.ui.LarpStrings
import com.example.ui.SfxType
import com.example.ui.components.ChessBoardView
import com.example.ui.components.GameResultBanner
import com.example.ui.components.resultReasonText
import com.example.ui.components.PlayerRankBadges
import com.example.ui.theme.BlunderRed
import com.example.ui.theme.ChampGold
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonGreen
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.runtime.produceState
import android.os.SystemClock

@Composable
fun OnlineGameScreen(
    matchId: String,
    currentUid: String,
    strings: LarpStrings,
    prefs: AppPreferences,
    activeStylePack: LarpStylePack = prefs.activeStylePack,
    allowCustomSounds: Boolean = false,
    repo: FirestoreRepository,
    feedback: ChessFeedback,
    onMatchFinished: (OnlineMatch, (OnlineEloOutcome) -> Unit) -> Unit = { _, _ -> },
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

    val matchFlow = remember(matchId) { repo.observeMatch(matchId) }
    val match by matchFlow.collectAsState(initial = null)
    var selectedSq by remember { mutableStateOf<Square?>(null) }
    var legalTargets by remember { mutableStateOf<Set<Square>>(emptySet()) }
    var flipped by remember { mutableStateOf(false) }
    var settledOutcome by remember(matchId) { mutableStateOf<OnlineEloOutcome?>(null) }
    var lastObservedMoveCount by remember(matchId) { mutableStateOf(-1) }
    var lastObservedStatus by remember(matchId) { mutableStateOf("") }
    // Set when the game ends while this screen is open, so reopening an old game announces nothing.
    var justFinished by remember(matchId) { mutableStateOf(false) }
    var premove by remember(matchId) { mutableStateOf<Pair<Square, Square>?>(null) }
    var premoveSelectedSq by remember(matchId) { mutableStateOf<Square?>(null) }

    val m = match
    var profileUid by remember { mutableStateOf<String?>(null) }
    profileUid?.let { uid -> PlayerProfileDialog(uid, repo, strings.isVi) { profileUid = null } }
    // Time used by the side to move, measured locally so device clock skew cannot affect live games.
    val seenSnapshot = remember(matchId) { booleanArrayOf(false) }
    val turnStartedAt = remember(matchId, m?.movesUci, m?.status) {
        val now = SystemClock.elapsedRealtime()
        if (m == null) now else {
            val first = !seenSnapshot[0]
            seenSnapshot[0] = true
            val sinceUpdate = System.currentTimeMillis() - (m.updatedAt?.toDate()?.time ?: System.currentTimeMillis())
            if (first) now - sinceUpdate.coerceIn(0L, m.timeControlSec * 1000L) else now
        }
    }
    var tick by remember(matchId) { mutableStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(m?.status) {
        while (m?.status == "ACTIVE") {
            tick = SystemClock.elapsedRealtime()
            delay(200)
        }
    }
    fun remaining(white: Boolean, now: Long): Long {
        if (m == null) return 0L
        val stored = if (white) m.whiteRemainingMs else m.blackRemainingMs
        val running = m.status == "ACTIVE" && (m.turn == "WHITE") == white
        return if (running) (stored - (now - turnStartedAt).coerceAtLeast(0L)).coerceAtLeast(0L) else stored
    }
    val whiteClock = remaining(true, tick)
    val blackClock = remaining(false, tick)
    val flagged = m != null && m.status == "ACTIVE" && (if (m.turn == "WHITE") whiteClock else blackClock) <= 0L
    LaunchedEffect(flagged, m?.movesUci) {
        if (!flagged || m == null) return@LaunchedEffect
        val whiteFlagged = m.turn == "WHITE"
        val winner = if (whiteFlagged) m.guestUid else m.whiteUid
        // The player who ran out reports at once; the opponent waits briefly in case a move is in flight.
        if ((if (whiteFlagged) m.whiteUid else m.guestUid) != currentUid) delay(3000)
        repo.finishOnlineMatch(m.docId, winner, "TIMEOUT")
    }
    LaunchedEffect(m?.whiteUid) {
        if (m != null && m.whiteUid != currentUid) flipped = true
    }
    LaunchedEffect(m?.docId, m?.movesUci, m?.status) {
        if (m == null) return@LaunchedEffect
        val moveList = if (m.movesUci.isBlank()) emptyList() else m.movesUci.trim().split(" ").filter { it.isNotBlank() }
        val prevMoves = lastObservedMoveCount
        val prevStatus = lastObservedStatus
        lastObservedMoveCount = moveList.size
        lastObservedStatus = m.status

        if (prevStatus == "WAITING" && m.status == "ACTIVE") {
            feedback.playEffect(SfxType.GAME_START, prefs.soundEnabled, prefs.vibrationEnabled)
        } else if (prevMoves >= 0 && moveList.size > prevMoves && m.status == "ACTIVE") {
            val isMyTurnNow = (m.turn == "WHITE" && m.whiteUid == currentUid) || (m.turn == "BLACK" && m.guestUid == currentUid)
            if (isMyTurnNow) {
                val parsed = ChessEngine.fromFen(m.fen)
                val st = ChessEngine.gameStatus(parsed)
                feedback.playMove(
                    soundEnabled = prefs.soundEnabled,
                    vibrationEnabled = prefs.vibrationEnabled,
                    isCapture = false,
                    isCheck = st == GameStatus.CHECK || st.isGameOver,
                    isOpponent = true,
                    customMoveSoundPath = "",
                    useWittyAlienMove = false,
                    useLevyMove = false
                )
            }
        }
        if (prevStatus.isNotBlank() && prevStatus != "FINISHED" && m.status == "FINISHED" && m.resultReason != "CANCELLED") {
            justFinished = true
            val iWon = m.winnerUid == currentUid
            if (iWon) {
                feedback.playWin(
                    soundEnabled = prefs.soundEnabled,
                    vibrationEnabled = prefs.vibrationEnabled,
                    customWinSoundPath = if (allowCustomSounds) prefs.customWinSoundPath else "",
                    useWittyAlienWin = activeStylePack == LarpStylePack.WITTY_ALIEN && prefs.wittySoundEnabled
                )
            } else {
                val endSfx = if (m.winnerUid.isBlank()) SfxType.GAME_DRAW else SfxType.GAME_LOSE
                feedback.playEffect(endSfx, prefs.soundEnabled, prefs.vibrationEnabled)
            }
        }
        if (m.status == "FINISHED" && m.guestUid.isNotBlank() && m.resultReason != "CANCELLED") {
            onMatchFinished(m) { settledOutcome = it }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = strings.playOnline,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            if (m != null) {
                Surface(shape = RoundedCornerShape(10.dp), color = ElectricBlue.copy(alpha = 0.2f)) {
                    Text(
                        text = m.joinCode,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        color = ElectricBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        if (m == null) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Column
        }

        if (m.status == "WAITING") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(color = ElectricBlue)
                    Text(strings.waitingForOpponent, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = m.joinCode,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 36.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Button(
                        onClick = {
                            clipboard.setText(AnnotatedString(m.joinCode))
                            onShowMessage(strings.copied)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.copy)
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                repo.cancelWaitingMatch(m.docId)
                                onBack()
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (strings.isVi) "Hủy phòng" else "Cancel Room")
                    }
                }
            }
            return@Column
        }

        val state = remember(m.fen) { ChessEngine.fromFen(m.fen) }
        val myColor = if (m.whiteUid == currentUid) PieceColor.WHITE else PieceColor.BLACK
        val isMyTurn = m.status == "ACTIVE" && state.turn == myColor
        val lastPair = remember(m.lastMoveUci) {
            if (m.lastMoveUci.length >= 4) {
                val a = Square.fromAlgebraic(m.lastMoveUci.substring(0, 2))
                val b = Square.fromAlgebraic(m.lastMoveUci.substring(2, 4))
                if (a != null && b != null) a to b else null
            } else null
        }

        val opponentName = if (myColor == PieceColor.WHITE) m.blackName.ifBlank { "Opponent" } else m.whiteName
        val selfName = if (myColor == PieceColor.WHITE) m.whiteName else m.blackName.ifBlank { "You" }
        val oppElo = (if (myColor == PieceColor.WHITE) m.blackElo else m.whiteElo).toInt()
        val oppTitle = if (myColor == PieceColor.WHITE) m.blackTitle else m.whiteTitle
        val oppIsAdmin = if (myColor == PieceColor.WHITE) m.blackIsAdmin else m.whiteIsAdmin
        val selfElo = (if (myColor == PieceColor.WHITE) m.whiteElo else m.blackElo).toInt()
        val selfTitle = if (myColor == PieceColor.WHITE) m.whiteTitle else m.blackTitle
        val selfIsAdmin = if (myColor == PieceColor.WHITE) m.whiteIsAdmin else m.blackIsAdmin

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PlayerRankBadges(
                elo = oppElo,
                rankTitle = oppTitle,
                hasBeatenAdmin = oppTitle.equals("LUCKY", ignoreCase = true),
                isAdminBadge = oppIsAdmin
            )
            Text(
                text = "$oppElo Elo",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        val opponentUid = m.memberUids.firstOrNull { it != currentUid }
        val opponentPicture by produceState("", opponentUid) {
            value = opponentUid?.let { repo.getPublicProfile(it).getOrNull()?.avatarB64 }.orEmpty()
        }
        val myPicture by produceState("", currentUid) {
            value = repo.getPublicProfile(currentUid).getOrNull()?.avatarB64.orEmpty()
        }
        PlayerStrip(
            modifier = Modifier.clickable(enabled = opponentUid != null) { profileUid = opponentUid },
            name = EloRanks.tag(opponentName, oppElo),
            clockMs = if (myColor == PieceColor.WHITE) blackClock else whiteClock,
            isActive = m.status == "ACTIVE" && !isMyTurn,
            capturedGlyphs = "",
            advantage = 0,
            pictureB64 = opponentPicture
        )

        // Auto-execute queued premove when it becomes my turn
        LaunchedEffect(m.fen, isMyTurn, m.status) {
            if (m.status != "ACTIVE") {
                premove = null
                premoveSelectedSq = null
                return@LaunchedEffect
            }
            val pm = premove
            if (isMyTurn && pm != null) {
                premove = null
                premoveSelectedSq = null
                val candidates = ChessEngine.generateLegalMovesForSquare(state, pm.first).filter { it.to == pm.second }
                val move = candidates.firstOrNull { it.promotion == PieceType.QUEEN } ?: candidates.firstOrNull()
                if (move != null) {
                    val next = ChessEngine.applyMove(state, move)
                    val st = ChessEngine.gameStatus(next)
                    val nextFen = ChessEngine.toFen(next)
                    val allUci = (if (m.movesUci.isBlank()) move.toUci() else "${m.movesUci} ${move.toUci()}")
                    val winnerUid = when (st) {
                        GameStatus.CHECKMATE_WHITE_WINS -> m.whiteUid
                        GameStatus.CHECKMATE_BLACK_WINS -> m.guestUid
                        else -> ""
                    }
                    feedback.playMove(
                        prefs.soundEnabled,
                        prefs.vibrationEnabled,
                        isCapture = move.isCapture,
                        isCheck = st == GameStatus.CHECK || st.isGameOver,
                        isCastle = move.isCastleKingSide || move.isCastleQueenSide,
                        isPromotion = move.promotion != null,
                        isOpponent = false,
                        customMoveSoundPath = if (allowCustomSounds) prefs.customMoveSoundPath else "",
                        useWittyAlienMove = activeStylePack == LarpStylePack.WITTY_ALIEN && prefs.wittySoundEnabled,
                        useLevyMove = activeStylePack == LarpStylePack.LEVY_ROZMAN && prefs.levySoundEnabled
                    )
                    val movedAt = SystemClock.elapsedRealtime()
                    val whiteLeft = remaining(true, movedAt)
                    val blackLeft = remaining(false, movedAt)
                    scope.launch {
                        repo.submitOnlineMove(
                            matchId = m.docId,
                            newFen = nextFen,
                            movesUci = allUci,
                            lastMoveUci = move.toUci(),
                            nextTurn = next.turn.name,
                            whiteRemainingMs = whiteLeft,
                            blackRemainingMs = blackLeft,
                            isFinished = st.isGameOver,
                            winnerUid = winnerUid,
                            resultReason = if (st.isGameOver) st.name else ""
                        )
                    }
                }
            }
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
                selectedSquare = if (isMyTurn) selectedSq else premoveSelectedSq,
                legalTargets = if (isMyTurn) legalTargets else emptySet(),
                lastMove = lastPair,
                showLegalHints = prefs.showLegalMoves,
                interactive = m.status == "ACTIVE" && !flagged,
                activeStylePack = activeStylePack,
                packPieceVariant = packPieceVariant,
                premove = premove,
                onSquareClick = { sq ->
                    if (!isMyTurn) {
                        val existing = premove
                        if (existing != null && (existing.first == sq || existing.second == sq) && premoveSelectedSq == null) {
                            premove = null
                            return@ChessBoardView
                        }
                        val pSel = premoveSelectedSq
                        if (pSel != null) {
                            val tp = state.pieceAt(sq)
                            if (sq == pSel) {
                                premoveSelectedSq = null
                            } else if (tp != null && tp.color == myColor) {
                                premoveSelectedSq = sq
                            } else {
                                premove = pSel to sq
                                premoveSelectedSq = null
                                feedback.playEffect(SfxType.PREMOVE, prefs.soundEnabled, prefs.vibrationEnabled)
                            }
                            return@ChessBoardView
                        }
                        val pc = state.pieceAt(sq)
                        if (pc != null && pc.color == myColor) {
                            premoveSelectedSq = sq
                        } else {
                            premove = null
                            premoveSelectedSq = null
                        }
                        return@ChessBoardView
                    }
                    val sel = selectedSq
                    if (sel != null) {
                        val move = ChessEngine.generateLegalMovesForSquare(state, sel).firstOrNull { it.to == sq }
                        if (move != null) {
                            val next = ChessEngine.applyMove(state, move)
                            val st = ChessEngine.gameStatus(next)
                            val nextFen = ChessEngine.toFen(next)
                            val allUci = (if (m.movesUci.isBlank()) move.toUci() else "${m.movesUci} ${move.toUci()}")
                            val winnerUid = when (st) {
                                GameStatus.CHECKMATE_WHITE_WINS -> m.whiteUid
                                GameStatus.CHECKMATE_BLACK_WINS -> m.guestUid
                                else -> ""
                            }
                            selectedSq = null
                            legalTargets = emptySet()
                            val useWittyMove = activeStylePack == LarpStylePack.WITTY_ALIEN && prefs.wittySoundEnabled
                            val useLevyMove = activeStylePack == LarpStylePack.LEVY_ROZMAN && prefs.levySoundEnabled
                            feedback.playMove(
                                prefs.soundEnabled,
                                prefs.vibrationEnabled,
                                isCapture = move.isCapture,
                                isCheck = st == GameStatus.CHECK || st.isGameOver,
                                isCastle = move.isCastleKingSide || move.isCastleQueenSide,
                                isPromotion = move.promotion != null,
                                isOpponent = false,
                                customMoveSoundPath = if (allowCustomSounds) prefs.customMoveSoundPath else "",
                                useWittyAlienMove = useWittyMove,
                                useLevyMove = useLevyMove
                            )
                            if (st.isGameOver) {
                                if (winnerUid == currentUid) {
                                    feedback.playWin(
                                        soundEnabled = prefs.soundEnabled,
                                        vibrationEnabled = prefs.vibrationEnabled,
                                        customWinSoundPath = if (allowCustomSounds) prefs.customWinSoundPath else "",
                                        useWittyAlienWin = activeStylePack == LarpStylePack.WITTY_ALIEN && prefs.wittySoundEnabled
                                    )
                                } else {
                                    val endSfx = if (winnerUid.isBlank()) SfxType.GAME_DRAW else SfxType.GAME_LOSE
                                    feedback.playEffect(endSfx, prefs.soundEnabled, prefs.vibrationEnabled)
                                }
                            }
                            val movedAt = SystemClock.elapsedRealtime()
                            val whiteLeft = remaining(true, movedAt)
                            val blackLeft = remaining(false, movedAt)
                            scope.launch {
                                repo.submitOnlineMove(
                                    matchId = m.docId,
                                    newFen = nextFen,
                                    movesUci = allUci,
                                    lastMoveUci = move.toUci(),
                                    nextTurn = next.turn.name,
                                    whiteRemainingMs = whiteLeft,
                                    blackRemainingMs = blackLeft,
                                    isFinished = st.isGameOver,
                                    winnerUid = winnerUid,
                                    resultReason = if (st.isGameOver) st.name else ""
                                )
                            }
                            return@ChessBoardView
                        }
                    }
                    val piece = state.pieceAt(sq)
                    if (piece != null && piece.color == myColor) {
                        selectedSq = sq
                        legalTargets = ChessEngine.generateLegalMovesForSquare(state, sq).map { it.to }.toSet()
                    } else {
                        selectedSq = null
                        legalTargets = emptySet()
                    }
                }
            )
            if (justFinished && m.status == "FINISHED") {
                GameResultBanner(
                    outcome = when {
                        m.winnerUid.isBlank() -> 0
                        m.winnerUid == currentUid -> 1
                        else -> -1
                    },
                    title = when {
                        m.winnerUid.isBlank() -> strings.draw
                        m.winnerUid == currentUid -> strings.youWin
                        else -> strings.youLose
                    },
                    detail = resultReasonText(m.resultReason, strings.isVi),
                    modifier = Modifier.matchParentSize()
                )
            }
        }
        if (premove != null && m.status == "ACTIVE") {
            Text(
                text = if (strings.isVi) "Đã đặt trước: ${premove!!.first.toAlgebraic()} → ${premove!!.second.toAlgebraic()} (chạm để hủy)"
                else "Premove queued: ${premove!!.first.toAlgebraic()} → ${premove!!.second.toAlgebraic()} (tap to cancel)",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF59E0B),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { premove = null; premoveSelectedSq = null }
                    .padding(horizontal = 4.dp, vertical = 8.dp)
            )
        }

        val userAvatarRes = remember(prefs.selectedAvatarId) { BotCatalog.findAvatarRes(prefs.selectedAvatarId) }
        PlayerStrip(
            modifier = Modifier.clickable { profileUid = currentUid },
            name = EloRanks.tag(selfName, selfElo),
            clockMs = if (myColor == PieceColor.WHITE) whiteClock else blackClock,
            isActive = isMyTurn,
            capturedGlyphs = "",
            advantage = 0,
            avatarRes = userAvatarRes,
            pictureB64 = myPicture
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PlayerRankBadges(
                elo = selfElo,
                rankTitle = selfTitle,
                hasBeatenAdmin = selfTitle.equals("LUCKY", ignoreCase = true),
                isAdminBadge = selfIsAdmin
            )
            Text(
                text = "$selfElo Elo",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (m.status == "FINISHED") {
            val outcomeText = when {
                m.winnerUid.isBlank() -> strings.draw
                m.winnerUid == currentUid -> strings.youWin
                else -> strings.youLose
            }
            val resOut = settledOutcome
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(outcomeText, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            Text(m.resultReason, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (resOut != null) {
                            val dPos = resOut.delta >= 0
                            val dColor = if (dPos) NeonGreen else BlunderRed
                            Surface(shape = RoundedCornerShape(10.dp), color = dColor.copy(alpha = 0.18f)) {
                                Text(
                                    text = "${if (dPos) "+" else ""}${resOut.delta} Elo",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = dColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    if (resOut != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${resOut.oldElo} → ${resOut.newElo} Elo",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (resOut.isPlacementRound) {
                                Surface(shape = RoundedCornerShape(8.dp), color = ElectricBlue.copy(alpha = 0.18f)) {
                                    Text(
                                        text = if (strings.isVi) "Xếp hạng ${resOut.placementRoundNumber}/${EloRatingSystem.PLACEMENT_ROUNDS}"
                                        else "Placement ${resOut.placementRoundNumber}/${EloRatingSystem.PLACEMENT_ROUNDS}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ElectricBlue,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        resOut.newlyUnlockedTitle?.let { newTitle ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ChampGold.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, ChampGold),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (strings.isVi) "🎉 Danh hiệu mới mở khóa: $newTitle!"
                                    else "🎉 New Rank Title Unlocked: $newTitle!",
                                    color = ChampGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                    Button(onClick = onBack, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(strings.navPlay)
                    }
                }
            }
        } else {
            val drawOfferedByOpponent = m.drawOfferBy.isNotBlank() && m.drawOfferBy != currentUid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { flipped = !flipped },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.SwapVert, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.flipBoard)
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            if (drawOfferedByOpponent) {
                                repo.finishOnlineMatch(m.docId, "", "DRAW_AGREED")
                            } else {
                                repo.toggleDrawOffer(m.docId, currentUid)
                                onShowMessage(if (strings.isVi) "Đã gửi lời cầu hòa" else "Draw offer sent")
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Handshake, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (drawOfferedByOpponent) strings.acceptDraw else strings.drawOffer, maxLines = 1)
                }
                Button(
                    onClick = {
                        val opponentUid = m.memberUids.firstOrNull { it != currentUid } ?: ""
                        scope.launch { repo.finishOnlineMatch(m.docId, opponentUid, "RESIGNATION") }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BlunderRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.resign)
                }
            }
        }
    }
}
