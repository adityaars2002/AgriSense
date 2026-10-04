package com.example.domain.repository

import com.example.domain.model.Crop
import com.example.domain.model.DiseasePrediction
import com.example.domain.model.RecommendationHistoryItem
import com.example.domain.model.SoilRecommendationRequest
import com.example.domain.model.SoilRecommendationResult
import com.example.utils.Resource
import kotlinx.coroutines.flow.Flow
import java.io.File

interface AgricultureRepository {

    fun getCrops(page: Int = 1, pageSize: Int = 20, forceRefresh: Boolean = false): Flow<Resource<List<Crop>>>

    suspend fun getCropDetails(id: Int): Resource<Crop>

    suspend fun recommendCrop(request: SoilRecommendationRequest): Resource<SoilRecommendationResult>

    fun getRecommendationHistory(page: Int = 1, pageSize: Int = 20, forceRefresh: Boolean = false): Flow<Resource<List<RecommendationHistoryItem>>>

    suspend fun predictDisease(imageFile: File): Resource<DiseasePrediction>

    fun searchLocalCrops(query: String): Flow<List<Crop>>
}
