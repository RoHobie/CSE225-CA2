package com.studytracker.data.repository

import android.content.Context
import com.studytracker.data.db.AppDatabase
import com.studytracker.data.model.Session
import com.studytracker.data.model.StudyRecord
import kotlinx.coroutines.flow.Flow

class StudyRepository(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val sessionDao = db.sessionDao()
    private val recordDao = db.studyRecordDao()

    // Sessions
    fun getAllSessions(): Flow<List<Session>> = sessionDao.getAllSessions()
    fun getActiveSessions(): Flow<List<Session>> = sessionDao.getActiveSessions()
    suspend fun getSessionById(id: Int) = sessionDao.getSessionById(id)
    suspend fun insertSession(session: Session) = sessionDao.insertSession(session)
    suspend fun deleteSession(session: Session) = sessionDao.deleteSession(session)
    suspend fun updateSession(session: Session) = sessionDao.updateSession(session)

    // Records
    fun getAllRecords(): Flow<List<StudyRecord>> = recordDao.getAllRecords()
    suspend fun insertRecord(record: StudyRecord) = recordDao.insertRecord(record)
    suspend fun getTotalAttended() = recordDao.getTotalAttended()
    suspend fun getTotalMissed() = recordDao.getTotalMissed()
    suspend fun getTotalDuration() = recordDao.getTotalDuration() ?: 0L
    suspend fun getAvgDuration() = recordDao.getAvgDuration() ?: 0.0
}
