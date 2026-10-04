package com.example.presentation.history

import com.example.domain.model.RecommendationHistoryItem

data class HistoryUiState(
    val items: List<RecommendationHistoryItem> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)
