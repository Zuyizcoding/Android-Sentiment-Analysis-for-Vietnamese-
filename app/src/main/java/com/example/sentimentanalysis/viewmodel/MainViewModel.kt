package com.example.sentimentanalysis.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sentimentanalysis.model.SentimentRequest
import com.example.sentimentanalysis.model.SentimentResponse
import com.example.sentimentanalysis.network.RetrofitClient
import kotlinx.coroutines.launch

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(val response: SentimentResponse) : UiState()
    data class Error(val message: String) : UiState()
}

class MainViewModel : ViewModel() {

    private val _uiState = MutableLiveData<UiState>(UiState.Idle)
    val uiState: LiveData<UiState> = _uiState

    fun analyze(text: String) {
        if (text.isBlank()) {
            _uiState.value = UiState.Error("Vui lòng nhập văn bản tiếng Việt")
            return
        }

        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val response = RetrofitClient.apiService.predict(SentimentRequest(text.trim()))
                if (response.isSuccessful && response.body() != null) {
                    _uiState.value = UiState.Success(response.body()!!)
                } else {
                    _uiState.value = UiState.Error("Lỗi server: ${response.code()} ${response.message()}")
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error(
                    "Không thể kết nối API.\nHãy chắc chắn Flask server đang chạy.\n(${e.message})"
                )
            }
        }
    }

    fun reset() {
        _uiState.value = UiState.Idle
    }
}
