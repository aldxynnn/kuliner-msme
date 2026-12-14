package com.kuliner.msme.admin.data.api

import android.content.Context
import com.kuliner.msme.admin.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Defaults to production Railway API (override locally via local.properties aroma.apiBaseUrl)
    private val BASE_URL = BuildConfig.API_BASE_URL

    @Volatile
    private var cachedApiService: ApiService? = null

    fun getApiService(context: Context): ApiService {
        cachedApiService?.let { return it }
        synchronized(this) {
            cachedApiService?.let { return it }
            val appContext = context.applicationContext
            val tokenManager = TokenManager(appContext)

            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BODY
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            }

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(
                    AuthInterceptor(
                        tokenProvider = tokenManager,
                        onUnauthorized = { SessionEvents.notifyUnauthorized() }
                    )
                )
                .addInterceptor(loggingInterceptor)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            return retrofit.create(ApiService::class.java).also {
                cachedApiService = it
            }
        }
    }
}
