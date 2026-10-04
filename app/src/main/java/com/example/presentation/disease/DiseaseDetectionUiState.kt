package com.example.presentation.disease

import android.net.Uri
import com.example.domain.model.DiseasePrediction

data class DiseaseDetectionUiState(
    val selectedImageUri: Uri? = null,
    val isLoading: Boolean = false,
    val loadingMessage: String = "Analyzing plant leaf image...",
    val predictionResult: DiseasePrediction? = null,
    val errorMessage: String? = null
)
