package com.example.sentimentanalysis.network

import com.example.sentimentanalysis.model.SentimentRequest
import com.example.sentimentanalysis.model.SentimentResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @GET("/")
    suspend fun healthCheck(): Response<Map<String, String>>

    @POST("/predict")
    suspend fun predict(@Body request: SentimentRequest): Response<SentimentResponse>
}
