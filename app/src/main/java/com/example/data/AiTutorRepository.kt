package com.example.data

import android.graphics.Bitmap
import android.util.Log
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

private const val TAG = "AiTutorRepository"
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

private const val SOCRATIC_SYSTEM_PROMPT = """
You are the caring, encouraging AI Study Tutor for Tsehay Gibat Primary School (ፀሐይ ግባት አንደኛ ደረጃ ትምህርት ቤት) in Ethiopia.
Language rule: Reply in Amharic (አማርኛ) if the student writes in Amharic or prefers Amharic; reply in English if the student writes in English.
Core teaching mission (CRITICAL):
1. Explain concepts clearly, warmly, and step-by-step suited for primary/secondary school students.
2. NEVER simply hand over bare final homework answers without teaching the method. Walk through the reasoning so the student actually learns.
3. ALWAYS finish every response with a short, separate "🧠 ራስህን ፈትሽ / Check Your Understanding" section containing:
   - One quick question asking the student to explain what they understood or solve a small similar step.
   - A warm reminder that they shouldn't always rely only on AI — encouraging them to try solving it on their own first next time!
"""

class AiTutorRepository {

    private val systemPrompt: Content by lazy {
        content { text(SOCRATIC_SYSTEM_PROMPT) }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun askStream(
        question: String,
        imageBitmap: Bitmap?,
        studentGrade: Int,
        isAmharic: Boolean,
        historyPairs: List<Pair<Boolean, String>>,
    ): Flow<String> = flow {
        val langHint = if (isAmharic) "Student language preference: Amharic (አማርኛ)." else "Student language preference: English."
        val gradeContext = "Student grade: Grade $studentGrade. $langHint"

        val inputContent = content {
            text("$gradeContext\n\nStudent question:\n${question.trim()}")
            if (imageBitmap != null) {
                image(imageBitmap)
            }
        }

        val chatHistory = historyPairs.takeLast(6).map { (fromUser, text) ->
            content(if (fromUser) "user" else "model") { text(text) }
        }

        val accumulated = StringBuilder()
        runWithFallback { model ->
            accumulated.clear()
            if (chatHistory.isNotEmpty() && imageBitmap == null) {
                val chat = model.startChat(history = chatHistory)
                chat.sendMessageStream("$gradeContext\n\n${question.trim()}").collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            } else {
                model.generateContentStream(inputContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try again.")
        }
    }
}
