package com.example.data.remote.api

import com.example.data.remote.dto.CropDetailsResponseDto
import com.example.data.remote.dto.CropDto
import com.example.data.remote.dto.DiseasePredictionResponseDto
import com.example.data.remote.dto.PaginatedCropResponseDto
import com.example.data.remote.dto.PaginatedHistoryResponseDto
import com.example.data.remote.dto.RecommendationRequestDto
import com.example.data.remote.dto.RecommendationResponseDto
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface AgricultureApiService {

    @GET("api/v1/crops/")
    suspend fun getCrops(
        @Query("page") page: Int? = null,
        @Query("page_size") pageSize: Int? = null,
        @Query("search") search: String? = null
    ): Response<PaginatedCropResponseDto>

    @GET("api/v1/crops/{id}/")
    suspend fun getCropDetails(
        @Path("id") id: Int
    ): Response<CropDetailsResponseDto>

    @POST("api/v1/crops/recommend/")
    suspend fun recommendCrop(
        @Body request: RecommendationRequestDto
    ): Response<RecommendationResponseDto>

    @GET("api/v1/crops/recommendations/history/")
    suspend fun getRecommendationHistory(
        @Query("page") page: Int? = null,
        @Query("page_size") pageSize: Int? = null
    ): Response<PaginatedHistoryResponseDto>

    @Multipart
    @POST("api/v1/crops/disease/predict/")
    suspend fun predictDisease(
        @Part image: MultipartBody.Part
    ): Response<DiseasePredictionResponseDto>
}
