package com.example.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.CropDao
import com.example.data.local.dao.RecommendationHistoryDao
import com.example.data.local.entity.CropEntity
import com.example.data.local.entity.LocalRecommendationEntity

@Database(
    entities = [CropEntity::class, LocalRecommendationEntity::class],
    version = 3,
    exportSchema = false
)
abstract class SmartAgriDatabase : RoomDatabase() {

    abstract fun cropDao(): CropDao
    abstract fun recommendationHistoryDao(): RecommendationHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: SmartAgriDatabase? = null

        fun getInstance(context: Context): SmartAgriDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SmartAgriDatabase::class.java,
                    "smart_agriculture_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
