package com.example.vishield.service

import android.content.Context
import android.util.Log
import com.example.vishield.config.ServerConfig
import com.example.vishield.network.NumberCheckRequest
import com.example.vishield.network.NumberCheckResponse
import com.example.vishield.network.ViShieldApiClient
import com.example.vishield.notification.ViShieldNotificationManager

class NumberCheckService(private val context: Context) {
    
    private val tag = "NumberCheckService"
    private val apiClient = ViShieldApiClient(context)
    private val notificationManager = ViShieldNotificationManager(context)
    
    suspend fun checkPhoneNumber(phoneNumber: String): Boolean {
        return try {
            Log.d(tag, "Checking phone number: $phoneNumber")
            
            val request = NumberCheckRequest(number = phoneNumber)
            val response = apiClient.checkPhoneNumber(request)
            
            val isSuspicious = response.isSuspicious
            
            if (isSuspicious) {
                Log.w(tag, "Suspicious number detected: $phoneNumber")
                notificationManager.showSuspiciousNumberAlert(phoneNumber)
            } else {
                Log.d(tag, "Number appears safe: $phoneNumber")
            }
            
            isSuspicious
            
        } catch (e: Exception) {
            Log.e(tag, "Error checking phone number: $phoneNumber", e)
            // Default to safe if check fails
            false
        }
    }
}
