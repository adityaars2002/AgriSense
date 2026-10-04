package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_crops")
data class CropEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val category: String,
    val scientificName: String,
    val description: String,
    val nitrogenMin: Double?,
    val nitrogenMax: Double?,
    val phosphorusMin: Double?,
    val phosphorusMax: Double?,
    val potassiumMin: Double?,
    val potassiumMax: Double?,
    val temperatureMin: Double?,
    val temperatureMax: Double?,
    val humidityMin: Double?,
    val humidityMax: Double?,
    val phMin: Double?,
    val phMax: Double?,
    val rainfallMin: Double?,
    val rainfallMax: Double?,
    val growthDuration: String,
    val season: String,
    val imageUrl: String?,
    val soilType: String,
    val waterRequirement: String = "",
    val fertilizerInformation: String = "",
    val generalInformation: String = "",
    val cachedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_recommendations")
data class LocalRecommendationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val remoteId: Int? = null,
    val nitrogen: Double,
    val phosphorus: Double,
    val potassium: Double,
    val temperature: Double,
    val humidity: Double,
    val ph: Double,
    val rainfall: Double,
    val recommendedCrop: String,
    val confidence: Double?,
    val createdAt: String,
    val timestamp: Long = System.currentTimeMillis()
)
