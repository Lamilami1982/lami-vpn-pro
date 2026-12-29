package com.lamivpn.pro.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws crisp vector country flags so they render identically on all Android versions
 * without relying on emoji font support.
 */
@Composable
fun CountryFlag(
    countryCode: String,
    width: Dp = 42.dp,
    height: Dp = 29.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(6.dp)
    Canvas(
        modifier = modifier
            .size(width = width, height = height)
            .clip(shape)
            .border(0.8.dp, Color(0x40FFFFFF), shape)
    ) {
        val w = size.width
        val h = size.height
        when (countryCode.uppercase()) {
            "MA" -> {
                // Morocco: red background + green pentagram star
                drawRect(Color(0xFFC1272D))
                val cx = w / 2f
                val cy = h / 2f
                val r = h * 0.28f
                val pts = (0 until 5).map { i ->
                    val angle = (-90.0 + i * 72.0) * PI / 180.0
                    Offset(
                        cx + (r * cos(angle)).toFloat(),
                        cy + (r * sin(angle)).toFloat()
                    )
                }
                val star = Path().apply {
                    moveTo(pts[0].x, pts[0].y)
                    lineTo(pts[2].x, pts[2].y)
                    lineTo(pts[4].x, pts[4].y)
                    lineTo(pts[1].x, pts[1].y)
                    lineTo(pts[3].x, pts[3].y)
                    close()
                }
                drawPath(star, color = Color(0xFF006233), style = Stroke(width = h * 0.065f))
            }

            "FR" -> {
                // France: vertical blue, white, red
                drawRect(Color(0xFF002395), Offset(0f, 0f), Size(w / 3f, h))
                drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, h))
                drawRect(Color(0xFFED2939), Offset(2f * w / 3f, 0f), Size(w / 3f, h))
            }

            "DE" -> {
                // Germany: horizontal black, red, gold
                drawRect(Color(0xFF111111), Offset(0f, 0f), Size(w, h / 3f))
                drawRect(Color(0xFFDD0000), Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFFFFCE00), Offset(0f, 2f * h / 3f), Size(w, h / 3f))
            }

            "NL" -> {
                // Netherlands: horizontal red, white, blue
                drawRect(Color(0xFFAE1C28), Offset(0f, 0f), Size(w, h / 3f))
                drawRect(Color.White, Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFF21468B), Offset(0f, 2f * h / 3f), Size(w, h / 3f))
            }

            "US" -> {
                // United States: stripes + blue canton with stars
                val stripeH = h / 7f
                for (i in 0 until 7) {
                    val color = if (i % 2 == 0) Color(0xFFB22234) else Color.White
                    drawRect(color, Offset(0f, i * stripeH), Size(w, stripeH + 0.5f))
                }
                drawRect(Color(0xFF3C3B6E), Offset(0f, 0f), Size(w * 0.44f, stripeH * 4f))
                val cols = 4
                val rows = 3
                val dx = (w * 0.44f) / (cols + 1)
                val dy = (stripeH * 4f) / (rows + 1)
                for (r in 1..rows) {
                    for (c in 1..cols) {
                        drawCircle(
                            color = Color.White,
                            radius = h * 0.032f,
                            center = Offset(c * dx, r * dy)
                        )
                    }
                }
            }

            "GB" -> {
                // United Kingdom: simplified Union Jack
                drawRect(Color(0xFF012169))
                val diagW = h * 0.22f
                drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = diagW)
                drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = diagW)
                drawLine(Color(0xFFC8102E), Offset(0f, 0f), Offset(w, h), strokeWidth = diagW * 0.45f)
                drawLine(Color(0xFFC8102E), Offset(w, 0f), Offset(0f, h), strokeWidth = diagW * 0.45f)
                drawRect(Color.White, Offset(0f, h * 0.36f), Size(w, h * 0.28f))
                drawRect(Color.White, Offset(w * 0.40f, 0f), Size(w * 0.20f, h))
                drawRect(Color(0xFFC8102E), Offset(0f, h * 0.42f), Size(w, h * 0.16f))
                drawRect(Color(0xFFC8102E), Offset(w * 0.44f, 0f), Size(w * 0.12f, h))
            }

            else -> {
                drawRect(Color(0xFF334155))
            }
        }
    }
}
