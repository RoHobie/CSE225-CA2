package com.studytracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class Session(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val repeatDays: String,        // e.g. "MON,WED,FRI"
    val notificationTime: String,  // "HH:mm"
    val defaultDuration: Int,      // minutes
    val isActive: Boolean = true
)
