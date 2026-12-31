package com.lamivpn.pro.ui.navigation

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lamivpn.pro.data.ConnectionState
import com.lamivpn.pro.ui.components.GradientBackground
import com.lamivpn.pro.ui.screens.AddTweakScreen
import com.lamivpn.pro.ui.screens.HomeScreen
import com.lamivpn.pro.ui.screens.PremiumScreen
import com.lamivpn.pro.ui.screens.SettingsScreen
import com.lamivpn.pro.ui.screens.SplashScreen
import com.lamivpn.pro.ui.theme.CardBorder
import com.lamivpn.pro.ui.theme.ElectricViolet
import com.lamivpn.pro.ui.theme.GoldPrimary
import com.lamivpn.pro.ui.theme.TextMuted
import com.lamivpn.pro.ui.theme.TextPrimary
import com.lamivpn.pro.viewmodel.VpnViewModel

private sealed class NavRoute(
    val route: String,
    val label: String,
    val icon: ImageVector? = null
) {
    data object Splash : NavRoute("splash", "Splash")
    data object Home : NavRoute("home", "VPN", Icons.Rounded.Home)
    data object AddTweak : NavRoute("add_tweak", "Add Tweak")
    data object Premium : NavRoute("premium", "Pro", Icons.Rounded.WorkspacePremium)
    data object Settings : NavRoute("settings", "Settings", Icons.Rounded.Settings)
}

@Composable
fun LamiNavGraph(viewModel: VpnViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }

    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val selectedServer by viewModel.selectedServer.collectAsStateWithLifecycle()
    val tweaks by viewModel.tweaks.collectAsStateWithLifecycle()
    val selectedTweakId by viewModel.selectedTweakId.collectAsStateWithLifecycle()
    val editingTweak by viewModel.editingTweak.collectAsStateWithLifecycle()
    val serverPings by viewModel.serverPings.collectAsStateWithLifecycle()
    val isRefreshingPings by viewModel.isRefreshingPings.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val plan by viewModel.subscriptionPlan.collectAsStateWithLifecycle()
    val uiNotice by viewModel.uiNotice.collectAsStateWithLifecycle()

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.startVpnService()
        } else {
            viewModel.onVpnPermissionDenied()
        }
    }

    fun launchIfNeeded(intent: Intent?) {
        if (intent != null) {
            vpnPermissionLauncher.launch(intent)
        }
    }

    LaunchedEffect(uiNotice) {
        val message = uiNotice
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearNotice()
        }
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showBottomBar = currentRoute != NavRoute.Splash.route && currentRoute != NavRoute.AddTweak.route

    GradientBackground(isConnected = connectionState == ConnectionState.CONNECTED) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = if (showBottomBar) 82.dp else 16.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = Color(0xFF1F2352),
                        contentColor = TextPrimary,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }
        ) { _ ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                NavHost(
                    navController = navController,
                    startDestination = NavRoute.Splash.route,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(NavRoute.Splash.route) {
                        SplashScreen(
                            onFinished = {
                                navController.navigate(NavRoute.Home.route) {
                                    popUpTo(NavRoute.Splash.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(NavRoute.Home.route) {
                        HomeScreen(
                            connectionState = connectionState,
                            selectedServer = selectedServer,
                            servers = viewModel.servers,
                            tweaks = tweaks,
                            selectedTweakId = selectedTweakId,
                            serverPings = serverPings,
                            isRefreshingPings = isRefreshingPings,
                            stats = stats,
                            statusMessage = statusMessage,
                            plan = plan,
                            onConnectClick = {
                                if (settings.hapticFeedback) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                launchIfNeeded(viewModel.onConnectButtonClicked())
                            },
                            onSelectServer = { server ->
                                launchIfNeeded(
                                    viewModel.selectServer(
                                        server = server,
                                        onRequirePro = { navigateTab(NavRoute.Premium.route) }
                                    )
                                )
                            },
                            onAddTweak = {
                                viewModel.startNewTweak()
                                navController.navigate(NavRoute.AddTweak.route)
                            },
                            onSelectTweak = { tweak ->
                                launchIfNeeded(viewModel.selectTweak(tweak))
                            },
                            onEditTweak = { tweak ->
                                viewModel.startEditingTweak(tweak)
                                navController.navigate(NavRoute.AddTweak.route)
                            },
                            onDeleteTweak = viewModel::deleteTweak,
                            onRefreshPings = viewModel::refreshPings,
                            onOpenSettings = { navigateTab(NavRoute.Settings.route) },
                            onOpenPremium = { navigateTab(NavRoute.Premium.route) }
                        )
                    }

                    composable(NavRoute.AddTweak.route) {
                        AddTweakScreen(
                            existingTweak = editingTweak,
                            deviceHwid = viewModel.deviceHwid,
                            onSave = { tweak ->
                                viewModel.saveTweak(tweak)
                                navController.popBackStack()
                            },
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(NavRoute.Premium.route) {
                        PremiumScreen(
                            currentPlan = plan,
                            onSelectPlan = viewModel::activatePlan
                        )
                    }

                    composable(NavRoute.Settings.route) {
                        SettingsScreen(
                            settings = settings,
                            onSelectProtocol = viewModel::updateProtocol,
                            onSelectDns = viewModel::updateDnsPreset,
                            onToggleAutoConnect = viewModel::setAutoConnect,
                            onToggleKillSwitch = viewModel::setKillSwitch,
                            onToggleSplitTunneling = viewModel::setSplitTunneling,
                            onToggleIpv6 = viewModel::setIpv6Protection,
                            onToggleNotifications = viewModel::setShowNotifications,
                            onToggleHaptics = viewModel::setHapticFeedback
                        )
                    }
                }

                if (showBottomBar) {
                    FloatingBottomBar(
                        currentRoute = currentRoute,
                        onSelectTab = ::navigateTab,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingBottomBar(
    currentRoute: String?,
    onSelectTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(NavRoute.Home, NavRoute.Premium, NavRoute.Settings)
    val barShape = RoundedCornerShape(26.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(barShape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xEE11183D),
                        Color(0xEE1C164A),
                        Color(0xEE11183D)
                    )
                )
            )
            .border(1.dp, CardBorder, barShape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { tab ->
            val selected = currentRoute == tab.route
            val interactionSource = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (selected) ElectricViolet.copy(alpha = 0.36f) else Color.Transparent
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { onSelectTab(tab.route) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                tab.icon?.let { icon ->
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = if (selected) GoldPrimary else TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) GoldPrimary else TextMuted
                    )
                )
            }
        }
    }
}
