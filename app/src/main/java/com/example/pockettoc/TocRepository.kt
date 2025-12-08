package com.example.pockettoc

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TocRepository(private val dao: TocDao) {

    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    //security events
    fun getCurrentSecurityEventsFlow(): Flow<List<SecurityEventEntity>> =
        dao.getCurrentSecurityEventsFlow()

    fun updateCurrentSecurityEvents(events: List<SecurityEventEntity>){
        coroutineScope.launch(Dispatchers.IO) {
            dao.deleteAll()
            dao.insertAll(events)
        }
    }

    fun updateSecurityEvent(event: SecurityEventEntity){
        coroutineScope.launch(Dispatchers.IO) {
            dao.updateSecurityEvent(event)
        }
    }

    //scheduled events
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

    fun updateScheduledEvent(event: ScheduledEvent){
        coroutineScope.launch ( Dispatchers.IO ) {
            dao.updateScheduledEvent(event)
        }
    }

    //historical events
    fun getHistoricalEventsFlow() : Flow<List<HistoricalEventEntity>> {
        return dao.getHistoricalEventsFlow()
    }

    fun insertHistoricalEventEntities(events: List<HistoricalEventEntity>){
        coroutineScope.launch(context = Dispatchers.IO) {
            dao.insertAllHistoricalEvents(events)
        }
    }

    fun deleteAllHistoricalEvents() {
        coroutineScope.launch(context = Dispatchers.IO) {
            dao.deleteAllHistoricalEvents()
        }
    }

    //app settings
    fun getAppSettingsFlow(): Flow<AppSettings> =
        dao.getAppSettingsFlow()

    fun updateAppSettings(appSettings: AppSettings){
        coroutineScope.launch(Dispatchers.IO) {
            dao.updateAppSettings(appSettings)
        }
    }

    fun initializeSettings(){
        coroutineScope.launch(Dispatchers.IO){
            if(dao.hasSettings() == 0){
                dao.updateAppSettings(AppSettings())
            }
        }
    }

}