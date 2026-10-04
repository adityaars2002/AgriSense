package com.example.data.mapper

import com.example.data.local.entity.CropEntity
import com.example.data.local.entity.LocalRecommendationEntity
import com.example.data.remote.dto.CropDto
import com.example.data.remote.dto.DiseasePredictionDto
import com.example.data.remote.dto.DiseasePredictionResponseDto
import com.example.data.remote.dto.RecommendationHistoryItemDto
import com.example.data.remote.dto.RecommendationRequestDto
import com.example.data.remote.dto.RecommendationResponseDto
import com.example.domain.model.Crop
import com.example.domain.model.CropRecommendationItem
import com.example.domain.model.DiseasePrediction
import com.example.domain.model.DiseasePredictionItem
import com.example.domain.model.RecommendationHistoryItem
import com.example.domain.model.SoilRecommendationRequest
import com.example.domain.model.SoilRecommendationResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun String.formatCropName(): String {
    if (isBlank()) return ""
    return replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
}

fun CropDto.toDomain(): Crop {
    val duration = growingDuration?.takeIf { it.isNotBlank() }
        ?: growthDuration?.takeIf { it.isNotBlank() }
        ?: ""
    val pMin = minPh ?: phMin
    val pMax = maxPh ?: phMax
    val tMin = minTemperature ?: temperatureMin
    val tMax = maxTemperature ?: temperatureMax
    val desc = description?.takeIf { it.isNotBlank() }
        ?: generalInformation?.takeIf { it.isNotBlank() }
        ?: ""

    val rawName = name ?: ""

    return Crop(
        id = id ?: 0,
        name = rawName.formatCropName(),
        category = category ?: "",
        scientificName = scientificName ?: "",
        description = desc,
        nitrogenRange = if (nitrogenMin != null && nitrogenMax != null) nitrogenMin..nitrogenMax else null,
        phosphorusRange = if (phosphorusMin != null && phosphorusMax != null) phosphorusMin..phosphorusMax else null,
        potassiumRange = if (potassiumMin != null && potassiumMax != null) potassiumMin..potassiumMax else null,
        temperatureRange = if (tMin != null && tMax != null) tMin..tMax else null,
        humidityRange = if (humidityMin != null && humidityMax != null) humidityMin..humidityMax else null,
        phRange = if (pMin != null && pMax != null) pMin..pMax else null,
        rainfallRange = if (rainfallMin != null && rainfallMax != null) rainfallMin..rainfallMax else null,
        growthDuration = duration,
        season = season ?: "",
        imageUrl = imageUrl ?: image,
        soilType = soilType ?: "",
        waterRequirement = waterRequirement ?: "",
        minPh = pMin,
        maxPh = pMax,
        minTemperature = tMin,
        maxTemperature = tMax,
        growingDuration = duration,
        fertilizerInformation = fertilizerInformation ?: "",
        generalInformation = generalInformation ?: ""
    )
}

fun CropDto.toEntity(): CropEntity {
    val duration = growingDuration?.takeIf { it.isNotBlank() }
        ?: growthDuration?.takeIf { it.isNotBlank() }
        ?: ""
    val pMin = minPh ?: phMin
    val pMax = maxPh ?: phMax
    val tMin = minTemperature ?: temperatureMin
    val tMax = maxTemperature ?: temperatureMax
    val desc = description?.takeIf { it.isNotBlank() }
        ?: generalInformation?.takeIf { it.isNotBlank() }
        ?: ""

    val rawName = name ?: ""

    return CropEntity(
        id = id ?: 0,
        name = rawName.formatCropName(),
        category = category ?: "",
        scientificName = scientificName ?: "",
        description = desc,
        nitrogenMin = nitrogenMin,
        nitrogenMax = nitrogenMax,
        phosphorusMin = phosphorusMin,
        phosphorusMax = phosphorusMax,
        potassiumMin = potassiumMin,
        potassiumMax = potassiumMax,
        temperatureMin = tMin,
        temperatureMax = tMax,
        humidityMin = humidityMin,
        humidityMax = humidityMax,
        phMin = pMin,
        phMax = pMax,
        rainfallMin = rainfallMin,
        rainfallMax = rainfallMax,
        growthDuration = duration,
        season = season ?: "",
        imageUrl = imageUrl ?: image,
        soilType = soilType ?: "",
        waterRequirement = waterRequirement ?: "",
        fertilizerInformation = fertilizerInformation ?: "",
        generalInformation = generalInformation ?: ""
    )
}

