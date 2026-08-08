package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.ServiceRequest
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceRequestDao {
    @Query("SELECT * FROM service_requests ORDER BY createdAt DESC")
    fun getAllRequests(): Flow<List<ServiceRequest>>

    @Query("SELECT * FROM service_requests WHERE requestId = :id")
    suspend fun getRequestById(id: String): ServiceRequest?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: ServiceRequest)

    @Query("UPDATE service_requests SET status = :status, updatedAt = :timestamp WHERE requestId = :id")
    suspend fun updateStatus(id: String, status: String, timestamp: Long)
}
