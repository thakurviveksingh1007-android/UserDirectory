package com.example.userdirectory.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.userdirectory.data.api.RetrofitClient
import com.example.userdirectory.data.model.User
import com.example.userdirectory.data.repository.UserRepository
import com.example.userdirectory.utils.NetworkUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import java.io.IOException

class UserViewModel (application: Application) : AndroidViewModel(application) {
    private val repository = UserRepository(RetrofitClient.apiService)

    private val _uiState =
        MutableStateFlow<UiState>(UiState.Idle)

    val uiState: StateFlow<UiState> = _uiState

    private var lastLimit: Int = 10

    fun loadUsers(limit:Int){
        lastLimit = limit
        fetchUsers(limit)
    }

    fun refreshUsers() {
        fetchUsers(lastLimit)
    }

    private fun fetchUsers(limit: Int) {
        viewModelScope.launch {
            if (!NetworkUtils.isInternetAvailable(getApplication())) {
                _uiState.value = UiState.NoInternet
                return@launch
            }
            _uiState.value = UiState.Loading

            val result = repository.getUsers(limit)
            result.fold(
                onSuccess = { users ->
                if (users.isEmpty()) {
                    _uiState.value = UiState.Empty
                } else {
                    _uiState.value = UiState.Success(users)
                }
            },
                onFailure = { exception ->
                    if (exception is IOException) {
                        _uiState.value = UiState.Error("Connection lost. Please try again.")
                    } else {
                        _uiState.value = UiState.Error(exception.message?:"Something went wrong")
                    }
                }
            )
        }
    }
}