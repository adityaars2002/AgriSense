package com.example.presentation.cropdetails

import com.example.domain.model.Crop

data class CropDetailsUiState(
    val crop: Crop? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
