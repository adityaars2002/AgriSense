package com.example.domain.usecase

import com.example.domain.model.Crop
import com.example.domain.model.DiseasePrediction
import com.example.domain.model.RecommendationHistoryItem
import com.example.domain.model.SoilRecommendationRequest
import com.example.domain.model.SoilRecommendationResult
import com.example.domain.repository.AgricultureRepository
import com.example.utils.Resource
import kotlinx.coroutines.flow.Flow
import java.io.File

class GetCropsUseCase(private val repository: AgricultureRepository) {
    operator fun invoke(page: Int = 1, pageSize: Int = 20, forceRefresh: Boolean = false): Flow<Resource<List<Crop>>> {
        return repository.getCrops(page, pageSize, forceRefresh)
    }
}

class GetCropDetailsUseCase(private val repository: AgricultureRepository) {
    suspend operator fun invoke(id: Int): Resource<Crop> {
        return repository.getCropDetails(id)
    }
}

class RecommendCropUseCase(private val repository: AgricultureRepository) {
    suspend operator fun invoke(request: SoilRecommendationRequest): Resource<SoilRecommendationResult> {
        return repository.recommendCrop(request)
    }
}

class DetectDiseaseUseCase(private val repository: AgricultureRepository) {
    suspend operator fun invoke(imageFile: File): Resource<DiseasePrediction> {
        return repository.predictDisease(imageFile)
    }
}

class GetRecommendationHistoryUseCase(private val repository: AgricultureRepository) {
    operator fun invoke(page: Int = 1, pageSize: Int = 20, forceRefresh: Boolean = false): Flow<Resource<List<RecommendationHistoryItem>>> {
        return repository.getRecommendationHistory(page, pageSize, forceRefresh)
    }
}

data class SoilValidationResult(
    val isValid: Boolean,
    val nitrogenError: String? = null,
    val phosphorusError: String? = null,
    val potassiumError: String? = null,
    val temperatureError: String? = null,
    val humidityError: String? = null,
    val phError: String? = null,
    val rainfallError: String? = null
)

class ValidateSoilInputsUseCase {
    operator fun invoke(
        nStr: String,
        pStr: String,
        kStr: String,
        tempStr: String,
        humidityStr: String,
        phStr: String,
        rainfallStr: String
    ): SoilValidationResult {
        var isValid = true

        val nVal = nStr.toDoubleOrNull()
        val nError = when {
            nStr.isBlank() -> { isValid = false; "Nitrogen is required" }
            nVal == null -> { isValid = false; "Enter a valid number" }
            nVal < 0 || nVal > 250 -> { isValid = false; "Range: 0 - 250 mg/kg" }
            else -> null
        }

        val pVal = pStr.toDoubleOrNull()
        val pError = when {
            pStr.isBlank() -> { isValid = false; "Phosphorus is required" }
            pVal == null -> { isValid = false; "Enter a valid number" }
            pVal < 0 || pVal > 250 -> { isValid = false; "Range: 0 - 250 mg/kg" }
            else -> null
        }

        val kVal = kStr.toDoubleOrNull()
        val kError = when {
            kStr.isBlank() -> { isValid = false; "Potassium is required" }
            kVal == null -> { isValid = false; "Enter a valid number" }
            kVal < 0 || kVal > 300 -> { isValid = false; "Range: 0 - 300 mg/kg" }
            else -> null
        }

        val tempVal = tempStr.toDoubleOrNull()
        val tempError = when {
            tempStr.isBlank() -> { isValid = false; "Temperature is required" }
            tempVal == null -> { isValid = false; "Enter a valid number" }
            tempVal < -10 || tempVal > 60 -> { isValid = false; "Range: -10°C to 60°C" }
            else -> null
        }

        val humVal = humidityStr.toDoubleOrNull()
        val humError = when {
            humidityStr.isBlank() -> { isValid = false; "Humidity is required" }
            humVal == null -> { isValid = false; "Enter a valid number" }
            humVal < 0 || humVal > 100 -> { isValid = false; "Range: 0% - 100%" }
            else -> null
        }

        val phVal = phStr.toDoubleOrNull()
        val phError = when {
            phStr.isBlank() -> { isValid = false; "pH is required" }
            phVal == null -> { isValid = false; "Enter a valid number" }
            phVal < 0 || phVal > 14 -> { isValid = false; "pH range: 0.0 - 14.0" }
            else -> null
        }

        val rainVal = rainfallStr.toDoubleOrNull()
        val rainError = when {
            rainfallStr.isBlank() -> { isValid = false; "Rainfall is required" }
            rainVal == null -> { isValid = false; "Enter a valid number" }
            rainVal < 0 || rainVal > 1000 -> { isValid = false; "Range: 0 - 1000 mm" }
            else -> null
        }

        return SoilValidationResult(
            isValid = isValid,
            nitrogenError = nError,
            phosphorusError = pError,
            potassiumError = kError,
            temperatureError = tempError,
            humidityError = humError,
            phError = phError,
            rainfallError = rainError
        )
    }
}
