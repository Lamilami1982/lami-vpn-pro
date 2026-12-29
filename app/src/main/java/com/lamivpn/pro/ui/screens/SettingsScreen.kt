package com.lamivpn.pro.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamivpn.pro.data.DnsPreset
import com.lamivpn.pro.data.VpnProtocol
import com.lamivpn.pro.data.VpnServerConfig
import com.lamivpn.pro.data.VpnSettings
import com.lamivpn.pro.ui.theme.CardBorder
import com.lamivpn.pro.ui.theme.CardSurface
import com.lamivpn.pro.ui.theme.CyberBlue
import com.lamivpn.pro.ui.theme.DeepNavy
import com.lamivpn.pro.ui.theme.ElectricViolet
import com.lamivpn.pro.ui.theme.GoldPrimary
import com.lamivpn.pro.ui.theme.StatusConnected
import com.lamivpn.pro.ui.theme.TextMuted
import com.lamivpn.pro.ui.theme.TextPrimary
import com.lamivpn.pro.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    settings: VpnSettings,
    onSelectProtocol: (VpnProtocol) -> Unit,
    onSelectDns: (DnsPreset) -> Unit,
    onToggleAutoConnect: (Boolean) -> Unit,
    onToggleKillSwitch: (Boolean) -> Unit,
    onToggleSplitTunneling: (Boolean) -> Unit,
    onToggleIpv6: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Configure your VPN protocol, privacy, and DNS preferences",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            }
        }

        // Server Configuration Status Banner
        item {
            val isConfigured = VpnServerConfig.USE_REAL_VPN_SERVERS
            val bannerColor = if (isConfigured) StatusConnected else GoldPrimary
            val shape = RoundedCornerShape(18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(bannerColor.copy(alpha = 0.12f))
                    .border(1.dp, bannerColor.copy(alpha = 0.4f), shape)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(bannerColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = bannerColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isConfigured) "Real VPN Servers Active" else "Demo Tunnel Mode",
                        style = MaterialTheme.typography.titleSmall.copy(color = bannerColor)
                    )
                    Text(
                        text = if (isConfigured) {
                            "Using endpoints configured in VpnServerConfig.kt"
                        } else {
                            "Add your own server IPs & keys in VpnServerConfig.kt and set USE_REAL_VPN_SERVERS = true"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
            }
        }

        // Protocol Selector
        item {
            SectionTitle(title = "VPN Protocol", icon = Icons.Rounded.Tune)
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardSurface)
                    .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VpnProtocol.entries.forEach { protocol ->
                    val selected = protocol == settings.protocol
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) ElectricViolet.copy(alpha = 0.35f) else Color.Transparent)
                            .border(
                                width = if (selected) 1.dp else 0.dp,
                                color = if (selected) GoldPrimary.copy(alpha = 0.6f) else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectProtocol(protocol) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = protocol.displayName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = if (selected) GoldPrimary else TextPrimary
                                )
                            )
                            Text(
                                text = "${protocol.description} • Port ${protocol.defaultPort}",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .border(
                                    width = 2.dp,
                                    color = if (selected) GoldPrimary else TextMuted,
                                    shape = CircleShape
                                )
                                .padding(4.dp)
                        ) {
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(GoldPrimary)
                                )
                            }
                        }
                    }
                }
            }
        }

        // DNS Selector
        item {
            SectionTitle(title = "DNS Resolver", icon = Icons.Rounded.Dns)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DnsPreset.entries.forEach { preset ->
                    val selected = preset == settings.dnsPreset
                    val chipShape = RoundedCornerShape(14.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(chipShape)
                            .background(if (selected) CyberBlue.copy(alpha = 0.22f) else CardSurface)
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) CyberBlue else CardBorder,
                                shape = chipShape
                            )
                            .clickable { onSelectDns(preset) }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = preset.displayName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 12.5.sp,
                                color = if (selected) CyberBlue else TextPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = preset.primary,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }
                }
            }
        }

        // Security & Connection Toggles
        item {
            SectionTitle(title = "Security & Privacy", icon = Icons.Rounded.Shield)
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardSurface)
                    .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
            ) {
                SettingToggleRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Auto-Connect",
                    subtitle = "Connect automatically on untrusted Wi-Fi",
                    checked = settings.autoConnect,
                    onCheckedChange = onToggleAutoConnect
                )
                SettingsDivider()
                SettingToggleRow(
                    icon = Icons.Rounded.Security,
                    title = "Kill Switch",
                    subtitle = "Block traffic if the VPN tunnel drops",
                    checked = settings.killSwitch,
                    onCheckedChange = onToggleKillSwitch
                )
                SettingsDivider()
                SettingToggleRow(
                    icon = Icons.AutoMirrored.Rounded.CallSplit,
                    title = "Split Tunneling",
                    subtitle = "Exclude selected local apps from VPN",
                    checked = settings.splitTunneling,
                    onCheckedChange = onToggleSplitTunneling
                )
                SettingsDivider()
                SettingToggleRow(
                    icon = Icons.Rounded.Shield,
                    title = "IPv6 Leak Protection",
                    subtitle = "Route IPv6 traffic safely inside tunnel",
                    checked = settings.ipv6Protection,
                    onCheckedChange = onToggleIpv6
                )
            }
        }

        // General Preferences
        item {
            SectionTitle(title = "General", icon = Icons.Rounded.NotificationsActive)
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardSurface)
                    .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
            ) {
                SettingToggleRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "Connection Notifications",
                    subtitle = "Show live speed & quick disconnect control",
                    checked = settings.showNotifications,
                    onCheckedChange = onToggleNotifications
                )
                SettingsDivider()
                SettingToggleRow(
                    icon = Icons.Rounded.Vibration,
                    title = "Haptic Feedback",
                    subtitle = "Subtle vibration when tapping Connect",
                    checked = settings.hapticFeedback,
                    onCheckedChange = onToggleHaptics
                )
            }
        }

        // About Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSurface)
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LAMI VPN PRO",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = GoldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Android VpnService • Kotlin + Jetpack Compose",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
                Text(
                    text = "v1.0.0",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GoldPrimary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
        )
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ElectricViolet.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CyberBlue,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DeepNavy,
                checkedTrackColor = GoldPrimary,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = Color(0x33FFFFFF),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .height(1.dp)
            .background(CardBorder)
    )
}
