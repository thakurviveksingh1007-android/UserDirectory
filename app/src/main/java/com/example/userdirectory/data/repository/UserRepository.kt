package com.example.userdirectory.data.repository

import com.example.userdirectory.data.api.ApiService
import com.example.userdirectory.data.model.User

class UserRepository (
    private val apiService: ApiService
) {
    suspend fun  getUsers(limit: Int): Result<List<User>> {
        return try {
            val response = apiService.getUsers(
                limit = limit,
                skip = 0
            )
            Result.success(
                response.users ?: emptyList()
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
