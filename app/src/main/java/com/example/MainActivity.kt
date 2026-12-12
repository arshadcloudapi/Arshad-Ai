package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.VoiceState
import com.example.ui.AppTab
import com.example.ui.MainViewModel
import com.example.ui.components.NeonBottomNavBar
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.TextChatSheet
import com.example.ui.components.TextPassPaywallModal
import com.example.ui.screens.AvatarScreen
import com.example.ui.screens.CoinsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ArshadAiTheme
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.NeonPink
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModel
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ObsidianBg.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(CharcoalSurface.toArgb())
        )

        setContent {
            ArshadAiTheme {
                ArshadAiRoot()
            }
        }
    }
}

@Composable
fun ArshadAiRoot(
    viewModel: MainViewModel = viewModel()
) {
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val rmsLevel by viewModel.rmsLevel.collectAsStateWithLifecycle()
    val partialTranscript by viewModel.partialTranscript.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val showTextPassModal by viewModel.showTextPassModal.collectAsStateWithLifecycle()
    val showTextChatSheet by viewModel.showTextChatSheet.collectAsStateWithLifecycle()
    val showNotificationsSheet by viewModel.showNotificationsSheet.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Handle Android Back navigation across modals and non-home tabs
    BackHandler(enabled = showTextPassModal || selectedTab != AppTab.HOME) {
        when {
            showTextPassModal -> viewModel.dismissTextPassModal()
            selectedTab != AppTab.HOME -> viewModel.selectTab(AppTab.HOME)
        }
    }

    val canClaimDaily = viewModel.canClaimDailyReward(settings)
    val hasUnread = notifications.any { it.isUnread }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = ObsidianBg,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CharcoalSurface,
                        contentColor = TextPrimary,
                        actionColor = NeonPink
                    )
                }
            },
            bottomBar = {
                NeonBottomNavBar(
                    selectedTab = selectedTab,
                    onSelectTab = viewModel::selectTab
                )
            }
        ) { innerPadding ->
            Crossfade(
                targetState = selectedTab,
                animationSpec = tween(durationMillis = 180),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                label = "tab_crossfade"
            ) { tab ->
                when (tab) {
                    AppTab.HOME -> HomeScreen(
                        greeting = viewModel.timeBasedGreeting(),
                        settings = settings,
                        voiceState = voiceState,
                        rmsLevel = rmsLevel,
                        partialTranscript = partialTranscript,
                        messages = messages,
                        aiError = aiError,
                        hasUnreadNotifications = hasUnread,
                        onAvatarClick = { viewModel.selectTab(AppTab.AVATAR) },
                        onCoinsClick = { viewModel.selectTab(AppTab.COINS) },
                        onNotificationsClick = viewModel::openNotifications,
                        onMicClick = viewModel::onMicAction,
                        onTypeMessageClick = viewModel::onTypeMessageClicked,
                        onActivityClick = viewModel::onStartActivity,
                        onDismissError = viewModel::clearAiError
                    )

                    AppTab.AVATAR -> AvatarScreen(
                        settings = settings,
                        onSelectCompanion = viewModel::selectCompanion,
                        onUpdateCustomName = viewModel::updateCustomCompanionName,
                        onSelectStyle = viewModel::updateCompanionStyle,
                        onTestVoice = viewModel::testVoice
                    )

                    AppTab.COINS -> CoinsScreen(
                        settings = settings,
                        canClaimDailyReward = canClaimDaily,
                        onUnlockTextPassWithCoins = viewModel::unlockTextPassWithCoins,
                        onClaimDailyReward = viewModel::claimDailyReward,
                        onOpenRewardsTab = { viewModel.selectTab(AppTab.REWARDS) }
                    )

                    AppTab.REWARDS -> RewardsScreen(
                        settings = settings,
                        canClaimDailyReward = canClaimDaily,
                        onRefreshReferrals = viewModel::refreshReferralProgress,
                        onRedeemFriendCode = viewModel::redeemFriendCode,
                        onClaimDailyReward = viewModel::claimDailyReward,
                        onShowMessage = viewModel::showMessage
                    )

                    AppTab.SETTINGS -> SettingsScreen(
                        settings = settings,
                        onUpdateUserName = viewModel::updateUserName,
                        onUpdateVoiceSettings = viewModel::updateVoiceSettings,
                        onTestVoice = viewModel::testVoice,
                        onToggleNotifications = viewModel::updateNotificationsEnabled,
                        onClearHistory = viewModel::clearConversationHistory
                    )
                }
            }
        }

        // B) Text Pass / Paywall Modal Overlay
        TextPassPaywallModal(
            visible = showTextPassModal,
            coinBalance = settings.coinBalance,
            onUnlockClick = viewModel::onUnlockTextPassFromModal,
            onDismiss = viewModel::dismissTextPassModal
        )

        if (showTextChatSheet) {
            TextChatSheet(
                companionName = settings.effectiveCompanionName,
                messages = messages,
                isThinking = voiceState == VoiceState.THINKING,
                onSendMessage = viewModel::sendTextMessage,
                onSpeakMessage = viewModel::speakMessage,
                onDismiss = viewModel::closeTextChatSheet
            )
        }

        if (showNotificationsSheet) {
            NotificationsSheet(
                notifications = notifications,
                onDismiss = viewModel::closeNotifications
            )
        }
    }
}
