package com.lamivpn.pro.ui.components

import android.graphics.Typeface
import android.text.method.LinkMovementMethod
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat
import com.lamivpn.pro.data.TweakSecurityHelper
import com.lamivpn.pro.data.VpnTweak
import com.lamivpn.pro.ui.theme.CardBorder
import com.lamivpn.pro.ui.theme.CardBorderActive
import com.lamivpn.pro.ui.theme.CardSurface
import com.lamivpn.pro.ui.theme.CyberBlue
import com.lamivpn.pro.ui.theme.DangerRed
import com.lamivpn.pro.ui.theme.ElectricViolet
import com.lamivpn.pro.ui.theme.GoldPrimary
import com.lamivpn.pro.ui.theme.StatusConnected
import com.lamivpn.pro.ui.theme.TextMuted
import com.lamivpn.pro.ui.theme.TextPrimary
import com.lamivpn.pro.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TweakCard(
    tweak: VpnTweak,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    val borderColor = if (isSelected) CardBorderActive else CardBorder
    val isExpired = tweak.expirationEnabled && TweakSecurityHelper.isExpired(tweak.expirationDate)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (isSelected) ElectricViolet.copy(alpha = 0.28f) else CardSurface
            )
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, shape)
            .clickable(onClick = onSelect)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isSelected) StatusConnected.copy(alpha = 0.2f)
                        else CyberBlue.copy(alpha = 0.16f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = if (isSelected) StatusConnected else CyberBlue,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = tweak.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    ModeBadge(label = tweak.mode.displayName)
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "${tweak.sshServer}:${tweak.sshPort}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        fontSize = 11.5.sp
                    )
                )

                if (tweak.sniHost.isNotBlank()) {
                    Text(
                        text = "SNI: ${tweak.normalizedSniHost()}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldPrimary.copy(alpha = 0.9f),
                            fontSize = 10.5.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            Icon(
                imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (isSelected) "Selected" else "Select",
                tint = if (isSelected) GoldPrimary else TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        // Extras badges row
        val hasExtras = tweak.expirationEnabled ||
            tweak.hwidLockEnabled ||
            tweak.passwordLockEnabled ||
            tweak.mobileDataOnly ||
            tweak.blockRootedDevices

        if (hasExtras) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (tweak.expirationEnabled && tweak.expirationDate.isNotBlank()) {
                    ExtraChip(
                        icon = Icons.Rounded.Event,
                        text = if (isExpired) "Expired: ${tweak.expirationDate}" else "Exp: ${tweak.expirationDate}",
                        color = if (isExpired) DangerRed else GoldPrimary
                    )
                }
                if (tweak.hwidLockEnabled) {
                    ExtraChip(
                        icon = Icons.Rounded.Fingerprint,
                        text = "HWID",
                        color = CyberBlue
                    )
                }
                if (tweak.passwordLockEnabled) {
                    ExtraChip(
                        icon = Icons.Rounded.Lock,
                        text = "Locked",
                        color = GoldPrimary
                    )
                }
                if (tweak.mobileDataOnly) {
                    ExtraChip(
                        icon = Icons.Rounded.SignalCellularAlt,
                        text = "Mobile Data",
                        color = StatusConnected
                    )
                }
                if (tweak.blockRootedDevices) {
                    ExtraChip(
                        icon = Icons.Rounded.Security,
                        text = "No Root",
                        color = DangerRed
                    )
                }
            }
        }

        // Optional HTML Tweak Message
        if (tweak.messageHtml.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x33060A1E))
                    .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                HtmlText(
                    html = tweak.messageHtml,
                    textColor = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Action row (Edit & Delete)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onEdit,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(CyberBlue.copy(alpha = 0.14f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit tweak",
                    tint = CyberBlue,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(DangerRed.copy(alpha = 0.14f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Delete tweak",
                    tint = DangerRed,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun ModeBadge(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(GoldPrimary.copy(alpha = 0.18f))
            .border(1.dp, GoldPrimary.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = GoldPrimary,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun ExtraChip(
    icon: ImageVector,
    text: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(11.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = color,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
fun HtmlText(
    html: String,
    textColor: Color = TextSecondary,
    modifier: Modifier = Modifier
) {
    val colorInt = textColor.toArgb()
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            TextView(context).apply {
                textSize = 12f
                typeface = Typeface.DEFAULT
                movementMethod = LinkMovementMethod.getInstance()
                setLinkTextColor(CyberBlue.toArgb())
            }
        },
        update = { textView ->
            textView.setTextColor(colorInt)
            textView.text = HtmlCompat.fromHtml(
                html,
                HtmlCompat.FROM_HTML_MODE_COMPACT
            )
        }
    )
}
