package com.example.data.remote.api

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

object ApiErrorParser {

    fun parseException(throwable: Throwable): String {
        return when (throwable) {
            is UnknownHostException -> "Unable to reach server. Please verify your internet connection or check if the server is running."
            is SocketTimeoutException -> "The server took too long to respond. The ML service may be waking up from sleep mode. Please retry."
            is ConnectException -> "Connection failed. Please ensure the backend server is reachable and active."
            is IOException -> "A network transmission error occurred. Please check your network connection."
            else -> throwable.localizedMessage ?: "An unexpected error occurred. Please try again."
        }
    }

    fun parseHttpError(statusCode: Int, errorBody: String?): String {
        return when (statusCode) {
            400 -> {
                if (!errorBody.isNullOrBlank() && errorBody.contains("detail")) {
                    extractDetail(errorBody)
                } else {
                    "Invalid input parameters. Please check your values and try again."
                }
            }
            404 -> "Requested agricultural record or crop was not found."
            500 -> "The server encountered an internal error while processing the request. Please try again shortly."
            502 -> "Bad Gateway: The server proxy could not reach the backend service."
            503 -> "The ML inference service is temporarily waking up or unavailable. Please try again in a few moments."
            else -> "Server returned an error ($statusCode). Please try again."
        }
    }

    private fun extractDetail(json: String): String {
        return try {
            val moshi = Moshi.Builder().build()
            val adapter = moshi.adapter(Map::class.java)
            val map = adapter.fromJson(json)
            (map?.get("detail") ?: map?.get("message") ?: map?.get("error"))?.toString()
                ?: "Invalid request. Please check the provided values."
        } catch (_: Exception) {
            "Invalid request parameters."
        }
    }
}

object ApiClient {

    fun create(baseUrlManager: ApiBaseUrlManager): AgricultureApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(baseUrlManager.createHostInterceptor())
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrlManager.getBaseUrl())
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AgricultureApiService::class.java)
    }
}
