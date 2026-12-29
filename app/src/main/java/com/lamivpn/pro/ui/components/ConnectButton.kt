package com.lamivpn.pro.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamivpn.pro.data.ConnectionState
import com.lamivpn.pro.ui.theme.CyberBlue
import com.lamivpn.pro.ui.theme.ElectricViolet
import com.lamivpn.pro.ui.theme.GoldDeep
import com.lamivpn.pro.ui.theme.GoldLight
import com.lamivpn.pro.ui.theme.GoldPrimary
import com.lamivpn.pro.ui.theme.StatusConnected
import com.lamivpn.pro.ui.theme.StatusConnecting
import com.lamivpn.pro.ui.theme.TextPrimary

/**
 * Big round central Connect button featuring a golden key icon and state rings.
 */
@Composable
fun ConnectButton(
    connectionState: ConnectionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = tween(120),
        label = "btn_press"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "connect_btn_anim")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin_ring"
    )

    val accentColor by animateColorAsState(
        targetValue = when (connectionState) {
            ConnectionState.DISCONNECTED -> GoldPrimary
            ConnectionState.CONNECTING -> StatusConnecting
            ConnectionState.CONNECTED -> StatusConnected
        },
        animationSpec = tween(400),
        label = "accent_color"
    )

    val keyAngle by animateFloatAsState(
        targetValue = when (connectionState) {
            ConnectionState.DISCONNECTED -> -32f
            ConnectionState.CONNECTING -> 0f
            ConnectionState.CONNECTED -> 12f
        },
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "key_angle"
    )

    Box(
        modifier = modifier
            .size(164.dp)
            .scale(pressScale),
        contentAlignment = Alignment.Center
    ) {
        // Outer ripple + rotating spinner ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            val baseRadius = size.minDimension * 0.42f

            if (connectionState == ConnectionState.CONNECTED || connectionState == ConnectionState.CONNECTING) {
                drawCircle(
                    color = accentColor.copy(alpha = pulseAlpha * 0.65f),
                    radius = baseRadius * pulseScale,
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            // Static subtle outer halo ring
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.45f),
                        ElectricViolet.copy(alpha = 0.45f)
                    )
                ),
                radius = baseRadius + 8.dp.toPx(),
                style = Stroke(width = 2.dp.toPx())
            )

            // Rotating arc while connecting
            if (connectionState == ConnectionState.CONNECTING) {
                rotate(spinAngle) {
                    val arcSize = (baseRadius + 8.dp.toPx()) * 2f
                    val topLeft = Offset(
                        center.x - arcSize / 2f,
                        center.y - arcSize / 2f
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(Color.Transparent, GoldLight, GoldPrimary, CyberBlue)
                        ),
                        startAngle = 0f,
                        sweepAngle = 220f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        // Main circular button surface
        Box(
            modifier = Modifier
                .size(126.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = CircleShape,
                    ambientColor = accentColor,
                    spotColor = if (connectionState == ConnectionState.CONNECTED) StatusConnected else ElectricViolet
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = when (connectionState) {
                            ConnectionState.CONNECTED -> listOf(
                                Color(0xFF1A3E52),
                                Color(0xFF11264D),
                                Color(0xFF0B1433)
                            )
                            ConnectionState.CONNECTING -> listOf(
                                Color(0xFF3A2D54),
                                Color(0xFF211A52),
                                Color(0xFF0F1336)
                            )
                            ConnectionState.DISCONNECTED -> listOf(
                                Color(0xFF312275),
                                Color(0xFF1A1E5A),
                                Color(0xFF0C1233)
                            )
                        }
                    )
                )
                .border(
                    width = 3.dp,
                    brush = Brush.linearGradient(
                        colors = when (connectionState) {
                            ConnectionState.CONNECTED -> listOf(StatusConnected, CyberBlue, StatusConnected)
                            ConnectionState.CONNECTING -> listOf(GoldLight, GoldPrimary, GoldDeep)
                            ConnectionState.DISCONNECTED -> listOf(GoldPrimary, ElectricViolet, CyberBlue)
                        }
                    ),
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                GoldenKeyGraphic(
                    modifier = Modifier
                        .size(width = 62.dp, height = 32.dp)
                        .graphicsLayer {
                            rotationZ = keyAngle
                        },
                    colorBrush = if (connectionState == ConnectionState.CONNECTED) {
                        Brush.linearGradient(listOf(GoldLight, StatusConnected))
                    } else {
                        Brush.linearGradient(listOf(GoldLight, GoldPrimary, GoldDeep))
                    }
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when (connectionState) {
                        ConnectionState.DISCONNECTED -> "CONNECT"
                        ConnectionState.CONNECTING -> "CANCEL"
                        ConnectionState.CONNECTED -> "CONNECTED"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 11.5.sp,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                )
            }
        }
    }
}
