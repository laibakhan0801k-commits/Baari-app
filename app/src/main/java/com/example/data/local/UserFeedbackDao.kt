package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.UserFeedback
import kotlinx.coroutines.flow.Flow

@Dao
interface UserFeedbackDao {
    @Query("SELECT * FROM user_feedback ORDER BY timestamp DESC")
    fun getAllFeedback(): Flow<List<UserFeedback>>

    @Query("SELECT * FROM user_feedback WHERE targetId = :targetId")
    fun getFeedbackForTarget(targetId: String): Flow<List<UserFeedback>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedback(feedback: UserFeedback): Long
}
