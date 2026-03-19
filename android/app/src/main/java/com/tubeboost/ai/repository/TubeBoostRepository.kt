package com.tubeboost.ai.repository

import com.google.gson.Gson
import com.tubeboost.ai.network.api.RetrofitClient
import com.tubeboost.ai.network.model.ApiResult
import com.tubeboost.ai.network.model.ErrorResponse
import com.tubeboost.ai.network.model.GenerateRequest
import com.tubeboost.ai.network.model.GenerateResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TubeBoostRepository {

    private val apiService = RetrofitClient.apiService
    private val gson = Gson()

    suspend fun generateSEOContent(topic: String): ApiResult<GenerateResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.generateSEOContent(GenerateRequest(title = topic))

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        ApiResult.Success(body)
                    } else {
                        ApiResult.Error("Empty response from server", response.code())
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = try {
                        val errorResponse = gson.fromJson(errorBody, ErrorResponse::class.java)
                        errorResponse.message ?: errorResponse.error ?: "Server error"
                    } catch (e: Exception) {
                        when (response.code()) {
                            400 -> "Invalid input. Please check your topic."
                            429 -> "Too many requests. Please wait a moment."
                            500, 502, 503 -> "Server error. Please try again later."
                            else -> "Error ${response.code()}: Please try again."
                        }
                    }
                    ApiResult.Error(errorMessage, response.code())
                }
            } catch (e: java.net.UnknownHostException) {
                ApiResult.Error("No internet connection. Please check your network.")
            } catch (e: java.net.SocketTimeoutException) {
                ApiResult.Error("Request timed out. Please try again.")
            } catch (e: java.io.IOException) {
                ApiResult.Error("Network error. Please check your connection.")
            } catch (e: Exception) {
                ApiResult.Error("Unexpected error: ${e.message ?: "Unknown error"}")
            }
        }
    }
}
