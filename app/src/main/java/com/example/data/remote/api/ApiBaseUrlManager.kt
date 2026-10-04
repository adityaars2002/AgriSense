package com.example.data.remote.api

import android.content.Context
import android.content.SharedPreferences
import com.example.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response

class ApiBaseUrlManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("agri_api_prefs", Context.MODE_PRIVATE)

    private val _currentBaseUrl = MutableStateFlow(getBaseUrl())
    val currentBaseUrl: StateFlow<String> = _currentBaseUrl.asStateFlow()

    fun getBaseUrl(): String {
        return prefs.getString(KEY_BASE_URL, null) ?: BuildConfig.API_BASE_URL
    }

    fun setBaseUrl(url: String) {
        val normalized = if (!url.endsWith("/")) "$url/" else url
        prefs.edit().putString(KEY_BASE_URL, normalized).apply()
        _currentBaseUrl.value = normalized
    }

    fun resetToDefault() {
        prefs.edit().remove(KEY_BASE_URL).apply()
        _currentBaseUrl.value = BuildConfig.API_BASE_URL
    }

    fun isCustomUrl(): Boolean {
        return prefs.contains(KEY_BASE_URL)
    }

    fun createHostInterceptor(): Interceptor {
        return Interceptor { chain ->
            var request = chain.request()
            val targetBase = _currentBaseUrl.value.toHttpUrlOrNull()
            if (targetBase != null) {
                val newUrl = request.url.newBuilder()
                    .scheme(targetBase.scheme)
                    .host(targetBase.host)
                    .port(targetBase.port)
                    .build()
                request = request.newBuilder().url(newUrl).build()
            }
            chain.proceed(request)
        }
    }

    companion object {
        private const val KEY_BASE_URL = "custom_base_url"
        const val PRESET_PRODUCTION = "https://smart-agriculture-api-7wb.onrender.com/"
        const val PRESET_EMULATOR = "http://10.0.2.2:8000/"
    }
}
