package com.example.userdirectory.viewmodel

import android.os.Message
import com.example.userdirectory.data.model.User

sealed class UiState {
    object Idle : UiState()

    object  Loading : UiState()

    data class Success(
        val users : List<User>
    ): UiState()

    data class Error(
        val message: String
    ): UiState()

    object NoInternet : UiState()

    object Empty : UiState()
}