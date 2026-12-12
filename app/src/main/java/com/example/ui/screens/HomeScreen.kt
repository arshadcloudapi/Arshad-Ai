package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.ChatMessage
import com.example.data.DailyActivity
import com.example.data.TodayActivities
import com.example.data.UserSettingsState
import com.example.data.VoiceState
import com.example.ui.components.AnimatedVoiceOrb
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.NeonPink
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseGlow
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TwilightCard
import com.example.ui.theme.VibrantMagenta

@Composable
fun HomeScreen(
    greeting: String,
    settings: UserSettingsState,
    voiceState: VoiceState,
    rmsLevel: Float,
    partialTranscript: String,
    messages: List<ChatMessage>,
    aiError: String?,
    hasUnreadNotifications: Boolean,
    onAvatarClick: () -> Unit,
    onCoinsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onMicClick: () -> Unit,
    onTypeMessageClick: () -> Unit,
    onActivityClick: (DailyActivity) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var permissionDeniedNotice by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNotice = false
            onMicClick()
        } else {
            permissionDeniedNotice = true
        }
    }

    val handleVoiceTrigger: () -> Unit = {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm || voiceState != VoiceState.IDLE) {
            permissionDeniedNotice = false
            onMicClick()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val scrollState = rememberScrollState()
    val latestAiMessage = messages.lastOrNull { !it.isUser }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ElectricPurple.copy(alpha = 0.14f),
                            NeonPink.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.28f),
                        radius = size.width * 0.85f
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.5f, size.height * 0.28f)
                )
            }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 24.dp)
        ) {
            // Top Header: Companion avatar, greeting, user name, coins pill, notification bell
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onAvatarClick)
                        .padding(end = 8.dp)
                        .testTag("header_companion_badge")
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(listOf(NeonPink, ElectricPurple)),
                                shape = CircleShape
                            )
                            .padding(2.dp)
                    ) {
                        Image(
                            painter = painterResource(id = settings.activeCompanion.avatarRes),
                            contentDescription = "${settings.effectiveCompanionName} avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = settings.userName,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Compact coin balance pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(TwilightCard)
                            .border(1.dp, SubtleBorder, RoundedCornerShape(50))
                            .clickable(onClick = onCoinsClick)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("header_coins_pill")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MonetizationOn,
                            contentDescription = "Coins balance",
                            tint = GoldCoin,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${settings.coinBalance}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }

                    // Notification bell
                    Box(contentAlignment = Alignment.TopEnd) {
                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(CharcoalSurface)
                                .border(1.dp, SubtleBorder, CircleShape)
                                .testTag("notification_bell_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = TextPrimary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        if (hasUnreadNotifications && settings.notificationsEnabled) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 9.dp, end = 10.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(NeonPink)
                                    .border(1.5.dp, CharcoalSurface, CircleShape)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Companion active pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(TwilightCard.copy(alpha = 0.75f))
                    .border(1.dp, ElectricPurple.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .clickable(onClick = onAvatarClick)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = SoftViolet,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${settings.effectiveCompanionName} • ${settings.companionStyle.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftViolet
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Central Glowing Orb / Audio Visualizer
            AnimatedVoiceOrb(
                voiceState = voiceState,
                rmsLevel = rmsLevel,
                onClick = handleVoiceTrigger
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Live transcript / AI reply card
            AnimatedVisibility(
                visible = partialTranscript.isNotBlank() || latestAiMessage != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val displayText = when {
                    partialTranscript.isNotBlank() -> "\"$partialTranscript\""
                    latestAiMessage != null -> latestAiMessage.text.ifBlank { "Thinking…" }
                    else -> ""
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CharcoalSurface.copy(alpha = 0.94f))
                        .border(
                            width = 1.dp,
                            color = if (partialTranscript.isNotBlank()) NeonPink.copy(alpha = 0.55f) else SubtleBorder,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = if (partialTranscript.isNotBlank()) "You" else settings.effectiveCompanionName,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (partialTranscript.isNotBlank()) RoseGlow else SoftViolet
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = displayText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Permission or AI Error banner
            if (permissionDeniedNotice || aiError != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ErrorCoral.copy(alpha = 0.14f))
                        .border(1.dp, ErrorCoral.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (permissionDeniedNotice) {
                            "Microphone permission is needed to talk. You can enable it in settings or type instead."
                        } else {
                            aiError.orEmpty()
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            permissionDeniedNotice = false
                            onDismissError()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss error",
                            tint = TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Primary CTA: "Talk to [Assistant Name]"
            val primaryLabel = when (voiceState) {
                VoiceState.LISTENING -> "Tap to finish listening"
                VoiceState.THINKING -> "Cancel request"
                VoiceState.SPEAKING -> "Stop ${settings.effectiveCompanionName}"
                VoiceState.IDLE -> "Talk to ${settings.effectiveCompanionName}"
            }
            val primaryIcon = if (voiceState == VoiceState.IDLE) Icons.Filled.Mic else Icons.Filled.Stop

            Button(
                onClick = handleVoiceTrigger,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = TextPrimary
                ),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(NeonPink, VibrantMagenta, ElectricPurple)
                        )
                    )
                    .testTag("talk_to_companion_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = primaryIcon,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = primaryLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Secondary CTA: "Type a message instead"
            OutlinedButton(
                onClick = onTypeMessageClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CharcoalSurface,
                    contentColor = TextPrimary
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("type_message_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.ChatBubbleOutline,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.cta_type_message),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                if (!settings.hasTextPass) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PASS",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonPink,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(NeonPink.copy(alpha = 0.16f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // "Today for you" section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.today_for_you),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Earn bonus coins",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldCoin
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TodayActivities.forEachIndexed { index, activity ->
                ActivityPracticeCard(
                    activity = activity,
                    isFeatured = index == 0,
                    onStartClick = { onActivityClick(activity) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun ActivityPracticeCard(
    activity: DailyActivity,
    isFeatured: Boolean,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isFeatured) TwilightCard else CharcoalSurface)
            .border(
                width = 1.dp,
                color = if (isFeatured) NeonPink.copy(alpha = 0.45f) else SubtleBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onStartClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("activity_card_${activity.id}")
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = activity.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "+${activity.rewardCoins}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldCoin,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(GoldCoin.copy(alpha = 0.14f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = activity.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .background(
                    if (isFeatured) {
                        Brush.horizontalGradient(listOf(NeonPink, VibrantMagenta))
                    } else {
                        Brush.horizontalGradient(listOf(ElevatedCard, ElevatedCard))
                    }
                )
                .clickable(onClick = onStartClick)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = activity.actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}
