package com.example.chess

import androidx.annotation.DrawableRes
import com.example.R

data class EloRank(val level: Int, val code: String, val label: String, @param:DrawableRes val iconRes: Int)

/** 30 ranks, one every 100 Elo from 100 up to Chess God at 3000. */
object EloRanks {
    val all = listOf(
        EloRank(1, "RK", "Rookie", R.drawable.rank_01),
        EloRank(2, "BG", "Beginner", R.drawable.rank_02),
        EloRank(3, "LR", "Learner", R.drawable.rank_03),
        EloRank(4, "FG", "Fighter", R.drawable.rank_04),
        EloRank(5, "BR", "Bronze", R.drawable.rank_05),
        EloRank(6, "SL", "Silver", R.drawable.rank_06),
        EloRank(7, "GD", "Gold", R.drawable.rank_07),
        EloRank(8, "KN", "Knight", R.drawable.rank_08),
        EloRank(9, "WR", "Warrior", R.drawable.rank_09),
        EloRank(10, "EX", "Expert", R.drawable.rank_10),
        EloRank(11, "AD", "Advanced", R.drawable.rank_11),
        EloRank(12, "SP", "Specialist", R.drawable.rank_12),
        EloRank(13, "EL", "Elite", R.drawable.rank_13),
        EloRank(14, "MS", "Master", R.drawable.rank_14),
        EloRank(15, "CD", "Candidate", R.drawable.rank_15),
        EloRank(16, "DM", "Diamond", R.drawable.rank_16),
        EloRank(17, "CH", "Champion", R.drawable.rank_17),
        EloRank(18, "PR", "Pro", R.drawable.rank_18),
        EloRank(19, "NM", "NM", R.drawable.rank_19),
        EloRank(20, "IM", "IM", R.drawable.rank_20),
        EloRank(21, "CM", "CM", R.drawable.rank_21),
        EloRank(22, "FM", "FM", R.drawable.rank_22),
        EloRank(23, "WGM", "WGM", R.drawable.rank_23),
        EloRank(24, "IM", "IM", R.drawable.rank_24),
        EloRank(25, "M", "Master", R.drawable.rank_25),
        EloRank(26, "EM", "Elite Master", R.drawable.rank_26),
        EloRank(27, "GM", "GM", R.drawable.rank_27),
        EloRank(28, "SGM", "Super GM", R.drawable.rank_28),
        EloRank(29, "WL", "World Legend", R.drawable.rank_29),
        EloRank(30, "CG", "Chess God", R.drawable.rank_30)
    )

    fun forElo(elo: Int): EloRank = all[(elo / 100).coerceIn(1, 30) - 1]

    /** Match name format, e.g. "GM Larp (2740)". */
    fun tag(name: String, elo: Int): String = "${forElo(elo).code} $name ($elo)"
}
