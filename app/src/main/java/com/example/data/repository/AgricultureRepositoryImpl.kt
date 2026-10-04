package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.local.dao.CropDao
import com.example.data.local.dao.RecommendationHistoryDao
import com.example.data.local.entity.LocalRecommendationEntity
import com.example.data.mapper.toDomain
import com.example.data.mapper.toDto
import com.example.data.mapper.toEntity
import com.example.data.remote.api.AgricultureApiService
import com.example.data.remote.api.ApiErrorParser
import com.example.domain.model.Crop
import com.example.domain.model.DiseasePrediction
import com.example.domain.model.RecommendationHistoryItem
import com.example.domain.model.SoilRecommendationRequest
import com.example.domain.model.SoilRecommendationResult
import com.example.domain.repository.AgricultureRepository
import com.example.utils.ImageCompressor
import com.example.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AgricultureRepositoryImpl(
    private val apiService: AgricultureApiService,
    private val cropDao: CropDao,
    private val historyDao: RecommendationHistoryDao
) : AgricultureRepository {

    override fun getCrops(page: Int, pageSize: Int, forceRefresh: Boolean): Flow<Resource<List<Crop>>> = flow {
        emit(Resource.Loading)

        // Read local cache first
        val cachedEntities = cropDao.getAllCrops().firstOrNull() ?: emptyList()
        if (cachedEntities.isNotEmpty() && !forceRefresh) {
            emit(Resource.Success(cachedEntities.map { it.toDomain() }))
        }

        try {
            val response = apiService.getCrops(page = page, pageSize = pageSize)
            if (response.isSuccessful && response.body() != null) {
                val cropDtos = response.body()!!.getCropList()
                if (cropDtos.isNotEmpty()) {
                    cropDao.insertCrops(cropDtos.map { it.toEntity() })
                }
                val updatedEntities = cropDao.getAllCrops().firstOrNull() ?: emptyList()
                val domainCrops = if (updatedEntities.isNotEmpty()) {
                    updatedEntities.map { it.toDomain() }
                } else {
                    cropDtos.map { it.toDomain() }
                }
                emit(Resource.Success(domainCrops))
            } else {
                val errorMsg = ApiErrorParser.parseHttpError(response.code(), response.errorBody()?.string())
                if (cachedEntities.isNotEmpty()) {
                    // Have cache, so keep showing it but could communicate error
                    emit(Resource.Success(cachedEntities.map { it.toDomain() }))
                } else {
                    emit(Resource.Error(errorMsg))
                }
            }
        } catch (t: Throwable) {
            if (cachedEntities.isNotEmpty()) {
                emit(Resource.Success(cachedEntities.map { it.toDomain() }))
            } else {
                emit(Resource.Error(ApiErrorParser.parseException(t), t))
            }
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun getCropDetails(id: Int): Resource<Crop> = withContext(Dispatchers.IO) {
        val cached = cropDao.getCropById(id)

        try {
            val response = apiService.getCropDetails(id)
            if (response.isSuccessful && response.body() != null) {
                val responseDto = response.body()!!
                val cropDto = responseDto.data
                if (cropDto != null) {
                    cropDao.insertCrops(listOf(cropDto.toEntity()))
                    Resource.Success(cropDto.toDomain())
                } else if (cached != null) {
                    Resource.Success(cached.toDomain())
                } else {
                    Resource.Error("Unable to load crop details.")
                }
            } else {
                if (cached != null) {
                    Resource.Success(cached.toDomain())
                } else {
                    val msg = ApiErrorParser.parseHttpError(response.code(), response.errorBody()?.string())
                    Resource.Error(msg.ifBlank { "Unable to load crop details." })
                }
            }
        } catch (t: Throwable) {
            if (cached != null) {
                Resource.Success(cached.toDomain())
            } else {
                Resource.Error("Unable to load crop details.", t)
            }
        }
    }

    override suspend fun recommendCrop(request: SoilRecommendationRequest): Resource<SoilRecommendationResult> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.recommendCrop(request.toDto())
            if (response.isSuccessful && response.body() != null) {
                val resultDto = response.body()!!
                val domainResult = resultDto.toDomain()

                // Save to local history DB
                val nowFormatted = SimpleDateFormat("MMM dd, yyyy · HH:mm", Locale.getDefault()).format(Date())
                historyDao.insert(
                    LocalRecommendationEntity(
                        remoteId = domainResult.cropId,
                        nitrogen = request.nitrogen,
                        phosphorus = request.phosphorus,
                        potassium = request.potassium,
                        temperature = request.temperature,
                        humidity = request.humidity,
                        ph = request.ph,
                        rainfall = request.rainfall,
                        recommendedCrop = domainResult.recommendedCrop,
                        confidence = domainResult.confidence,
                        createdAt = nowFormatted
                    )
                )

                Resource.Success(domainResult)
            } else {
                val errorMsg = ApiErrorParser.parseHttpError(response.code(), response.errorBody()?.string())
                Resource.Error(errorMsg)
            }
        } catch (t: Throwable) {
            Resource.Error(ApiErrorParser.parseException(t), t)
        }
    }

    override fun getRecommendationHistory(
        page: Int,
        pageSize: Int,
        forceRefresh: Boolean
    ): Flow<Resource<List<RecommendationHistoryItem>>> = flow {
        emit(Resource.Loading)

        val localEntities = historyDao.getAllHistory().firstOrNull() ?: emptyList()
        if (localEntities.isNotEmpty()) {
            emit(Resource.Success(localEntities.map { it.toDomain() }))
        }

        try {
            val response = apiService.getRecommendationHistory(page = page, pageSize = pageSize)
            if (response.isSuccessful) {
                val remoteItems = response.body()?.results ?: emptyList()
                if (remoteItems.isNotEmpty()) {
                    val localConverted = remoteItems.map { dto ->
                        LocalRecommendationEntity(
                            remoteId = dto.id,
                            nitrogen = dto.nitrogen ?: 0.0,
                            phosphorus = dto.phosphorus ?: 0.0,
                            potassium = dto.potassium ?: 0.0,
                            temperature = dto.temperature ?: 0.0,
                            humidity = dto.humidity ?: 0.0,
                            ph = dto.ph ?: 0.0,
                            rainfall = dto.rainfall ?: 0.0,
                            recommendedCrop = dto.recommendedCrop ?: dto.crop ?: "Crop",
                            confidence = dto.confidence,
                            createdAt = dto.createdAt ?: dto.timestamp ?: SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                        )
                    }
                    historyDao.insertAll(localConverted)
                }
                val freshLocal = historyDao.getAllHistory().firstOrNull() ?: emptyList()
                emit(Resource.Success(freshLocal.map { it.toDomain() }))
            } else {
                if (localEntities.isNotEmpty()) {
                    emit(Resource.Success(localEntities.map { it.toDomain() }))
                } else {
                    emit(Resource.Error(ApiErrorParser.parseHttpError(response.code(), response.errorBody()?.string())))
                }
            }
        } catch (t: Throwable) {
            if (localEntities.isNotEmpty()) {
                emit(Resource.Success(localEntities.map { it.toDomain() }))
            } else {
                emit(Resource.Error(ApiErrorParser.parseException(t), t))
            }
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun predictDisease(imageFile: File): Resource<DiseasePrediction> = withContext(Dispatchers.IO) {
        try {
            if (BuildConfig.DEBUG) {
                Log.d("DiseaseUpload", "Starting disease prediction upload: filename=${imageFile.name}, size=${imageFile.length()} bytes")
            }
            val part = ImageCompressor.toMultipartPart(imageFile, partName = "image")
            val response = apiService.predictDisease(part)
            if (BuildConfig.DEBUG) {
                Log.d("DiseaseUpload", "Disease prediction response code: ${response.code()}")
            }
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!.toDomain())
            } else {
                val errorMsg = ApiErrorParser.parseHttpError(response.code(), response.errorBody()?.string())
                Resource.Error(errorMsg)
            }
        } catch (t: Throwable) {
            Resource.Error(ApiErrorParser.parseException(t), t)
        }
    }

    override fun searchLocalCrops(query: String): Flow<List<Crop>> {
        return cropDao.searchCrops(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }
}
