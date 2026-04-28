package com.example.vishield.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ActiveCallStatus(
    val phoneNumber: String,
    val status: String,
    val confidence: Int
)

object ActiveCallManager {
    private val _currentCall = MutableStateFlow<ActiveCallStatus?>(null)
    val currentCall = _currentCall.asStateFlow()

    fun updateCall(phoneNumber: String, status: String, confidence: Int) {
        _currentCall.value = ActiveCallStatus(phoneNumber, status, confidence)
    }

    fun clearCall() {
        _currentCall.value = null
    }
}
