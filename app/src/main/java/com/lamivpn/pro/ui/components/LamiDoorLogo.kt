package com.lamivpn.pro.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lamivpn.pro.data.ConnectionState
import com.lamivpn.pro.ui.theme.CyberBlue
import com.lamivpn.pro.ui.theme.ElectricViolet
import com.lamivpn.pro.ui.theme.GoldDeep
import com.lamivpn.pro.ui.theme.GoldLight
import com.lamivpn.pro.ui.theme.GoldPrimary
import com.lamivpn.pro.ui.theme.GoldShadow
import com.lamivpn.pro.ui.theme.StatusConnected

/**
 * Signature LAMI VPN PRO visual centerpiece and logo.
 *
 * - DISCONNECTED: Door is closed & locked with golden lock emblem.
 * - CONNECTING: Golden key glides into the lock and turns with an amber glow.
 * - CONNECTED: Door swings smoothly open revealing YouTube, TikTok & Google icons inside!
 *
 * Pass [forceOpen] = true on the SplashScreen to display the iconic opened-door logo.
 */
@Composable
fun LamiDoorScene(
    connectionState: ConnectionState,
    modifier: Modifier = Modifier,
    width: Dp = 152.dp,
    height: Dp = 186.dp,
    forceOpen: Boolean = false
) {
    val effectiveState = if (forceOpen) ConnectionState.CONNECTED else connectionState
    val isOpen = effectiveState == ConnectionState.CONNECTED
    val isConnecting = effectiveState == ConnectionState.CONNECTING

    val doorAngle by animateFloatAsState(
        targetValue = if (isOpen) -72f else 0f,
        animationSpec = if (isOpen) {
            spring(dampingRatio = 0.72f, stiffness = 75f)
        } else {
            tween(durationMillis = 550, easing = FastOutSlowInEasing)
        },
        label = "door_swing"
    )

    val iconsReveal by animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = tween(durationMillis = if (isOpen) 620 else 250, easing = FastOutSlowInEasing),
        label = "icons_reveal"
    )

    val keyOffset by animateFloatAsState(
        targetValue = when (effectiveState) {
            ConnectionState.DISCONNECTED -> -22f
            ConnectionState.CONNECTING -> 2f
            ConnectionState.CONNECTED -> 10f
        },
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "key_slide"
    )

    val keyRotation by animateFloatAsState(
        targetValue = when (effectiveState) {
            ConnectionState.DISCONNECTED -> -12f
            ConnectionState.CONNECTING -> 35f
            ConnectionState.CONNECTED -> 0f
        },
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "key_turn"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "door_ambient")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    val density = LocalDensity.current.density
    val frameShape = RoundedCornerShape(
        topStart = width * 0.44f,
        topEnd = width * 0.44f,
        bottomStart = 12.dp,
        bottomEnd = 12.dp
    )
    val innerShape = RoundedCornerShape(
        topStart = width * 0.40f,
        topEnd = width * 0.40f,
        bottomStart = 8.dp,
        bottomEnd = 8.dp
    )

    val iconSize = (width * 0.27f).coerceAtLeast(30.dp)

    Box(
        modifier = modifier.size(width = width + 48.dp, height = height + 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer aura behind doorway
        Canvas(modifier = Modifier.fillMaxSize()) {
            val auraColor = when (effectiveState) {
                ConnectionState.CONNECTED -> StatusConnected.copy(alpha = 0.26f * glowPulse)
                ConnectionState.CONNECTING -> GoldPrimary.copy(alpha = 0.28f * glowPulse)
                ConnectionState.DISCONNECTED -> ElectricViolet.copy(alpha = 0.20f)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(auraColor, Color.Transparent),
                    center = center,
                    radius = size.maxDimension * 0.56f
                ),
                radius = size.maxDimension * 0.56f,
                center = center
            )

            // Golden floor shadow / threshold light
            if (isOpen) {
                val beamPath = Path().apply {
                    moveTo(size.width * 0.28f, size.height * 0.90f)
                    lineTo(size.width * 0.72f, size.height * 0.90f)
                    lineTo(size.width * 0.92f, size.height)
                    lineTo(size.width * 0.08f, size.height)
                    close()
                }
                drawPath(
                    beamPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            GoldPrimary.copy(alpha = 0.26f * glowPulse),
                            Color.Transparent
                        ),
                        startY = size.height * 0.88f,
                        endY = size.height
                    )
                )
            }
        }

        // Door frame + interior portal
        Box(
            modifier = Modifier
                .size(width = width, height = height)
                .clip(frameShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1A235A), Color(0xFF0E1438))
                    )
                )
                .border(
                    width = 2.5.dp,
                    brush = Brush.linearGradient(
                        colors = if (isOpen || isConnecting) {
                            listOf(GoldLight, GoldPrimary, GoldDeep, GoldPrimary)
                        } else {
                            listOf(Color(0xFF6366F1), Color(0xFF4C1D95), Color(0xFF334155))
                        }
                    ),
                    shape = frameShape
                )
                .padding(7.dp)
        ) {
            // Luminous Interior shown when door opens
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(innerShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF3B1D8C),
                                Color(0xFF1D4ED8),
                                Color(0xFF0A163F)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Radiant inner spotlight
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                CyberBlue.copy(alpha = 0.42f * iconsReveal * glowPulse),
                                ElectricViolet.copy(alpha = 0.25f * iconsReveal),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.52f, size.height * 0.48f),
                            radius = size.maxDimension * 0.58f
                        ),
                        radius = size.maxDimension * 0.58f,
                        center = Offset(size.width * 0.52f, size.height * 0.48f)
                    )
                }

                // YouTube, TikTok & Google icons inside the opened doorway
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = height * 0.14f, bottom = height * 0.08f, start = 14.dp, end = 6.dp)
                        .alpha(iconsReveal)
                        .scale(0.68f + 0.32f * iconsReveal),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    YouTubeBadge(
                        size = iconSize,
                        modifier = Modifier.offset(x = 8.dp, y = (floatOffset * 0.6f).dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TikTokBadge(
                            size = iconSize * 0.96f,
                            modifier = Modifier.offset(y = (-floatOffset * 0.7f).dp)
                        )
                        GoogleBadge(
                            size = iconSize * 0.96f,
                            modifier = Modifier.offset(y = (floatOffset * 0.5f).dp)
                        )
                    }
                }
            }

            // 3D Swinging Door Panel hinged on the left
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationY = doorAngle
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        cameraDistance = 12f * density
                    }
                    .clip(innerShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1F2B6B), Color(0xFF161C4D), Color(0xFF0E1336))
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (isOpen) GoldPrimary.copy(alpha = 0.85f) else Color(0x45A5B4FC),
                        shape = innerShape
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Decorative upper recessed panel
                    drawRoundRect(
                        color = Color(0x22000000),
                        topLeft = Offset(w * 0.16f, h * 0.22f),
                        size = Size(w * 0.68f, h * 0.26f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = if (isOpen) GoldPrimary.copy(alpha = 0.32f) else Color(0x337C8DB5),
                        topLeft = Offset(w * 0.16f, h * 0.22f),
                        size = Size(w * 0.68f, h * 0.26f),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(width = 2f)
                    )

                    // Decorative lower recessed panel
                    drawRoundRect(
                        color = Color(0x22000000),
                        topLeft = Offset(w * 0.16f, h * 0.56f),
                        size = Size(w * 0.68f, h * 0.32f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = if (isOpen) GoldPrimary.copy(alpha = 0.32f) else Color(0x337C8DB5),
                        topLeft = Offset(w * 0.16f, h * 0.56f),
                        size = Size(w * 0.68f, h * 0.32f),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(width = 2f)
                    )

                    // Lock Escutcheon Plate on right edge of door
                    val lockCenter = Offset(w * 0.78f, h * 0.52f)
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(GoldLight, GoldPrimary, GoldShadow)),
                        topLeft = Offset(lockCenter.x - w * 0.08f, lockCenter.y - h * 0.08f),
                        size = Size(w * 0.16f, h * 0.16f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    // Keyhole
                    drawCircle(
                        color = Color(0xFF1A1230),
                        radius = w * 0.036f,
                        center = Offset(lockCenter.x, lockCenter.y - h * 0.018f)
                    )
                    val slotPath = Path().apply {
                        moveTo(lockCenter.x - w * 0.018f, lockCenter.y - h * 0.012f)
                        lineTo(lockCenter.x + w * 0.018f, lockCenter.y - h * 0.012f)
                        lineTo(lockCenter.x + w * 0.026f, lockCenter.y + h * 0.044f)
                        lineTo(lockCenter.x - w * 0.026f, lockCenter.y + h * 0.044f)
                        close()
                    }
                    drawPath(slotPath, color = Color(0xFF1A1230))

                    // Subtle padlock shackle when locked (disconnected)
                    if (!isOpen && !isConnecting) {
                        val badgeCenter = Offset(w * 0.5f, h * 0.35f)
                        drawCircle(
                            color = Color(0x66060A1E),
                            radius = w * 0.15f,
                            center = badgeCenter
                        )
                        drawCircle(
                            color = Color(0x558FA0C8),
                            radius = w * 0.15f,
                            center = badgeCenter,
                            style = Stroke(width = 2f)
                        )
                        // Mini padlock shackle
                        drawArc(
                            color = Color(0xFFDCE2F7),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(badgeCenter.x - w * 0.055f, badgeCenter.y - w * 0.09f),
                            size = Size(w * 0.11f, w * 0.11f),
                            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                        )
                        // Mini padlock body
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(GoldLight, GoldDeep)),
                            topLeft = Offset(badgeCenter.x - w * 0.075f, badgeCenter.y - w * 0.03f),
                            size = Size(w * 0.15f, w * 0.12f),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                }
            }
        }

        // Golden Key floating/inserting into the lock
        GoldenKeyGraphic(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = keyOffset.dp, y = (height * 0.04f))
                .graphicsLayer {
                    rotationZ = keyRotation
                }
                .size(width = width * 0.46f, height = width * 0.24f)
        )
    }
}

