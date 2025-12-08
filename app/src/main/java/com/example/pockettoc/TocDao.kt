package com.example.pockettoc

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TocDao {


    //Commands for today's current events
    @Query("SELECT * FROM security_events")
    fun getCurrentSecurityEventsFlow(): Flow<List<SecurityEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSecurityEvent(event: SecurityEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(events: List<SecurityEventEntity>)

    @Query("DELETE FROM security_events")
    fun deleteAll()

    @Delete
    fun deleteSecurityEvent(event: SecurityEventEntity)

    @Update
    fun updateSecurityEvent(event: SecurityEventEntity)


    //Commands for managing daily scheduled events
    @Query("SELECT * FROM scheduled_events")
    fun getScheduledEventsFlow(): Flow<List<ScheduledEvent>>

    @Query("SELECT * FROM scheduled_events WHERE dayOfWeek = :dayOfWeek")
    fun getDailyScheduledEventsFlow(dayOfWeek: Int): Flow<List<ScheduledEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAllScheduled(events: List<ScheduledEvent>)

    @Query("DELETE FROM scheduled_events")
    fun deleteAllScheduled()

    @Update
    fun updateScheduledEvent(event: ScheduledEvent)


    //commands for historical events
    @Query("SELECT * FROM historical_events")
    fun getHistoricalEventsFlow(): Flow<List<HistoricalEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAllHistoricalEvents(events: List<HistoricalEventEntity>)

    @Query("DELETE FROM historical_events")
    fun deleteAllHistoricalEvents()


    //Commands for settings
    @Query("SELECT * FROM app_settings")
    fun getAppSettingsFlow(): Flow<AppSettings>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun updateAppSettings(appSettings: AppSettings)

    @Query("SELECT COUNT(*) FROM app_settings")
    fun hasSettings(): Int

}