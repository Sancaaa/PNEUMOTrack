package com.sancasite.pneumotrack.data.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/**
 * Builds the [PneumoApi]. Inference on the server can take several seconds
 * (audio preprocessing + two model passes), so read/call timeouts are generous.
 */
object NetworkModule {

    // Host root only, MUST end with "/". The "predict" path comes from @POST("predict").
    const val BASE_URL = "http://100.105.246.119:8777/"

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    fun createApi(enableLogging: Boolean): PneumoApi {
        val clientBuilder = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .callTimeout(180, TimeUnit.SECONDS)

        if (enableLogging) {
            clientBuilder.addInterceptor(
                HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
            )
        }

        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(clientBuilder.build())
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(PneumoApi::class.java)
    }
}
