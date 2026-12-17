package com.example.data.repository

import android.util.Log
import com.example.data.model.AiAssistantRole
import com.example.data.model.AiChatMessage
import com.example.data.model.AiForecastResult
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessTransaction
import com.example.data.model.ForecastBarPoint
import com.example.data.model.KhataParty
import com.example.data.model.Product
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
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiForecastRepo"
private const val MODEL_PRIMARY = "gemini-4-hydrogen"
private const val MODEL_FAST_LITE = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

class AiForecastRepository {

    private val forecastSchema = Schema.obj(
        properties = mapOf(
            "projected7DaySales" to Schema.double(description = "Projected wholesale revenue in INR for next 7 days"),
            "projected7DayProfit" to Schema.double(description = "Projected net profit in INR for next 7 days"),
            "projected30DaySales" to Schema.double(description = "Projected wholesale revenue in INR for next 30 days"),
            "trendSummary" to Schema.string(description = "Short 1-2 sentence trend summary in requested language"),
            "restockRecommendations" to Schema.array(
                items = Schema.string(),
                description = "Up to 3 actionable restock alerts"
            ),
            "profitTips" to Schema.array(
                items = Schema.string(),
                description = "Up to 3 margin and credit-collection tips"
            ),
            "forecastPoints" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "label" to Schema.string(description = "Short day or period label like +1D, +2D, +3D, +4D, +5D"),
                        "sales" to Schema.double(description = "Projected sales amount"),
                        "profit" to Schema.double(description = "Projected profit amount")
                    )
                ),
                description = "5 projected future chart points"
            )
        )
    )

    private val forecastPrimaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_PRIMARY,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = forecastSchema
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val forecastFallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_FAST_LITE,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = forecastSchema
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private fun isTransientAiFailure(error: Throwable): Boolean {
        if (error is TimeoutCancellationException ||
            error is RequestTimeoutException ||
            error is QuotaExceededException
        ) return true
        if (error is ServerException) {
            val msg = error.message.orEmpty()
            return msg.contains("429") ||
                msg.contains("503") ||
                msg.contains("504") ||
                msg.contains("UNAVAILABLE", ignoreCase = true) ||
                msg.contains("RESOURCE_EXHAUSTED", ignoreCase = true)
        }
        val msg = error.message.orEmpty()
        return msg.contains("429") || msg.contains("503") || msg.contains("504")
    }

    private fun languageInstruction(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> "Respond in crisp, simple English suited for an Indian wholesale distributor."
        AppLanguage.HI -> "Respond in simple, clear Hindi (Devanagari script) suited for Indian wholesale shop owners."
        AppLanguage.HINGLISH -> "Respond in clear Hinglish (Hindi words in English script, practical shopkeeper style)."
    }

    suspend fun generateForecast(
        language: AppLanguage,
        products: List<Product>,
        transactions: List<BusinessTransaction>,
        parties: List<KhataParty>,
        cashBalance: Double
    ): Result<AiForecastResult> {
        return try {
            val totalSales = transactions.filter { it.type == "SALE" }.sumOf { it.totalAmount }
            val totalPurchases = transactions.filter { it.type == "PURCHASE" }.sumOf { it.totalAmount }
            val totalProfit = transactions.filter { it.type == "SALE" }.sumOf { it.totalProfit }
            val receivable = parties.filter { it.balance > 0 }.sumOf { it.balance }
            val lowStockNames = products.filter { it.isLowStock }.take(5).joinToString {
                "${it.name} (${it.formattedStockBreakdown()})"
            }
            val topProducts = products.sortedByDescending { it.totalSoldPieces }.take(5).joinToString {
                "${it.name}: sold ${it.totalSoldPieces} ${it.unit1Name}, rev ₹${it.totalRevenue.toInt()}, profit ₹${it.totalProfit.toInt()}"
            }

            val langInstruction = languageInstruction(language)
            val prompt = """
                You are an AI retail & wholesale distribution analyst for an Indian FMCG, grocery, and general distributor.
                $langInstruction
                Analyze this real-time shop snapshot and return realistic future projections in INR:
                - Total Products in Catalog: ${products.size}
                - Total Recorded Sales: ₹${totalSales.toInt()}
                - Total Recorded Purchases: ₹${totalPurchases.toInt()}
                - Total Recorded Net Profit: ₹${totalProfit.toInt()}
                - Current Cashbook Balance: ₹${cashBalance.toInt()}
                - Udhar Receivable (Market Due): ₹${receivable.toInt()}
                - Low Stock Items: ${lowStockNames.ifBlank { "None" }}
                - Top Selling Products: ${topProducts.ifBlank { "No sales recorded yet" }}
                
                Provide 5 short-horizon forecast points (+1D, +2D, +3D, +4D, +5D) and concise, practical recommendations.
            """.trimIndent()

            val response = try {
                withTimeout(PRIMARY_TIMEOUT_MS) {
                    forecastPrimaryModel.generateContent(prompt)
                }
            } catch (primaryErr: Throwable) {
                if (primaryErr is CancellationException && primaryErr !is TimeoutCancellationException) {
                    throw primaryErr
                }
                if (!isTransientAiFailure(primaryErr)) throw primaryErr
                Log.w(TAG, "Primary forecast model transient failure, failing over to $MODEL_FAST_LITE", primaryErr)
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    forecastFallbackModel.generateContent(prompt)
                }
            }

            val raw = response.text ?: return Result.failure(
                IllegalStateException("AI model returned an empty forecast response.")
            )
            val json = JSONObject(raw)
            val restockArr = json.optJSONArray("restockRecommendations")
            val restockList = if (restockArr != null) {
                (0 until restockArr.length()).map { restockArr.getString(it) }
            } else emptyList()

            val tipsArr = json.optJSONArray("profitTips")
            val tipsList = if (tipsArr != null) {
                (0 until tipsArr.length()).map { tipsArr.getString(it) }
            } else emptyList()

            val pointsArr = json.optJSONArray("forecastPoints")
            val pointsList = if (pointsArr != null) {
                (0 until pointsArr.length()).map { idx ->
                    val obj = pointsArr.getJSONObject(idx)
                    ForecastBarPoint(
                        label = obj.optString("label", "+${idx + 1}D"),
                        sales = obj.optDouble("sales", 0.0),
                        profit = obj.optDouble("profit", 0.0)
                    )
                }
            } else emptyList()

            Result.success(
                AiForecastResult(
                    projected7DaySales = json.optDouble("projected7DaySales", 0.0),
                    projected7DayProfit = json.optDouble("projected7DayProfit", 0.0),
                    projected30DaySales = json.optDouble("projected30DaySales", 0.0),
                    trendSummary = json.optString("trendSummary", ""),
                    restockRecommendations = restockList,
                    profitTips = tipsList,
                    forecastPoints = pointsList
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI Forecast timed out", e)
            Result.failure(Exception("AI forecast timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI Forecast generation failed", e)
            Result.failure(e)
        }
    }

    private fun buildChatModel(
        modelName: String,
        thinkingLevel: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                this.thinkingLevel = thinkingLevel
            }
        },
        systemInstruction = content {
            text(systemPrompt)
        }
    )

    suspend fun sendBusinessChatStream(
        userMessage: String,
        history: List<AiChatMessage>,
        role: AiAssistantRole,
        deepMode: Boolean,
        fastMode: Boolean,
        language: AppLanguage,
        shopContextSummary: String,
        onChunk: (accumulatedText: String, modelUsed: String) -> Unit
    ): Result<Pair<String, String>> {
        val sysPrompt = buildString {
            appendLine("You are VyaparFlow Business AI, a sharp financial and wholesale operations assistant for an Indian semi-wholesaler.")
            appendLine("Active Specialist Role: ${role.label} — ${role.systemHint}")
            appendLine(languageInstruction(language))
            appendLine("Keep answers structured, actionable, and grounded in numbers when shop metrics are provided. Never invent fake invoices or customer names.")
            if (shopContextSummary.isNotBlank()) {
                appendLine()
                appendLine("LIVE SHOP CONTEXT SNAPSHOT:")
                appendLine(shopContextSummary)
            }
        }

        val chatHistory: List<Content> = history
            .filter { it.text.isNotBlank() && !it.isStreaming }
            .takeLast(16)
            .map { msg ->
                val roleKey = if (msg.role == "USER") "user" else "model"
                content(role = roleKey) {
                    text(msg.text)
                }
            }

        val primaryName = if (fastMode) MODEL_FAST_LITE else MODEL_PRIMARY
        val primaryThinking = when {
            fastMode -> ThinkingLevel.MINIMAL
            deepMode -> ThinkingLevel.MEDIUM
            else -> ThinkingLevel.LOW
        }

        suspend fun runStream(modelName: String, thinking: ThinkingLevel, timeoutMs: Long): String {
            val gm = buildChatModel(modelName, thinking, sysPrompt)
            val chat = gm.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            withTimeout(timeoutMs) {
                chat.sendMessageStream(userMessage).collect { chunk ->
                    val piece = chunk.text
                    if (!piece.isNullOrEmpty()) {
                        accumulated.append(piece)
                        onChunk(accumulated.toString(), modelName)
                    }
                }
            }
            val finalText = accumulated.toString().trim()
            if (finalText.isBlank()) {
                throw IllegalStateException("Empty response from $modelName")
            }
            return finalText
        }

        return try {
            try {
                val text = runStream(primaryName, primaryThinking, PRIMARY_TIMEOUT_MS)
                Result.success(text to primaryName)
            } catch (primaryErr: Throwable) {
                if (primaryErr is CancellationException && primaryErr !is TimeoutCancellationException) {
                    throw primaryErr
                }
                if (!isTransientAiFailure(primaryErr) || primaryName == MODEL_FAST_LITE) {
                    throw primaryErr
                }
                Log.w(TAG, "Chat primary model $primaryName failed transiently; failing over to $MODEL_FAST_LITE", primaryErr)
                val fallbackText = runStream(MODEL_FAST_LITE, ThinkingLevel.MINIMAL, FALLBACK_TIMEOUT_MS)
                Result.success(fallbackText to MODEL_FAST_LITE)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Business AI chat timed out", e)
            Result.failure(Exception("AI response timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Business AI chat failed", e)
            Result.failure(e)
        }
    }
}
