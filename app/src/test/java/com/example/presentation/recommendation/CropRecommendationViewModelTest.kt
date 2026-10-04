package com.example.presentation.recommendation

import com.example.domain.model.Crop
import com.example.domain.model.DiseasePrediction
import com.example.domain.model.RecommendationHistoryItem
import com.example.domain.model.SoilRecommendationRequest
import com.example.domain.model.SoilRecommendationResult
import com.example.domain.repository.AgricultureRepository
import com.example.domain.usecase.RecommendCropUseCase
import com.example.domain.usecase.ValidateSoilInputsUseCase
import com.example.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.File

class CropRecommendationViewModelTest {

    private lateinit var viewModel: CropRecommendationViewModel
    private val fakeRepository = object : AgricultureRepository {
        override fun getCrops(page: Int, pageSize: Int, forceRefresh: Boolean): Flow<Resource<List<Crop>>> = flowOf(Resource.Success(emptyList()))
        override suspend fun getCropDetails(id: Int): Resource<Crop> = Resource.Error("Not implemented")
        override suspend fun recommendCrop(request: SoilRecommendationRequest): Resource<SoilRecommendationResult> {
            return Resource.Success(
                SoilRecommendationResult(
                    recommendedCrop = "Rice",
                    confidence = 0.96,
                    cropId = 1,
                    cropDetails = null,
                    message = "Ideal for wet loamy soil"
                )
            )
        }
        override fun getRecommendationHistory(page: Int, pageSize: Int, forceRefresh: Boolean): Flow<Resource<List<RecommendationHistoryItem>>> = flowOf(Resource.Success(emptyList()))
        override suspend fun predictDisease(imageFile: File): Resource<DiseasePrediction> = Resource.Error("Not implemented")
        override fun searchLocalCrops(query: String): Flow<List<Crop>> = flowOf(emptyList())
    }

    @Before
    fun setUp() {
        val recommendUseCase = RecommendCropUseCase(fakeRepository)
        val validateUseCase = ValidateSoilInputsUseCase()
        viewModel = CropRecommendationViewModel(recommendUseCase, validateUseCase)
    }

    @Test
    fun `loadSampleData sets optimal soil parameters`() {
        viewModel.loadSampleData(0)
        val state = viewModel.uiState.value

        assertEquals("90", state.nitrogen)
        assertEquals("42", state.phosphorus)
        assertEquals("43", state.potassium)
        assertEquals("20.8", state.temperature)
        assertEquals("82.0", state.humidity)
        assertEquals("6.5", state.ph)
        assertEquals("202.9", state.rainfall)
        assertNull(state.nitrogenError)
    }

    @Test
    fun `submitRecommendation with empty fields flags validation errors`() {
        viewModel.submitRecommendation()
        val state = viewModel.uiState.value

        assertNotNull(state.nitrogenError)
        assertNotNull(state.phosphorusError)
        assertNotNull(state.potassiumError)
        assertNotNull(state.temperatureError)
        assertNotNull(state.humidityError)
        assertNotNull(state.phError)
        assertNotNull(state.rainfallError)
    }

    @Test
    fun `onNitrogenChange clears previous nitrogen error`() {
        viewModel.submitRecommendation()
        assertNotNull(viewModel.uiState.value.nitrogenError)

        viewModel.onNitrogenChange("85")
        val state = viewModel.uiState.value
        assertEquals("85", state.nitrogen)
        assertNull(state.nitrogenError)
    }
}
