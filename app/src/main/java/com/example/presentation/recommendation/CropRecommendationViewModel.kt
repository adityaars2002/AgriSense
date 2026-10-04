package com.example.presentation.recommendation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.SoilRecommendationRequest
import com.example.domain.usecase.RecommendCropUseCase
import com.example.domain.usecase.ValidateSoilInputsUseCase
import com.example.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CropRecommendationViewModel(
    private val recommendCropUseCase: RecommendCropUseCase,
    private val validateSoilInputsUseCase: ValidateSoilInputsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CropRecommendationUiState())
    val uiState: StateFlow<CropRecommendationUiState> = _uiState.asStateFlow()

    fun onNitrogenChange(value: String) {
        _uiState.value = _uiState.value.copy(nitrogen = value, nitrogenError = null, apiError = null)
    }

    fun onPhosphorusChange(value: String) {
        _uiState.value = _uiState.value.copy(phosphorus = value, phosphorusError = null, apiError = null)
    }

    fun onPotassiumChange(value: String) {
        _uiState.value = _uiState.value.copy(potassium = value, potassiumError = null, apiError = null)
    }

    fun onTemperatureChange(value: String) {
        _uiState.value = _uiState.value.copy(temperature = value, temperatureError = null, apiError = null)
    }

    fun onHumidityChange(value: String) {
        _uiState.value = _uiState.value.copy(humidity = value, humidityError = null, apiError = null)
    }

    fun onPhChange(value: String) {
        _uiState.value = _uiState.value.copy(ph = value, phError = null, apiError = null)
    }

    fun onRainfallChange(value: String) {
        _uiState.value = _uiState.value.copy(rainfall = value, rainfallError = null, apiError = null)
    }

    fun loadSampleData(sampleType: Int = 0) {
        when (sampleType) {
            0 -> {
                // Ideal Rice conditions
                _uiState.value = _uiState.value.copy(
                    nitrogen = "90",
                    phosphorus = "42",
                    potassium = "43",
                    temperature = "20.8",
                    humidity = "82.0",
                    ph = "6.5",
                    rainfall = "202.9",
                    nitrogenError = null,
                    phosphorusError = null,
                    potassiumError = null,
                    temperatureError = null,
                    humidityError = null,
                    phError = null,
                    rainfallError = null,
                    apiError = null
                )
            }
            1 -> {
                // Ideal Maize conditions
                _uiState.value = _uiState.value.copy(
                    nitrogen = "70",
                    phosphorus = "45",
                    potassium = "20",
                    temperature = "22.5",
                    humidity = "65.0",
                    ph = "6.8",
                    rainfall = "105.0",
                    nitrogenError = null,
                    phosphorusError = null,
                    potassiumError = null,
                    temperatureError = null,
                    humidityError = null,
                    phError = null,
                    rainfallError = null,
                    apiError = null
                )
            }
        }
    }

    fun submitRecommendation() {
        val state = _uiState.value
        val validation = validateSoilInputsUseCase(
            nStr = state.nitrogen,
            pStr = state.phosphorus,
            kStr = state.potassium,
            tempStr = state.temperature,
            humidityStr = state.humidity,
            phStr = state.ph,
            rainfallStr = state.rainfall
        )

        if (!validation.isValid) {
            _uiState.value = state.copy(
                nitrogenError = validation.nitrogenError,
                phosphorusError = validation.phosphorusError,
                potassiumError = validation.potassiumError,
                temperatureError = validation.temperatureError,
                humidityError = validation.humidityError,
                phError = validation.phError,
                rainfallError = validation.rainfallError
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, apiError = null)

            val request = SoilRecommendationRequest(
                nitrogen = state.nitrogen.toDouble(),
                phosphorus = state.phosphorus.toDouble(),
                potassium = state.potassium.toDouble(),
                temperature = state.temperature.toDouble(),
                humidity = state.humidity.toDouble(),
                ph = state.ph.toDouble(),
                rainfall = state.rainfall.toDouble()
            )

            when (val resource = recommendCropUseCase(request)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        result = resource.data,
                        apiError = null
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        apiError = resource.message
                    )
                }
                is Resource.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
            }
        }
    }

    fun resetResult() {
        _uiState.value = _uiState.value.copy(result = null, apiError = null)
    }
}
