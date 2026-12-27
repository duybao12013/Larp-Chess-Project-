package com.example

import com.example.chess.EloRanks
import com.example.chess.Ladder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LadderTest {
    @Test
    fun `every tier has five bots at or above its floor`() {
        Ladder.tiers.forEach { tier ->
            assertEquals(tier.floorElo.toString(), 5, tier.bots.size)
            assertTrue(tier.bots.all { it.elo >= tier.floorElo })
        }
    }

    @Test
    fun `upset win gives 200 only once per bot`() {
        val gm = Ladder.tiers.first { it.floorElo == 2700 }.bots.first()
        assertEquals(700, Ladder.settle(500, 540, gm, true, emptySet()).newElo)
        assertEquals(540, Ladder.settle(500, 540, gm, true, setOf(gm.id)).newElo)
        assertEquals(480, Ladder.settle(500, 480, gm, false, emptySet()).newElo)
    }

    @Test
    fun `beating all five bots promotes to the tier`() {
        val tier = Ladder.tiers.first { it.floorElo == 2700 }
        val before = tier.bots.dropLast(1).map { it.id }.toSet()
        val result = Ladder.settle(1900, 1930, tier.bots.last(), true, before)
        assertTrue(result.promoted)
        assertEquals(2700, result.newElo)
    }

    @Test
    fun `rank names follow elo`() {
        assertEquals("GM Larp (2740)", EloRanks.tag("Larp", 2740))
    }
}
