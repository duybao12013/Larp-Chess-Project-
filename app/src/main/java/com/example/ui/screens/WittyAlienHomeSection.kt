package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppPreferences
import com.example.data.GlobalTrialConfig
import com.example.data.UserProfile
import com.example.ui.LarpStrings
import com.example.ui.components.CustomOrDefaultLogo
import com.example.ui.components.GlobalTrialBanner
import com.example.ui.components.PlayerRankBadges

private val AlienBg = Color(0xFF0A0614)
private val AlienSurface = Color(0xFF150E26)
private val AlienPurple = Color(0xFF9B4DFF)
private val AlienPurpleDark = Color(0xFF5D21B5)
private val AlienGreen = Color(0xFF8DFF3B)

/**
 * Custom cosmic neon-green/purple Home Menu shown when Witty Aliens Mode is active,
 * matching the uploaded Witty Aliens LarpChess mockup layout.
 */
@Composable
internal fun WittyAlienHomeScreen(
    strings: LarpStrings,
    prefs: AppPreferences,
    cloudProfile: UserProfile?,
    globalTrial: GlobalTrialConfig?,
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
    onOpenStats: () -> Unit
) {
    val displayName = cloudProfile?.username?.takeIf { it.isNotBlank() } ?: prefs.guestUsername
    val rapid = cloudProfile?.rapidRating?.toInt() ?: prefs.guestRapid
    val rankTitle = cloudProfile?.rankTitle ?: ""
    val hasBeatenAdmin = cloudProfile?.hasBeatenAdmin ?: false

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AlienBg)
            .testTag("witty_alien_home_screen"),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Brand Header matching Witty Aliens mockup
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CustomOrDefaultLogo(
                    customIconPath = prefs.customIconPath,
                    fallbackRes = R.drawable.larp_board_badge,
                    contentDescription = "LarpChess logo",
                    size = 34.dp,
                    circular = prefs.customIconPath.isNotBlank(),
                    borderColor = AlienGreen
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                            append("Larp")
                        }
                        withStyle(SpanStyle(color = AlienGreen, fontWeight = FontWeight.ExtraBold)) {
                            append("Chess")
                        }
                        withStyle(SpanStyle(color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)) {
                            append(".com")
                        }
                    },
                    fontSize = 23.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("home_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search players",
                        tint = AlienPurple.copy(alpha = 0.95f)
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("home_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = strings.settings,
                        tint = AlienPurple.copy(alpha = 0.95f)
                    )
                }
            }
        }

        // Cosmic Hero Art Banner (Alien + UFO beam + "Think Beyond Chess...")
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(232.dp)
                    .clickable(onClick = onPlayNow)
            ) {
                Image(
                    painter = painterResource(R.drawable.witty_hero_banner),
                    contentDescription = "Witty Aliens Hero",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Soft top/bottom fade into obsidian purple
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .align(Alignment.TopCenter)
                        .background(Brush.verticalGradient(listOf(AlienBg, Color.Transparent)))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .align(Alignment.BottomCenter)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, AlienBg)))
                )
            }
        }

        // Global Free Trial Banner (when active)
        if (globalTrial != null && globalTrial.isActive()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    GlobalTrialBanner(
                        trial = globalTrial,
                        isVi = strings.isVi,
                        onClick = onOpenStore
                    )
                }
            }
        }

        // Cosmic Account / Sign-in Strip with Neon Green Alien Avatar
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = AlienSurface,
                border = BorderStroke(1.2.dp, AlienPurple.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { if (isSignedIn) onProfileClick() else onSignInClick() }
                    .testTag("home_account_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.witty_alien_head_green),
                        contentDescription = displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .border(2.dp, AlienPurple, CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isSignedIn) "@$displayName" else strings.guest,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1
                        )
                        if (isSignedIn) {
                            PlayerRankBadges(
                                elo = rapid,
                                rankTitle = rankTitle,
                                hasBeatenAdmin = hasBeatenAdmin,
                                isAdminBadge = isAdmin
                            )
                        } else {
                            Text(
                                text = if (strings.isVi) "Đăng nhập để lưu Elo & thứ hạng!" else "Sign in to track your progress!",
                                color = Color.White.copy(alpha = 0.68f),
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AlienBg.copy(alpha = 0.7f),
                        border = BorderStroke(1.2.dp, AlienPurple),
                        modifier = Modifier
                            .clickable { if (isSignedIn) onProfileClick() else onSignInClick() }
                            .testTag("home_signin_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isSignedIn) strings.profile else strings.signIn,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Neon Green / Purple "Play Now" Banner with Glowing White King
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF10200F),
                border = BorderStroke(1.5.dp, AlienGreen.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(104.dp)
                    .clickable(onClick = onPlayNow)
                    .testTag("hero_cta_button")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0f to Color(0xFF0A1609),
                                    0.45f to Color(0xFF193C10),
                                    0.78f to Color(0xFF281748),
                                    1f to Color(0xFF3A1A6C)
                                )
                            )
                    )
                    Image(
                        painter = painterResource(R.drawable.witty_play_king_left),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxHeight()
                            .width(142.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxHeight()
                            .width(156.dp)
                            .background(
                                Brush.horizontalGradient(
                                    0.65f to Color.Transparent,
                                    1f to Color(0xFF193C10)
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxWidth(0.68f)
                            .padding(end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = if (strings.isVi) "Chơi ngay" else "Play Now",
                            color = Color.White,
                            fontSize = 31.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic
                        )
                        Spacer(Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        // 4 Cosmic Quick-Action Tiles (Puzzles, Analysis, Lessons, Store)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AlienActionTile(
                    icon = Icons.Rounded.Extension,
                    label = strings.puzzles,
                    glowColor = AlienPurple,
                    iconTint = AlienPurple.copy(alpha = 0.95f),
                    onClick = onOpenPuzzles,
                    modifier = Modifier.weight(1f).testTag("tile_puzzles")
                )
                AlienActionTile(
                    icon = Icons.Rounded.Search,
                    label = strings.analysis,
                    glowColor = AlienGreen,
                    iconTint = Color.White,
                    onClick = onOpenAnalysis,
                    modifier = Modifier.weight(1f).testTag("tile_analysis")
                )
                AlienActionTile(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    label = strings.lessons,
                    glowColor = AlienPurple,
                    iconTint = AlienPurple.copy(alpha = 0.95f),
                    onClick = onOpenLessons,
                    modifier = Modifier.weight(1f).testTag("tile_lessons")
                )
                AlienActionTile(
                    icon = Icons.Rounded.ShoppingCart,
                    label = strings.store,
                    glowColor = AlienGreen,
                    iconTint = Color.White,
                    onClick = onOpenStore,
                    modifier = Modifier.weight(1f).testTag("tile_store")
                )
            }
        }

        // Continue Playing — Witty Aliens Mode Card
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.continuePlaying,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenStats)
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.seeAll, color = AlienPurple, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.width(3.dp))
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = AlienPurple,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AlienSurface,
                    border = BorderStroke(1.dp, AlienPurple.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onPlayNow)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.witty_continue_thumb),
                            contentDescription = "Witty Aliens Mode",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(138.dp)
                                .height(86.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, AlienGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = if (strings.isVi) "Chế độ Witty Aliens" else "Witty Aliens Mode",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = if (strings.isVi) "Trải nghiệm cờ vua ngoài hành tinh!" else "Play the alien chess experience!",
                                color = Color.White.copy(alpha = 0.68f),
                                fontSize = 11.5.sp,
                                maxLines = 1
                            )
                            Button(
                                onClick = onPlayNow,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AlienPurpleDark, contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .testTag("witty_resume_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (strings.isVi) "Tiếp tục" else "Resume", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        // Cosmic Footer Art Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .height(112.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, AlienGreen.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onPlayNow)
            ) {
                Image(
                    painter = painterResource(R.drawable.witty_footer_banner),
                    contentDescription = "Witty Aliens Chess",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun AlienActionTile(
    icon: ImageVector,
    label: String,
    glowColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AlienSurface,
        border = BorderStroke(1.2.dp, glowColor.copy(alpha = 0.55f)),
        modifier = modifier
            .height(94.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(glowColor.copy(alpha = 0.22f), Color.Transparent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(30.dp))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AlienBg.copy(alpha = 0.55f))
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = glowColor,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}
