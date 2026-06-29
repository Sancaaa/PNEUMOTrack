package com.sancasite.pneumotrack.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Mirrors the JSON returned by `POST /predict` (see server_side/app.py).
 *
 * Fields are nullable because the server returns HTTP 200 even on internal
 * failure with `status == "error"` and most fields null (predictor.py).
 */
@Serializable
data class PredictResponse(
    val status: String? = null,
    val prediction: String? = null,
    val confidence: Float? = null,
    val chunks: Int? = null,
    val svm: SvmDto? = null,
    val autoencoder: AutoencoderDto? = null
) {
    val isSuccess: Boolean
        get() = status.equals("success", ignoreCase = true) && prediction != null
}

@Serializable
data class SvmDto(
    val label: String? = null,
    val score: Float? = null
)

@Serializable
data class AutoencoderDto(
    val label: String? = null,
    val error: Float? = null,
    val threshold: Float? = null
)
