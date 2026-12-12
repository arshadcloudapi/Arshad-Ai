package com.example.ai

import android.util.Log
import com.example.data.CompanionProfile
import com.example.data.CompanionStyle
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "AiCompanionRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiCompanionRepository {

    private fun buildSystemInstruction(
        companionName: String,
        companion: CompanionProfile,
        style: CompanionStyle,
        userName: String
    ): Content = content {
        text(
            """
            You are $companionName, a personalized AI Voice Companion & Conversational Assistant inside the Arshad AI app.
            Your persona role: ${companion.role}.
            Personality summary: ${companion.tagline}
            Conversational style: ${style.directive}
            The user's name is $userName. Address them warmly when natural, without overusing their name.
            Keep responses natural, engaging, and well-suited for both voice playback (avoid markdown tables, raw URLs, or heavy asterisk formatting) and concise screen reading.
            Typically reply in 2-4 crisp sentences unless the user explicitly asks for a detailed explanation.
            """.trimIndent()
        )
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstruction
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    fun streamReply(
        userMessage: String,
        history: List<Content>,
        companionName: String,
        companion: CompanionProfile,
        style: CompanionStyle,
        userName: String
    ): Flow<String> = flow {
        val instruction = buildSystemInstruction(companionName, companion, style, userName)
        val primaryModel by lazy {
            createModel("gemini-4-hydrogen", ThinkingLevel.LOW, instruction)
        }
        val fallbackModel by lazy {
            createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, instruction)
        }

        suspend fun streamFromModel(model: GenerativeModel): String {
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(buffer.toString())
                }
            }
            return buffer.toString()
        }

        val fullReply = try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                streamFromModel(primaryModel)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                streamFromModel(fallbackModel)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model hit transient error; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                streamFromModel(fallbackModel)
            }
        }

        if (fullReply.isBlank()) {
            throw IllegalStateException("Companion returned an empty response.")
        }
    }
}
