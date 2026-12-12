package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserSettingsState
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.NeonPink
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TwilightCard
import com.example.ui.theme.VibrantMagenta

@Composable
fun CoinsScreen(
    settings: UserSettingsState,
    canClaimDailyReward: Boolean,
    onUnlockTextPassWithCoins: () -> Unit,
    onClaimDailyReward: () -> Unit,
    onOpenRewardsTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 28.dp)
        ) {
            // Top profile avatar and balance card
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(TwilightCard, CharcoalSurface)
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(NeonPink.copy(alpha = 0.55f), ElectricPurple.copy(alpha = 0.45f))
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(18.dp)
            ) {
                Image(
                    painter = painterResource(id = settings.activeCompanion.avatarRes),
                    contentDescription = settings.userName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .border(2.dp, NeonPink, CircleShape)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.current_balance),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.MonetizationOn,
                            contentDescription = null,
                            tint = GoldCoin,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${settings.coinBalance} Coins",
                            style = MaterialTheme.typography.displaySmall,
                            color = TextPrimary,
                            modifier = Modifier.testTag("coins_balance_text")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Text Pass Unlock Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(CharcoalSurface)
                    .border(
                        width = 1.5.dp,
                        color = if (settings.hasTextPass) MintSuccess.copy(alpha = 0.65f) else NeonPink.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(TwilightCard)
                                .border(1.dp, NeonPink.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = if (settings.hasTextPass) MintSuccess else NeonPink,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Text Pass",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = if (settings.hasTextPass) "Unlimited text chat unlocked" else "50 Coins • Lifetime access",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (settings.hasTextPass) MintSuccess else TextSecondary
                            )
                        }
                    }

                    if (settings.hasTextPass) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MintSuccess.copy(alpha = 0.16f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MintSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ACTIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MintSuccess
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Send unlimited text messages to ${settings.effectiveCompanionName} anytime, even when you prefer silent typing over voice.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                if (!settings.hasTextPass) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onUnlockTextPassWithCoins,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = TextPrimary
                        ),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(NeonPink, VibrantMagenta, ElectricPurple)
                                )
                            )
                            .testTag("coins_unlock_pass_button")
                    ) {
                        Text(
                            text = if (settings.coinBalance >= 50) "Unlock Text Pass (50 Coins)" else "Need ${50 - settings.coinBalance} more Coins • Tap to check",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Daily Reward Card
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(TwilightCard)
                    .border(1.dp, GoldCoin.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GoldCoin.copy(alpha = 0.14f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Redeem,
                            contentDescription = null,
                            tint = GoldCoin,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.daily_reward),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (canClaimDailyReward) "Available now" else "Claimed today • Come back tomorrow",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (canClaimDailyReward) {
                                Brush.horizontalGradient(listOf(NeonPink, VibrantMagenta))
                            } else {
                                Brush.horizontalGradient(listOf(ElevatedCard, ElevatedCard))
                            }
                        )
                        .clickable(enabled = canClaimDailyReward, onClick = onClaimDailyReward)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("coins_daily_reward_pill")
                ) {
                    Text(
                        text = if (canClaimDailyReward) "+10 Coins" else "Claimed",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (canClaimDailyReward) TextPrimary else TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Shortcut to Refer & Earn
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CharcoalSurface)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenRewardsTab)
                    .padding(16.dp)
                    .testTag("coins_open_rewards_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = null,
                        tint = SoftViolet,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Refer & Earn 500 Coins",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Invite 3 friends to unlock Text Pass free",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Go to Rewards",
                    tint = NeonPink
                )
            }
        }
    }
}
