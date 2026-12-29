package com.lamivpn.pro.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.lamivpn.pro.ui.theme.CyberBlue
import com.lamivpn.pro.ui.theme.DeepNavy
import com.lamivpn.pro.ui.theme.DeepPurple
import com.lamivpn.pro.ui.theme.ElectricViolet
import com.lamivpn.pro.ui.theme.MidnightBlue
import com.lamivpn.pro.ui.theme.RoyalIndigo
import com.lamivpn.pro.ui.theme.StatusConnectedGlow

@Composable
fun GradientBackground(
    modifier: Modifier = Modifier,
    isConnected: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(DeepNavy, MidnightBlue, RoyalIndigo, DeepPurple),
                    start = Offset(0f, 0f),
                    end = Offset(1100f, 2200f)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Top-left blue ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isConnected) StatusConnectedGlow else CyberBlue).copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.15f, h * 0.10f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.15f, h * 0.10f)
            )

            // Center-right purple ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricViolet.copy(alpha = 0.34f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.88f, h * 0.36f),
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = Offset(w * 0.88f, h * 0.36f)
            )

            // Bottom subtle indigo glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isConnected) Color(0xFF34D399) else Color(0xFF6D28D9)).copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.3f, h * 0.92f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.3f, h * 0.92f)
            )
        }
        content()
    }
}
