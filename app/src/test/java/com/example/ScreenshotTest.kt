package com.example

import android.graphics.Bitmap
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.data.AppLanguage
import com.example.data.PublicProfile
import com.example.ui.screens.LadderScreen
import com.example.ui.screens.PlayHubScreen
import com.example.ui.screens.SocialScreen
import com.example.ui.stringsFor
import com.example.ui.theme.LarpChessTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xhdpi")
class ScreenshotTest {
    init {
        // Without this Robolectric cannot capture Compose content.
        System.setProperty("robolectric.pixelCopyRenderMode", "hardware")
    }

    @get:Rule
    val rule = createComposeRule()

    private val strings = stringsFor(AppLanguage.VIETNAMESE)

    private fun show(content: @Composable () -> Unit) = rule.setContent {
        LarpChessTheme { Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { content() } }
    }

    private fun save(name: String) {
        rule.waitForIdle()
        val dir = File("build/screens").apply { mkdirs() }
        val bitmap = rule.onAllNodes(isRoot())[0].captureToImage().asAndroidBitmap()
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun playHub() {
        show {
            PlayHubScreen(
                strings = strings, isSignedIn = true, selectedBotId = "level_6", onSelectBotId = {},
                openMatches = emptyList(), myMatches = emptyList(), currentUid = "me", elo = 2740,
                onStartAiGame = { _, _, _, _ -> }, onStartPassAndPlay = { _, _ -> }, onOpenLadder = {},
                onCreateOnlineMatch = { _, _ -> }, onJoinMatchByCode = { _, _ -> }, onJoinMatchById = { _, _ -> },
                onOpenExistingMatch = {}, onRequireSignIn = {}, onShowMessage = {}
            )
        }
        save("play")
        rule.onNodeWithTag("choose_bot_button").performClick()
        rule.waitForIdle()
    }

    @Test
    fun ladder() {
        show { LadderScreen(isVi = true, elo = 900, beaten = setOf("level_7"), onPlay = {}, onBack = {}) }
        save("ladder")
    }

    @Test
    fun ranking() {
        val players = listOf(
            PublicProfile(userId = "a", username = "Larp", rapidRating = 2740, caption = "Brilliant cuz I said so", proBadge = true),
            PublicProfile(userId = "b", username = "duybao", rapidRating = 1650, wins = 12, losses = 5),
            PublicProfile(userId = "c", username = "newbie", rapidRating = 420)
        )
        show {
            SocialScreen(
                strings = strings, isSignedIn = true, currentUid = "b", leaderboard = players,
                loadProfile = { players[1] }, onRequireSignIn = {}
            )
        }
        rule.mainClock.autoAdvance = false
        rule.mainClock.advanceTimeByFrame()
        rule.onNodeWithTag("social_tab_2").performClick()
        rule.mainClock.advanceTimeBy(600)
        val dir = File("build/screens").apply { mkdirs() }
        val bitmap = rule.onAllNodes(isRoot())[0].captureToImage().asAndroidBitmap()
        File(dir, "ranking.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
