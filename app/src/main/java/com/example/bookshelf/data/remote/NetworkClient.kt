package com.example.bookshelf.data.remote

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query

// 1. API interface
interface BookApi {
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("fields") fields: String = "key,title,author_name,cover_i",
        @Query("limit") limit: Int = 20
    ): SearchResponse
}

// 2. Retrofit setup
object NetworkClient {
    private const val BASE_URL = "https://openlibrary.org/"

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val bookApi: BookApi by lazy {
        retrofit.create(BookApi::class.java)
    }
}