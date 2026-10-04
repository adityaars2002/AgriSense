package com.example.domain.model

data class Crop(
    val id: Int,
    val name: String,
    val category: String = "",
    val scientificName: String = "",
    val description: String = "",
    val nitrogenRange: ClosedFloatingPointRange<Double>? = null,
    val phosphorusRange: ClosedFloatingPointRange<Double>? = null,
    val potassiumRange: ClosedFloatingPointRange<Double>? = null,
    val temperatureRange: ClosedFloatingPointRange<Double>? = null,
    val humidityRange: ClosedFloatingPointRange<Double>? = null,
    val phRange: ClosedFloatingPointRange<Double>? = null,
    val rainfallRange: ClosedFloatingPointRange<Double>? = null,
    val growthDuration: String = "",
    val season: String = "",
    val imageUrl: String? = null,
    val soilType: String = "",
    val waterRequirement: String = "",
    val minPh: Double? = null,
    val maxPh: Double? = null,
    val minTemperature: Double? = null,
    val maxTemperature: Double? = null,
    val growingDuration: String = "",
    val fertilizerInformation: String = "",
    val generalInformation: String = ""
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

data class CropRecommendationItem(
    val rank: Int,
    val cropName: String,
    val score: Double,
    val cropId: Int?,
    val cropDetails: Crop?
)

data class SoilRecommendationResult(
    val recommendedCrop: String,
    val confidence: Double?,
    val cropId: Int?,
    val cropDetails: Crop?,
    val message: String?,
    val recommendations: List<CropRecommendationItem> = emptyList()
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
    val className: String = "",
    val crop: String,
    val disease: String,
    val status: String,
    val score: Double
) {
    val isHealthy: Boolean get() = status.equals("healthy", ignoreCase = true) || disease.equals("healthy", ignoreCase = true)
    val isDiseased: Boolean get() = status.equals("diseased", ignoreCase = true)
    val isUncertain: Boolean get() = status.equals("uncertain", ignoreCase = true)

    val diseaseFormatted: String
        get() = disease.replace("_", " ").split(" ").joinToString(" ") { word ->
            word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }
        }
}

data class DiseasePrediction(
    val topPrediction: DiseasePredictionItem,
    val top3: List<DiseasePredictionItem>,
    val disclaimer: String = "AI-assisted screening based on MobileNetV2. Not a definitive laboratory diagnosis. Consult an agronomist before applying chemical treatments."
)
