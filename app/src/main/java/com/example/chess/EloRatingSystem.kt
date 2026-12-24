package com.example.chess

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BrilliantTeal
import com.example.ui.theme.ChampGold
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SlateGray
import kotlin.math.pow
import kotlin.math.roundToInt

enum class StartingSkillTier(
    val key: String,
    val startingElo: Int,
    val titleEn: String,
    val titleVi: String,
    val subtitleEn: String,
    val subtitleVi: String
) {
    BEGINNER(
        key = "beginner",
        startingElo = 300,
        titleEn = "I'm a Beginner",
        titleVi = "Tôi mới tập chơi",
        subtitleEn = "Just learning pieces & checkmates • Starts at 300 Elo",
        subtitleVi = "Mới làm quen luật cờ • Bắt đầu từ 300 Elo"
    ),
    NORMAL(
        key = "normal",
        startingElo = 700,
        titleEn = "I know how to play chess",
        titleVi = "Tôi biết chơi cờ vua",
        subtitleEn = "Knows tactics, openings & basics • Starts at 700 Elo",
        subtitleVi = "Biết chiến thuật & khai cuộc cơ bản • Bắt đầu từ 700 Elo"
    ),
    MASTER(
        key = "master",
        startingElo = 1500,
        titleEn = "I'm a Chess Master",
        titleVi = "Tôi là Kiện tướng",
        subtitleEn = "Strong competitive player • Starts at 1500 Elo",
        subtitleVi = "Kỳ thủ kinh nghiệm • Bắt đầu từ 1500 Elo"
    )
}

enum class RankBadgeInfo(
    val code: String,
    val labelEn: String,
    val labelVi: String,
    val color: Color,
    val isSpecialTitle: Boolean
) {
    BEGINNER("BEG", "Beginner", "Tập sự", SlateGray, false),
    NOVICE("NOV", "Novice", "Sơ cấp", Color(0xFF7FA682), false),
    INTERMEDIATE("INT", "Intermediate", "Trung cấp", NeonGreen, false),
    CLUB("CLB", "Club Player", "Câu lạc bộ", ElectricBlue, false),
    EXPERT("EXP", "Expert", "Chuyên gia", BrilliantTeal, false),
    MASTER("MST", "Master", "Kiện tướng", Color(0xFFF59E0B), false),
    IM("IM", "International Master", "Kiện tướng QT (IM)", Color(0xFFF97316), true),
    CM("CM", "Candidate Master", "Dự bị Kiện tướng (CM)", ElectricBlue, true),
    GM("GM", "Grandmaster", "Đại Kiện tướng (GM)", ChampGold, true),
    LUCKY("LUCKY", "Lucky Rank", "Hạng Lucky (Thắng Admin)", RoyalPurple, true)
}

data class OnlineEloOutcome(
    val oldElo: Int,
    val newElo: Int,
    val delta: Int,
    val isPlacementRound: Boolean,
    val placementRoundNumber: Int,
    val newOnlineGamesPlayed: Int,
    val newImWins: Int,
    val newCmWins: Int,
    val newHasBeatenAdmin: Boolean,
    val newRankTitle: String,
    val newlyUnlockedTitle: String?
)

object EloRatingSystem {
    const val PLACEMENT_ROUNDS = 5
    const val IM_REQUIRED_ELO = 2200
    const val CM_REQUIRED_IM_WINS = 5
    const val CM_REQUIRED_CM_WINS = 1
    const val GM_REQUIRED_CM_WINS = 10
    const val GM_REQUIRED_ELO = 2500

