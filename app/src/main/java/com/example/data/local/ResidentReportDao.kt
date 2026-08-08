package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ResidentReport
import kotlinx.coroutines.flow.Flow

@Dao
interface ResidentReportDao {
    @Query("SELECT * FROM resident_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<ResidentReport>>

    @Query("SELECT * FROM resident_reports WHERE mohallaBlock = :mohallaBlock AND city = :city ORDER BY timestamp DESC")
    fun getReportsForMohalla(mohallaBlock: String, city: String): Flow<List<ResidentReport>>

    @Query("SELECT * FROM resident_reports WHERE utilityType = :utilityType ORDER BY timestamp DESC")
    fun getReportsByUtility(utilityType: String): Flow<List<ResidentReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ResidentReport): Long

    @Query("UPDATE resident_reports SET upvotes = upvotes + 1 WHERE id = :id")
    suspend fun incrementUpvote(id: Long)

    @Query("UPDATE resident_reports SET isResolved = 1 WHERE id = :id")
    suspend fun markAsResolved(id: Long)

    @Query("DELETE FROM resident_reports WHERE id = :id")
    suspend fun deleteReport(id: Long)
}
