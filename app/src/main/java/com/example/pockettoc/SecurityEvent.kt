/**
 * CS5520 - Fall 2025
 * Alexander Alling
 *
 * This file provides a class for SecurityEvents, as well as a Room entity for storing SecurityEvents in the database
 *  as well as functions for converting from one to the other
 */

package com.example.pockettoc

import android.location.Location
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

//domain model
data class SecurityEvent(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val notes: String = "",
    val eventPriority: EventPriority = EventPriority.NORMAL,
    val completed: Boolean = false,
    val timeCompleted: Instant? = null,
    val gpsStamp: Location? = null
)

//enum for domain model
enum class EventPriority{
    NORMAL,
    ANOMALY,
    INCIDENT
}

//database Entity
@Entity(tableName = "security_events")
data class SecurityEventEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val notes: String,
    val eventPriority: String,
    val completed: Boolean,
    val timeCompleted: Long?,
    val latitude: Double?,
    val longitude: Double?
)

@Entity(tableName = "historical_events")
data class HistoricalEventEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val notes: String,
    val eventPriority: String,
    val completed: Boolean,
    val timeCompleted: Long?,
    val latitude: Double?,
    val longitude: Double?
)

//map Domain Object to Entity Object
fun SecurityEvent.toEntity() = SecurityEventEntity(
    id = id,
    name = name,
    notes = notes,
    eventPriority = eventPriority.toString(),
    completed = completed,
    timeCompleted = timeCompleted?.toEpochMilli(),
    latitude = gpsStamp?.latitude,
    longitude = gpsStamp?.longitude
)

//map Entity Object to Domain Object
fun SecurityEventEntity.toDomainObject() = SecurityEvent(
    id = id,
    name = name,
    notes = notes,
    eventPriority = EventPriority.valueOf(eventPriority),
    completed = completed,
    timeCompleted = timeCompleted?.let {Instant.ofEpochMilli(timeCompleted)},
    gpsStamp = latitude?.let{longitude?.let{Location(null).apply{latitude = this@toDomainObject.latitude; longitude = this@toDomainObject.longitude}}}
)

//map historical entity to Domain Object
fun HistoricalEventEntity.toDomainObject() = SecurityEvent(
    id = id,
    name = name,
    notes = notes,
    eventPriority = EventPriority.valueOf(eventPriority),
    completed = completed,
    timeCompleted = timeCompleted?.let {Instant.ofEpochMilli(timeCompleted)},
    gpsStamp = latitude?.let{longitude?.let{Location(null).apply{latitude = this@toDomainObject.latitude; longitude = this@toDomainObject.longitude}}}
)

//map Event object to Historical Entity
fun SecurityEvent.toHistoricalEntity() = HistoricalEventEntity(
    id = id,
    name = name,
    notes = notes,
    eventPriority = eventPriority.toString(),
    completed = completed,
    timeCompleted = timeCompleted?.toEpochMilli(),
    latitude = gpsStamp?.latitude,
    longitude = gpsStamp?.longitude
)


//Entity for Daily lists of events
@Entity(tableName = "scheduled_events")
data class ScheduledEvent(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val dayOfWeek: Int, //map 1-7 to days of the week
    val name: String
)

fun ScheduledEvent.toSecurityEvent() = SecurityEvent(
    name = name
)

data class EmergencyLocation(
    val type: String, //police, fire, hospital
    val name: String,
    val location: Location
)