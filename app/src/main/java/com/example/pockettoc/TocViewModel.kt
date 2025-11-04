package com.example.pockettoc

import android.app.Application
import androidx.compose.runtime.mutableIntStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class TocViewModel(application: Application) : AndroidViewModel(application) {

    val navSelector = mutableIntStateOf(1)

    //repository type
    private val repository: TocRepository = TocDatabase.getInstance(application)
        .tocDao()
        .let { TocRepository(it) }

    private val _isDragging = MutableStateFlow(false)
    private val _localEvents = MutableStateFlow<List<SecurityEvent>>(emptyList())

    val currentSecurityEvents: StateFlow<List<SecurityEvent>> = _localEvents

    init{
        viewModelScope.launch {
            repository.getCurrentSecurityEventsFlow()
                .map { entities -> entities.map { it.toDomainObject() } }
                .collect {dbEvents ->
                    if (!_isDragging.value){
                        _localEvents.value = dbEvents
                    }
                }
        }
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

    fun updateCurrentSecurityEvents(events: List<SecurityEvent>){
        viewModelScope.launch {
            repository.updateCurrentSecurityEvents(events.map { it.toEntity() })
        }
    }

    fun reorderSecurityEvents(from: Int, to: Int) {
        _localEvents.value = _localEvents.value.toMutableList().apply {
            add(to, removeAt(from))
        }
    }

    fun markFirstNonCompletedSecurityEvent(){

    }

    //fun updateScheduledSecurityEvents(events: List<SecurityEvent>, dayOfWeek: DayOfWeek){}
}