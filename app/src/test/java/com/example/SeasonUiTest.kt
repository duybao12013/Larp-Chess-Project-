package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.data.AppPreferences
import com.example.data.Wallet
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xhdpi")
class SeasonUiTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun still() {
        // The screens animate forever, so the clock is stepped by hand.
        rule.mainClock.autoAdvance = false
    }

    @Test
    fun menuShowsTilesAndOpensShop() {
        var shop = false
        still()
        rule.setContent {
            SeasonMenuScreen(
                isVi = true, name = "Duy", avatarRes = null, signedIn = false, elo = 700,
                stats = SeasonMenuStats(1, 2, 1), wallet = Wallet(coins = 10), dailyReady = true, liemTheme = false,
                actions = SeasonMenuActions({}, {}, { shop = true }, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
            )
        }
        rule.mainClock.advanceTimeBy(2000)
        rule.onNodeWithTag("tile_shop").performClick()
        rule.mainClock.advanceTimeBy(500)
        assertTrue(shop)
    }

    @Test
    fun shopTabsAndAvatarPickerRender() {
        still()
        rule.setContent {
            ShopScreen(
                isVi = false, prefs = AppPreferences(), wallet = Wallet(), ownsAll = false,
                actions = ShopActions({}, {}, {}, {}, {}, {}, {}, {}, {}, {})
            )
        }
        rule.mainClock.advanceTimeBy(1000)
        rule.onNodeWithTag("shop_pack_witty_alien").assertExists()
        for (tab in 1..3) {
            rule.onNodeWithTag("shop_tab_$tab").performClick()
            rule.mainClock.advanceTimeBy(1000)
        }
        rule.onNodeWithTag("earn_play_ladder").assertExists()
    }

    @Test
    fun avatarPickerConfirmsAFreeAvatar() {
        var picked = ""
        still()
        rule.setContent {
            AvatarScreen(false, Wallet(), false, "", onConfirm = { picked = it.id }, onMore = {}, onBack = {})
        }
        rule.mainClock.advanceTimeBy(1000)
        rule.onNodeWithTag("pick_ava_knight").performClick()
        rule.mainClock.advanceTimeBy(500)
        rule.onNodeWithTag("avatar_confirm").performClick()
        rule.mainClock.advanceTimeBy(500)
        assertEquals("ava_knight", picked)
    }
}
