package com.project.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.myapplication.data.api.Post
import com.project.myapplication.data.api.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class GetState {
    object Idle : GetState()
    object Loading : GetState()
    data class Success(val post: Post) : GetState()
    data class Error(val message: String) : GetState()
}

sealed class PutState {
    object Idle : PutState()
    object Loading : PutState()
    data class Success(val httpCode: Int, val post: Post) : PutState()
    data class Error(val message: String) : PutState()
}

class RestViewModel : ViewModel() {

    private val _getState = MutableStateFlow<GetState>(GetState.Idle)
    val getState: StateFlow<GetState> = _getState.asStateFlow()

    private val _putState = MutableStateFlow<PutState>(PutState.Idle)
    val putState: StateFlow<PutState> = _putState.asStateFlow()

    fun getPost(id: Int) {
        viewModelScope.launch {
            _getState.value = GetState.Loading
            _putState.value = PutState.Idle
            try {
                val post = RetrofitClient.apiService.getPost(id)
                _getState.value = GetState.Success(post)
            } catch (e: Exception) {
                _getState.value = GetState.Error(e.message ?: "Error al obtener el post")
            }
        }
    }

    fun putPost(id: Int, title: String, body: String) {
        val currentPost = (_getState.value as? GetState.Success)?.post ?: return
        viewModelScope.launch {
            _putState.value = PutState.Loading
            try {
                val response = RetrofitClient.apiService.updatePost(
                    id = id,
                    post = currentPost.copy(title = title, body = body)
                )
                if (response.isSuccessful && response.body() != null) {
                    _putState.value = PutState.Success(response.code(), response.body()!!)
                } else {
                    _putState.value = PutState.Error("HTTP ${response.code()}: ${response.message()}")
                }
            } catch (e: Exception) {
                _putState.value = PutState.Error(e.message ?: "Error al actualizar el post")
            }
        }
    }
}
