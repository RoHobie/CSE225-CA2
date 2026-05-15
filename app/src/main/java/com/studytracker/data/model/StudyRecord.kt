package com.studytracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SessionStatus { ATTENDED, MISSED, PARTIAL }

@Entity(tableName = "study_records")
data class StudyRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessionId: Int,
    val sessionName: String,
    val startTime: Long,
    val endTime: Long,
    val duration: Long,   // millis
    val status: SessionStatus
)
