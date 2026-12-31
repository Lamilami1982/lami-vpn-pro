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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamivpn.pro.data.ConnectionState
import com.lamivpn.pro.data.SubscriptionPlan
import com.lamivpn.pro.data.VpnServer
import com.lamivpn.pro.data.VpnServerConfig
import com.lamivpn.pro.data.VpnStats
import com.lamivpn.pro.data.VpnTweak
import com.lamivpn.pro.ui.components.ConnectButton
import com.lamivpn.pro.ui.components.CountryFlag
import com.lamivpn.pro.ui.components.GoogleBadge
import com.lamivpn.pro.ui.components.LamiDoorScene
import com.lamivpn.pro.ui.components.ServerCard
import com.lamivpn.pro.ui.components.StatsBar
import com.lamivpn.pro.ui.components.TikTokBadge
import com.lamivpn.pro.ui.components.TweakCard
import com.lamivpn.pro.ui.components.YouTubeBadge
import com.lamivpn.pro.ui.theme.CardBorder
import com.lamivpn.pro.ui.theme.CardSurface
import com.lamivpn.pro.ui.theme.CyberBlue
import com.lamivpn.pro.ui.theme.DangerRed
import com.lamivpn.pro.ui.theme.GoldDeep
import com.lamivpn.pro.ui.theme.GoldLight
import com.lamivpn.pro.ui.theme.GoldPrimary
import com.lamivpn.pro.ui.theme.StatusConnected
import com.lamivpn.pro.ui.theme.StatusConnecting
import com.lamivpn.pro.ui.theme.StatusDisconnected
import com.lamivpn.pro.ui.theme.TextMuted
import com.lamivpn.pro.ui.theme.TextPrimary
import com.lamivpn.pro.ui.theme.TextSecondary

private enum class LockedAction {
    SELECT,
    EDIT,
    DELETE
}

