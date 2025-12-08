package com.example.pockettoc

import android.app.Application
import android.location.Location
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class TocViewModel(application: Application) : AndroidViewModel(application) {

    //repository type
    private val repository: TocRepository = TocDatabase.getInstance(application)
        .tocDao()
        .let { TocRepository(it) }

    //val dayLabels = mutableStateListOf("Today's Events", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

    val navSelector = mutableIntStateOf(1)
    val scheduleNavSelector = mutableIntStateOf(0)
    val selectedEvent = mutableStateOf("")
    val exportSelector = mutableIntStateOf(0)
    val exportStartDate = mutableStateOf(Instant.EPOCH)
    val exportEndDate = mutableStateOf(Instant.now())

    private val _isDragging = MutableStateFlow(false)
    private val _localEvents = MutableStateFlow<List<SecurityEvent>>(emptyList())
    private val _localScheduled = MutableStateFlow<List<ScheduledEvent>>(emptyList())
    private val _localDayOfScheduled = MutableStateFlow<List<ScheduledEvent>>(emptyList())
    private val _appSettings = MutableStateFlow<AppSettings>(AppSettings())
    private val _historicalEvents = MutableStateFlow<List<SecurityEvent>>(emptyList())

    val currentSecurityEvents: StateFlow<List<SecurityEvent>> = _localEvents
    val scheduledEvents: StateFlow<List<ScheduledEvent>> = _localScheduled
    val scheduledDayOfEvents: StateFlow<List<ScheduledEvent>> = _localDayOfScheduled
    val appSettings: StateFlow<AppSettings> = _appSettings
    val historicalEvents: StateFlow<List<SecurityEvent>> = _historicalEvents

    private val _location = MutableStateFlow<Location>(Location(null).apply{latitude = 0.0; longitude = 0.0})
    val baseLocation = MutableStateFlow<Location>(Location(null).apply{latitude = 0.0; longitude = 0.0})
    val location: StateFlow<Location> = _location

    //hardcoded
    val emergencyLocations = listOf<EmergencyLocation>(
        EmergencyLocation("police", "Portland Police Department", Location(null).apply{latitude = 43.65918; longitude = -70.25222}),
        EmergencyLocation("fire", "Portland Fire Department", Location(null).apply{latitude = 43.66564; longitude = -70.24802}),
        EmergencyLocation("hospital", "Maine Medical Center", Location(null).apply{latitude = 43.65334; longitude = -70.27525}),
    )


    init{
        //initialize appSettings if never set before
        viewModelScope.launch {
            repository.initializeSettings()
        }

        viewModelScope.launch {
            repository.getCurrentSecurityEventsFlow()
                .map { entities -> entities.map { it.toDomainObject() } }
                .collect {dbEvents ->
                    if (!_isDragging.value){
                        _localEvents.value = dbEvents
                    }
                }
        }

        viewModelScope.launch {
            repository.getScheduledEventsFlow()
                .collect { dbScheduledEvents ->
                    if (!_isDragging.value) {
                        _localScheduled.value = dbScheduledEvents
                    }
                }
        }

        viewModelScope.launch {
            snapshotFlow { scheduleNavSelector.intValue }
                .flatMapLatest { scheduleNavSelectorValue ->
                    repository.getDailyScheduledEventsFlow(scheduleNavSelectorValue)
                }.collect { dbScheduledEvents ->
                    if (!_isDragging.value) {
                        _localDayOfScheduled.value = dbScheduledEvents
                    }
                }
        }

        viewModelScope.launch {
            repository.getAppSettingsFlow()
                .collect { settings ->
                    _appSettings.value = settings
                }
        }

        viewModelScope.launch {
            repository.getHistoricalEventsFlow()
                .map { entities -> entities.map { it.toDomainObject() } }
                .collect {dbHistoricalEvents ->
                    _historicalEvents.value = dbHistoricalEvents
                }
        }

    }

    fun deselectEvent(){
        selectedEvent.value = ""
    }

    fun deleteSelectedEvent(){
        updateCurrentSecurityEvents(currentSecurityEvents.value.filter{it.id != selectedEvent.value})
        deselectEvent()
    }

    fun deleteSelectedScheduledEvent(){
        updateScheduledSecurityEvents(scheduledEvents.value.filter{it.id != selectedEvent.value})
        deselectEvent()
    }

    fun startDragging(){
        _isDragging.value = true
    }

    fun stopDragging(){
        viewModelScope.launch {
            repository.updateCurrentSecurityEvents(_localEvents.value.map { it.toEntity() })
            _isDragging.value = false
        }
    }

    fun stopDraggingScheduled(){
        viewModelScope.launch {

            repository.updateScheduledEvents(scheduledDayOfEvents.value + scheduledEvents.value.filter{it.dayOfWeek != scheduleNavSelector.intValue})
            _isDragging.value = false
        }
    }

    fun updateCurrentSecurityEvents(events: List<SecurityEvent>){
        viewModelScope.launch {
            repository.updateCurrentSecurityEvents(events.map { it.toEntity() })
        }
    }

    fun updateSecurityEvent(event: SecurityEvent){
        viewModelScope.launch {
            repository.updateSecurityEvent(event.toEntity())
        }
    }

    fun updateScheduledEvent(event: ScheduledEvent){
        viewModelScope.launch {
            repository.updateScheduledEvent(event)
        }
    }

    fun reorderSecurityEvents(from: Int, to: Int) {
        _localEvents.value = _localEvents.value.toMutableList().apply {
            add(to, removeAt(from))
        }
    }

    fun updateScheduledSecurityEvents(events: List<ScheduledEvent>){
        viewModelScope.launch {
            repository.updateScheduledEvents(events)
        }
    }

    fun reorderDayOfScheduledEvents(from: Int, to: Int) {
        _localDayOfScheduled.value = _localDayOfScheduled.value.toMutableList().apply {
            add(to, removeAt(from))
        }
    }

    fun updateLocation(lat: Double, long: Double){
        val results = floatArrayOf(0f,0f,0f)
        Location.distanceBetween(lat, long, _location.value.latitude, _location.value.longitude, results)
        if (results[0] > 10000){ //if further than 10 kilometers away
            baseLocation.value = Location(null).apply{latitude = lat; longitude = long}
            //ToDo: Trigger effects for new area
        }
        _location.value = Location(null).apply{latitude = lat; longitude = long}
    }

    fun updateAppSettings(newAppSettings: AppSettings){
        viewModelScope.launch{
            repository.updateAppSettings(newAppSettings)

        }
    }

    fun insertHistoricalEvents(events: List<SecurityEvent>){
        viewModelScope.launch{
            repository.insertHistoricalEventEntities(events.map{it.toHistoricalEntity()})
        }
    }

    fun deleteAllHistoricalEvents(){
        viewModelScope.launch {
            repository.deleteAllHistoricalEvents()
        }
    }

    fun formatTime(instant: Instant): String {
        return when (appSettings.value.timeFormat) {
            "MilitaryLocal" -> TimeFormatters.military24HourTimeOnly.format(instant)
            "MilitaryZulu" -> TimeFormatters.militaryZuluTimeOnly.format(instant)
            "Standard" -> TimeFormatters.standardTimeOnly.format(instant)
            else -> TimeFormatters.militaryLocalTimeOnly.format(instant)
        }
    }

    fun formatDateAndTime(instant: Instant): String {
        return when (appSettings.value.timeFormat) {
            "MilitaryLocal" -> TimeFormatters.military24HourWithDateAndTimezone.format(instant)
            "MilitaryZulu" -> TimeFormatters.militaryZuluWithDate.format(instant)
            "Standard" -> TimeFormatters.standardWithDate.format(instant)
            else -> TimeFormatters.military24HourWithDateAndTimezone.format(instant)
        }
    }

    fun formatDate(instant: Instant): String {
        return TimeFormatters.dateOnly.format(instant)
    }

}