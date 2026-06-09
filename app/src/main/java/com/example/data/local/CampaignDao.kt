package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.CampaignSettings
import com.example.data.model.VoterFeed
import kotlinx.coroutines.flow.Flow

@Dao
interface CampaignDao {
    @Query("SELECT * FROM voter_feeds ORDER BY timestamp DESC")
    fun getAllFeeds(): Flow<List<VoterFeed>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeed(feed: VoterFeed)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeds(feeds: List<VoterFeed>)

    @Query("DELETE FROM voter_feeds")
    suspend fun clearFeeds()

    @Query("SELECT * FROM campaign_settings WHERE `key` = 'global_settings' LIMIT 1")
    fun getSettingsFlow(): Flow<CampaignSettings?>

    @Query("SELECT * FROM campaign_settings WHERE `key` = 'global_settings' LIMIT 1")
    suspend fun getSettingsDirect(): CampaignSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: CampaignSettings)
}
