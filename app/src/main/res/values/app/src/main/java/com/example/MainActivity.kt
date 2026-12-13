package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ScreenDestination
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpeedTestScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.BrushedSteelElevated
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.DaniVpnTheme
import com.example.ui.theme.EmeraldSteel
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlatinumHighlight
import com.example.viewmodel.DaniVpnViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ObsidianBlack.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(ObsidianBlack.toArgb())
        )
        setContent {
            DaniVpnTheme {
                DaniVpnApp()
            }
        }
    }
}

@Composable
fun DaniVpnApp(
    viewModel: DaniVpnViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Automatically attempt to fetch free servers on app launch while running the 12s splash progress
    LaunchedEffect(Unit) {
        viewModel.autoFetchServersOnStartup(context)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = uiState.currentScreen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screen_transition"
                ) { destination ->
                    when (destination) {
                        ScreenDestination.SPLASH -> {
                            SplashScreen(
                                progress = uiState.splashProgress,
                                statusLabel = uiState.splashStatusLabel
                            )
                        }

                        ScreenDestination.HOME -> {
                            HomeScreen(
                                uiState = uiState,
                                onToggleConnect = viewModel::toggleConnection,
                                onOpenServerList = { viewModel.setServerSheetVisible(true) },
                                onCloseServerList = { viewModel.setServerSheetVisible(false) },
                                onSubscriptionUrlChange = viewModel::updateSubscriptionUrlInput,
                                onFetchSubscriptionServers = { viewModel.fetchSubscriptionServers(context) },
                                onFilterTabChange = viewModel::setServerFilterTab,
                                onSelectServer = viewModel::selectServer,
                                onAutoConnectFastestServer = viewModel::autoConnectFastestFreeServer,
                                onQuickSelectBestServer = viewModel::quickSelectBestFreeServer,
                                onRefreshServers = { viewModel.refreshServerList(context) },
                                onTestServerPing = viewModel::testSelectedServerPing,
                                onDismissAnnouncement = viewModel::dismissAnnouncement,
                                onRestoreAnnouncement = viewModel::restoreAnnouncement,
                                onRunQuickSpeedTest = {
                                    viewModel.navigateTo(ScreenDestination.SPEED_TEST)
                                    viewModel.runQuickSpeedTest(context)
                                },
                                onOpenSpeedTestDashboard = {
                                    viewModel.navigateTo(ScreenDestination.SPEED_TEST)
                                },
                                onShareClick = viewModel::onShareClicked,
                                onOpenSettings = { viewModel.navigateTo(ScreenDestination.SETTINGS) }
                            )
                        }

                        ScreenDestination.SPEED_TEST -> {
                            SpeedTestScreen(
                                uiState = uiState,
                                onBackToHome = { viewModel.navigateTo(ScreenDestination.HOME) },
                                onStartSpeedTest = { viewModel.runQuickSpeedTest(context) },
                                onStopSpeedTest = viewModel::stopSpeedTest
                            )
                        }

                        ScreenDestination.SETTINGS -> {
                            SettingsScreen(
                                uiState = uiState,
                                onBackToHome = { viewModel.navigateTo(ScreenDestination.HOME) },
                                onSubscriptionUrlChange = viewModel::updateSubscriptionUrlInput,
                                onFetchSubscriptionServers = { viewModel.fetchSubscriptionServers(context) },
                                onToggleKillSwitch = viewModel::toggleKillSwitch,
                                onToggleSplitTunneling = viewModel::toggleSplitTunneling,
                                onToggleTunnelApp = viewModel::toggleTunnelApp,
                                onSetAllTunnelApps = viewModel::setAllTunnelApps,
                                onOpenInfoDialog = viewModel::openInfoDialog,
                                onCloseInfoDialog = viewModel::closeInfoDialog
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = uiState.feedbackBannerMessage != null,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                            .clickable { viewModel.dismissFeedbackBanner() }
                            .testTag("feedback_snackbar_banner"),
                        shape = RoundedCornerShape(14.dp),
                        color = BrushedSteelElevated,
                        border = BorderStroke(1.2.dp, ChromeSilver),
                        shadowElevation = 12.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldSteel,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = uiState.feedbackBannerMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = PlatinumHighlight
                            )
                        }
                    }
                }
            }
        }
    }
}
