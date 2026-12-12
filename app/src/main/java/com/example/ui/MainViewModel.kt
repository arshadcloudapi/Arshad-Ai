package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiCompanionRepository
import com.example.data.AppNotification
import com.example.data.ChatMessage
import com.example.data.CompanionStyle
import com.example.data.DailyActivity
import com.example.data.UserPreferencesRepository
import com.example.data.UserSettingsState
import com.example.data.VoiceState
import com.example.voice.VoiceEngine
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val TAG = "MainViewModel"

enum class AppTab {
    HOME,
    AVATAR,
    COINS,
    REWARDS,
    SETTINGS
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    private val aiRepo = AiCompanionRepository()
    private val voiceEngine = VoiceEngine(application)

    val userSettings: StateFlow<UserSettingsState> = prefsRepo.userStateFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UserSettingsState()
        )

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _isThinking = MutableStateFlow(false)
    val rmsLevel: StateFlow<Float> = voiceEngine.rmsLevel
    val partialTranscript: StateFlow<String> = voiceEngine.partialText

    val voiceState: StateFlow<VoiceState> = combine(
        voiceEngine.isListening,
        _isThinking,
        voiceEngine.isSpeaking
    ) { listening, thinking, speaking ->
        when {
            listening -> VoiceState.LISTENING
            thinking -> VoiceState.THINKING
            speaking -> VoiceState.SPEAKING
            else -> VoiceState.IDLE
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = VoiceState.IDLE
    )

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _showTextPassModal = MutableStateFlow(false)
    val showTextPassModal: StateFlow<Boolean> = _showTextPassModal.asStateFlow()

    private val _showTextChatSheet = MutableStateFlow(false)
    val showTextChatSheet: StateFlow<Boolean> = _showTextChatSheet.asStateFlow()

    private val _showNotificationsSheet = MutableStateFlow(false)
    val showNotificationsSheet: StateFlow<Boolean> = _showNotificationsSheet.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _notifications = MutableStateFlow(
        listOf(
            AppNotification(
                id = "daily_welcome",
                title = "Daily Reward Ready",
                body = "Claim +10 Coins today in the Rewards or Coins tab.",
                timeLabel = "Just now",
                isUnread = true
            ),
            AppNotification(
                id = "english_coach",
                title = "Today's Practice",
                body = "Try a 3-minute English speaking check-in with your companion.",
                timeLabel = "Today",
                isUnread = true
            )
        )
    )
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    private val conversationHistory = mutableListOf<Content>()
    private val completedActivityIds = mutableSetOf<String>()
    private var activeInferenceJob: Job? = null

    init {
        viewModelScope.launch {
            prefsRepo.ensureReferralCodeInitialized("ARSHAD")
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun timeBasedGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            in 17..20 -> "Good Evening"
            else -> "Good Night"
        }
    }

    fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

    fun canClaimDailyReward(state: UserSettingsState): Boolean {
        return currentEpochDay() > state.lastDailyRewardEpochDay
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearAiError() {
        _aiError.value = null
    }

    fun openNotifications() {
        _showNotificationsSheet.value = true
        _notifications.value = _notifications.value.map { it.copy(isUnread = false) }
    }

    fun closeNotifications() {
        _showNotificationsSheet.value = false
    }

    fun onTypeMessageClicked() {
        if (userSettings.value.hasTextPass) {
            _showTextChatSheet.value = true
        } else {
            _showTextPassModal.value = true
        }
    }

    fun dismissTextPassModal() {
        _showTextPassModal.value = false
    }

    fun onUnlockTextPassFromModal() {
        _showTextPassModal.value = false
        _selectedTab.value = AppTab.COINS
    }

    fun closeTextChatSheet() {
        _showTextChatSheet.value = false
    }

    fun isSpeechAvailable(): Boolean = voiceEngine.isSpeechRecognitionAvailable()

    fun onMicAction() {
        _aiError.value = null
        when (voiceState.value) {
            VoiceState.LISTENING -> voiceEngine.stopListening()
            VoiceState.SPEAKING -> voiceEngine.stopSpeaking()
            VoiceState.THINKING -> {
                activeInferenceJob?.cancel()
                _isThinking.value = false
            }
            VoiceState.IDLE -> {
                voiceEngine.startListening(
                    onResult = { transcript ->
                        sendUserPrompt(transcript, speakReply = true)
                    },
                    onError = { errorMsg ->
                        _aiError.value = errorMsg
                    }
                )
            }
        }
    }

    fun stopSpeaking() {
        voiceEngine.stopSpeaking()
    }

    fun onStartActivity(activity: DailyActivity) {
        _aiError.value = null
        sendUserPrompt(
            prompt = activity.seedPrompt,
            displayUserText = activity.title,
            speakReply = true
        )
        if (completedActivityIds.add(activity.id)) {
            viewModelScope.launch {
                prefsRepo.addCoins(activity.rewardCoins)
                _snackbarMessage.value = "+${activity.rewardCoins} Coins earned for starting ${activity.title}!"
            }
        }
    }

    fun sendTextMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        if (!userSettings.value.hasTextPass) {
            _showTextChatSheet.value = false
            _showTextPassModal.value = true
            return
        }
        sendUserPrompt(trimmed, speakReply = userSettings.value.autoSpeakReplies)
    }

    fun sendUserPrompt(
        prompt: String,
        displayUserText: String = prompt,
        speakReply: Boolean = true
    ) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return

        activeInferenceJob?.cancel()
        voiceEngine.stopSpeaking()
        _aiError.value = null

        val nowLabel = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        val userMsgId = UUID.randomUUID().toString()
        val aiMsgId = UUID.randomUUID().toString()

        _messages.value = _messages.value + listOf(
            ChatMessage(id = userMsgId, isUser = true, text = displayUserText, timestampLabel = nowLabel),
            ChatMessage(id = aiMsgId, isUser = false, text = "", timestampLabel = nowLabel, isStreaming = true)
        )

        val settings = userSettings.value
        val historySnapshot = conversationHistory.toList()

        activeInferenceJob = viewModelScope.launch {
            _isThinking.value = true
            var latestReply = ""
            try {
                aiRepo.streamReply(
                    userMessage = trimmed,
                    history = historySnapshot,
                    companionName = settings.effectiveCompanionName,
                    companion = settings.activeCompanion,
                    style = settings.companionStyle,
                    userName = settings.userName
                ).collect { accumulated ->
                    latestReply = accumulated
                    if (_isThinking.value && accumulated.isNotBlank()) {
                        _isThinking.value = false
                    }
                    _messages.value = _messages.value.map { msg ->
                        if (msg.id == aiMsgId) msg.copy(text = accumulated, isStreaming = true) else msg
                    }
                }

                _isThinking.value = false
                _messages.value = _messages.value.map { msg ->
                    if (msg.id == aiMsgId) msg.copy(text = latestReply, isStreaming = false) else msg
                }

                if (latestReply.isNotBlank()) {
                    conversationHistory.add(content("user") { text(trimmed) })
                    conversationHistory.add(content("model") { text(latestReply) })
                    if (conversationHistory.size > 20) {
                        conversationHistory.subList(0, conversationHistory.size - 20).clear()
                    }
                    if (speakReply && settings.autoSpeakReplies) {
                        voiceEngine.speak(
                            text = latestReply,
                            rate = settings.speechRate,
                            pitch = settings.speechPitch
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                _isThinking.value = false
                Log.e(TAG, "AI reply timed out", e)
                removePendingEmptyBubble(aiMsgId)
                _aiError.value = "Connection timed out while reaching ${settings.effectiveCompanionName}. Please try again."
            } catch (e: CancellationException) {
                _isThinking.value = false
                throw e
            } catch (e: Exception) {
                _isThinking.value = false
                Log.e(TAG, "AI generation failed", e)
                removePendingEmptyBubble(aiMsgId)
                _aiError.value = e.localizedMessage ?: "Couldn't reach ${settings.effectiveCompanionName}. Please try again."
            }
        }
    }

    private fun removePendingEmptyBubble(aiMsgId: String) {
        _messages.value = _messages.value.filterNot { it.id == aiMsgId && it.text.isBlank() }
    }

    fun speakMessage(text: String) {
        val s = userSettings.value
        voiceEngine.speak(text = text, rate = s.speechRate, pitch = s.speechPitch)
    }

    fun selectCompanion(companionId: String) {
        viewModelScope.launch {
            prefsRepo.selectCompanion(companionId)
            _snackbarMessage.value = "Companion updated!"
        }
    }

    fun updateCustomCompanionName(name: String) {
        viewModelScope.launch {
            prefsRepo.updateCustomCompanionName(name)
        }
    }

    fun updateCompanionStyle(style: CompanionStyle) {
        viewModelScope.launch {
            prefsRepo.updateCompanionStyle(style)
        }
    }

    fun updateUserName(name: String) {
        viewModelScope.launch {
            prefsRepo.updateUserName(name)
            _snackbarMessage.value = "Profile name saved"
        }
    }

    fun claimDailyReward() {
        viewModelScope.launch {
            val claimed = prefsRepo.claimDailyReward(currentEpochDay())
            if (claimed) {
                _snackbarMessage.value = "+10 Coins claimed! Come back tomorrow for more."
            } else {
                _snackbarMessage.value = "Today's +10 Coins already claimed. Check back tomorrow!"
            }
        }
    }

    fun unlockTextPassWithCoins() {
        viewModelScope.launch {
            val success = prefsRepo.unlockTextPassWithCoins(cost = 50)
            if (success) {
                _snackbarMessage.value = "Text Pass unlocked! Unlimited text chat is now active."
            } else {
                val needed = (50 - userSettings.value.coinBalance).coerceAtLeast(1)
                _snackbarMessage.value = "You need $needed more Coins to unlock Text Pass."
            }
        }
    }

    fun redeemFriendCode(code: String) {
        viewModelScope.launch {
            val trimmed = code.trim().uppercase()
            if (trimmed.length < 6) {
                _snackbarMessage.value = "Enter a valid invite code (at least 6 characters)."
                return@launch
            }
            if (trimmed == userSettings.value.referralCode.uppercase()) {
                _snackbarMessage.value = "You can't redeem your own invite code."
                return@launch
            }
            val redeemed = prefsRepo.redeemFriendCode(trimmed)
            if (redeemed) {
                _snackbarMessage.value = "Invite code applied! +50 Coins added to your balance."
            } else {
                _snackbarMessage.value = "Friend referral bonus was already claimed on this device."
            }
        }
    }

    fun refreshReferralProgress() {
        val count = userSettings.value.referralCount
        _snackbarMessage.value = if (count >= 3) {
            "All 3 referrals verified — Text Pass is unlocked!"
        } else {
            "Referral tracker synced ($count / 3 friends joined). Share your invite code to unlock!"
        }
    }

    fun updateVoiceSettings(rate: Float, pitch: Float, autoSpeak: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateVoiceSettings(rate, pitch, autoSpeak)
        }
    }

    fun testVoice() {
        val s = userSettings.value
        voiceEngine.speak(
            text = "Hey ${s.userName}, this is ${s.effectiveCompanionName}. I'm ready whenever you want to talk.",
            rate = s.speechRate,
            pitch = s.speechPitch
        )
    }

    fun updateNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateNotificationsEnabled(enabled)
        }
    }

    fun clearConversationHistory() {
        conversationHistory.clear()
        _messages.value = emptyList()
        _aiError.value = null
        voiceEngine.stopSpeaking()
        _snackbarMessage.value = "Conversation history cleared"
    }

    override fun onCleared() {
        super.onCleared()
        voiceEngine.release()
    }
}
