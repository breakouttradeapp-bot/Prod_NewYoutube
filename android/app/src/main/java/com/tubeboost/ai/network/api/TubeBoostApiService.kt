package com.tubeboost.ai.network.api

import com.tubeboost.ai.network.model.GenerateRequest
import com.tubeboost.ai.network.model.GenerateResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface TubeBoostApiService {

    @POST("api/generate")
    suspend fun generateSEOContent(
        @Body request: GenerateRequest
    ): Response<GenerateResponse>
}
