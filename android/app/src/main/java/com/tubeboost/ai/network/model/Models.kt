package com.tubeboost.ai.network.model

import com.google.gson.annotations.SerializedName

data class GenerateRequest(
    @SerializedName("title")
    val title: String
)

data class GenerateResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("topic")
    val topic: String?,

    @SerializedName("tags")
    val tags: List<String>,

    @SerializedName("hashtags")
    val hashtags: List<String>,

    @SerializedName("description")
    val description: String
)

data class ErrorResponse(
    @SerializedName("error")
    val error: String?,

    @SerializedName("message")
    val message: String?,

    @SerializedName("details")
    val details: List<String>?
)

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int = 0) : ApiResult<Nothing>()
    object Loading : ApiResult<Nothing>()
}
