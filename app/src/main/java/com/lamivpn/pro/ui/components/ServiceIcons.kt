package com.lamivpn.pro.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Crisp custom vector icon for YouTube.
 */
@Composable
fun YouTubeBadge(size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(6.dp, CircleShape, ambientColor = Color(0xFFFF0033), spotColor = Color(0xFFFF0033))
            .clip(CircleShape)
            .background(Color(0xFF14081A))
            .border(1.dp, Color(0x55FF3355), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.2f)) {
            val w = this.size.width
            val h = this.size.height
            val pillH = h * 0.72f
            val top = (h - pillH) / 2f

            drawRoundRect(
                color = Color(0xFFFF0033),
                topLeft = Offset(0f, top),
                size = Size(w, pillH),
                cornerRadius = CornerRadius(pillH * 0.26f, pillH * 0.26f)
            )
            val playPath = Path().apply {
                moveTo(w * 0.41f, top + pillH * 0.26f)
                lineTo(w * 0.67f, top + pillH * 0.50f)
                lineTo(w * 0.41f, top + pillH * 0.74f)
                close()
            }
            drawPath(playPath, color = Color.White)
        }
    }
}

/**
 * Crisp custom vector icon for TikTok (neon cyan/magenta offset note).
 */
@Composable
fun TikTokBadge(size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(6.dp, CircleShape, ambientColor = Color(0xFF25F4EE), spotColor = Color(0xFFFE2C55))
            .clip(CircleShape)
            .background(Color(0xFF0A0E1A))
            .border(1.dp, Color(0x44FFFFFF), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.22f)) {
            val w = this.size.width
            val h = this.size.height

            fun drawNote(dx: Float, dy: Float, color: Color) {
                val stemX = w * 0.55f + dx
                val strokeW = w * 0.14f
                // Vertical stem
                drawLine(
                    color = color,
                    start = Offset(stemX, h * 0.15f + dy),
                    end = Offset(stemX, h * 0.69f + dy),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
                // Bottom curve loop
                drawArc(
                    color = color,
                    startAngle = 0f,
                    sweepAngle = 265f,
                    useCenter = false,
                    topLeft = Offset(w * 0.17f + dx, h * 0.50f + dy),
                    size = Size(w * 0.38f, h * 0.38f),
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                // Top flag curve
                drawArc(
                    color = color,
                    startAngle = 95f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(stemX, -h * 0.03f + dy),
                    size = Size(w * 0.36f, h * 0.36f),
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            }

            drawNote(dx = -w * 0.04f, dy = -h * 0.025f, color = Color(0xFF25F4EE))
            drawNote(dx = w * 0.04f, dy = h * 0.025f, color = Color(0xFFFE2C55))
            drawNote(dx = 0f, dy = 0f, color = Color.White)
        }
    }
}

/**
 * Crisp custom vector icon for Google ('G' multicolor emblem).
 */
@Composable
fun GoogleBadge(size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(6.dp, CircleShape, ambientColor = Color(0xFF4285F4), spotColor = Color(0xFF4285F4))
            .clip(CircleShape)
            .background(Color.White)
            .border(1.dp, Color(0x44FFFFFF), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.22f)) {
            val stroke = this.size.minDimension * 0.24f
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(inset, inset)

            // Red top arc
            drawArc(
                color = Color(0xFFEA4335),
                startAngle = -140f,
                sweepAngle = 98f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            // Yellow left arc
            drawArc(
                color = Color(0xFFFBBC05),
                startAngle = 140f,
                sweepAngle = 82f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            // Green bottom arc
            drawArc(
                color = Color(0xFF34A853),
                startAngle = 42f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            // Blue right arc
            drawArc(
                color = Color(0xFF4285F4),
                startAngle = -6f,
                sweepAngle = 50f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            // Blue horizontal bar
            drawRoundRect(
                color = Color(0xFF4285F4),
                topLeft = Offset(this.size.width * 0.49f, this.size.height * 0.5f - stroke * 0.46f),
                size = Size(this.size.width * 0.48f, stroke * 0.92f),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }
}
