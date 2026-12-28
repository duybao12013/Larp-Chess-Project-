package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Currency

object SeasonColors {
    val Gold = Color(0xFFF2C14E)
    val GoldLight = Color(0xFFFFE08A)
    val Night = Color(0xFF07060A)
    val Panel = Color(0xFF14100C)
    val Violet = Color(0xFF9B4DFF)
}

/** Gold dust drifting upwards behind the season screens. */
@Composable
fun GoldDust(modifier: Modifier = Modifier, color: Color = SeasonColors.Gold) {
    val t by rememberInfiniteTransition(label = "dust").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Restart),
        label = "dustT"
    )
    Canvas(modifier.fillMaxSize()) {
        for (i in 0 until 36) {
            // Fixed pseudo-random lanes; the speed is a whole number so the loop has no jump.
            val x = (i * 0.6180339f) % 1f
            val y = 1f - ((i * 0.3819660f + t * (1 + i % 3)) % 1f)
            val glow = 0.15f + 0.35f * (1f - y)
            drawCircle(color.copy(alpha = glow), radius = (1 + i % 4) * 1.2f * density, center = Offset(x * size.width, y * size.height))
        }
    }
}

@Composable
fun CurrencyIcon(currency: Currency, size: Dp = 18.dp) {
    Image(
        painterResource(if (currency == Currency.COINS) R.drawable.ic_coin else R.drawable.ic_diamond),
        contentDescription = if (currency == Currency.COINS) "coins" else "diamonds",
        modifier = Modifier.size(size)
    )
}

@Composable
fun CurrencyPill(currency: Currency, amount: Int, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xCC0E0B08))
            .border(1.dp, SeasonColors.Gold.copy(alpha = 0.55f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("pill_${currency.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CurrencyIcon(currency)
        Spacer(Modifier.width(5.dp))
        Text("%,d".format(amount), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("  +", color = SeasonColors.Gold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
    }
}

/** Price with its currency icon, striking through the regular price during a discount. */
@Composable
fun PriceTag(currency: Currency, price: Int, regular: Int = price, fontSize: Int = 14) {
    Box {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            CurrencyIcon(currency, (fontSize + 3).dp)
            Text("%,d".format(price), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = fontSize.sp)
            if (regular > price) {
                Text(
                    "%,d".format(regular),
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = (fontSize - 2).sp,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                )
            }
        }
    }
}
