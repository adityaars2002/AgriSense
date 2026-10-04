package com.example.presentation.disease

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.usecase.DetectDiseaseUseCase
import com.example.utils.ImageCompressor
import com.example.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DiseaseDetectionViewModel(
    private val detectDiseaseUseCase: DetectDiseaseUseCase,
    private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiseaseDetectionUiState())
    val uiState: StateFlow<DiseaseDetectionUiState> = _uiState.asStateFlow()

    fun onImageSelected(uri: Uri?) {
        _uiState.value = _uiState.value.copy(
            selectedImageUri = uri,
            errorMessage = null,
            predictionResult = null
        )
    }

    fun clearImage() {
        _uiState.value = DiseaseDetectionUiState()
    }

    fun analyzePlant() {
        val uri = _uiState.value.selectedImageUri ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                loadingMessage = "Compressing leaf image...",
                errorMessage = null
            )

            try {
                val compressedFile = ImageCompressor.compressImage(context, uri)

                _uiState.value = _uiState.value.copy(
                    loadingMessage = "Running MobileNetV2 disease inference..."
                )

                when (val result = detectDiseaseUseCase(compressedFile)) {
                    is Resource.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            predictionResult = result.data,
                            errorMessage = null
                        )
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                    is Resource.Loading -> {
                        _uiState.value = _uiState.value.copy(isLoading = true)
                    }
                }
            } catch (t: Throwable) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to process image: ${t.localizedMessage ?: "Invalid image format"}"
                )
            }
        }
    }
}