@Composable
fun HomeScreen(
    connectionState: ConnectionState,
    selectedServer: VpnServer,
    servers: List<VpnServer>,
    tweaks: List<VpnTweak>,
    selectedTweakId: String?,
    serverPings: Map<String, Int>,
    isRefreshingPings: Boolean,
    stats: VpnStats,
    statusMessage: String?,
    plan: SubscriptionPlan,
    onConnectClick: () -> Unit,
    onSelectServer: (VpnServer) -> Unit,
    onAddTweak: () -> Unit,
    onSelectTweak: (VpnTweak) -> Unit,
    onEditTweak: (VpnTweak) -> Unit,
    onDeleteTweak: (String) -> Unit,
    onRefreshPings: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPremium: () -> Unit
) {
    val isConnected = connectionState == ConnectionState.CONNECTED
    val isProUser = plan == SubscriptionPlan.PRO
    val isCustomTweakActive = selectedServer.isCustomTweak

    var pendingLockedTweak by remember { mutableStateOf<Pair<VpnTweak, LockedAction>?>(null) }
    var unlockPasswordInput by remember { mutableStateOf("") }
    var unlockError by remember { mutableStateOf<String?>(null) }
    var unlockPasswordVisible by remember { mutableStateOf(false) }

    var pendingDeleteTweak by remember { mutableStateOf<VpnTweak?>(null) }

    fun requestTweakAction(tweak: VpnTweak, action: LockedAction) {
        if (tweak.passwordLockEnabled && tweak.lockPassword.isNotBlank()) {
            unlockPasswordInput = ""
            unlockError = null
            unlockPasswordVisible = false
            pendingLockedTweak = tweak to action
        } else {
            when (action) {
                LockedAction.SELECT -> onSelectTweak(tweak)
                LockedAction.EDIT -> onEditTweak(tweak)
                LockedAction.DELETE -> pendingDeleteTweak = tweak
            }
        }
    }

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
                Column(modifier = Modifier.weight(1f)) {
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
                        text = when {
                            isCustomTweakActive ->
                                "Tweak Mode • ${selectedServer.tweakMode?.displayName ?: "SSL"}"
                            VpnServerConfig.USE_REAL_VPN_SERVERS -> "Live Server Mode"
                            else -> "Demo Tunnel Mode"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isCustomTweakActive || VpnServerConfig.USE_REAL_VPN_SERVERS) {
                                StatusConnected
                            } else {
                                GoldPrimary
                            }
                        )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Prominent + button to Add Tweak
                    IconButton(
                        onClick = onAddTweak,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(GoldLight, GoldPrimary, GoldDeep))
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add Tweak",
                            tint = Color(0xFF1A1033),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.linearGradient(listOf(GoldLight, GoldPrimary, GoldDeep))
                            )
                            .clickable(onClick = onOpenPremium)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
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

        // Selected Location / Active Tweak Pill
        item {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardSurface)
                    .border(
                        1.dp,
                        if (isCustomTweakActive) StatusConnected.copy(alpha = 0.55f) else CardBorder,
                        RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isCustomTweakActive) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = StatusConnected,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "${selectedServer.city} • ${selectedServer.tweakMode?.displayName ?: "SSL"}",
                        style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                    )
                    Text(
                        text = "${selectedServer.host}:${selectedServer.port}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                } else {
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
        }

        // Download Speed, Upload Speed & Connected Time Counter
        item {
            StatsBar(
                stats = stats,
                isConnected = isConnected
            )
        }

        // Saved Tweaks Section Header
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
                        text = "My Tweaks",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = if (tweaks.isEmpty()) "Tap + to add your custom tweak"
                        else "${tweaks.size} saved • Select, edit or delete",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(GoldPrimary.copy(alpha = 0.18f))
                        .border(1.dp, GoldPrimary.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .clickable(onClick = onAddTweak)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add Tweak",
                        tint = GoldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Add Tweak",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        if (tweaks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardSurface)
                        .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                        .clickable(onClick = onAddTweak)
                        .padding(vertical = 18.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No tweaks saved yet. Tap + to create your first SSL / HTTP / WebSocket tweak.",
                        color = TextSecondary,
                        fontSize = 12.5.sp
                    )
                }
            }
        } else {
            items(tweaks, key = { it.id }) { tweak ->
                TweakCard(
                    tweak = tweak,
                    isSelected = selectedTweakId == tweak.id,
                    onSelect = { requestTweakAction(tweak, LockedAction.SELECT) },
                    onEdit = { requestTweakAction(tweak, LockedAction.EDIT) },
                    onDelete = { requestTweakAction(tweak, LockedAction.DELETE) }
                )
            }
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
                isSelected = selectedTweakId == null && server.id == selectedServer.id,
                isProUser = isProUser,
                onClick = { onSelectServer(server) }
            )
        }
    }

    // Password Lock Unlock Dialog
    val lockedRequest = pendingLockedTweak
    if (lockedRequest != null) {
        val (tweak, action) = lockedRequest
        AlertDialog(
            onDismissRequest = { pendingLockedTweak = null },
            containerColor = Color(0xFF141B42),
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = "Password Required",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "\"${tweak.name}\" is protected by a password lock.",
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = unlockPasswordInput,
                        onValueChange = {
                            unlockPasswordInput = it
                            unlockError = null
                        },
                        label = { Text("Enter password") },
                        singleLine = true,
                        visualTransformation = if (unlockPasswordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { unlockPasswordVisible = !unlockPasswordVisible }) {
                                Icon(
                                    imageVector = if (unlockPasswordVisible) Icons.Rounded.VisibilityOff
                                    else Icons.Rounded.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = TextSecondary
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = CardBorder,
                            focusedLabelColor = GoldPrimary,
                            unfocusedLabelColor = TextSecondary,
                            cursorColor = GoldPrimary
                        )
                    )
                    if (unlockError != null) {
                        Text(
                            text = unlockError!!,
                            color = DangerRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (unlockPasswordInput == tweak.lockPassword) {
                            pendingLockedTweak = null
                            when (action) {
                                LockedAction.SELECT -> onSelectTweak(tweak)
                                LockedAction.EDIT -> onEditTweak(tweak)
                                LockedAction.DELETE -> pendingDeleteTweak = tweak
                            }
                        } else {
                            unlockError = "Incorrect password."
                        }
                    }
                ) {
                    Text("UNLOCK", color = GoldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingLockedTweak = null }) {
                    Text("CANCEL", color = TextMuted)
                }
            }
        )
    }

    // Delete Confirmation Dialog
    val deleteTarget = pendingDeleteTweak
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteTweak = null },
            containerColor = Color(0xFF141B42),
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = "Delete Tweak?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to permanently delete \"${deleteTarget.name}\"?",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTweak(deleteTarget.id)
                        pendingDeleteTweak = null
                    }
                ) {
                    Text("DELETE", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteTweak = null }) {
                    Text("CANCEL", color = CyberBlue)
                }
            }
        )
    }
}
