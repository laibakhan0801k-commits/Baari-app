package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.PredictiveRecommendation
import kotlinx.coroutines.flow.Flow

@Dao
interface PredictiveRecommendationDao {
    @Query("SELECT * FROM predictive_recommendations ORDER BY timestamp DESC")
    fun getAllRecommendations(): Flow<List<PredictiveRecommendation>>

    @Query("SELECT * FROM predictive_recommendations WHERE mohallaBlock = :mohallaBlock AND city = :city ORDER BY timestamp DESC")
    fun getRecommendationsForMohalla(mohallaBlock: String, city: String): Flow<List<PredictiveRecommendation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(recommendations: List<PredictiveRecommendation>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recommendation: PredictiveRecommendation)
}