    fun tierFor(elo: Int, rankTitle: String, hasBeatenAdmin: Boolean): RankBadgeInfo {
        return when {
            rankTitle.equals("GM", ignoreCase = true) -> RankBadgeInfo.GM
            hasBeatenAdmin || rankTitle.equals("LUCKY", ignoreCase = true) -> RankBadgeInfo.LUCKY
            rankTitle.equals("CM", ignoreCase = true) -> RankBadgeInfo.CM
            rankTitle.equals("IM", ignoreCase = true) || elo >= IM_REQUIRED_ELO -> RankBadgeInfo.IM
            elo >= 2000 -> RankBadgeInfo.MASTER
            elo >= 1700 -> RankBadgeInfo.EXPERT
            elo >= 1300 -> RankBadgeInfo.CLUB
            elo >= 900 -> RankBadgeInfo.INTERMEDIATE
            elo >= 600 -> RankBadgeInfo.NOVICE
            else -> RankBadgeInfo.BEGINNER
        }
    }

    fun badgeFromCode(code: String): RankBadgeInfo? = when (code.uppercase()) {
        "GM" -> RankBadgeInfo.GM
        "CM" -> RankBadgeInfo.CM
        "IM" -> RankBadgeInfo.IM
        "LUCKY" -> RankBadgeInfo.LUCKY
        else -> null
    }

    /**
     * Placement boost: first 5 online rounds use K = 80 (big Elo swings),
     * games 6..15 use K = 36, then normal slower Elo scaling K = 24.
     */
    fun kFactorFor(onlineGamesPlayedBefore: Int): Int = when {
        onlineGamesPlayedBefore < PLACEMENT_ROUNDS -> 80
        onlineGamesPlayedBefore < 15 -> 36
        else -> 24
    }

    fun computeOnlineOutcome(
        currentElo: Int,
        opponentElo: Int,
        outcomeScore: Double, // 1.0 = win, 0.5 = draw, 0.0 = loss
        onlineGamesPlayedBefore: Int,
        currentTitle: String,
        imWinsBefore: Int,
        cmWinsBefore: Int,
        hasBeatenAdminBefore: Boolean,
        opponentTitle: String,
        opponentIsAdmin: Boolean
    ): OnlineEloOutcome {
        val isPlacement = onlineGamesPlayedBefore < PLACEMENT_ROUNDS
        val k = kFactorFor(onlineGamesPlayedBefore)
        val expected = 1.0 / (1.0 + 10.0.pow((opponentElo - currentElo) / 400.0))
        var rawDelta = (k * (outcomeScore - expected)).roundToInt()

        if (outcomeScore >= 0.99) {
            rawDelta = rawDelta.coerceAtLeast(if (isPlacement) 28 else 4)
        } else if (outcomeScore <= 0.01) {
            rawDelta = rawDelta.coerceAtMost(if (isPlacement) -16 else -4)
        }

        val newElo = (currentElo + rawDelta).coerceIn(100, 4000)
        val finalDelta = newElo - currentElo

        val didWin = outcomeScore >= 0.99
        val oppUpper = opponentTitle.uppercase()
        val newImWins = imWinsBefore + if (didWin && oppUpper == "IM") 1 else 0
        val newCmWins = cmWinsBefore + if (didWin && oppUpper == "CM") 1 else 0
        val newBeatAdmin = hasBeatenAdminBefore || (didWin && opponentIsAdmin)

        // Title Ladder:
        // IM: reach 2200 Elo
        // CM: beat 5 IM OR 1 CM
        // GM: beat 10 CM AND 2500 Elo required
        // LUCKY: beat Admin online (special crown title)
        val qualifiedGm = newCmWins >= GM_REQUIRED_CM_WINS && newElo >= GM_REQUIRED_ELO
        val qualifiedCm = newImWins >= CM_REQUIRED_IM_WINS || newCmWins >= CM_REQUIRED_CM_WINS
        val qualifiedIm = newElo >= IM_REQUIRED_ELO

        val prevUpper = currentTitle.uppercase()
        val promotedTitle = when {
            qualifiedGm || prevUpper == "GM" -> "GM"
            qualifiedCm || prevUpper == "CM" -> "CM"
            qualifiedIm || prevUpper == "IM" -> "IM"
            newBeatAdmin || prevUpper == "LUCKY" -> "LUCKY"
            else -> ""
        }

        val newlyUnlocked = when {
            newBeatAdmin && !hasBeatenAdminBefore -> "LUCKY"
            promotedTitle == "GM" && prevUpper != "GM" -> "GM"
            promotedTitle == "CM" && prevUpper != "CM" && prevUpper != "GM" -> "CM"
            promotedTitle == "IM" && prevUpper != "IM" && prevUpper != "CM" && prevUpper != "GM" -> "IM"
            else -> null
        }

        return OnlineEloOutcome(
            oldElo = currentElo,
            newElo = newElo,
            delta = finalDelta,
            isPlacementRound = isPlacement,
            placementRoundNumber = (onlineGamesPlayedBefore + 1).coerceAtMost(PLACEMENT_ROUNDS),
            newOnlineGamesPlayed = onlineGamesPlayedBefore + 1,
            newImWins = newImWins,
            newCmWins = newCmWins,
            newHasBeatenAdmin = newBeatAdmin,
            newRankTitle = promotedTitle,
            newlyUnlockedTitle = newlyUnlocked
        )
    }

