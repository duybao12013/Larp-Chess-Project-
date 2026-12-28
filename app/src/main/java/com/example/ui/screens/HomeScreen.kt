package com.example.ui.screens

import com.example.ui.components.PackEnterEffect
import androidx.compose.runtime.Composable
import com.example.data.AppPreferences
import com.example.data.UserProfile
import com.example.ui.LarpStrings

@Composable
fun HomeScreen(
    strings: LarpStrings,
    prefs: AppPreferences,
    cloudProfile: UserProfile?,
    isSignedIn: Boolean,
    isAdmin: Boolean,
    onPlayNow: () -> Unit,
    onSignInClick: () -> Unit,
    onProfileClick: () -> Unit,
    onOpenPuzzles: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onOpenLessons: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStats: () -> Unit,
    onUiSound: () -> Unit = {}
) {
    val activePack = prefs.activeStylePack
    fun withSound(action: () -> Unit): () -> Unit = {
        onUiSound()
        action()
    }
    if (activePack == com.example.data.LarpStylePack.WITTY_ALIEN) {
        PackEnterEffect(activePack) {
            WittyAlienHomeScreen(
                strings = strings,
                prefs = prefs,
                cloudProfile = cloudProfile,
                isSignedIn = isSignedIn,
                isAdmin = isAdmin,
                onPlayNow = withSound(onPlayNow),
                onSignInClick = withSound(onSignInClick),
                onProfileClick = withSound(onProfileClick),
                onOpenPuzzles = withSound(onOpenPuzzles),
                onOpenAnalysis = withSound(onOpenAnalysis),
                onOpenLessons = withSound(onOpenLessons),
                onOpenStore = withSound(onOpenStore),
                onOpenSearch = withSound(onOpenSearch),
                onOpenSettings = withSound(onOpenSettings),
                onOpenStats = withSound(onOpenStats)
            )
        }
        return
    }
    val creatorSpec = creatorHomeSpecFor(activePack)
    if (creatorSpec != null) {
        CreatorThemedHomeScreen(
            spec = creatorSpec,
            strings = strings,
            prefs = prefs,
            cloudProfile = cloudProfile,
            isSignedIn = isSignedIn,
            isAdmin = isAdmin,
            onPlayNow = withSound(onPlayNow),
            onSignInClick = withSound(onSignInClick),
            onProfileClick = withSound(onProfileClick),
            onOpenPuzzles = withSound(onOpenPuzzles),
            onOpenAnalysis = withSound(onOpenAnalysis),
            onOpenLessons = withSound(onOpenLessons),
            onOpenStore = withSound(onOpenStore),
            onOpenSearch = withSound(onOpenSearch),
            onOpenSettings = withSound(onOpenSettings),
            onOpenStats = withSound(onOpenStats)
        )
        return
    }
}
