package com.example.data.mapper

import com.example.data.local.entity.CropEntity
import com.example.data.local.entity.LocalRecommendationEntity
import com.example.data.remote.dto.CropDto
import com.example.data.remote.dto.DiseaseItemDto
import com.example.data.remote.dto.DiseasePredictionResponseDto
import com.example.data.remote.dto.RecommendationHistoryItemDto
import com.example.data.remote.dto.RecommendationRequestDto
import com.example.data.remote.dto.RecommendationResponseDto
import com.example.domain.model.Crop
import com.example.domain.model.DiseasePrediction
import com.example.domain.model.DiseasePredictionItem
import com.example.domain.model.RecommendationHistoryItem
import com.example.domain.model.SoilRecommendationRequest
import com.example.domain.model.SoilRecommendationResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun CropDto.toDomain(): Crop {
    return Crop(
        id = id ?: 0,
        name = name?.replaceFirstChar { it.uppercase() } ?: "Unknown Crop",
        category = category ?: "General",
        scientificName = scientificName ?: "",
        description = description ?: "Optimal crop for designated soil and climate conditions.",
        nitrogenRange = if (nitrogenMin != null && nitrogenMax != null) nitrogenMin..nitrogenMax else null,
        phosphorusRange = if (phosphorusMin != null && phosphorusMax != null) phosphorusMin..phosphorusMax else null,
        potassiumRange = if (potassiumMin != null && potassiumMax != null) potassiumMin..potassiumMax else null,
        temperatureRange = if (temperatureMin != null && temperatureMax != null) temperatureMin..temperatureMax else null,
        humidityRange = if (humidityMin != null && humidityMax != null) humidityMin..humidityMax else null,
        phRange = if (phMin != null && phMax != null) phMin..phMax else null,
        rainfallRange = if (rainfallMin != null && rainfallMax != null) rainfallMin..rainfallMax else null,
        growthDuration = growthDuration ?: "90 - 120 days",
        season = season ?: "Seasonal",
        imageUrl = imageUrl ?: image,
        soilType = soilType ?: "Loamy / Alluvial"
    )
}

fun CropDto.toEntity(): CropEntity {
    return CropEntity(
        id = id ?: 0,
        name = name?.replaceFirstChar { it.uppercase() } ?: "Unknown Crop",
        category = category ?: "General",
        scientificName = scientificName ?: "",
        description = description ?: "",
        nitrogenMin = nitrogenMin,
        nitrogenMax = nitrogenMax,
        phosphorusMin = phosphorusMin,
        phosphorusMax = phosphorusMax,
        potassiumMin = potassiumMin,
        potassiumMax = potassiumMax,
        temperatureMin = temperatureMin,
        temperatureMax = temperatureMax,
        humidityMin = humidityMin,
        humidityMax = humidityMax,
        phMin = phMin,
        phMax = phMax,
        rainfallMin = rainfallMin,
        rainfallMax = rainfallMax,
        growthDuration = growthDuration ?: "",
        season = season ?: "",
        imageUrl = imageUrl ?: image,
        soilType = soilType ?: ""
    )
}

fun CropEntity.toDomain(): Crop {
    return Crop(
        id = id,
        name = name,
        category = category,
        scientificName = scientificName,
        description = description.ifBlank { "Optimal crop for designated soil and climate conditions." },
        nitrogenRange = if (nitrogenMin != null && nitrogenMax != null) nitrogenMin..nitrogenMax else null,
        phosphorusRange = if (phosphorusMin != null && phosphorusMax != null) phosphorusMin..phosphorusMax else null,
        potassiumRange = if (potassiumMin != null && potassiumMax != null) potassiumMin..potassiumMax else null,
        temperatureRange = if (temperatureMin != null && temperatureMax != null) temperatureMin..temperatureMax else null,
        humidityRange = if (humidityMin != null && humidityMax != null) humidityMin..humidityMax else null,
        phRange = if (phMin != null && phMax != null) phMin..phMax else null,
        rainfallRange = if (rainfallMin != null && rainfallMax != null) rainfallMin..rainfallMax else null,
        growthDuration = growthDuration.ifBlank { "90 - 120 days" },
        season = season.ifBlank { "Seasonal" },
        imageUrl = imageUrl,
        soilType = soilType.ifBlank { "Loamy / Alluvial" }
    )
}

fun SoilRecommendationRequest.toDto(): RecommendationRequestDto {
    return RecommendationRequestDto(
        nitrogen = nitrogen,
        phosphorus = phosphorus,
        potassium = potassium,
        temperature = temperature,
        humidity = humidity,
        ph = ph,
        rainfall = rainfall
    )
}

fun RecommendationResponseDto.toDomain(): SoilRecommendationResult {
    val detectedName = recommendedCrop ?: crop ?: "Unknown Crop"
    return SoilRecommendationResult(
        recommendedCrop = detectedName.replaceFirstChar { it.uppercase() },
        confidence = confidence,
        cropId = cropId,
        cropDetails = cropDetails?.toDomain(),
        message = message
    )
}

fun RecommendationHistoryItemDto.toDomain(): RecommendationHistoryItem {
    val dateStr = createdAt ?: timestamp ?: SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
    return RecommendationHistoryItem(
        id = id ?: 0,
        nitrogen = nitrogen ?: 0.0,
        phosphorus = phosphorus ?: 0.0,
        potassium = potassium ?: 0.0,
        temperature = temperature ?: 0.0,
        humidity = humidity ?: 0.0,
        ph = ph ?: 0.0,
        rainfall = rainfall ?: 0.0,
        recommendedCrop = (recommendedCrop ?: crop ?: "Recommended Crop").replaceFirstChar { it.uppercase() },
        confidence = confidence,
        formattedDate = dateStr
    )
}

fun LocalRecommendationEntity.toDomain(): RecommendationHistoryItem {
    return RecommendationHistoryItem(
        id = id,
        nitrogen = nitrogen,
        phosphorus = phosphorus,
        potassium = potassium,
        temperature = temperature,
        humidity = humidity,
        ph = ph,
        rainfall = rainfall,
        recommendedCrop = recommendedCrop.replaceFirstChar { it.uppercase() },
        confidence = confidence,
        formattedDate = createdAt
    )
}

fun DiseaseItemDto.toDomain(): DiseasePredictionItem {
    return DiseasePredictionItem(
        crop = crop?.replaceFirstChar { it.uppercase() } ?: "Plant",
        disease = disease ?: "Unknown Condition",
        status = status ?: if (disease?.contains("healthy", ignoreCase = true) == true) "Healthy" else "Diseased",
        score = score ?: 0.0
    )
}

fun DiseasePredictionResponseDto.toDomain(): DiseasePrediction {
    val top = prediction?.toDomain() ?: DiseasePredictionItem(
        crop = "Plant",
        disease = "Undetected",
        status = "Unknown",
        score = 0.0
    )
    val list = top3?.map { it.toDomain() } ?: listOf(top)
    return DiseasePrediction(
        topPrediction = top,
        top3 = list
    )
}
