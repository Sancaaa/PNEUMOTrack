package com.sancasite.pneumotrack.data.network

import com.sancasite.pneumotrack.data.network.dto.PredictResponse
import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface PneumoApi {

    /**
     * Uploads a WAV recording for pneumonia analysis.
     * The multipart field MUST be named "audio" to match the FastAPI handler:
     *   `async def predict(audio: UploadFile = File(...))`
     */
    @Multipart
    @POST("predict")
    suspend fun predict(
        @Part audio: MultipartBody.Part
    ): PredictResponse
}
