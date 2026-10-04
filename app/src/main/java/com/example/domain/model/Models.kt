package com.example.domain.model

data class Crop(
    val id: Int,
    val name: String,
    val category: String,
    val scientificName: String,
    val description: String,
    val nitrogenRange: ClosedFloatingPointRange<Double>?,
    val phosphorusRange: ClosedFloatingPointRange<Double>?,
    val potassiumRange: ClosedFloatingPointRange<Double>?,
    val temperatureRange: ClosedFloatingPointRange<Double>?,
    val humidityRange: ClosedFloatingPointRange<Double>?,
    val phRange: ClosedFloatingPointRange<Double>?,
    val rainfallRange: ClosedFloatingPointRange<Double>?,
    val growthDuration: String,
    val season: String,
    val imageUrl: String?,
    val soilType: String
)

data class SoilRecommendationRequest(
    val nitrogen: Double,
    val phosphorus: Double,
    val potassium: Double,
    val temperature: Double,
    val humidity: Double,
    val ph: Double,
    val rainfall: Double
)

data class SoilRecommendationResult(
    val recommendedCrop: String,
    val confidence: Double?,
    val cropId: Int?,
    val cropDetails: Crop?,
    val message: String?
)

data class RecommendationHistoryItem(
    val id: Int,
    val nitrogen: Double,
    val phosphorus: Double,
    val potassium: Double,
    val temperature: Double,
    val humidity: Double,
    val ph: Double,
    val rainfall: Double,
    val recommendedCrop: String,
    val confidence: Double?,
    val formattedDate: String
)

data class DiseasePredictionItem(
    val crop: String,
    val disease: String,
    val status: String,
    val score: Double
) {
    val isHealthy: Boolean get() = status.equals("Healthy", ignoreCase = true) || disease.equals("Healthy", ignoreCase = true)
    val confidencePercentage: String get() = "%.1f%%".format(score * 100)
}

data class DiseasePrediction(
    val topPrediction: DiseasePredictionItem,
    val top3: List<DiseasePredictionItem>,
    val disclaimer: String = "AI-assisted screening based on MobileNetV2. Not a definitive laboratory diagnosis. Consult an agronomist before applying chemical treatments."
)
