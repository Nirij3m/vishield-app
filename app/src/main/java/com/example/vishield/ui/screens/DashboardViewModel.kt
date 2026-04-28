package com.example.vishield.ui.screens

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vishield.config.ServerConfig
import com.example.vishield.data.db.CallRecord
import com.example.vishield.data.db.ViShieldDatabase
import com.example.vishield.network.ViShieldApiClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(app: Application) : AndroidViewModel(app) {

    private val tag = "DashboardViewModel"
    private val dao = ViShieldDatabase.getInstance(app).callRecordDao()
    private val apiClient = ViShieldApiClient(app)

    val calls: StateFlow<List<CallRecord>> = dao.getAllCalls()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val suspiciousCalls: StateFlow<List<CallRecord>> = dao.getSuspiciousCalls()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totalCalls: StateFlow<Int> = dao.countAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val threatsBlocked: StateFlow<Int> = dao.countSuspicious()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val lastSuspiciousCall: StateFlow<CallRecord?> = dao.getLastSuspiciousCall()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _selectedCall = MutableStateFlow<CallRecord?>(null)
    val selectedCall: StateFlow<CallRecord?> = _selectedCall.asStateFlow()

    private val _isServerValidated = MutableStateFlow<Boolean>(ServerConfig.isServerValidated(app))
    val isServerValidated: StateFlow<Boolean> = _isServerValidated.asStateFlow()

    init {
        startServerHealthPolling()
    }

    private fun startServerHealthPolling() {
        viewModelScope.launch {
            while (true) {
                checkServerHealth()
                delay(5 * 60 * 1000) // Poll every 5 minutes
            }
        }
    }

    fun refreshServerStatus() {
        viewModelScope.launch {
            checkServerHealth()
        }
    }

    private suspend fun checkServerHealth() {
        try {
            val response = apiClient.getHealth()
            val isValid = response.status == "ok"
            _isServerValidated.value = isValid
            ServerConfig.setServerValidated(getApplication(), isValid)
            Log.d(tag, "Health check result: ${if (isValid) "Success" else "Failed"}")
        } catch (e: Exception) {
            Log.e(tag, "Health check: Connection error", e)
            _isServerValidated.value = false
            ServerConfig.setServerValidated(getApplication(), false)
        }
    }

    fun selectCall(call: CallRecord) {
        _selectedCall.value = call
    }

    fun insert(call: CallRecord) = viewModelScope.launch { dao.insert(call) }

    fun delete(id: Long) = viewModelScope.launch { dao.delete(id) }
}
