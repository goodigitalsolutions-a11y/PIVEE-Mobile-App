package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "campaign_settings")
data class CampaignSettings(
    @PrimaryKey
    val key: String = "global_settings",
    val campaignName: String = "Vanguard 2026",
    val dateRangeText: String = "Last 7 Days",
    val webhookUrl: String = "https://your-n8n-instance.com/webhook/pivee-sentiment",
    val isWebhookEnabled: Boolean = false
)
