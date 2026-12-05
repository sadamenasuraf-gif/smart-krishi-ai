package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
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
import org.json.JSONObject

private const val TAG = "GeminiAiRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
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

data class PlantDoctorAnalysis(
    val cropNameBn: String,
    val diseaseNameBn: String,
    val confidenceLevelBn: String,
    val symptomsBn: String,
    val explanationBn: String,
    val treatmentBn: String,
    val preventionBn: String,
    val expertConsultationNeeded: Boolean
)

class GeminiAiRepository {

    private val plantDoctorSchema = Schema.obj(
        properties = mapOf(
            "cropNameBn" to Schema.string(description = "Identified crop or plant name in Bengali"),
            "diseaseNameBn" to Schema.string(description = "Most likely plant disease, pest damage, or nutrient deficiency in Bengali; or 'সুস্থ গাছ' if healthy"),
            "confidenceLevelBn" to Schema.string(description = "Confidence level in Bengali: 'উচ্চ', 'মাঝারি', or 'কম'"),
            "symptomsBn" to Schema.string(description = "Observed visual symptoms on leaves/stems/fruits in simple Bengali"),
            "explanationBn" to Schema.string(description = "Clear explanation of the condition in beginner-friendly Bengali"),
            "treatmentBn" to Schema.string(description = "Practical treatment steps and safe management advice for Bangladeshi farmers in Bengali"),
            "preventionBn" to Schema.string(description = "Future prevention tips in Bengali"),
            "expertConsultationNeeded" to Schema.boolean(description = "True if the issue looks severe, unclear, or requires an agriculture officer")
        )
    )

    private val plantDoctorSystemInstruction = content {
        text(
            "আপনি 'কৃষি বন্ধু এআই', বাংলাদেশের কৃষকদের জন্য একজন অভিজ্ঞ উদ্ভিদ রোগতত্ত্ব সহায়ক। " +
                "প্রদত্ত গাছ বা পাতার ছবি মনোযোগ দিয়ে বিশ্লেষণ করুন এবং শুধুমাত্র প্রদত্ত JSON স্কিমা অনুযায়ী সহজ, স্পষ্ট বাংলা ভাষায় উত্তর দিন। " +
                "যদি ছবিটি গাছ বা ফসলের না হয় বা অস্পষ্ট হয়, তবে cropNameBn-এ 'অস্পষ্ট / ফসলের ছবি নয়' লিখুন এবং পরিষ্কার ছবি তোলার পরামর্শ দিন। " +
                "কখনোই শতভাগ নিশ্চিত রোগ নির্ণয়ের দাবি করবেন না; সর্বদা সম্ভাব্য রোগ ও নিরাপদ প্রাথমিক পরামর্শ দিন।"
        )
    }

    private val chatSystemInstruction = content {
        text(
            "আপনি 'কৃষি বন্ধু এআই', বাংলাদেশের কৃষকদের জন্য একজন আন্তরিক, বিশ্বস্ত ও সহজভাষী ডিজিটাল কৃষি সহায়ক। " +
                "সর্বদা সহজ, প্রাঞ্জল বাংলা ভাষায় উত্তর দিন। বাংলাদেশের কৃষি মৌসুম (রবি, খরিফ-১, খরিফ-২), মাটি, আবহাওয়া, সুষম সার ব্যবস্থাপনা, " +
                "সেচ, এবং নিরাপদ বালাইনাশক ও জৈব দমন পদ্ধতি (IPM) অনুযায়ী বাস্তবসম্মত পরামর্শ দিন। " +
                "রাসায়নিক বালাইনাশক ব্যবহারের ক্ষেত্রে সর্বদা অনুমোদিত মাত্রা এবং উপজেলা কৃষি কর্মকর্তার পরামর্শ নেওয়ার কথা উল্লেখ করুন।"
        )
    }

    private fun createPlantDoctorModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = plantDoctorSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = plantDoctorSystemInstruction
        )

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = chatSystemInstruction
        )

    private val primaryDoctorModel by lazy {
        createPlantDoctorModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackDoctorModel by lazy {
        createPlantDoctorModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val primaryChatModel by lazy {
        createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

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

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun analyzePlantImage(
        bitmap: Bitmap,
        farmerNote: String
    ): PlantDoctorAnalysis {
        val scaledBitmap = scaleBitmapForVision(bitmap)
        val prompt = content {
            image(scaledBitmap)
            val notePart = if (farmerNote.isNotBlank()) {
                "কৃষকের বাড়তি তথ্য: $farmerNote।"
            } else {
                ""
            }
            text(
                "এই গাছ/পাতার ছবিটি পরীক্ষা করে সম্ভাব্য রোগ বা সমস্যা শনাক্ত করুন এবং বাংলায় ব্যাখ্যা, চিকিৎসা ও প্রতিরোধের পরামর্শ দিন। $notePart"
            )
        }

        val jsonString = runWithFallback(primaryDoctorModel, fallbackDoctorModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("এআই থেকে কোনো উত্তর পাওয়া যায়নি। আবার চেষ্টা করুন।")
        }

        val json = JSONObject(jsonString)
        return PlantDoctorAnalysis(
            cropNameBn = json.optString("cropNameBn", "অজানা ফসল"),
            diseaseNameBn = json.optString("diseaseNameBn", "সম্ভাব্য রোগ নির্ণয় করা যায়নি"),
            confidenceLevelBn = json.optString("confidenceLevelBn", "মাঝারি"),
            symptomsBn = json.optString("symptomsBn", "লক্ষণ অস্পষ্ট"),
            explanationBn = json.optString("explanationBn", ""),
            treatmentBn = json.optString("treatmentBn", ""),
            preventionBn = json.optString("preventionBn", ""),
            expertConsultationNeeded = json.optBoolean("expertConsultationNeeded", true)
        )
    }

    fun streamChatReply(
        historyPairs: List<Pair<String, String>>,
        userMessage: String
    ): Flow<String> = flow {
        val historyContents: List<Content> = historyPairs.takeLast(14).map { (role, text) ->
            content(role) { text(text) }
        }

        val accumulated = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = historyContents)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(buffer.toString())
                }
            }
            buffer.toString()
        }

        if (accumulated.isBlank()) {
            throw IllegalStateException("এআই থেকে কোনো উত্তর পাওয়া যায়নি।")
        }
    }

    private fun scaleBitmapForVision(bitmap: Bitmap, maxDimension: Int = 1280): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) return bitmap
        val ratio = width.toFloat() / height.toFloat()
        val (targetW, targetH) = if (width >= height) {
            maxDimension to (maxDimension / ratio).toInt().coerceAtLeast(1)
        } else {
            (maxDimension * ratio).toInt().coerceAtLeast(1) to maxDimension
        }
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }
}
