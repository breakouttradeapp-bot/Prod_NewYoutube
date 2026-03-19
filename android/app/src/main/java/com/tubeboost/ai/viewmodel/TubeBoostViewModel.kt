package com.tubeboost.ai.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tubeboost.ai.network.model.ApiResult
import com.tubeboost.ai.network.model.GenerateResponse
import com.tubeboost.ai.repository.TubeBoostRepository
import kotlinx.coroutines.launch

class TubeBoostViewModel : ViewModel() {

    private val repository = TubeBoostRepository()

    private val _generateState = MutableLiveData<ApiResult<GenerateResponse>>()
    val generateState: LiveData<ApiResult<GenerateResponse>> = _generateState

    fun generateSEOContent(topic: String) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty()) {
            _generateState.value = ApiResult.Error("Please enter a YouTube topic")
            return
        }
        if (cleanTopic.length > 200) {
            _generateState.value = ApiResult.Error("Topic is too long. Keep it under 200 characters.")
            return
        }

        _generateState.value = ApiResult.Loading

        viewModelScope.launch {
            val result = repository.generateSEOContent(cleanTopic)
            _generateState.value = result
        }
    }

    fun clearState() {
        _generateState.value = null
    }
}
