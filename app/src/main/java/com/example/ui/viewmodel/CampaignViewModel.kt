package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.CampaignSettings
import com.example.data.model.VoterFeed
import com.example.data.repository.CampaignRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class CampaignViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CampaignRepository

    // UI Tab selection: "Overview", "Analytics", "Regional Mapping", "Crisis Control", "Simulate Ingestion"
    private val _activeTab = MutableStateFlow("Overview")
    val activeTab: StateFlow<String> = _activeTab.asStateFlow()

    // Temporary storage for simulation inputs
    private val _simulatedInputText = MutableStateFlow("")
    val simulatedInputText: StateFlow<String> = _simulatedInputText.asStateFlow()

    // Webhook action log and status
    private val _webhookLog = MutableStateFlow<String?>(null)
    val webhookLog: StateFlow<String?> = _webhookLog.asStateFlow()

    private val _isProcessingFile = MutableStateFlow(false)
    val isProcessingFile: StateFlow<Boolean> = _isProcessingFile.asStateFlow()

    init {
        val database = AppDatabase.getInstance(application)
        repository = CampaignRepository(database.campaignDao())

        // Insert initial mock data if database is empty
        viewModelScope.launch {
            repository.allFeeds.collect { feeds ->
                if (feeds.isEmpty() && !_isProcessingFile.value) {
                    populateInitialData()
                }
            }
        }
    }

    // Active streams of data from Room
    val allFeeds: StateFlow<List<VoterFeed>> = repository.allFeeds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val settings: StateFlow<CampaignSettings> = repository.settings
        .combine(MutableStateFlow(CampaignSettings())) { saved, default ->
            saved ?: default
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CampaignSettings()
        )

    fun setActiveTab(tab: String) {
        _activeTab.value = tab
    }

    fun setSimulatedInputText(text: String) {
        _simulatedInputText.value = text
    }

    fun clearWebhookLog() {
        _webhookLog.value = null
    }

    fun updateCampaignName(name: String) {
        viewModelScope.launch {
            val current = getSettingsDirect()
            repository.saveSettings(current.copy(campaignName = name))
        }
    }

    fun updateDateRange(range: String) {
        viewModelScope.launch {
            val current = getSettingsDirect()
            repository.saveSettings(current.copy(dateRangeText = range))
        }
    }

    fun updateWebhookUrl(url: String) {
        viewModelScope.launch {
            val current = getSettingsDirect()
            repository.saveSettings(current.copy(webhookUrl = url))
        }
    }

    fun updateWebhookEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val current = getSettingsDirect()
            repository.saveSettings(current.copy(isWebhookEnabled = enabled))
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearFeeds()
        }
    }

    private suspend fun getSettingsDirect(): CampaignSettings {
        return repository.getSettingsDirect() ?: CampaignSettings()
    }

    /**
     * Parses the pasted simulation text using basic keyword sentiment analysis,
     * updates local Room Database, and optional n8n Webhook integration.
     */
    fun performSimulatedAnalysis() {
        val text = _simulatedInputText.value
        if (text.isBlank()) return

        _isProcessingFile.value = true
        _webhookLog.value = "Analyzing text block with PIVEE Engine..."

        viewModelScope.launch {
            // Split pasted comments by lines or double newlines
            val lines = text.split("\n")
                .map { it.trim() }
                .filter { it.isNotBlank() && it.length > 5 }

            if (lines.isEmpty()) {
                _webhookLog.value = "Engine Warning: No valid feedback parsed from input."
                _isProcessingFile.value = false
                return@launch
            }

            val parsedFeeds = mutableListOf<VoterFeed>()
            val now = System.currentTimeMillis()

            for ((index, line) in lines.withIndex()) {
                // Determine Source
                val source = when {
                    line.contains("Tweet:", ignoreCase = true) || line.contains("Twitter", ignoreCase = true) -> "Twitter / X"
                    line.contains("FB:", ignoreCase = true) || line.contains("Facebook", ignoreCase = true) -> "Facebook"
                    line.contains("Reddit", ignoreCase = true) || line.contains("Subreddit", ignoreCase = true) -> "Reddit"
                    line.contains("Townhall:", ignoreCase = true) || line.contains("Town Hall", ignoreCase = true) || line.contains("Field", ignoreCase = true) -> "Town Hall Campaign"
                    else -> {
                        // Random source assigner
                        val sources = listOf("Twitter / X", "Facebook", "Reddit", "Town Hall Campaign", "Local Media RSS")
                        sources[index % sources.size]
                    }
                }

                // Remove source prefix if present
                var cleanLine = line
                    .replace(Regex("^(Tweet:|FB:|Reddit:|Townhall:|Facebook:)", RegexOption.IGNORE_CASE), "")
                    .trim()

                // Determine Sentiment
                val sentiment = analyzeSentiment(cleanLine)

                // Determine Issue Category
                val category = analyzeCategory(cleanLine)

                // Generate a staggered timestamp to simulate realistic feed entry
                val staggeredTime = now - (index * 60_000 * (15 + (index % 10)))

                parsedFeeds.add(
                    VoterFeed(
                        source = source,
                        timestamp = staggeredTime,
                        rawText = cleanLine,
                        sentiment = sentiment,
                        category = category
                    )
                )
            }

            // Save to Local Database (Room is reactive: all charts & tables update auto-magically)
            repository.insertFeeds(parsedFeeds)

            // Trigger n8n webhook connection if enabled
            val currentSettings = getSettingsDirect()
            if (currentSettings.isWebhookEnabled) {
                _webhookLog.value = "Syncing voter intelligence to Webhook: ${currentSettings.webhookUrl}..."
                val result = repository.sendWebhookAnalysis(
                    rawPastedText = text,
                    feeds = parsedFeeds,
                    webhookUrl = currentSettings.webhookUrl
                )
                result.fold(
                    onSuccess = { msg -> _webhookLog.value = "Web Integration Successful!\n$msg" },
                    onFailure = { err -> _webhookLog.value = "Integration Failed: ${err.message}" }
                )
            } else {
                _webhookLog.value = "Analysis finalized. ${parsedFeeds.size} feeds ingested locally (Webhook connection disabled)."
            }

            // Clear input area
            _simulatedInputText.value = ""
            _isProcessingFile.value = false
        }
    }

    private fun analyzeSentiment(text: String): String {
        val lower = text.lowercase()
        val posKeywords = listOf("good", "great", "excellent", "love", "support", "progress", "grow", "success", "resolved", "improvement", "forward", "best", "agree", "clean", "wonderful")
        val negKeywords = listOf("bad", "terrible", "expensive", "fail", "worse", "ruined", "neglect", "protest", "worry", "unhappy", "broke", "crisis", "rising prices", "poor", "stuck", "frustrated", "scared", "inflation", "cost")

        val posCount = posKeywords.count { lower.contains(it) }
        val negCount = negKeywords.count { lower.contains(it) }

        return when {
            posCount > negCount -> "Positive"
            negCount > posCount -> "Negative"
            else -> "Neutral"
        }
    }

    private fun analyzeCategory(text: String): String {
        val lower = text.lowercase()
        return when {
            lower.contains("economy") || lower.contains("price") || lower.contains("inflation") || lower.contains("cost") || lower.contains("rent") || lower.contains("money") || lower.contains("job") || lower.contains("tax") || lower.contains("wage") || lower.contains("finance") -> "Economy"
            lower.contains("road") || lower.contains("bridge") || lower.contains("transit") || lower.contains("subway") || lower.contains("highway") || lower.contains("train") || lower.contains("water") || lower.contains("infrastructure") || lower.contains("electricity") || lower.contains("utility") -> "Infrastructure"
            lower.contains("health") || lower.contains("hospital") || lower.contains("doctor") || lower.contains("clinic") || lower.contains("nurse") || lower.contains("insurance") || lower.contains("medical") || lower.contains("care") -> "Healthcare"
            lower.contains("school") || lower.contains("education") || lower.contains("teacher") || lower.contains("college") || lower.contains("student") || lower.contains("class") || lower.contains("university") -> "Education"
            lower.contains("crime") || lower.contains("police") || lower.contains("safe") || lower.contains("threat") || lower.contains("robbery") || lower.contains("security") || lower.contains("law") || lower.contains("patrol") -> "Public Safety"
            else -> "General / Other"
        }
    }

    private suspend fun populateInitialData() {
        val now = System.currentTimeMillis()
        val initialMockFeeds = listOf(
            VoterFeed(
                source = "Twitter / X",
                timestamp = now - 5 * 60 * 1000,
                rawText = "The proposed public transit link expansion is amazing! Finally our voices are heard on Infrastructure.",
                sentiment = "Positive",
                category = "Infrastructure"
            ),
            VoterFeed(
                source = "Town Hall Campaign",
                timestamp = now - 20 * 60 * 1000,
                rawText = "Voters in Ward 3 are deep in crisis. High cost of living has forced retail shops to close. Local economy needs life support.",
                sentiment = "Negative",
                category = "Economy"
            ),
            VoterFeed(
                source = "Facebook",
                timestamp = now - 45 * 60 * 1000,
                rawText = "The community clinic is running a fantastic healthcare drive this Saturday. Full praise for the campaign organizers!",
                sentiment = "Positive",
                category = "Healthcare"
            ),
            VoterFeed(
                source = "Reddit",
                timestamp = now - 2 * 3600 * 1000,
                rawText = "Teacher pay has stagnated for 3 years straight in our county. School districts are losing experienced educators to neighboring areas.",
                sentiment = "Negative",
                category = "Education"
            ),
            VoterFeed(
                source = "Twitter / X",
                timestamp = now - 4 * 3600 * 1000,
                rawText = "Overall police response times are relatively average in the south side. Some improvements made, but security could be stronger.",
                sentiment = "Neutral",
                category = "Public Safety"
            ),
            VoterFeed(
                source = "Local Media RSS",
                timestamp = now - 8 * 3600 * 1000,
                rawText = "Economic indicators show inflation is cooling down slightly, but working families are still seeing astronomical gas prices.",
                sentiment = "Neutral",
                category = "Economy"
            ),
            VoterFeed(
                source = "Town Hall Campaign",
                timestamp = now - 12 * 3600 * 1000,
                rawText = "The route 9 reconstruction is taking forever. Traffic is absolutely terrible, detour signs are non-existent. Worst scheduling!",
                sentiment = "Negative",
                category = "Infrastructure"
            ),
            VoterFeed(
                source = "Facebook",
                timestamp = now - 18 * 3600 * 1000,
                rawText = "Safeguarding school pathways has seen massive support. Parents love the new pedestrian zone safeguards near elementary schools.",
                sentiment = "Positive",
                category = "Public Safety"
            )
        )
        repository.insertFeeds(initialMockFeeds)
    }
}
