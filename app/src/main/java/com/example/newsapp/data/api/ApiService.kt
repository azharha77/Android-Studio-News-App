package com.example.newsapp.data.api

import com.example.newsapp.data.model.NewsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("top-headlines")
    suspend fun getTopHeadlines(
        @Query("country")
        country: String = "us",

        @Query("category")
        category: String? = null,

        @Query("apiKey")
        apiKey: String
    ): NewsResponse

    @GET("everything")
    suspend fun searchNews(
        @Query("q")
        query: String,

        @Query("apiKey")
        apiKey: String
    ): NewsResponse
}