package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FreshWater

@Composable
fun WaterBottleView(
    currentMl: Int,
    targetMl: Int = 2000,
    modifier: Modifier = Modifier
) {
    val progressFraction = (currentMl.toFloat() / targetMl.toFloat()).coerceIn(0f, 1f)

    // Smooth filling animation
    val animatedFraction by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "waterFill"
    )

    // Bottle bounce scale on water change
    var isBouncing by remember { mutableStateOf(false) }
    LaunchedEffect(currentMl) {
        if (currentMl > 0) {
            isBouncing = true
            kotlinx.coroutines.delay(250)
            isBouncing = false
        }
    }

    val bottleScale by animateFloatAsState(
        targetValue = if (isBouncing) 1.08f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioHighBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounce"
    )

    Box(
        modifier = modifier
            .scale(bottleScale)
            .size(width = 130.dp, height = 220.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val capWidth = width * 0.35f
            val capHeight = height * 0.10f
            val bottleNeckWidth = width * 0.45f
            val bottleNeckHeight = height * 0.12f

            val bottleBodyTop = capHeight + bottleNeckHeight
            val bottleBodyWidth = width * 0.85f
            val bottleBodyHeight = height - bottleBodyTop - 10f
            val bottleLeft = (width - bottleBodyWidth) / 2f

            // Draw Bottle Cap
            drawRoundRect(
                color = Color(0xFF0284C7),
                topLeft = Offset((width - capWidth) / 2f, 2f),
                size = Size(capWidth, capHeight),
                cornerRadius = CornerRadius(8f, 8f)
            )

            // Draw Bottle Outline Path
            val bottlePath = Path().apply {
                // Top neck
                moveTo((width - bottleNeckWidth) / 2f, capHeight)
                lineTo((width + bottleNeckWidth) / 2f, capHeight)
                lineTo((width + bottleNeckWidth) / 2f, bottleBodyTop)
                // Expand to body
                lineTo(bottleLeft + bottleBodyWidth, bottleBodyTop)
                lineTo(bottleLeft + bottleBodyWidth, bottleBodyTop + bottleBodyHeight)
                // Bottom curve
                lineTo(bottleLeft, bottleBodyTop + bottleBodyHeight)
                lineTo(bottleLeft, bottleBodyTop)
                lineTo((width - bottleNeckWidth) / 2f, bottleBodyTop)
                close()
            }

            // Draw Bottle Glass Background (semi-transparent)
            drawPath(
                path = bottlePath,
                color = Color(0xFF0284C7).copy(alpha = 0.15f)
            )

            // Draw Liquid Fill
            val fillHeight = bottleBodyHeight * animatedFraction
            val fillTop = (bottleBodyTop + bottleBodyHeight) - fillHeight

            if (fillHeight > 0) {
                val fillPath = Path().apply {
                    moveTo(bottleLeft + 4f, fillTop)
                    lineTo(bottleLeft + bottleBodyWidth - 4f, fillTop)
                    lineTo(bottleLeft + bottleBodyWidth - 4f, bottleBodyTop + bottleBodyHeight - 4f)
                    lineTo(bottleLeft + 4f, bottleBodyTop + bottleBodyHeight - 4f)
                    close()
                }

                drawPath(
                    path = fillPath,
                    color = FreshWater
                )
            }

            // Draw Glass Outline Stroke
            drawPath(
                path = bottlePath,
                color = FreshWater,
                style = Stroke(width = 6f)
            )

            // Draw Measurement Marks
            for (i in 1..3) {
                val y = bottleBodyTop + (bottleBodyHeight * (i / 4f))
                drawLine(
                    color = Color.White.copy(alpha = 0.5f),
                    start = Offset(bottleLeft + bottleBodyWidth - 20f, y),
                    end = Offset(bottleLeft + bottleBodyWidth - 5f, y),
                    strokeWidth = 3f
                )
            }
        }

        // Center Percentage overlay
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .offset(y = 12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.4f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "${(progressFraction * 100).toInt()}%",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = "%.2f L".format(currentMl / 1000.0),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = FreshWater
            )
        }
    }
}
