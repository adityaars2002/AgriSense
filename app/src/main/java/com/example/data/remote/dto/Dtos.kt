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
    @Json(name = "soil_type") val soilType: String? = null,
    @Json(name = "min_ph") val minPh: Double? = null,
    @Json(name = "max_ph") val maxPh: Double? = null,
    @Json(name = "min_temperature") val minTemperature: Double? = null,
    @Json(name = "max_temperature") val maxTemperature: Double? = null,
    @Json(name = "water_requirement") val waterRequirement: String? = null,
    @Json(name = "growing_duration") val growingDuration: String? = null,
    @Json(name = "fertilizer_information") val fertilizerInformation: String? = null,
    @Json(name = "general_information") val generalInformation: String? = null,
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
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "updated_at") val updatedAt: String? = null
)

@JsonClass(generateAdapter = true)
data class CropDetailsResponseDto(
    @Json(name = "success") val success: Boolean? = null,
    @Json(name = "data") val data: CropDto? = null
)

@JsonClass(generateAdapter = true)
data class PaginatedCropResponseDto(
    @Json(name = "success") val success: Boolean? = null,
    @Json(name = "data") val data: List<CropDto>? = null,
    @Json(name = "pagination") val pagination: PaginationDto? = null,
    @Json(name = "count") val count: Int? = null,
    @Json(name = "next") val next: String? = null,
    @Json(name = "previous") val previous: String? = null,
    @Json(name = "results") val results: List<CropDto>? = null
) {
    fun getCropList(): List<CropDto> = data ?: results ?: emptyList()
}

@JsonClass(generateAdapter = true)
data class PaginationDto(
    @Json(name = "count") val count: Int? = null,
    @Json(name = "next") val next: String? = null,
    @Json(name = "previous") val previous: String? = null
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
    @Json(name = "success") val success: Boolean? = null,
    @Json(name = "data") val data: RecommendationDataDto? = null,
    @Json(name = "recommended_crop") val recommendedCrop: String? = null,
    @Json(name = "crop") val crop: String? = null,
    @Json(name = "confidence") val confidence: Double? = null,
    @Json(name = "crop_id") val cropId: Int? = null,
    @Json(name = "crop_details") val cropDetails: CropDto? = null,
    @Json(name = "message") val message: String? = null
)

@JsonClass(generateAdapter = true)
data class RecommendationDataDto(
    @Json(name = "id") val id: Int? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "input") val input: RecommendationInputDto? = null,
    @Json(name = "recommendations") val recommendations: List<RecommendationItemDto>? = null
)

@JsonClass(generateAdapter = true)
data class RecommendationInputDto(
    @Json(name = "nitrogen") val nitrogen: Double? = null,
    @Json(name = "phosphorus") val phosphorus: Double? = null,
    @Json(name = "potassium") val potassium: Double? = null,
    @Json(name = "temperature") val temperature: Double? = null,
    @Json(name = "humidity") val humidity: Double? = null,
    @Json(name = "ph") val ph: Double? = null,
    @Json(name = "rainfall") val rainfall: Double? = null
)

@JsonClass(generateAdapter = true)
data class RecommendationItemDto(
    @Json(name = "rank") val rank: Int? = null,
    @Json(name = "crop") val crop: CropDto? = null,
    @Json(name = "score") val score: Double? = null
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
data class DiseasePredictionResponseDto(
    @Json(name = "success") val success: Boolean? = null,
    @Json(name = "data") val data: DiseasePredictionDataDto? = null,
    @Json(name = "prediction") val prediction: DiseasePredictionDto? = null,
    @Json(name = "top_3") val top3: List<DiseasePredictionDto>? = null,
    @Json(name = "message") val message: String? = null
)

@JsonClass(generateAdapter = true)
data class DiseasePredictionDataDto(
    @Json(name = "prediction") val prediction: DiseasePredictionDto? = null,
    @Json(name = "top_3") val top3: List<DiseasePredictionDto>? = null
)

@JsonClass(generateAdapter = true)
data class DiseasePredictionDto(
    @Json(name = "class_name") val className: String? = null,
    @Json(name = "crop") val crop: String? = null,
    @Json(name = "disease") val disease: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "score") val score: Double? = null
)

typealias DiseaseItemDto = DiseasePredictionDto
