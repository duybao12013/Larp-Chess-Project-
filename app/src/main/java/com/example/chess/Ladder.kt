package com.example.chess

/** One ladder step: beat all five bots to be promoted to [floorElo]. */
data class LadderTier(val floorElo: Int, val bots: List<BotProfile>) {
    val rank: EloRank get() = EloRanks.forElo(floorElo)
}

data class LadderResult(val newElo: Int, val promoted: Boolean, val upset: Boolean)

object Ladder {
    /** Beating a bot this far above you counts as an upset. */
    const val UPSET_GAP = 1000
    const val UPSET_BONUS = 200

    private val floors = listOf(500, 800, 1100, 1400, 1700, 2000, 2300, 2700, 2800)

    val tiers: List<LadderTier> by lazy {
        val sorted = BotCatalog.bots.filter { it.category != BotCategory.COACH }.sortedBy { it.elo }
        floors.map { floor -> LadderTier(floor, sorted.filter { it.elo >= floor }.take(5)) }
    }

    /**
     * Applies ladder rules on top of the normal Elo result.
     * [beatenBefore] holds bot ids this player already defeated on the ladder.
     */
    fun settle(currentElo: Int, normalElo: Int, bot: BotProfile, won: Boolean, beatenBefore: Set<String>): LadderResult {
        if (!won) return LadderResult(normalElo, promoted = false, upset = false)
        val firstWin = bot.id !in beatenBefore
        val upset = firstWin && bot.elo - currentElo >= UPSET_GAP
        var elo = if (upset) currentElo + UPSET_BONUS else normalElo
        val beaten = beatenBefore + bot.id
        val promotion = tiers
            .filter { tier -> tier.bots.any { it.id == bot.id } && tier.bots.all { it.id in beaten } }
            .maxOfOrNull { it.floorElo }
        val promoted = promotion != null && promotion > elo
        if (promoted) elo = promotion!!
        return LadderResult(elo.coerceIn(100, 4000), promoted, upset)
    }
}
