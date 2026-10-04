package com.example.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Crop
import com.example.domain.model.RecommendationHistoryItem
import com.example.domain.repository.AgricultureRepository
import com.example.domain.usecase.GetCropsUseCase
import com.example.domain.usecase.GetRecommendationHistoryUseCase
import com.example.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val featuredCrops: List<Crop> = emptyList(),
    val recentRecommendations: List<RecommendationHistoryItem> = emptyList(),
    val errorMessage: String? = null
)

class HomeViewModel(
    private val repository: AgricultureRepository,
    private val getCropsUseCase: GetCropsUseCase,
    private val getRecommendationHistoryUseCase: GetRecommendationHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            launch {
                getCropsUseCase(page = 1, pageSize = 4, forceRefresh = forceRefresh).collect { resource ->
                    when (resource) {
                        is Resource.Success -> {
                            _uiState.value = _uiState.value.copy(
                                featuredCrops = resource.data.take(4),
                                isLoading = false
                            )
                        }
                        is Resource.Error -> {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                errorMessage = resource.message
                            )
                        }
                        is Resource.Loading -> {
                            _uiState.value = _uiState.value.copy(isLoading = true)
                        }
                    }
                }
            }

            launch {
                getRecommendationHistoryUseCase(page = 1, pageSize = 3, forceRefresh = forceRefresh).collect { resource ->
                    if (resource is Resource.Success) {
                        _uiState.value = _uiState.value.copy(
                            recentRecommendations = resource.data.take(3)
                        )
                    }
                }
            }
        }
    }
}
