package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.CropEntity
import com.example.data.local.entity.LocalRecommendationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CropDao {

    @Query("SELECT * FROM cached_crops ORDER BY name ASC")
    fun getAllCrops(): Flow<List<CropEntity>>

    @Query("SELECT * FROM cached_crops WHERE name LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchCrops(query: String): Flow<List<CropEntity>>

    @Query("SELECT * FROM cached_crops WHERE id = :id LIMIT 1")
    suspend fun getCropById(id: Int): CropEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrops(crops: List<CropEntity>)

    @Query("DELETE FROM cached_crops")
    suspend fun clearCrops()
}

@Dao
interface RecommendationHistoryDao {

    @Query("SELECT * FROM local_recommendations ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<LocalRecommendationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: LocalRecommendationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<LocalRecommendationEntity>)

    @Query("DELETE FROM local_recommendations")
    suspend fun clearHistory()
}
