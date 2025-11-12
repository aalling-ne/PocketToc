package com.example.pockettoc

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TocRepository(private val dao: TocDao) {

    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    fun getCurrentSecurityEventsFlow(): Flow<List<SecurityEventEntity>> =
        dao.getCurrentSecurityEventsFlow()

    fun updateCurrentSecurityEvents(events: List<SecurityEventEntity>){
        coroutineScope.launch(Dispatchers.IO) {
            dao.deleteAll()
            dao.insertAll(events)
        }
    }

    fun getScheduledEventsFlow(): Flow<List<ScheduledEvent>> =
        dao.getScheduledEventsFlow()

    fun getDailyScheduledEventsFlow(dayOfWeek: Int): Flow<List<ScheduledEvent>>{
        return dao.getDailyScheduledEventsFlow(dayOfWeek)
    }

    fun updateScheduledEvents(events: List<ScheduledEvent>){
        coroutineScope.launch(Dispatchers.IO) {
            dao.deleteAllScheduled()
            dao.insertAllScheduled(events)
        }
    }



}