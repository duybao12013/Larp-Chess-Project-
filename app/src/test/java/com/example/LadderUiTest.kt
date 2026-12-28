package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.chess.CoachMood
import com.example.chess.CoachPack
import com.example.ui.components.RankUpOverlay
import com.example.ui.screens.CoachPickerContent
import com.example.ui.screens.LadderScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xhdpi")
class LadderUiTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun ladder(onPlay: (String) -> Unit) = rule.setContent {
        LadderScreen(
            isVi = true, elo = 900, beaten = setOf("level_7"), playerName = "Larp", avatarB64 = "",
            leaderboardPlace = "#1", coachId = CoachPack.DEFAULT_ID, onSelectCoach = {}, onPlay = onPlay,
            onOpenLeaderboard = {}, onOpenProgress = {}, onBack = {}
        )
    }

    @Test
    fun `ladder shows tiers and starts a game`() {
        var played: String? = null
        ladder { played = it }
        rule.onNodeWithTag("tier_2800").performClick()
        rule.onNodeWithTag("play_ladder_button").assertIsDisplayed().performClick()
        rule.waitForIdle()
        assert(played != null)
        rule.onNodeWithTag("ladder_coach_button").performClick()
        rule.onNodeWithTag("coach_command").assertIsDisplayed()
    }

    @Test
    fun `coach picker selects a coach`() {
        var picked: String? = null
        rule.setContent { CoachPickerContent(CoachPack.DEFAULT_ID, true, { picked = it }, {}) }
        rule.onNodeWithTag("coach_pack_magnus").performClick()
        rule.waitForIdle()
        assertEquals("pack_magnus", picked)
    }

    @Test
    fun `rank up overlay renders for every rank`() {
        var dismissed = false
        var elo = androidx.compose.runtime.mutableIntStateOf(100)
        rule.setContent { RankUpOverlay(elo.intValue, true) { dismissed = true } }
        for (value in 100..3000 step 100) {
            elo.intValue = value
            rule.waitForIdle()
        }
        rule.onNodeWithText("THĂNG HẠNG!").assertExists()
        rule.onNodeWithTag("rank_up_continue").performClick()
        rule.waitForIdle()
        assert(dismissed)
    }

    @Test
    fun `coach pack has twenty coaches and slash commands`() {
        assertEquals(20, CoachPack.coaches.size)
        assertEquals("pack_magnus", CoachPack.fromCommand("/coach magnus")?.id)
        assertEquals("pack_giri", CoachPack.fromCommand("Anish Giri")?.id)
        assertNull(CoachPack.fromCommand("/coach nobody"))
        assertEquals("Excellent calculation!", CoachPack.line(CoachMood.BRILLIANT, false))
    }
}
