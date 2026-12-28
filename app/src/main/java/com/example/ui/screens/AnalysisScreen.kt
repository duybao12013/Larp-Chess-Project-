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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.BotCatalog
import com.example.chess.ChessAiAndAnalyzer
import com.example.chess.ChessEngine
import com.example.chess.CoachMood
import com.example.chess.GameAnalysisResult
import com.example.chess.MoveClassification
import com.example.chess.Square
import com.example.data.AppPreferences
import com.example.data.LarpStylePack
import com.example.ui.ChessFeedback
import com.example.ui.LarpStrings
import com.example.ui.SfxType
import com.example.ui.components.ChessBoardView
import com.example.ui.components.CoachReactionBar
import com.example.ui.components.badgeColor
import com.example.ui.theme.BestGreen
import com.example.ui.theme.BlunderRed
import com.example.ui.theme.BrilliantTeal
import com.example.ui.theme.InaccuracyAmber
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MistakeOrange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AnalysisScreen(
    movesSan: List<String>,
    whiteName: String,
    blackName: String,
    strings: LarpStrings,
    prefs: AppPreferences,
    activeStylePack: LarpStylePack = prefs.activeStylePack,
    feedback: ChessFeedback? = null,
    onSelectCoachId: (String) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val coach = remember(prefs.selectedCoachId) { BotCatalog.findCoach(prefs.selectedCoachId) }
    var result by remember(movesSan) { mutableStateOf<GameAnalysisResult?>(null) }
    var activeIdx by remember(movesSan) { mutableIntStateOf(-1) }

    LaunchedEffect(movesSan) {
        result = withContext(Dispatchers.Default) {
            ChessAiAndAnalyzer.analyzeMovesSan(movesSan)
        }
        activeIdx = (result?.moves?.size ?: 0) - 1
        result?.let { res ->
            val avgAcc = (res.accuracyWhite + res.accuracyBlack) / 2
            val sfx = when {
                res.brilliantCount > 0 -> SfxType.BRILLIANT
                avgAcc >= 78 -> SfxType.TRAINING_GOOD
                avgAcc >= 55 -> SfxType.TRAINING_OK
                else -> SfxType.TRAINING_BAD
            }
            feedback?.playEffect(sfx, prefs.soundEnabled)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp).testTag("analysis_screen"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            Column(Modifier.weight(1f)) {
                Text(strings.analysis, style = MaterialTheme.typography.titleLarge)
                Text("$whiteName vs $blackName", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        val r = result
        if (r == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(if (strings.isVi) "Đang phân tích ván đấu..." else "Analyzing moves...")
                }
            }
            return@Column
        }

        // Accuracy + Badge summary row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AccuracyPill(whiteName, "${r.accuracyWhite}%", Color(0xFFF5F8F5), Color(0xFF141816), Modifier.weight(1f))
            AccuracyPill(blackName, "${r.accuracyBlack}%", Color(0xFF232B26), Color.White, Modifier.weight(1f))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BadgeCountChip("!!", r.brilliantCount, BrilliantTeal, Modifier.weight(1f))
            BadgeCountChip("!", r.bestCount, BestGreen, Modifier.weight(1f))
            BadgeCountChip("?!", r.inaccuracyCount, InaccuracyAmber, Modifier.weight(1f))
            BadgeCountChip("?", r.mistakeCount, MistakeOrange, Modifier.weight(1f))
            BadgeCountChip("??", r.blunderCount, BlunderRed, Modifier.weight(1f))
        }

        val evalMove = r.moves.getOrNull(activeIdx)
        val boardState = remember(evalMove) {
            if (evalMove != null) ChessEngine.fromFen(evalMove.fenAfter) else ChessEngine.initialState()
        }
        val evalCp = evalMove?.evalAfterCp ?: 0
        val whiteFrac = ChessAiAndAnalyzer.evalToWhiteFraction(evalCp)

        // Evaluation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF222825)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(whiteFrac)
                    .fillMaxHeight()
                    .background(Color(0xFFF2F6F2)),
                contentAlignment = Alignment.CenterStart
            ) {
                if (whiteFrac >= 0.25f) {
                    Text(
                        text = ChessAiAndAnalyzer.formatEval(evalCp),
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF141816),
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }
            if (whiteFrac < 0.25f) {
                Text(
                    text = ChessAiAndAnalyzer.formatEval(evalCp),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }

        val badgePair = evalMove?.let { em ->
            val to = Square.fromAlgebraic(em.uci.substring(2, 4))
            if (to != null && em.classification.badge.isNotEmpty()) to to em.classification else null
        }
        val lastPair = evalMove?.let { em ->
            val from = Square.fromAlgebraic(em.uci.substring(0, 2))
            val to = Square.fromAlgebraic(em.uci.substring(2, 4))
            if (from != null && to != null) from to to else null
        }

        val packCustomBadge = evalMove?.let { em ->
            val to = Square.fromAlgebraic(em.uci.substring(2, 4)) ?: return@let null
            when (activeStylePack) {
                LarpStylePack.WITTY_ALIEN -> to to "!!"
                LarpStylePack.BOBBY_FISCHER -> to to "??"
                LarpStylePack.LEVY_ROZMAN -> to to "Tricky?"
                LarpStylePack.HIKARU_NAKAMURA -> to to "!!"
                LarpStylePack.MAGNUS_CARLSEN -> to to "!"
                LarpStylePack.LE_QUANG_LIEM -> to to "★"
                LarpStylePack.NONE -> null
            }
        }
        val packCustomColor = when (activeStylePack) {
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

        ChessBoardView(
            state = boardState,
            boardTheme = prefs.boardTheme,
            pieceStyle = prefs.pieceStyle,
            lastMove = lastPair,
            moveBadge = if (packCustomBadge == null) badgePair else null,
            customMoveBadge = packCustomBadge,
            customMoveBadgeColor = packCustomColor,
            activeStylePack = activeStylePack,
            packPieceVariant = packPieceVariant,
            interactive = false
        )

        // Coach reaction verdict banner
        val mood = when (activeStylePack) {
            LarpStylePack.WITTY_ALIEN -> CoachMood.BRILLIANT
            LarpStylePack.BOBBY_FISCHER -> CoachMood.SAD
            LarpStylePack.LEVY_ROZMAN -> CoachMood.TRICKY
            LarpStylePack.HIKARU_NAKAMURA -> CoachMood.BRILLIANT
            LarpStylePack.MAGNUS_CARLSEN -> CoachMood.HAPPY
            LarpStylePack.LE_QUANG_LIEM, LarpStylePack.NONE -> evalMove?.let { BotCatalog.moodForClassification(it.classification) } ?: CoachMood.NEUTRAL
        }
        val coachMsg = if (activeStylePack != LarpStylePack.NONE && activeStylePack != LarpStylePack.LE_QUANG_LIEM) {
            BotCatalog.coachLineFor(coach, mood, strings.isVi)
        } else if (evalMove != null) {
            val base = BotCatalog.coachLineFor(coach, mood, strings.isVi, evalMove.bestMoveSan)
            "${evalMove.san} (${if (strings.isVi) evalMove.classification.labelVi else evalMove.classification.labelEn}) • $base"
        } else {
            BotCatalog.coachLineFor(coach, CoachMood.NEUTRAL, strings.isVi)
        }
        CoachReactionBar(
            coach = coach,
            mood = mood,
            message = coachMsg,
            isVi = strings.isVi,
            compact = true,
            onSwitchCoach = {
                val list = BotCatalog.coaches
                val next = list[(list.indexOfFirst { it.id == coach.id } + 1) % list.size]
                onSelectCoachId(next.id)
                feedback?.playEffect(SfxType.CLICK, prefs.soundEnabled)
            }
        )

        // Scrubbing row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            itemsIndexed(r.moves) { idx, em ->
                val active = idx == activeIdx
                val prefix = if (idx % 2 == 0) "${idx / 2 + 1}." else ""
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) em.classification.badgeColor().copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (active) em.classification.badgeColor() else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.clickable {
                        activeIdx = idx
                        val sfx = if (em.classification == MoveClassification.BRILLIANT) SfxType.BRILLIANT else SfxType.CLICK
                        feedback?.playEffect(sfx, prefs.soundEnabled)
                    }
                ) {
                    Text(
                        text = "$prefix${em.san} ${em.classification.badge}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { if (activeIdx > -1) activeIdx-- },
                enabled = activeIdx > -1,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.NavigateBefore, contentDescription = "Previous")
                Text(if (strings.isVi) "Trước" else "Prev")
            }
            Button(
                onClick = { if (activeIdx < r.moves.lastIndex) activeIdx++ },
                enabled = activeIdx < r.moves.lastIndex,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text(if (strings.isVi) "Tiếp" else "Next")
                Icon(Icons.AutoMirrored.Rounded.NavigateNext, contentDescription = "Next")
            }
        }
    }
}

@Composable
private fun AccuracyPill(label: String, pct: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(12.dp), color = bg, modifier = modifier) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 12.sp, color = fg.copy(alpha = 0.78f), maxLines = 1, modifier = Modifier.weight(1f))
            Text(pct, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = fg)
        }
    }
}

@Composable
private fun BadgeCountChip(symbol: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(symbol, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = color)
            Text(count.toString(), fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
