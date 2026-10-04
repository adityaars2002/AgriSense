package com.example.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.database.SmartAgriDatabase
import com.example.data.remote.api.ApiClient
import com.example.data.remote.api.ApiBaseUrlManager
import com.example.data.repository.AgricultureRepositoryImpl
import com.example.domain.repository.AgricultureRepository
import com.example.domain.usecase.DetectDiseaseUseCase
import com.example.domain.usecase.GetCropDetailsUseCase
import com.example.domain.usecase.GetCropsUseCase
import com.example.domain.usecase.GetRecommendationHistoryUseCase
import com.example.domain.usecase.RecommendCropUseCase
import com.example.domain.usecase.ValidateSoilInputsUseCase
import com.example.presentation.cropdetails.CropDetailsViewModel
import com.example.presentation.crops.CropsViewModel
import com.example.presentation.disease.DiseaseDetectionViewModel
import com.example.presentation.history.HistoryViewModel
import com.example.presentation.home.HomeViewModel
import com.example.presentation.recommendation.CropRecommendationViewModel

class AppContainer(val context: Context) {

    val baseUrlManager: ApiBaseUrlManager by lazy {
        ApiBaseUrlManager(context)
    }

    val database: SmartAgriDatabase by lazy {
        SmartAgriDatabase.getInstance(context)
    }

    val apiService by lazy {
        ApiClient.create(baseUrlManager)
    }

    val repository: AgricultureRepository by lazy {
        AgricultureRepositoryImpl(
            apiService = apiService,
            cropDao = database.cropDao(),
            historyDao = database.recommendationHistoryDao()
        )
    }

    // Use cases
    val getCropsUseCase by lazy { GetCropsUseCase(repository) }
    val getCropDetailsUseCase by lazy { GetCropDetailsUseCase(repository) }
    val recommendCropUseCase by lazy { RecommendCropUseCase(repository) }
    val detectDiseaseUseCase by lazy { DetectDiseaseUseCase(repository) }
    val getRecommendationHistoryUseCase by lazy { GetRecommendationHistoryUseCase(repository) }
    val validateSoilInputsUseCase by lazy { ValidateSoilInputsUseCase() }

    val viewModelFactory: ViewModelProvider.Factory by lazy {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return when {
                    modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                        HomeViewModel(repository, getCropsUseCase, getRecommendationHistoryUseCase) as T
                    }
                    modelClass.isAssignableFrom(CropRecommendationViewModel::class.java) -> {
                        CropRecommendationViewModel(recommendCropUseCase, validateSoilInputsUseCase) as T
                    }
                    modelClass.isAssignableFrom(DiseaseDetectionViewModel::class.java) -> {
                        DiseaseDetectionViewModel(detectDiseaseUseCase, context) as T
                    }
                    modelClass.isAssignableFrom(CropsViewModel::class.java) -> {
                        CropsViewModel(getCropsUseCase, repository) as T
                    }
                    modelClass.isAssignableFrom(CropDetailsViewModel::class.java) -> {
                        CropDetailsViewModel(getCropDetailsUseCase) as T
                    }
                    modelClass.isAssignableFrom(HistoryViewModel::class.java) -> {
                        HistoryViewModel(getRecommendationHistoryUseCase) as T
                    }
                    else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
        }
    }
}
