package com.example

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performClick
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class StartupCrashProbeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `MainActivity self-initializes Firebase without crashing`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        assertTrue(FirebaseApp.getApps(activity).isNotEmpty())
        controller.pause().stop().destroy()
    }

    @Test
    fun `render full LarpChessApp and navigate main tabs`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        controller.pause().stop().destroy()
        composeRule.setContent {
            LarpChessApp()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("season_menu").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_store").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shop_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_playhub").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("season_menu").assertDoesNotExist()
    }
}
