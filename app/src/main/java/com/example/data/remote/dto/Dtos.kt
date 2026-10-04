package com.example.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CropDto(
    @Json(name = "id") val id: Int? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "category") val category: String? = null,
    @Json(name = "scientific_name") val scientificName: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "nitrogen_min") val nitrogenMin: Double? = null,
    @Json(name = "nitrogen_max") val nitrogenMax: Double? = null,
    @Json(name = "phosphorus_min") val phosphorusMin: Double? = null,
    @Json(name = "phosphorus_max") val phosphorusMax: Double? = null,
    @Json(name = "potassium_min") val potassiumMin: Double? = null,
    @Json(name = "potassium_max") val potassiumMax: Double? = null,
    @Json(name = "temperature_min") val temperatureMin: Double? = null,
    @Json(name = "temperature_max") val temperatureMax: Double? = null,
    @Json(name = "humidity_min") val humidityMin: Double? = null,
    @Json(name = "humidity_max") val humidityMax: Double? = null,
    @Json(name = "ph_min") val phMin: Double? = null,
    @Json(name = "ph_max") val phMax: Double? = null,
    @Json(name = "rainfall_min") val rainfallMin: Double? = null,
    @Json(name = "rainfall_max") val rainfallMax: Double? = null,
    @Json(name = "growth_duration") val growthDuration: String? = null,
    @Json(name = "season") val season: String? = null,
    @Json(name = "image") val image: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "soil_type") val soilType: String? = null
)

@JsonClass(generateAdapter = true)
data class PaginatedCropResponseDto(
    @Json(name = "count") val count: Int? = null,
    @Json(name = "next") val next: String? = null,
    @Json(name = "previous") val previous: String? = null,
    @Json(name = "results") val results: List<CropDto>? = null
)

@JsonClass(generateAdapter = true)
data class RecommendationRequestDto(
    @Json(name = "nitrogen") val nitrogen: Double,
    @Json(name = "phosphorus") val phosphorus: Double,
    @Json(name = "potassium") val potassium: Double,
    @Json(name = "temperature") val temperature: Double,
    @Json(name = "humidity") val humidity: Double,
    @Json(name = "ph") val ph: Double,
    @Json(name = "rainfall") val rainfall: Double
)

@JsonClass(generateAdapter = true)
data class RecommendationResponseDto(
    @Json(name = "recommended_crop") val recommendedCrop: String? = null,
    @Json(name = "crop") val crop: String? = null,
    @Json(name = "confidence") val confidence: Double? = null,
    @Json(name = "crop_id") val cropId: Int? = null,
    @Json(name = "crop_details") val cropDetails: CropDto? = null,
    @Json(name = "message") val message: String? = null
)

@JsonClass(generateAdapter = true)
data class RecommendationHistoryItemDto(
    @Json(name = "id") val id: Int? = null,
    @Json(name = "nitrogen") val nitrogen: Double? = null,
    @Json(name = "phosphorus") val phosphorus: Double? = null,
    @Json(name = "potassium") val potassium: Double? = null,
    @Json(name = "temperature") val temperature: Double? = null,
    @Json(name = "humidity") val humidity: Double? = null,
    @Json(name = "ph") val ph: Double? = null,
    @Json(name = "rainfall") val rainfall: Double? = null,
    @Json(name = "recommended_crop") val recommendedCrop: String? = null,
    @Json(name = "crop") val crop: String? = null,
    @Json(name = "confidence") val confidence: Double? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "timestamp") val timestamp: String? = null
)

@JsonClass(generateAdapter = true)
data class PaginatedHistoryResponseDto(
    @Json(name = "count") val count: Int? = null,
    @Json(name = "next") val next: String? = null,
    @Json(name = "previous") val previous: String? = null,
    @Json(name = "results") val results: List<RecommendationHistoryItemDto>? = null
)

@JsonClass(generateAdapter = true)
data class DiseaseItemDto(
    @Json(name = "crop") val crop: String? = null,
    @Json(name = "disease") val disease: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "score") val score: Double? = null
)

@JsonClass(generateAdapter = true)
data class DiseasePredictionResponseDto(
    @Json(name = "prediction") val prediction: DiseaseItemDto? = null,
    @Json(name = "top_3") val top3: List<DiseaseItemDto>? = null,
    @Json(name = "message") val message: String? = null
)
