package com.example.presentation.crops

import com.example.domain.model.Crop

data class CropsUiState(
    val crops: List<Crop> = emptyList(),
    val filteredCrops: List<Crop> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val availableCategories: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isRefreshing: Boolean = false
)
