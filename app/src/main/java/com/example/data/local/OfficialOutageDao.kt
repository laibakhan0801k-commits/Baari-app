package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.OfficialOutageData
import kotlinx.coroutines.flow.Flow

@Dao
interface OfficialOutageDao {
    @Query("SELECT * FROM official_outages ORDER BY startTime DESC")
    fun getAllOfficialOutages(): Flow<List<OfficialOutageData>>

    @Query("SELECT * FROM official_outages WHERE mohallaBlock = :mohallaBlock AND city = :city ORDER BY startTime DESC")
    fun getOfficialOutagesForMohalla(mohallaBlock: String, city: String): Flow<List<OfficialOutageData>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(outages: List<OfficialOutageData>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(outage: OfficialOutageData)

    @Query("DELETE FROM official_outages WHERE id = :id")
    suspend fun deleteById(id: String)
}