/**
 * Custom vector golden key used on both the animated door scene and the Connect button.
 */
@Composable
fun GoldenKeyGraphic(
    modifier: Modifier = Modifier,
    colorBrush: Brush = Brush.linearGradient(listOf(GoldLight, GoldPrimary, GoldDeep))
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h * 0.5f

        // Key ring (left)
        val ringRadius = h * 0.34f
        val ringCenter = Offset(w * 0.22f, cy)
        drawCircle(
            brush = colorBrush,
            radius = ringRadius,
            center = ringCenter,
            style = Stroke(width = h * 0.19f)
        )
        // Inner decorative cutout glint
        drawCircle(
            color = GoldLight.copy(alpha = 0.6f),
            radius = ringRadius * 0.42f,
            center = Offset(ringCenter.x - ringRadius * 0.18f, ringCenter.y - ringRadius * 0.18f),
            style = Stroke(width = h * 0.05f)
        )

        // Key shaft
        drawLine(
            brush = colorBrush,
            start = Offset(w * 0.38f, cy),
            end = Offset(w * 0.94f, cy),
            strokeWidth = h * 0.18f,
            cap = StrokeCap.Round
        )

        // Key collar
        drawLine(
            brush = Brush.verticalGradient(listOf(GoldLight, GoldShadow)),
            start = Offset(w * 0.47f, cy - h * 0.19f),
            end = Offset(w * 0.47f, cy + h * 0.19f),
            strokeWidth = h * 0.10f,
            cap = StrokeCap.Round
        )

        // Key teeth
        drawLine(
            brush = colorBrush,
            start = Offset(w * 0.74f, cy + h * 0.05f),
            end = Offset(w * 0.74f, cy + h * 0.34f),
            strokeWidth = h * 0.13f,
            cap = StrokeCap.Round
        )
        drawLine(
            brush = colorBrush,
            start = Offset(w * 0.89f, cy + h * 0.05f),
            end = Offset(w * 0.89f, cy + h * 0.28f),
            strokeWidth = h * 0.13f,
            cap = StrokeCap.Round
        )
    }
}
