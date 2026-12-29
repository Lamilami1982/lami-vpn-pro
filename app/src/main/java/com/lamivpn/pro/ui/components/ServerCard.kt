package com.lamivpn.pro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamivpn.pro.data.VpnServer
import com.lamivpn.pro.ui.theme.CardBorder
import com.lamivpn.pro.ui.theme.CardBorderActive
import com.lamivpn.pro.ui.theme.CardSurface
import com.lamivpn.pro.ui.theme.CardSurfaceElevated
import com.lamivpn.pro.ui.theme.GoldDeep
import com.lamivpn.pro.ui.theme.GoldPrimary
import com.lamivpn.pro.ui.theme.PingExcellent
import com.lamivpn.pro.ui.theme.PingGood
import com.lamivpn.pro.ui.theme.PingSlow
import com.lamivpn.pro.ui.theme.StatusConnected
import com.lamivpn.pro.ui.theme.TextMuted
import com.lamivpn.pro.ui.theme.TextPrimary
import com.lamivpn.pro.ui.theme.TextSecondary

@Composable
fun ServerCard(
    server: VpnServer,
    pingMs: Int,
    isSelected: Boolean,
    isProUser: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locked = server.isProOnly && !isProUser
    val shape = RoundedCornerShape(18.dp)
    val borderBrush = if (isSelected) {
        Brush.linearGradient(listOf(GoldPrimary, StatusConnected))
    } else {
        Brush.linearGradient(listOf(CardBorder, CardBorder))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isSelected) CardSurfaceElevated else CardSurface)
            .border(if (isSelected) 1.5.dp else 1.dp, borderBrush, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CountryFlag(countryCode = server.countryCode)

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = server.countryName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                )
                if (server.isProOnly) {
                    Spacer(modifier = Modifier.width(6.dp))
                    ProChip()
                }
            }
            Text(
                text = server.city,
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
            )
        }

        // Signal bars + ping ms
        PingIndicator(pingMs = pingMs)

        Spacer(modifier = Modifier.width(10.dp))

        if (isSelected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Selected",
                tint = StatusConnected,
                modifier = Modifier.size(22.dp)
            )
        } else if (locked) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color(0x28FFD166)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Pro Server",
                    tint = GoldPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, TextMuted.copy(alpha = 0.6f), CircleShape)
            )
        }
    }
}

@Composable
fun ProChip() {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Brush.linearGradient(listOf(GoldPrimary, GoldDeep)))
            .padding(horizontal = 5.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.WorkspacePremium,
            contentDescription = null,
            tint = Color(0xFF1A1033),
            modifier = Modifier.size(10.dp)
        )
        Text(
            text = "PRO",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1A1033),
                letterSpacing = 0.4.sp
            )
        )
    }
}

@Composable
fun PingIndicator(pingMs: Int, modifier: Modifier = Modifier) {
    val color = when {
        pingMs <= 50 -> PingExcellent
        pingMs <= 90 -> PingGood
        else -> PingSlow
    }
    val activeBars = when {
        pingMs <= 50 -> 4
        pingMs <= 75 -> 3
        pingMs <= 115 -> 2
        else -> 1
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            listOf(5.dp, 8.dp, 11.dp, 14.dp).forEachIndexed { index, barHeight ->
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height(barHeight)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (index < activeBars) color else Color(0x33FFFFFF))
                )
            }
        }
        Text(
            text = "$pingMs ms",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        )
    }
}
