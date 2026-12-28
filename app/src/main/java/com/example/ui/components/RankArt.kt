package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.example.R
import com.example.chess.EloRank

/** Colour and particle sprites that belong to a rank. */
data class RankStyle(
    val color: Color,
    @param:DrawableRes val wings: Int,
    @param:DrawableRes val beam: Int,
    @param:DrawableRes val ring: Int
)

fun rankStyle(rank: EloRank): RankStyle = when (rank.level) {
    in 1..10 -> RankStyle(Color(0xFFB9BED6), R.drawable.fx_wing_silver, R.drawable.fx_beam_silver, R.drawable.fx_ring_silver)
    in 11..13 -> RankStyle(Color(0xFF3B8CFF), R.drawable.fx_wing_blue, R.drawable.fx_beam_blue, R.drawable.fx_ring_blue)
    in 14..16 -> RankStyle(Color(0xFFA855F7), R.drawable.fx_wing_purple, R.drawable.fx_beam_purple, R.drawable.fx_ring_purple)
    17, 18 -> RankStyle(Color(0xFF38BDF8), R.drawable.fx_wing_blue, R.drawable.fx_beam_star, R.drawable.fx_ring_blue)
    23 -> RankStyle(Color(0xFFEC4899), R.drawable.fx_wing_pink, R.drawable.fx_beam_pink, R.drawable.fx_ring_purple)
    in 19..26 -> RankStyle(Color(0xFFFF6A3D), R.drawable.fx_wing_red, R.drawable.fx_beam_red, R.drawable.fx_ring_gold)
    28 -> RankStyle(Color(0xFFC77DFF), R.drawable.fx_wing_gold, R.drawable.fx_beam_violet, R.drawable.fx_ring_swirl)
    else -> RankStyle(Color(0xFFFFC53D), R.drawable.fx_wing_gold, R.drawable.fx_beam_gold, R.drawable.fx_ring_swirl)
}

/** Winged emblem art for the ranks that have one. */
@DrawableRes
fun rankEmblemRes(rank: EloRank): Int? = when (rank.code) {
    "KN" -> R.drawable.emb_kn
    "AD" -> R.drawable.emb_ad
    "CH" -> R.drawable.emb_ch
    "MS" -> R.drawable.emb_ms
    "WGM" -> R.drawable.emb_wgm
    "GM" -> R.drawable.emb_gmgold
    "SGM" -> R.drawable.emb_sgm
    else -> null
}

/** Emblem [width] wide; ranks without their own art get wings behind the rank icon. */
@Composable
fun RankEmblem(rank: EloRank, width: Dp, modifier: Modifier = Modifier) {
    val emblem = rankEmblemRes(rank)
    Box(modifier.size(width, width * 0.66f), contentAlignment = Alignment.Center) {
        if (emblem != null) {
            Image(painterResource(emblem), contentDescription = rank.label, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
        } else {
            Image(painterResource(rankStyle(rank).wings), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth())
            Image(painterResource(rank.iconRes), contentDescription = rank.label, modifier = Modifier.size(width * 0.5f))
        }
    }
}
