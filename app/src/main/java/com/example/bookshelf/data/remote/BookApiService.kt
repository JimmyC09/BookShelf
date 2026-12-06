package com.example.bookshelf.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface BookApiService {

    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,

        @Query("fields")
        fields: String = "key,title,author_name,cover_i",

        @Query("limit")
        limit: Int = 30
    ): BookSearchResponse
}