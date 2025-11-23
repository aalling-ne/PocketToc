package com.example.pockettoc

import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

object TimeFormatters {

    // ============================================
    // MILITARY TIME (ZULU/UTC) - DD HHMM(SS)Z MON YY
    // ============================================

    /**
     * Military Zulu with date: "15 1930 (45) Z NOV 24"
     * Standard DTG (Date Time Group) format
     */
    val militaryZuluWithDate = DateTimeFormatter
        .ofPattern("dd HHmm (ss) 'Z' MMM yy")
        .withZone(ZoneOffset.UTC)

    /**
     * Military Zulu time only: "1930 (45) Z"
     * Just the time portion in Zulu
     */
    val militaryZuluTimeOnly = DateTimeFormatter
        .ofPattern("HHmm (ss) 'Z'")
        .withZone(ZoneOffset.UTC)

    // ============================================
    // MILITARY TIME (LOCAL)
    // ============================================

    /**
     * Military local with date: "15 1430 (45) L NOV 24"
     * Uses 'L' to indicate local time (common military convention)
     */
    val militaryLocalWithDate = DateTimeFormatter
        .ofPattern("dd HHmm (ss) 'L' MMM yy")
        .withZone(ZoneId.systemDefault())

    /**
     * Military local time only: "1430 (45) L"
     */
    val militaryLocalTimeOnly = DateTimeFormatter
        .ofPattern("HHmm (ss) 'L'")
        .withZone(ZoneId.systemDefault())

    /**
     * Military local with timezone indicator: "15 1430 (45) EST NOV 24"
     * Shows actual timezone abbreviation instead of 'L'
     */
    val militaryLocalWithTimezone = DateTimeFormatter
        .ofPattern("dd HHmm (ss) zzz MMM yy")
        .withZone(ZoneId.systemDefault())

    /**
     * Military 24-hour with date: "15 NOV 2024 14:30:45"
     * Alternative military format that's more readable
     */
    val military24HourWithDate = DateTimeFormatter
        .ofPattern("dd MMM yyyy HH:mm:ss")
        .withZone(ZoneId.systemDefault())

    /**
     * Military 24-hour with date: "15 NOV 2024 14:30:45"
     * Alternative military format that's more readable
     */
    val military24HourWithDateAndTimezone = DateTimeFormatter
        .ofPattern("dd MMM yyyy HH:mm:ss zzz")
        .withZone(ZoneId.systemDefault())

    /**
     * Military 24-hour time only: "14:30:45"
     */
    val military24HourTimeOnly = DateTimeFormatter
        .ofPattern("HHmm:ss")
        .withZone(ZoneId.systemDefault())

    // ============================================
    // STANDARD AM/PM TIME
    // ============================================

    /**
     * Standard 12-hour with date: "Nov 15, 2024 2:30:45 PM"
     * Full date and time with AM/PM
     */
    val standardWithDate = DateTimeFormatter
        .ofPattern("MMM dd, yyyy h:mm:ss a")
        .withZone(ZoneId.systemDefault())

    /**
     * Standard 12-hour time only: "2:30:45 PM"
     */
    val standardTimeOnly = DateTimeFormatter
        .ofPattern("h:mm:ss a")
        .withZone(ZoneId.systemDefault())

    /**
     * Standard with day of week: "Fri, Nov 15, 2024 2:30:45 PM"
     */
    val standardWithDayOfWeek = DateTimeFormatter
        .ofPattern("EEE, MMM dd, yyyy h:mm:ss a")
        .withZone(ZoneId.systemDefault())

    /**
     * Compact standard format: "11/15/24 2:30:45 PM"
     */
    val standardCompact = DateTimeFormatter
        .ofPattern("MM/dd/yy h:mm:ss a")
        .withZone(ZoneId.systemDefault())

    /**
     * Standard time only (compact): "2:30:45p"
     * More compact AM/PM indicator
     */
    val standardTimeCompact = DateTimeFormatter
        .ofPattern("h:mm:ssa")
        .withZone(ZoneId.systemDefault())

    // ============================================
    // Date Only
    // ============================================

    /**
     * Standard time only (compact): "2:30:45p"
     * More compact AM/PM indicator
     */
    val dateOnly = DateTimeFormatter
        .ofPattern("MMM dd, yyyy")
        .withZone(ZoneId.systemDefault())
}