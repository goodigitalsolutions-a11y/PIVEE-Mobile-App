package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "voter_feeds")
data class VoterFeed(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val source: String,
    val timestamp: Long,
    val rawText: String,
    val sentiment: String, // "Positive", "Negative", "Neutral"
    val category: String   // "Economy", "Infrastructure", "Healthcare", "Education", "Public Safety", etc.
)
