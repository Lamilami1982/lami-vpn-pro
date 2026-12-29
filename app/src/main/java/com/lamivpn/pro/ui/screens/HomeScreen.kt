package com.lamivpn.pro.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamivpn.pro.data.ConnectionState
import com.lamivpn.pro.data.SubscriptionPlan
import com.lamivpn.pro.data.VpnServer
import com.lamivpn.pro.data.VpnServerConfig
import com.lamivpn.pro.data.VpnStats
import com.lamivpn.pro.ui.components.ConnectButton
import com.lamivpn.pro.ui.components.CountryFlag
import com.lamivpn.pro.ui.components.GoogleBadge
import com.lamivpn.pro.ui.components.LamiDoorScene
import com.lamivpn.pro.ui.components.ServerCard
import com.lamivpn.pro.ui.components.StatsBar
import com.lamivpn.pro.ui.components.TikTokBadge
import com.lamivpn.pro.ui.components.YouTubeBadge
import com.lamivpn.pro.ui.theme.CardBorder
import com.lamivpn.pro.ui.theme.CardSurface
import com.lamivpn.pro.ui.theme.GoldDeep
import com.lamivpn.pro.ui.theme.GoldLight
import com.lamivpn.pro.ui.theme.GoldPrimary
import com.lamivpn.pro.ui.theme.StatusConnected
import com.lamivpn.pro.ui.theme.StatusConnecting
import com.lamivpn.pro.ui.theme.StatusDisconnected
import com.lamivpn.pro.ui.theme.TextPrimary
import com.lamivpn.pro.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    connectionState: ConnectionState,
    selectedServer: VpnServer,
    servers: List<VpnServer>,
    serverPings: Map<String, Int>,
    isRefreshingPings: Boolean,
    stats: VpnStats,
    statusMessage: String?,
    plan: SubscriptionPlan,
    onConnectClick: () -> Unit,
    onSelectServer: (VpnServer) -> Unit,
    onRefreshPings: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPremium: () -> Unit
) {
    val isConnected = connectionState == ConnectionState.CONNECTED
    val isProUser = plan == SubscriptionPlan.PRO

    val statusColor by animateColorAsState(
        targetValue = when (connectionState) {
            ConnectionState.DISCONNECTED -> StatusDisconnected
            ConnectionState.CONNECTING -> StatusConnecting
            ConnectionState.CONNECTED -> StatusConnected
        },
        animationSpec = tween(350),
        label = "status_color"
    )

    val statusLabel = when (connectionState) {
        ConnectionState.DISCONNECTED -> "Disconnected"
        ConnectionState.CONNECTING -> "Connecting…"
        ConnectionState.CONNECTED -> "Connected"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "LAMI VPN PRO",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = if (VpnServerConfig.USE_REAL_VPN_SERVERS) "Live Server Mode" else "Demo Tunnel Mode",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (VpnServerConfig.USE_REAL_VPN_SERVERS) StatusConnected else GoldPrimary
                        )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.linearGradient(listOf(GoldLight, GoldPrimary, GoldDeep))
                            )
                            .clickable(onClick = onOpenPremium)
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "Premium",
                            tint = Color(0xFF1A1033),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isProUser) "PRO" else "GO PRO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1A1033)
                            )
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(CardSurface)
                            .border(1.dp, CardBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Connection Status Pill
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(statusColor.copy(alpha = 0.14f))
                        .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                    )
                }

                if (!statusMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary,
                            fontSize = 11.5.sp
                        )
                    )
                }
            }
        }

        // Animated Door Hero (Closed & Locked -> Opens to reveal YouTube, TikTok, Google)
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LamiDoorScene(
                    connectionState = connectionState,
                    width = 136.dp,
                    height = 166.dp
                )

                AnimatedVisibility(
                    visible = isConnected,
                    enter = fadeIn(tween(400)),
                    exit = fadeOut(tween(250))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(CardSurface)
                            .border(1.dp, StatusConnected.copy(alpha = 0.35f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        YouTubeBadge(size = 22.dp)
                        TikTokBadge(size = 22.dp)
                        GoogleBadge(size = 22.dp)
                        Text(
                            text = "Unlocked",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = StatusConnected,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        // Big Round Connect Button with Golden Key Icon
        item {
            ConnectButton(
                connectionState = connectionState,
                onClick = onConnectClick
            )
        }

        // Selected Location Pill
        item {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardSurface)
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CountryFlag(countryCode = selectedServer.countryCode, width = 30.dp, height = 21.dp)
                Text(
                    text = "${selectedServer.countryName} • ${selectedServer.city}",
                    style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                )
                Text(
                    text = "${serverPings[selectedServer.id] ?: selectedServer.defaultPingMs} ms",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = StatusConnected,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        // Download Speed, Upload Speed & Connected Time Counter
        item {
            StatsBar(
                stats = stats,
                isConnected = isConnected
            )
        }

        // Server List Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Server Locations",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "Choose a country • Tap refresh to test ping",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                    )
                }

                IconButton(
                    onClick = onRefreshPings,
                    enabled = !isRefreshingPings,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CardSurface)
                        .border(1.dp, CardBorder, CircleShape)
                ) {
                    if (isRefreshingPings) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = GoldPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh ping",
                            tint = GoldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // All 6 countries with flags and ping
        items(servers, key = { it.id }) { server ->
            ServerCard(
                server = server,
                pingMs = serverPings[server.id] ?: server.defaultPingMs,
                isSelected = server.id == selectedServer.id,
                isProUser = isProUser,
                onClick = { onSelectServer(server) }
            )
        }
    }
}