fun CropEntity.toDomain(): Crop {
    val pMin = phMin
    val pMax = phMax
    val tMin = temperatureMin
    val tMax = temperatureMax

    return Crop(
        id = id,
        name = name.formatCropName(),
        category = category,
        scientificName = scientificName,
        description = description,
        nitrogenRange = if (nitrogenMin != null && nitrogenMax != null) nitrogenMin..nitrogenMax else null,
        phosphorusRange = if (phosphorusMin != null && phosphorusMax != null) phosphorusMin..phosphorusMax else null,
        potassiumRange = if (potassiumMin != null && potassiumMax != null) potassiumMin..potassiumMax else null,
        temperatureRange = if (tMin != null && tMax != null) tMin..tMax else null,
        humidityRange = if (humidityMin != null && humidityMax != null) humidityMin..humidityMax else null,
        phRange = if (pMin != null && pMax != null) pMin..pMax else null,
        rainfallRange = if (rainfallMin != null && rainfallMax != null) rainfallMin..rainfallMax else null,
        growthDuration = growthDuration,
        season = season,
        imageUrl = imageUrl,
        soilType = soilType,
        waterRequirement = waterRequirement,
        minPh = pMin,
        maxPh = pMax,
        minTemperature = tMin,
        maxTemperature = tMax,
        growingDuration = growthDuration,
        fertilizerInformation = fertilizerInformation,
        generalInformation = generalInformation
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
    val items = data?.recommendations?.mapNotNull { itemDto ->
        val cropDto = itemDto.crop
        val rawName = cropDto?.name
        val cropName = rawName?.replaceFirstChar { it.uppercase() } ?: return@mapNotNull null
        val score = itemDto.score ?: 0.0
        val rank = itemDto.rank ?: 1
        CropRecommendationItem(
            rank = rank,
            cropName = cropName,
            score = score,
            cropId = cropDto.id,
            cropDetails = cropDto.toDomain()
        )
    } ?: emptyList()

    val topRecommendation = items.firstOrNull()

    val topCropName = topRecommendation?.cropName
        ?: recommendedCrop?.replaceFirstChar { it.uppercase() }
        ?: crop?.replaceFirstChar { it.uppercase() }
        ?: "Unknown Crop"

    val topScore = topRecommendation?.score ?: confidence
    val topCropId = topRecommendation?.cropId ?: cropId
    val topCropDetails = topRecommendation?.cropDetails ?: cropDetails?.toDomain()

    return SoilRecommendationResult(
        recommendedCrop = topCropName,
        confidence = topScore,
        cropId = topCropId,
        cropDetails = topCropDetails,
        message = message,
        recommendations = items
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

fun DiseasePredictionDto.toDomain(): DiseasePredictionItem {
    val rawCrop = crop?.takeIf { it.isNotBlank() } ?: "Plant"
    val rawDisease = disease?.takeIf { it.isNotBlank() } ?: "Condition"
    val rawStatus = status?.takeIf { it.isNotBlank() }
        ?: if (rawDisease.contains("healthy", ignoreCase = true)) "healthy" else "diseased"
    val rawClassName = className ?: ""

    return DiseasePredictionItem(
        className = rawClassName,
        crop = rawCrop.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
        disease = rawDisease,
        status = rawStatus,
        score = score ?: 0.0
    )
}

fun DiseasePredictionResponseDto.toDomain(): DiseasePrediction {
    val predictionDto = data?.prediction ?: prediction
    val top3Dtos = data?.top3 ?: top3

    val topDomain = predictionDto?.toDomain() ?: DiseasePredictionItem(
        className = "",
        crop = "Plant",
        disease = "Undetected",
        status = "Unknown",
        score = 0.0
    )

    val top3Domain = top3Dtos?.map { it.toDomain() }?.ifEmpty { null } ?: listOf(topDomain)

    return DiseasePrediction(
        topPrediction = topDomain,
        top3 = top3Domain
    )
}
