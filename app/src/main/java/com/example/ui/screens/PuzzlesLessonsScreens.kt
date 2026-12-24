package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.BotCatalog
import com.example.chess.ChessContent
import com.example.chess.ChessEngine
import com.example.chess.ChessLesson
import com.example.chess.CoachMood
import com.example.chess.MoveClassification
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.data.AppPreferences
import com.example.ui.ChessFeedback
import com.example.ui.LarpStrings
import com.example.ui.SfxType
import com.example.ui.components.ChessBoardView
import com.example.ui.components.CoachReactionBar
import com.example.ui.theme.BlunderRed
import com.example.ui.theme.BrilliantTeal
import com.example.ui.theme.ChampGold
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun PuzzlesScreen(
    startIndex: Int,
    strings: LarpStrings,
    prefs: AppPreferences,
    feedback: ChessFeedback,
    onSelectCoachId: (String) -> Unit = {},
    onPuzzleSolved: (puzzleId: String, ratingDelta: Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val accent = MaterialTheme.colorScheme.primary
    val coach = remember(prefs.selectedCoachId) { BotCatalog.findCoach(prefs.selectedCoachId) }
    val puzzles = ChessContent.puzzles
    var currentIdx by remember { mutableIntStateOf(startIndex.coerceIn(0, puzzles.lastIndex)) }
    val puzzle = puzzles[currentIdx]

    var boardState by remember(puzzle.id) { mutableStateOf(ChessEngine.fromFen(puzzle.fen)) }
    var selectedSq by remember(puzzle.id) { mutableStateOf<Square?>(null) }
    var legalTargets by remember(puzzle.id) { mutableStateOf<Set<Square>>(emptySet()) }
    var lastMove by remember(puzzle.id) { mutableStateOf<Pair<Square, Square>?>(null) }
    var badge by remember(puzzle.id) { mutableStateOf<Pair<Square, MoveClassification>?>(null) }
    var message by remember(puzzle.id) { mutableStateOf<String?>(null) }
    var solved by remember(puzzle.id) { mutableStateOf(false) }
    var showHint by remember(puzzle.id) { mutableStateOf(false) }
    var coachMood by remember(puzzle.id) { mutableStateOf(CoachMood.NEUTRAL) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp).testTag("puzzles_screen"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            Column(Modifier.weight(1f)) {
                Text(if (strings.isVi) puzzle.titleVi else puzzle.titleEn, style = MaterialTheme.typography.titleLarge)
                Text("${if (strings.isVi) puzzle.themeVi else puzzle.themeEn} • ${puzzle.rating}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(shape = RoundedCornerShape(10.dp), color = ChampGold.copy(alpha = 0.2f)) {
                Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = ChampGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${prefs.guestPuzzleStreak}", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = ChampGold)
                }
            }
        }

        val puzzlePrompt = message ?: if (showHint && !solved) {
            if (strings.isVi) puzzle.hintVi else puzzle.hintEn
        } else if (boardState.turn == PieceColor.WHITE) {
            if (strings.isVi) "Lượt Trắng đi — Tìm nước thắng!" else "White to move — Find the winning tactic!"
        } else {
            if (strings.isVi) "Lượt Đen đi — Tìm nước thắng!" else "Black to move — Find the winning tactic!"
        }
        CoachReactionBar(
            coach = coach,
            mood = coachMood,
            message = puzzlePrompt,
            isVi = strings.isVi,
            compact = true,
            onSwitchCoach = {
                val list = BotCatalog.coaches
                val next = list[(list.indexOfFirst { it.id == coach.id } + 1) % list.size]
                onSelectCoachId(next.id)
                feedback.playEffect(SfxType.CLICK, prefs.soundEnabled)
            }
        )

        ChessBoardView(
            state = boardState,
            boardTheme = prefs.boardTheme,
            pieceStyle = prefs.pieceStyle,
            flipped = ChessEngine.fromFen(puzzle.fen).turn == PieceColor.BLACK,
            selectedSquare = selectedSq,
            legalTargets = legalTargets,
            lastMove = lastMove,
            moveBadge = badge,
            showLegalHints = prefs.showLegalMoves,
            interactive = !solved,
            onSquareClick = { sq ->
                val sel = selectedSq
                if (sel != null) {
                    val move = ChessEngine.generateLegalMovesForSquare(boardState, sel).firstOrNull { it.to == sq }
                    if (move != null) {
                        val expected = puzzle.solutionUci.first()
                        val matches = move.toUci() == expected || move.toUci().startsWith(expected.take(4)) && expected.length == 5
                        if (matches) {
                            boardState = ChessEngine.applyMove(boardState, move)
                            lastMove = move.from to move.to
                            badge = move.to to MoveClassification.BRILLIANT
                            solved = true
                            coachMood = CoachMood.BRILLIANT
                            message = strings.correctMove
                            val solvedCount = prefs.solvedPuzzleIds.size + if (puzzle.id in prefs.solvedPuzzleIds) 0 else 1
                            feedback.playEffect(
                                if (solvedCount % 3 == 0 && puzzle.id !in prefs.solvedPuzzleIds) SfxType.MILESTONE else SfxType.PUZZLE_CORRECT,
                                prefs.soundEnabled,
                                prefs.vibrationEnabled
                            )
                            onPuzzleSolved(puzzle.id, if (puzzle.id in prefs.solvedPuzzleIds) 2 else 16)
                        } else {
                            lastMove = move.from to move.to
                            badge = move.to to MoveClassification.BLUNDER
                            coachMood = CoachMood.SURPRISED
                            message = strings.tryAgain
                            feedback.playEffect(SfxType.PUZZLE_INCORRECT, prefs.soundEnabled, prefs.vibrationEnabled)
                        }
                        selectedSq = null
                        legalTargets = emptySet()
                        return@ChessBoardView
                    }
                }
                val p = boardState.pieceAt(sq)
                if (p != null && p.color == boardState.turn) {
                    selectedSq = sq
                    legalTargets = ChessEngine.generateLegalMovesForSquare(boardState, sq).map { it.to }.toSet()
                } else {
                    selectedSq = null
                    legalTargets = emptySet()
                }
            }
        )

        if (message != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (solved) BrilliantTeal.copy(alpha = 0.18f) else BlunderRed.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, if (solved) BrilliantTeal else BlunderRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = message!!,
                    fontWeight = FontWeight.Bold,
                    color = if (solved) BrilliantTeal else BlunderRed,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (showHint && !solved) {
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "💡 ${if (strings.isVi) puzzle.hintVi else puzzle.hintEn}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    showHint = true
                    coachMood = CoachMood.ENCOURAGING
                    feedback.playEffect(SfxType.CLICK, prefs.soundEnabled)
                },
                enabled = !solved,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(strings.hint)
            }
            Button(
                onClick = { currentIdx = (currentIdx + 1) % puzzles.size },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text(strings.nextPuzzle, fontWeight = FontWeight.Bold)
            }
        }

        Text("${strings.solvedLabel}: ${prefs.solvedPuzzleIds.size}/${puzzles.size}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun LessonsScreen(
    strings: LarpStrings,
    prefs: AppPreferences,
    feedback: ChessFeedback,
    onSelectCoachId: (String) -> Unit = {},
    onLessonCompleted: (lessonId: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val accent = MaterialTheme.colorScheme.primary
    val coach = remember(prefs.selectedCoachId) { BotCatalog.findCoach(prefs.selectedCoachId) }
    var activeLesson by remember { mutableStateOf<ChessLesson?>(null) }

    val lesson = activeLesson
    if (lesson == null) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("lessons_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
                    Text(strings.lessons, style = MaterialTheme.typography.headlineLarge)
                }
            }
            itemsIndexed(ChessContent.lessons) { _, item ->
                val done = item.id in prefs.completedLessonIds
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (done) accent.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().clickable { activeLesson = item }
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = if (done) accent else ChampGold,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(if (strings.isVi) item.titleVi else item.titleEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${if (strings.isVi) item.categoryVi else item.categoryEn} • ${item.durationMin} min • Lv.${item.level}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = accent)
                    }
                }
            }
        }
    } else {
        var stepIdx by remember(lesson.id) { mutableIntStateOf(0) }
        val step = lesson.steps[stepIdx]
        var boardState by remember(lesson.id, stepIdx) { mutableStateOf(ChessEngine.fromFen(step.fen)) }
        var selectedSq by remember(lesson.id, stepIdx) { mutableStateOf<Square?>(null) }
        var legalTargets by remember(lesson.id, stepIdx) { mutableStateOf<Set<Square>>(emptySet()) }
        var lastMove by remember(lesson.id, stepIdx) { mutableStateOf<Pair<Square, Square>?>(null) }
        var stepDone by remember(lesson.id, stepIdx) { mutableStateOf(false) }
        var coachText by remember(lesson.id, stepIdx) {
            mutableStateOf(if (strings.isVi) step.instructionVi else step.instructionEn)
        }
        var lessonMood by remember(lesson.id, stepIdx) { mutableStateOf(CoachMood.NEUTRAL) }

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { activeLesson = null }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
                Text(if (strings.isVi) lesson.titleVi else lesson.titleEn, style = MaterialTheme.typography.titleLarge)
            }

            CoachReactionBar(
                coach = coach,
                mood = lessonMood,
                message = coachText,
                isVi = strings.isVi,
                onSwitchCoach = {
                    val list = BotCatalog.coaches
                    val next = list[(list.indexOfFirst { it.id == coach.id } + 1) % list.size]
                    onSelectCoachId(next.id)
                    feedback.playEffect(SfxType.CLICK, prefs.soundEnabled)
                }
            )

            ChessBoardView(
                state = boardState,
                boardTheme = prefs.boardTheme,
                pieceStyle = prefs.pieceStyle,
                selectedSquare = selectedSq,
                legalTargets = legalTargets,
                lastMove = lastMove,
                showLegalHints = prefs.showLegalMoves,
                moveBadge = if (stepDone && lastMove != null) lastMove!!.second to MoveClassification.BEST else null,
                interactive = !stepDone,
                onSquareClick = { sq ->
                    val sel = selectedSq
                    if (sel != null) {
                        val move = ChessEngine.generateLegalMovesForSquare(boardState, sel).firstOrNull { it.to == sq }
                        if (move != null) {
                            if (move.toUci() == step.expectedMoveUci || move.toUci().startsWith(step.expectedMoveUci.take(4))) {
                                boardState = ChessEngine.applyMove(boardState, move)
                                lastMove = move.from to move.to
                                stepDone = true
                                lessonMood = if (stepIdx == lesson.steps.lastIndex) CoachMood.VICTORY else CoachMood.HAPPY
                                coachText = if (strings.isVi) step.feedbackVi else step.feedbackEn
                                feedback.playEffect(
                                    if (stepIdx == lesson.steps.lastIndex) SfxType.LEVEL_UP else SfxType.LESSON_PASS,
                                    prefs.soundEnabled,
                                    prefs.vibrationEnabled
                                )
                                if (stepIdx == lesson.steps.lastIndex) onLessonCompleted(lesson.id)
                            } else {
                                lessonMood = CoachMood.WARNING
                                coachText = strings.tryAgain
                                feedback.playEffect(SfxType.LESSON_FAIL, prefs.soundEnabled, prefs.vibrationEnabled)
                            }
                            selectedSq = null
                            legalTargets = emptySet()
                            return@ChessBoardView
                        }
                    }
                    val p = boardState.pieceAt(sq)
                    if (p != null && p.color == boardState.turn) {
                        selectedSq = sq
                        legalTargets = ChessEngine.generateLegalMovesForSquare(boardState, sq).map { it.to }.toSet()
                    } else {
                        selectedSq = null
                        legalTargets = emptySet()
                    }
                }
            )

            if (stepDone) {
                Button(
                    onClick = {
                        if (stepIdx < lesson.steps.lastIndex) stepIdx++ else activeLesson = null
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(
                        if (stepIdx < lesson.steps.lastIndex) strings.nextPuzzle else strings.completed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
