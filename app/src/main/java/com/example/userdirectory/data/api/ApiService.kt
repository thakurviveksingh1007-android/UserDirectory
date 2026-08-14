package com.example.userdirectory.data.api

import com.example.userdirectory.data.model.UserResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("users")
    suspend fun  getUsers(
        @Query("limit") limit : Int,
        @Query("skip") skip : Int = 0
    ): UserResponse
}