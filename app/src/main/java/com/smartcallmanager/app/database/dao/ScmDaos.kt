package com.smartcallmanager.app.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.smartcallmanager.app.database.entity.ActivityLogEntity
import com.smartcallmanager.app.database.entity.AppSettingEntity
import com.smartcallmanager.app.database.entity.CallHistoryEntity
import com.smartcallmanager.app.database.entity.ForwardingRuleEntity
import com.smartcallmanager.app.database.entity.GreetingRecordingEntity
import com.smartcallmanager.app.database.entity.SimConfigurationEntity
import com.smartcallmanager.app.database.entity.VoiceMailSettingEntity
import com.smartcallmanager.app.database.entity.VoiceMessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SimConfigurationDao {
    @Query("SELECT * FROM sim_configurations ORDER BY simSlot ASC")
    fun observeAll(): Flow<List<SimConfigurationEntity>>

    @Query("SELECT * FROM sim_configurations WHERE simSlot = :slot LIMIT 1")
    suspend fun getBySlot(slot: Int): SimConfigurationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(sim: SimConfigurationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(sims: List<SimConfigurationEntity>)

    @Query("UPDATE sim_configurations SET isEnabled = :enabled WHERE simSlot = :slot")
    suspend fun setEnabled(slot: Int, enabled: Boolean)

    @Query("UPDATE sim_configurations SET isDefaultAutomationSim = (simSlot = :slot)")
    suspend fun setDefaultSim(slot: Int)
}

@Dao
interface ForwardingRuleDao {
    @Query("SELECT * FROM forwarding_rules ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<ForwardingRuleEntity>>

    @Query("SELECT * FROM forwarding_rules WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ForwardingRuleEntity?

    @Query("SELECT * FROM forwarding_rules WHERE isEnabled = 1")
    suspend fun getActiveRules(): List<ForwardingRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rule: ForwardingRuleEntity): Long

    @Update
    suspend fun update(rule: ForwardingRuleEntity)

    @Query("UPDATE forwarding_rules SET isEnabled = :enabled, updatedAtEpochMs = :now WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean, now: Long = System.currentTimeMillis())

    @Query("UPDATE forwarding_rules SET carrierStatus = :status, lastCarrierMessage = :message, updatedAtEpochMs = :now WHERE id = :id")
    suspend fun updateCarrierStatus(
        id: Long,
        status: String,
        message: String,
        now: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM forwarding_rules WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface VoiceMailSettingDao {
    @Query("SELECT * FROM voicemail_settings ORDER BY simSlot ASC")
    fun observeAll(): Flow<List<VoiceMailSettingEntity>>

    @Query("SELECT * FROM voicemail_settings WHERE simSlot = :slot LIMIT 1")
    suspend fun getBySlot(slot: Int): VoiceMailSettingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(setting: VoiceMailSettingEntity)
}

@Dao
interface GreetingRecordingDao {
    @Query("SELECT * FROM greeting_recordings ORDER BY simSlot ASC")
    fun observeAll(): Flow<List<GreetingRecordingEntity>>

    @Query("SELECT * FROM greeting_recordings WHERE simSlot = :slot LIMIT 1")
    suspend fun getBySlot(slot: Int): GreetingRecordingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(recording: GreetingRecordingEntity)
}

@Dao
interface VoiceMessageDao {
    @Query("SELECT * FROM voice_messages ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<VoiceMessageEntity>>

    @Query("SELECT * FROM voice_messages WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): VoiceMessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: VoiceMessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<VoiceMessageEntity>)

    @Query("UPDATE voice_messages SET isUnread = :unread WHERE id = :id")
    suspend fun setUnread(id: Long, unread: Boolean)

    @Query("UPDATE voice_messages SET isImportant = :important WHERE id = :id")
    suspend fun setImportant(id: Long, important: Boolean)

    @Query("DELETE FROM voice_messages WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface CallHistoryDao {
    @Query("SELECT * FROM call_history ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<CallHistoryEntity>>

    @Query(
        "SELECT * FROM call_history WHERE callerName LIKE '%' || :query || '%' OR callerNumber LIKE '%' || :query || '%' ORDER BY createdAtEpochMs DESC"
    )
    fun search(query: String): Flow<List<CallHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: CallHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<CallHistoryEntity>)

    @Query("DELETE FROM call_history WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: ActivityLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<ActivityLogEntity>)

    @Query("DELETE FROM activity_logs WHERE createdAtEpochMs < :beforeEpochMs")
    suspend fun pruneOlderThan(beforeEpochMs: Long)
}

@Dao
interface AppSettingDao {
    @Query("SELECT * FROM app_settings")
    fun observeAll(): Flow<List<AppSettingEntity>>

    @Query("SELECT value FROM app_settings WHERE `key` = :key LIMIT 1")
    suspend fun getValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(setting: AppSettingEntity)
}
