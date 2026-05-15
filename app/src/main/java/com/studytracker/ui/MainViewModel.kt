package com.studytracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.studytracker.alarm.AlarmScheduler
import com.studytracker.data.model.Session
import com.studytracker.data.model.SessionStatus
import com.studytracker.data.model.StudyRecord
import com.studytracker.data.repository.StudyRepository
import com.studytracker.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StatsData(
    val totalAttended: Int = 0,
    val totalMissed: Int = 0,
    val totalDurationMs: Long = 0L,
    val avgDurationMs: Double = 0.0
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StudyRepository(application)
    private val prefs = UserPreferencesRepository(application)

    val sessions: StateFlow<List<Session>> = repository.getAllSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _stats = MutableStateFlow(StatsData())
    val stats: StateFlow<StatsData> = _stats.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        loadStats()
    }

    fun createSession(session: Session) {
        viewModelScope.launch {
            val id = repository.insertSession(session)
            val saved = session.copy(id = id.toInt())
            AlarmScheduler.scheduleSession(getApplication(), saved)
            _toastMessage.value = "Session '${session.name}' created!"
        }
    }

    fun deleteSession(session: Session) {
        viewModelScope.launch {
            AlarmScheduler.cancelSession(getApplication(), session)
            repository.deleteSession(session)
            _toastMessage.value = "Session deleted"
        }
    }

    fun saveStudyRecord(sessionId: Int, sessionName: String, startMs: Long, durationMs: Long, status: SessionStatus) {
        viewModelScope.launch {
            val record = StudyRecord(
                sessionId = sessionId,
                sessionName = sessionName,
                startTime = startMs,
                endTime = startMs + durationMs,
                duration = durationMs,
                status = status
            )
            repository.insertRecord(record)
            loadStats()
        }
    }

    private fun loadStats() {
        viewModelScope.launch {
            _stats.value = StatsData(
                totalAttended = repository.getTotalAttended(),
                totalMissed = repository.getTotalMissed(),
                totalDurationMs = repository.getTotalDuration(),
                avgDurationMs = repository.getAvgDuration()
            )
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
