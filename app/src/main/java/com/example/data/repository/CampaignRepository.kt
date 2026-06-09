package com.example.data.repository

import com.example.data.local.CampaignDao
import com.example.data.model.CampaignSettings
import com.example.data.model.VoterFeed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class CampaignRepository(private val campaignDao: CampaignDao) {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val allFeeds: Flow<List<VoterFeed>> = campaignDao.getAllFeeds()
    val settings: Flow<CampaignSettings?> = campaignDao.getSettingsFlow()

    suspend fun insertFeed(feed: VoterFeed) = withContext(Dispatchers.IO) {
        campaignDao.insertFeed(feed)
    }

    suspend fun insertFeeds(feeds: List<VoterFeed>) = withContext(Dispatchers.IO) {
        campaignDao.insertFeeds(feeds)
    }

    suspend fun clearFeeds() = withContext(Dispatchers.IO) {
        campaignDao.clearFeeds()
    }

    suspend fun saveSettings(settings: CampaignSettings) = withContext(Dispatchers.IO) {
        campaignDao.saveSettings(settings)
    }

    suspend fun getSettingsDirect(): CampaignSettings? = withContext(Dispatchers.IO) {
        campaignDao.getSettingsDirect()
    }

    /**
     * Executes a real HTTP POST request containing ingested feedback analysis
     * to the political campaign's designated n8n webhook URL.
     */
    suspend fun sendWebhookAnalysis(
        rawPastedText: String,
        feeds: List<VoterFeed>,
        webhookUrl: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (webhookUrl.isBlank() || !webhookUrl.startsWith("http")) {
                return@withContext Result.failure(IllegalArgumentException("Invalid webhook URL"))
            }

            // Create media type
            val mediaType = "application/json; charset=utf-8".toMediaTypeOrNull()

            // Prepare serialized feeds in custom escape-safe JSON block
            val feedsJson = feeds.joinToString(",") { feed ->
                """
                {
                  "source": "${feed.source}",
                  "timestamp": ${feed.timestamp},
                  "sentiment": "${feed.sentiment}",
                  "category": "${feed.category}",
                  "rawText": ${escapeJson(feed.rawText)}
                }
                """.trimIndent()
            }

            // Compute metrics for payload metadata
            val posCount = feeds.count { it.sentiment.equals("positive", ignoreCase = true) }
            val negCount = feeds.count { it.sentiment.equals("negative", ignoreCase = true) }
            val neuCount = feeds.count { it.sentiment.equals("neutral", ignoreCase = true) }

            val payload = """
            {
              "event": "pivee_ingestion_analysis",
              "timestamp": ${System.currentTimeMillis()},
              "summary": {
                "totalIngested": ${feeds.size},
                "positiveCount": $posCount,
                "negativeCount": $negCount,
                "neutralCount": $neuCount
              },
              "rawInput": ${escapeJson(rawPastedText)},
              "feeds": [$feedsJson]
            }
            """.trimIndent()

            val body = payload.toRequestBody(mediaType)
            val request = Request.Builder()
                .url(webhookUrl)
                .post(body)
                .header("Content-Type", "application/json")
                .header("User-Agent", "PIVEE-Dashboard-AndroidPrototype")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyString = response.body?.string() ?: ""
                    Result.success("Success: HTTP ${response.code} - $bodyString")
                } else {
                    Result.failure(Exception("HTTP Error ${response.code} from webhook receiver"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun escapeJson(value: String): String {
        return "\"" + value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t") + "\""
    }
}
