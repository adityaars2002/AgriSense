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
import java.io.File
import java.io.IOException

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
        val uri = _uiState.value.selectedImageUri
        if (uri == null) {
            _uiState.value = _uiState.value.copy(errorMessage = "No image selected. Please select or take a photo.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                loadingMessage = "Preparing leaf photo for ML analysis...",
                errorMessage = null
            )

            var compressedFile: File? = null
            try {
                compressedFile = ImageCompressor.compressImage(context, uri)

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
                val userFriendlyMessage = when (t) {
                    is IOException -> t.message ?: "Unable to access the selected image. Please choose another image."
                    is IllegalArgumentException -> t.message ?: "Unsupported image format."
                    else -> "Unable to process the image. Please try selecting another photo."
                }
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = userFriendlyMessage
                )
            } finally {
                compressedFile?.let { file ->
                    if (file.exists()) {
                        file.delete()
                    }
                }
            }
        }
    }
}
