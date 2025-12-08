package com.example.pockettoc

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey
    val id: Int = 0,

    val theme: String = "light",

    val label1: String = "Sunday",
    val label2: String = "Monday",
    val label3: String = "Tuesday",
    val label4: String = "Wednesday",
    val label5: String = "Thursday",
    val label6: String = "Friday",
    val label7: String = "Saturday",

    val timeFormat: String = "MilitaryLocal",

    val defaultEmail: String = "",

    val displayNotes: Boolean = false,

    val exportOnCompleteDay: Boolean = true,
    val exportWithAttachment: Boolean = true,

    val reportHeader: String = "DETAIL:",
    val reportFooter: String = "NOTES:\n\nCONTACTS:\n"
)
