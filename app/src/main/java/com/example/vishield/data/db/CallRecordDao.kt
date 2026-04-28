package com.example.vishield.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CallRecordDao {

    @Query("SELECT * FROM call_records ORDER BY timestamp DESC")
    fun getAllCalls(): Flow<List<CallRecord>>

    @Query("SELECT * FROM call_records WHERE status = 'suspicious' OR status = 'uncertain_suspicious' ORDER BY timestamp DESC")
    fun getSuspiciousCalls(): Flow<List<CallRecord>>

    @Insert
    suspend fun insert(call: CallRecord): Long

    @Query("DELETE FROM call_records WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT COUNT(*) FROM call_records")
    fun countAll(): Flow<Int>

    @Query("SELECT COUNT(*) FROM call_records WHERE status = 'suspicious'")
    fun countSuspicious(): Flow<Int>

    @Query("SELECT * FROM call_records WHERE status = 'suspicious' ORDER BY timestamp DESC LIMIT 1")
    fun getLastSuspiciousCall(): Flow<CallRecord?>

    @Query("DELETE FROM call_records")
    suspend fun deleteAll()

    @Query("UPDATE call_records SET status = :status, confidenceScore = :confidenceScore WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, confidenceScore: Int)

    @Query("UPDATE call_records SET durationSeconds = :duration WHERE id = :id")
    suspend fun updateDuration(id: Long, duration: Int)

    @Query("UPDATE call_records SET name = :number, phoneNumber = :number WHERE id = :id")
    suspend fun updateNumber(id: Long, number: String)
}
