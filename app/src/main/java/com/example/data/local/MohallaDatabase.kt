package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.OfficialOutageData
import com.example.data.model.PredictiveRecommendation
import com.example.data.model.ResidentReport
import com.example.data.model.ServiceRequest
import com.example.data.model.UserFeedback

@Database(
    entities = [
        ResidentReport::class,
        OfficialOutageData::class,
        UserFeedback::class,
        PredictiveRecommendation::class,
        ServiceRequest::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MohallaDatabase : RoomDatabase() {
    abstract fun residentReportDao(): ResidentReportDao
    abstract fun officialOutageDao(): OfficialOutageDao
    abstract fun userFeedbackDao(): UserFeedbackDao
    abstract fun predictiveRecommendationDao(): PredictiveRecommendationDao
    abstract fun serviceRequestDao(): ServiceRequestDao

    companion object {
        @Volatile
        private var INSTANCE: MohallaDatabase? = null

        fun getDatabase(context: Context): MohallaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MohallaDatabase::class.java,
                    "mohalla_monitor_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
