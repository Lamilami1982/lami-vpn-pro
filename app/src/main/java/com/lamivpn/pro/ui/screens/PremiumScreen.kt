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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamivpn.pro.data.SubscriptionPlan
import com.lamivpn.pro.ui.components.GoogleBadge
import com.lamivpn.pro.ui.components.TikTokBadge
import com.lamivpn.pro.ui.components.YouTubeBadge
import com.lamivpn.pro.ui.theme.CardBorder
import com.lamivpn.pro.ui.theme.CardSurface
import com.lamivpn.pro.ui.theme.DeepNavy
import com.lamivpn.pro.ui.theme.ElectricViolet
import com.lamivpn.pro.ui.theme.GoldDeep
import com.lamivpn.pro.ui.theme.GoldLight
import com.lamivpn.pro.ui.theme.GoldPrimary
import com.lamivpn.pro.ui.theme.StatusConnected
import com.lamivpn.pro.ui.theme.TextMuted
import com.lamivpn.pro.ui.theme.TextPrimary
import com.lamivpn.pro.ui.theme.TextSecondary

@Composable
fun PremiumScreen(
    currentPlan: SubscriptionPlan,
    onSelectPlan: (SubscriptionPlan) -> Unit
) {
    var yearlyBilling by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(GoldLight, GoldPrimary, GoldDeep))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = DeepNavy,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "LAMI VPN PRO",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = TextPrimary,
                        letterSpacing = 1.4.sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Unlock every country & maximum streaming speed",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    YouTubeBadge(size = 32.dp)
                    TikTokBadge(size = 32.dp)
                    GoogleBadge(size = 32.dp)
                }
            }
        }

        // Billing Toggle
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(CardSurface)
                    .border(1.dp, CardBorder, RoundedCornerShape(50))
                    .padding(4.dp)
            ) {
                BillingTab(
                    label = "Monthly",
                    selected = !yearlyBilling,
                    onClick = { yearlyBilling = false },
                    modifier = Modifier.weight(1f)
                )
                BillingTab(
                    label = "Yearly  •  Save 45%",
                    selected = yearlyBilling,
                    onClick = { yearlyBilling = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // PRO Plan Card
        item {
            val isActive = currentPlan == SubscriptionPlan.PRO
            val shape = RoundedCornerShape(22.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                ElectricViolet.copy(alpha = 0.55f),
                                Color(0xFF1A174B),
                                Color(0xFF11163A)
                            )
                        )
                    )
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(listOf(GoldLight, GoldPrimary, GoldDeep)),
                        shape = shape
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Pro Plan",
                                style = MaterialTheme.typography.headlineSmall.copy(color = GoldPrimary)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(GoldPrimary)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isActive) "ACTIVE" else "BEST VALUE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepNavy
                                    )
                                )
                            }
                        }
                        Text(
                            text = if (yearlyBilling) "Billed \$39.99/year" else "Billed monthly, cancel anytime",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (yearlyBilling) "\$3.33" else "\$5.99",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Text(
                            text = "/ month",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                PlanFeatureRow("All 6 countries (MA, FR, DE, NL, US, UK)", included = true, isPro = true)
                PlanFeatureRow("Ultra-fast WireGuard & OpenVPN servers", included = true, isPro = true)
                PlanFeatureRow("Unlimited bandwidth & zero ads", included = true, isPro = true)
                PlanFeatureRow("4K streaming for YouTube, TikTok & Google", included = true, isPro = true)
                PlanFeatureRow("Priority Kill Switch & DNS leak shield", included = true, isPro = true)

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        // TODO: Hook up Google Play BillingClient purchase flow here
                        onSelectPlan(SubscriptionPlan.PRO)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = DeepNavy
                    )
                ) {
                    Text(
                        text = if (isActive) "PRO PLAN ACTIVE" else "UNLOCK PRO PREVIEW",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = DeepNavy,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }
        }

        // FREE Plan Card
        item {
            val isActive = currentPlan == SubscriptionPlan.FREE
            val shape = RoundedCornerShape(22.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(CardSurface)
                    .border(
                        width = if (isActive) 1.5.dp else 1.dp,
                        color = if (isActive) StatusConnected.copy(alpha = 0.7f) else CardBorder,
                        shape = shape
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Free Plan",
                                style = MaterialTheme.typography.headlineSmall.copy(color = TextPrimary)
                            )
                            if (isActive) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(StatusConnected.copy(alpha = 0.18f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "CURRENT",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = StatusConnected
                                        )
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Essential privacy forever free",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                    Text(
                        text = "\$0",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                PlanFeatureRow("3 locations (Morocco, France, Germany)", included = true, isPro = false)
                PlanFeatureRow("Standard encrypted VPN tunnel", included = true, isPro = false)
                PlanFeatureRow("Netherlands, US & UK servers", included = false, isPro = false)
                PlanFeatureRow("Maximum Turbo streaming speed", included = false, isPro = false)

                if (!isActive) {
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = { onSelectPlan(SubscriptionPlan.FREE) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
                    ) {
                        Text(
                            text = "Switch to Free Plan",
                            style = MaterialTheme.typography.labelLarge.copy(color = TextSecondary)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Note: Plan toggle is a local preview. Connect Google Play Billing in VpnViewModel.kt before publishing to the Play Store.",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextMuted,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}

@Composable
private fun BillingTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) Brush.linearGradient(listOf(GoldLight, GoldPrimary))
                else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                color = if (selected) DeepNavy else TextSecondary,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
            )
        )
    }
}

@Composable
private fun PlanFeatureRow(
    text: String,
    included: Boolean,
    isPro: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (included) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
            contentDescription = null,
            tint = when {
                !included -> TextMuted.copy(alpha = 0.6f)
                isPro -> GoldPrimary
                else -> StatusConnected
            },
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.5.sp,
                color = if (included) TextPrimary else TextMuted
            )
        )
    }
}
