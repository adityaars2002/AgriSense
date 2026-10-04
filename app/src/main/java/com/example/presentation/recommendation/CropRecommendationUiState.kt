package com.example.presentation.recommendation

import com.example.domain.model.SoilRecommendationResult

data class CropRecommendationUiState(
    // Inputs
    val nitrogen: String = "",
    val phosphorus: String = "",
    val potassium: String = "",
    val temperature: String = "",
    val humidity: String = "",
    val ph: String = "",
    val rainfall: String = "",

    // Field Errors
    val nitrogenError: String? = null,
    val phosphorusError: String? = null,
    val potassiumError: String? = null,
    val temperatureError: String? = null,
    val humidityError: String? = null,
    val phError: String? = null,
    val rainfallError: String? = null,

    // Status
    val isLoading: Boolean = false,
    val apiError: String? = null,
    val result: SoilRecommendationResult? = null
)
