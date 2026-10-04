package com.example.presentation.crops

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Crop
import com.example.domain.repository.AgricultureRepository
import com.example.domain.usecase.GetCropsUseCase
import com.example.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CropsViewModel(
    private val getCropsUseCase: GetCropsUseCase,
    private val repository: AgricultureRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CropsUiState(isLoading = true))
    val uiState: StateFlow<CropsUiState> = _uiState.asStateFlow()

    init {
        loadCrops()
    }

    fun loadCrops(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = !forceRefresh,
                isRefreshing = forceRefresh,
                errorMessage = null
            )

            getCropsUseCase(page = 1, pageSize = 50, forceRefresh = forceRefresh).collect { resource ->
                when (resource) {
                    is Resource.Success -> {
                        val crops = resource.data
                        val categories = crops.map { it.category }.distinct().filter { it.isNotBlank() }
                        _uiState.value = _uiState.value.copy(
                            crops = crops,
                            availableCategories = categories,
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null
                        )
                        applyFilter()
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = resource.message
                        )
                    }
                    is Resource.Loading -> {
                        if (!forceRefresh) {
                            _uiState.value = _uiState.value.copy(isLoading = true)
                        }
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        applyFilter()
    }

    fun onCategorySelect(category: String?) {
        val newSelection = if (_uiState.value.selectedCategory == category) null else category
        _uiState.value = _uiState.value.copy(selectedCategory = newSelection)
        applyFilter()
    }

    private fun applyFilter() {
        val query = _uiState.value.searchQuery.trim().lowercase()
        val category = _uiState.value.selectedCategory

        val filtered = _uiState.value.crops.filter { crop ->
            val matchesQuery = query.isEmpty() ||
                crop.name.lowercase().contains(query) ||
                crop.scientificName.lowercase().contains(query) ||
                crop.category.lowercase().contains(query) ||
                crop.season.lowercase().contains(query)

            val matchesCategory = category == null || crop.category.equals(category, ignoreCase = true)

            matchesQuery && matchesCategory
        }

        _uiState.value = _uiState.value.copy(filteredCrops = filtered)
    }
}
