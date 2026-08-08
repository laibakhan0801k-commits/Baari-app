package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_feedback")
data class UserFeedback(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val targetId: String, // Alert ID or Recommendation ID
    val targetType: String, // "ALERT", "RECOMMENDATION", "REPORT"
    val isHelpful: Boolean,
    val accuracyRating: Int, // 1 to 5 stars
    val comments: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
