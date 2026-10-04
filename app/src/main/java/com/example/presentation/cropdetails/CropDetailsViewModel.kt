package com.example.presentation.cropdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.usecase.GetCropDetailsUseCase
import com.example.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CropDetailsViewModel(
    private val getCropDetailsUseCase: GetCropDetailsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CropDetailsUiState(isLoading = true))
    val uiState: StateFlow<CropDetailsUiState> = _uiState.asStateFlow()

    fun loadCropDetails(cropId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = getCropDetailsUseCase(cropId)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        crop = result.data,
                        isLoading = false,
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
        }
    }
}
