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
    fun upDateSecurityEvent(event: SecurityEventEntity)


    //Commands for managing daily scheduled events

}