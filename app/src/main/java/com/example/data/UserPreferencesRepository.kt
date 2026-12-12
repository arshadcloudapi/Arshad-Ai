package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.random.Random

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "arshad_ai_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val SELECTED_COMPANION_ID = stringPreferencesKey("selected_companion_id")
        val CUSTOM_COMPANION_NAME = stringPreferencesKey("custom_companion_name")
        val COMPANION_STYLE = stringPreferencesKey("companion_style")
        val COIN_BALANCE = intPreferencesKey("coin_balance")
        val HAS_TEXT_PASS = booleanPreferencesKey("has_text_pass")
        val REFERRAL_CODE = stringPreferencesKey("referral_code")
        val REFERRAL_COUNT = intPreferencesKey("referral_count")
        val HAS_REDEEMED_FRIEND_CODE = booleanPreferencesKey("has_redeemed_friend_code")
        val LAST_DAILY_REWARD_DAY = longPreferencesKey("last_daily_reward_day")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val SPEECH_PITCH = floatPreferencesKey("speech_pitch")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    }

    val userStateFlow: Flow<UserSettingsState> = context.dataStore.data.map { prefs ->
        val styleName = prefs[Keys.COMPANION_STYLE] ?: CompanionStyle.FRIENDLY.name
        val style = CompanionStyle.entries.firstOrNull { it.name == styleName } ?: CompanionStyle.FRIENDLY
        val savedCode = prefs[Keys.REFERRAL_CODE]
        UserSettingsState(
            userName = prefs[Keys.USER_NAME] ?: "Arshad",
            selectedCompanionId = prefs[Keys.SELECTED_COMPANION_ID] ?: "nova",
            customCompanionName = prefs[Keys.CUSTOM_COMPANION_NAME] ?: "",
            companionStyle = style,
            coinBalance = prefs[Keys.COIN_BALANCE] ?: 10,
            hasTextPass = prefs[Keys.HAS_TEXT_PASS] ?: false,
            referralCode = savedCode ?: "ARSHAD-7X9K",
            referralCount = prefs[Keys.REFERRAL_COUNT] ?: 0,
            hasRedeemedFriendCode = prefs[Keys.HAS_REDEEMED_FRIEND_CODE] ?: false,
            lastDailyRewardEpochDay = prefs[Keys.LAST_DAILY_REWARD_DAY] ?: -1L,
            speechRate = prefs[Keys.SPEECH_RATE] ?: 1.0f,
            speechPitch = prefs[Keys.SPEECH_PITCH] ?: 1.0f,
            autoSpeakReplies = prefs[Keys.AUTO_SPEAK] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
        )
    }

    suspend fun ensureReferralCodeInitialized(userName: String) {
        context.dataStore.edit { prefs ->
            if (prefs[Keys.REFERRAL_CODE].isNullOrBlank()) {
                prefs[Keys.REFERRAL_CODE] = generateReferralCode(userName)
            }
        }
    }

    suspend fun updateUserName(name: String) {
        val cleaned = name.trim().ifEmpty { "Arshad" }
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = cleaned
        }
    }

    suspend fun selectCompanion(companionId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_COMPANION_ID] = companionId
        }
    }

    suspend fun updateCustomCompanionName(name: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CUSTOM_COMPANION_NAME] = name.trim()
        }
    }

    suspend fun updateCompanionStyle(style: CompanionStyle) {
        context.dataStore.edit { prefs ->
            prefs[Keys.COMPANION_STYLE] = style.name
        }
    }

    suspend fun addCoins(amount: Int) {
        if (amount <= 0) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COIN_BALANCE] ?: 10
            prefs[Keys.COIN_BALANCE] = current + amount
        }
    }

    suspend fun claimDailyReward(currentEpochDay: Long): Boolean {
        var claimed = false
        context.dataStore.edit { prefs ->
            val lastDay = prefs[Keys.LAST_DAILY_REWARD_DAY] ?: -1L
            if (currentEpochDay > lastDay) {
                val current = prefs[Keys.COIN_BALANCE] ?: 10
                prefs[Keys.COIN_BALANCE] = current + 10
                prefs[Keys.LAST_DAILY_REWARD_DAY] = currentEpochDay
                claimed = true
            }
        }
        return claimed
    }

    suspend fun unlockTextPassWithCoins(cost: Int = 50): Boolean {
        var unlocked = false
        context.dataStore.edit { prefs ->
            val alreadyUnlocked = prefs[Keys.HAS_TEXT_PASS] ?: false
            val current = prefs[Keys.COIN_BALANCE] ?: 10
            if (alreadyUnlocked) {
                unlocked = true
            } else if (current >= cost) {
                prefs[Keys.COIN_BALANCE] = current - cost
                prefs[Keys.HAS_TEXT_PASS] = true
                unlocked = true
            }
        }
        return unlocked
    }

    suspend fun redeemFriendCode(code: String): Boolean {
        var redeemed = false
        val normalized = code.trim().uppercase()
        context.dataStore.edit { prefs ->
            val already = prefs[Keys.HAS_REDEEMED_FRIEND_CODE] ?: false
            val ownCode = (prefs[Keys.REFERRAL_CODE] ?: "ARSHAD-7X9K").uppercase()
            if (!already && normalized.length >= 6 && normalized != ownCode) {
                val current = prefs[Keys.COIN_BALANCE] ?: 10
                prefs[Keys.COIN_BALANCE] = current + 50
                prefs[Keys.HAS_REDEEMED_FRIEND_CODE] = true
                redeemed = true
            }
        }
        return redeemed
    }

    suspend fun updateVoiceSettings(rate: Float, pitch: Float, autoSpeak: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.5f)
            prefs[Keys.SPEECH_PITCH] = pitch.coerceIn(0.7f, 1.4f)
            prefs[Keys.AUTO_SPEAK] = autoSpeak
        }
    }

    suspend fun updateNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    private fun generateReferralCode(userName: String): String {
        val prefix = userName.uppercase().replace(Regex("[^A-Z0-9]"), "").take(6).ifEmpty { "ARSHAD" }
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val suffix = (1..4).map { chars[Random.nextInt(chars.length)] }.joinToString("")
        return "$prefix-$suffix"
    }
}