    /** Returns progress 0f..1f and target text toward the next rating or prestige title milestone. */
    fun nextGoalProgress(
        elo: Int,
        rankTitle: String,
        imWins: Int,
        cmWins: Int,
        isVi: Boolean
    ): Pair<Float, String> {
        val upper = rankTitle.uppercase()
        return when {
            upper == "GM" -> 1f to (if (isVi) "Đã đạt đỉnh Đại Kiện tướng!" else "Max Prestige: Grandmaster!")
            upper == "CM" -> {
                val eloProg = (elo.toFloat() / GM_REQUIRED_ELO).coerceIn(0f, 1f)
                val cmProg = (cmWins.toFloat() / GM_REQUIRED_CM_WINS).coerceIn(0f, 1f)
                val combined = (eloProg + cmProg) / 2f
                val label = if (isVi) "GM: $cmWins/10 CM • $elo/$GM_REQUIRED_ELO Elo" else "GM: $cmWins/10 CM • $elo/$GM_REQUIRED_ELO Elo"
                combined to label
            }
            upper == "IM" || elo >= IM_REQUIRED_ELO -> {
                val imProg = (imWins.toFloat() / CM_REQUIRED_IM_WINS).coerceIn(0f, 1f)
                val cmProg = (cmWins.toFloat() / CM_REQUIRED_CM_WINS).coerceIn(0f, 1f)
                val combined = maxOf(imProg, cmProg)
                val label = if (isVi) "CM: Thắng $imWins/5 IM hoặc $cmWins/1 CM" else "CM: Beat $imWins/5 IM or $cmWins/1 CM"
                combined to label
            }
            else -> {
                val bounds = when {
                    elo < 600 -> 100 to 600
                    elo < 900 -> 600 to 900
                    elo < 1300 -> 900 to 1300
                    elo < 1700 -> 1300 to 1700
                    elo < 2000 -> 1700 to 2000
                    else -> 2000 to IM_REQUIRED_ELO
                }
                val nextName = when (bounds.second) {
                    600 -> if (isVi) "Sơ cấp" else "Novice"
                    900 -> if (isVi) "Trung cấp" else "Intermediate"
                    1300 -> if (isVi) "CLB" else "Club"
                    1700 -> if (isVi) "Chuyên gia" else "Expert"
                    2000 -> if (isVi) "Kiện tướng" else "Master"
                    else -> "IM"
                }
                val prog = ((elo - bounds.first).toFloat() / (bounds.second - bounds.first).coerceAtLeast(1)).coerceIn(0f, 1f)
                val label = if (isVi) "$elo / ${bounds.second} → $nextName" else "$elo / ${bounds.second} → $nextName"
                prog to label
            }
        }
    }
}
