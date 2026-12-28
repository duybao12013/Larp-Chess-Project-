package com.example

import com.example.data.*
import org.junit.Assert.*
import org.junit.Test

class EconomyTest {
    private val duringSeason = SEASON_ONE.endsAtMillis - 1
    private val afterSeason = SEASON_ONE.endsAtMillis + 1

    @Test
    fun buyingChargesOnceAndRefusesWhenShort() {
        val item = Shop.packOf(LarpStylePack.LEVY_ROZMAN)!!.item
        assertEquals(399, item.priceNow(duringSeason))
        assertEquals(570, item.priceNow(afterSeason))
        assertNull(Wallet(coins = 398).buy(item, duringSeason))
        val bought = Wallet(coins = 500).buy(item, duringSeason)!!
        assertEquals(101, bought.coins)
        assertTrue(bought.ownsPack(LarpStylePack.LEVY_ROZMAN))
        assertNull(bought.copy(coins = 999).buy(item, duringSeason))
    }

    @Test
    fun unownedPurchasesFallBackToTheFreeDefaults() {
        val prefs = AppPreferences(
            activeStylePack = LarpStylePack.MAGNUS_CARLSEN,
            boardTheme = BoardTheme.OCEAN,
            selectedAvatarId = "ava_magnus",
            customMoveSoundPath = "x.mp3"
        )
        val free = prefs.gated(Wallet(), ownsAll = false)
        assertEquals(LarpStylePack.NONE, free.activeStylePack)
        assertEquals(BoardTheme.CLASSIC, free.boardTheme)
        assertEquals("", free.selectedAvatarId)
        assertEquals("", free.customMoveSoundPath)
        assertEquals(prefs, prefs.gated(Wallet(), ownsAll = true))
    }

    @Test
    fun packAvatarComesWithThePack() {
        val avatar = Shop.avatarById("ava_liem_pack")!!
        assertFalse(Wallet().ownsAvatar(avatar))
        assertTrue(Wallet(owned = setOf("pack_le_quang_liem")).ownsAvatar(avatar))
        assertTrue(Wallet().ownsAvatar(Shop.avatarById("ava_knight")!!))
    }

    @Test
    fun levelsAndRewards() {
        assertEquals(1, Level.of(99).level)
        assertEquals(2, Level.of(100).level)
        assertEquals(3, Level.of(225).level)
        val up = Wallet(xp = 90).apply(Reward(coins = 50, xp = 40))
        assertEquals(50 + Rewards.LEVEL_COINS, up.coins)
        assertEquals(Rewards.LEVEL_DIAMONDS, up.diamonds)
        assertEquals(50, Rewards.ladderWinCoins(500))
        assertEquals(200, Rewards.ladderWinCoins(2800))
        assertTrue(Rewards.online(-1, 0, 4).isEmpty)
    }

    @Test
    fun dailyGiftAndRankPayOnlyOnce() {
        val claimed = Wallet().claimDaily(10)!!
        assertNull(claimed.claimDaily(10))
        assertNotNull(claimed.claimDaily(11))
        val seen = Wallet().reachRank(7)
        assertEquals(0, seen.diamonds)
        val up = seen.reachRank(8)
        assertEquals(Rewards.RANK_DIAMONDS, up.diamonds)
        assertEquals(up, up.reachRank(7).reachRank(8))
    }
}
