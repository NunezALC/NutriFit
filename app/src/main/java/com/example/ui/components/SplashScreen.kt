package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FreshEmerald
import com.example.ui.theme.FreshLime
import com.example.ui.theme.FreshOrange

@Composable
fun SplashScreenAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_clean")

    // Basket subtle pulse animation
    val basketScale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "basketScale"
    )

    // Falling item 1 progress (0.0 to 1.0)
    val progress1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "item1_prog"
    )

    // Falling item 2 progress
    val progress2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, delayMillis = 400, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "item2_prog"
    )

    // Falling item 3 progress
    val progress3 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, delayMillis = 800, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "item3_prog"
    )

    // Background gradient adapting to theme colors
    val bgColors = listOf(
        MaterialTheme.colorScheme.background,
        MaterialTheme.colorScheme.surface,
        MaterialTheme.colorScheme.background
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(bgColors)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background subtle glow aura
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                        .background(FreshEmerald.copy(alpha = 0.12f))
                )

                // Item 1: Left item dropping directly into basket
                val y1 = -105f + progress1 * 100f
                val alpha1 = when {
                    progress1 < 0.15f -> progress1 / 0.15f
                    progress1 > 0.70f -> (1f - progress1) / 0.30f
                    else -> 1f
                }.coerceIn(0f, 1f)
                val scale1 = if (progress1 > 0.70f) (1f - (progress1 - 0.70f) * 1.5f).coerceAtLeast(0.4f) else 1f

                Icon(
                    imageVector = Icons.Default.Egg,
                    contentDescription = null,
                    tint = FreshOrange,
                    modifier = Modifier
                        .size(24.dp)
                        .offset(x = (-14).dp, y = y1.dp)
                        .scale(scale1)
                        .alpha(alpha1)
                )

                // Item 2: Center item dropping directly into basket
                val y2 = -105f + progress2 * 100f
                val alpha2 = when {
                    progress2 < 0.15f -> progress2 / 0.15f
                    progress2 > 0.70f -> (1f - progress2) / 0.30f
                    else -> 1f
                }.coerceIn(0f, 1f)
                val scale2 = if (progress2 > 0.70f) (1f - (progress2 - 0.70f) * 1.5f).coerceAtLeast(0.4f) else 1f

                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = null,
                    tint = FreshLime,
                    modifier = Modifier
                        .size(26.dp)
                        .offset(x = 0.dp, y = y2.dp)
                        .scale(scale2)
                        .alpha(alpha2)
                )

                // Item 3: Right item dropping directly into basket
                val y3 = -105f + progress3 * 100f
                val alpha3 = when {
                    progress3 < 0.15f -> progress3 / 0.15f
                    progress3 > 0.70f -> (1f - progress3) / 0.30f
                    else -> 1f
                }.coerceIn(0f, 1f)
                val scale3 = if (progress3 > 0.70f) (1f - (progress3 - 0.70f) * 1.5f).coerceAtLeast(0.4f) else 1f

                Icon(
                    imageVector = Icons.Default.LocalGroceryStore,
                    contentDescription = null,
                    tint = FreshEmerald,
                    modifier = Modifier
                        .size(24.dp)
                        .offset(x = 14.dp, y = y3.dp)
                        .scale(scale3)
                        .alpha(alpha3)
                )

                // Central Basket Container
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .scale(basketScale)
                        .clip(CircleShape)
                        .background(FreshEmerald.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingBasket,
                        contentDescription = "Cesta NutriFeira",
                        tint = FreshEmerald,
                        modifier = Modifier.size(60.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "NutriFeira Fit",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Alimentação Saudável & Feira Inteligente",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
            )

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(FreshEmerald)
                    )
                    Text(
                        text = "Preparando seu plano de nutrição...",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
