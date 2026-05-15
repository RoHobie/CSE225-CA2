package com.studytracker.data.db

import androidx.room.*
import com.studytracker.data.model.StudyRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyRecordDao {
    @Query("SELECT * FROM study_records ORDER BY startTime DESC")
    fun getAllRecords(): Flow<List<StudyRecord>>

    @Query("SELECT * FROM study_records WHERE sessionId = :sessionId ORDER BY startTime DESC")
    fun getRecordsBySession(sessionId: Int): Flow<List<StudyRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: StudyRecord): Long

    @Query("SELECT COUNT(*) FROM study_records WHERE status = 'ATTENDED'")
    suspend fun getTotalAttended(): Int

    @Query("SELECT COUNT(*) FROM study_records WHERE status = 'MISSED'")
    suspend fun getTotalMissed(): Int

    @Query("SELECT SUM(duration) FROM study_records WHERE status != 'MISSED'")
    suspend fun getTotalDuration(): Long?

    @Query("SELECT AVG(duration) FROM study_records WHERE status != 'MISSED'")
    suspend fun getAvgDuration(): Double?
}
