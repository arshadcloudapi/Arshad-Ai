package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

enum class VoiceState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING
}

enum class CompanionStyle(val label: String, val directive: String) {
    FRIENDLY("Friendly", "Warm, conversational, encouraging, and naturally curious."),
    COACH("Coach", "Supportive language and speaking coach who gently polishes phrasing and asks engaging follow-up questions."),
    CONCISE("Concise", "Crisp, clear, and direct in 2-3 natural spoken sentences."),
    DEEP_TALK("Deep Talk", "Thoughtful, reflective, philosophical, and empathetic.")
}

data class CompanionProfile(
    val id: String,
    val defaultName: String,
    val role: String,
    val tagline: String,
    val voiceHint: String,
    @DrawableRes val avatarRes: Int,
    val defaultStyle: CompanionStyle
)

val AvailableCompanions = listOf(
    CompanionProfile(
        id = "nova",
        defaultName = "Nova",
        role = "Warm Muse & English Coach",
        tagline = "Expressive, encouraging voice companion for daily chats & English fluency.",
        voiceHint = "Natural & upbeat tone",
        avatarRes = R.drawable.img_avatar_nova,
        defaultStyle = CompanionStyle.FRIENDLY
    ),
    CompanionProfile(
        id = "orion",
        defaultName = "Orion",
        role = "Calm Strategist & Mentor",
        tagline = "Composed, articulate thinking partner for clarity, focus, and smart decisions.",
        voiceHint = "Grounded & steady cadence",
        avatarRes = R.drawable.img_avatar_orion,
        defaultStyle = CompanionStyle.COACH
    ),
    CompanionProfile(
        id = "lyra",
        defaultName = "Lyra",
        role = "Creative Spark & Tech Guide",
        tagline = "Energetic, imaginative co-pilot for brainstorming, coding ideas, and storytelling.",
        voiceHint = "Bright & dynamic delivery",
        avatarRes = R.drawable.img_avatar_lyra,
        defaultStyle = CompanionStyle.DEEP_TALK
    )
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampLabel: String,
    val isStreaming: Boolean = false
)

data class DailyActivity(
    val id: String,
    val title: String,
    val subtitle: String,
    val actionLabel: String,
    val seedPrompt: String,
    val rewardCoins: Int = 5
)

val TodayActivities = listOf(
    DailyActivity(
        id = "english_practice",
        title = "Continue English practice",
        subtitle = "3-min natural speaking flow & gentle feedback",
        actionLabel = "Start",
        seedPrompt = "Let's do a quick, natural English speaking practice session. Ask me an engaging question about my day or interests, and gently suggest one natural phrasing tip after I reply.",
        rewardCoins = 10
    ),
    DailyActivity(
        id = "mindfulness",
        title = "Evening unwind check-in",
        subtitle = "Reflect on highlights and clear your mind",
        actionLabel = "Reflect",
        seedPrompt = "Guide me through a calm, 2-minute evening reflection. Ask me what felt rewarding today and help me unwind.",
        rewardCoins = 5
    ),
    DailyActivity(
        id = "brainstorm",
        title = "Quick creative spark",
        subtitle = "Bounce a fresh idea around in 60 seconds",
        actionLabel = "Ideate",
        seedPrompt = "Give me one intriguing creative prompt or mini-challenge to brainstorm together right now.",
        rewardCoins = 5
    )
)

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeLabel: String,
    val isUnread: Boolean = true
)

data class UserSettingsState(
    val userName: String = "Arshad",
    val selectedCompanionId: String = "nova",
    val customCompanionName: String = "",
    val companionStyle: CompanionStyle = CompanionStyle.FRIENDLY,
    val coinBalance: Int = 10,
    val hasTextPass: Boolean = false,
    val referralCode: String = "ARSHAD-7X9K",
    val referralCount: Int = 0,
    val hasRedeemedFriendCode: Boolean = false,
    val lastDailyRewardEpochDay: Long = -1L,
    val speechRate: Float = 1.0f,
    val speechPitch: Float = 1.0f,
    val autoSpeakReplies: Boolean = true,
    val notificationsEnabled: Boolean = true
) {
    val activeCompanion: CompanionProfile
        get() = AvailableCompanions.firstOrNull { it.id == selectedCompanionId } ?: AvailableCompanions.first()

    val effectiveCompanionName: String
        get() = customCompanionName.trim().ifEmpty { activeCompanion.defaultName }
}
