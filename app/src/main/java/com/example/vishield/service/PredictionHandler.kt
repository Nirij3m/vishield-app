package com.example.vishield.service

import android.content.Context
import android.util.Log
import com.example.vishield.data.db.ViShieldDatabase
import com.example.vishield.network.AudioUploadResponse
import com.example.vishield.notification.ViShieldNotificationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PredictionHandler(private val context: Context) {
    
    private val tag = "PredictionHandler"
    private val notificationManager = ViShieldNotificationManager(context)
    
    companion object {
        // Persistent memory for the duration of an active call
        private var currentCallId: Long? = null
        private val vishingScores = mutableListOf<Double>()
        private var wasNotificationSent = false
    }
    
    fun handlePredictionResult(predictionResult: AudioUploadResponse, phoneNumber: String?, callRecordId: Long?) {
        try {
            // Reset history ONLY if it's a completely new call
            if (callRecordId != currentCallId) {
                currentCallId = callRecordId
                vishingScores.clear()
                wasNotificationSent = false
            }

            Log.d(tag, "Processing prediction result: $predictionResult")
            
            val prefs = context.getSharedPreferences("vishield_prefs", Context.MODE_PRIVATE)
            val levelIndex = prefs.getInt("protection_level", 1)
            val notificationsEnabled = prefs.getBoolean("notifications", true)
            
            val threshold = when(levelIndex) {
                0 -> 0.80 // Low
                2 -> 0.97 // High
                else -> 0.90 // Medium
            }

            val serverIndicatesPhishing = when {
                predictionResult.label.equals("phishing", ignoreCase = true) -> true
                predictionResult.label.equals("safe", ignoreCase = true) -> false
                predictionResult.id == 0 -> true
                predictionResult.id == 1 -> false
                else -> false
            }

            val currentConfidence = predictionResult.confidence
            val scorePercent = (currentConfidence * 100).toInt().coerceIn(0, 100)

            var finalDbStatus: String
            
            if (wasNotificationSent) {
                // If threat already confirmed, keep status as suspicious
                finalDbStatus = "suspicious"
                Log.d(tag, "Status locked to SUSPICIOUS (vishing previously confirmed)")
            } else if (serverIndicatesPhishing) {
                // Accumulate ALL vishing segments detected so far
                vishingScores.add(currentConfidence)
                Log.d(tag, "Vishing segment detected. Total suspicious segments so far: ${vishingScores.size}")
                
                if (vishingScores.size >= 3) {
                    // Calculate average of all suspicious segments accumulated
                    val meanConfidence = vishingScores.average()
                    
                    Log.d(tag, "--- Mean Calculation ---")
                    Log.d(tag, "Accumulated vishing scores: $vishingScores")
                    Log.d(tag, "Current average: %.4f".format(meanConfidence))
                    Log.d(tag, "Threshold: $threshold")
                    Log.d(tag, "------------------------")
                    
                    if (meanConfidence >= threshold) {
                        finalDbStatus = "suspicious"
                        if (notificationsEnabled) {
                            notificationManager.showPhishingAlert(phoneNumber ?: "Unknown")
                            wasNotificationSent = true
                            Log.w(tag, "NOTIFICATION SENT: Mean confidence %.4f crossed threshold".format(meanConfidence))
                        }
                    } else {
                        finalDbStatus = "uncertain_suspicious"
                        Log.d(tag, "Alert postponed: Mean %.4f is still below threshold".format(meanConfidence))
                    }
                } else {
                    finalDbStatus = "uncertain_suspicious"
                    Log.d(tag, "Waiting for more suspicious segments (${vishingScores.size}/3)")
                }
            } else {
                // Server says Safe: we keep the vishing memory but the current status reflects the latest guess
                finalDbStatus = if (currentConfidence >= threshold) "safe" else "uncertain_safe"
                Log.d(tag, "Current segment is SAFE. Vishing history preserved (${vishingScores.size} segments).")
            }
            
            Log.d(tag, "Final Status for DB: $finalDbStatus")
            updateCallRecordInDatabase(callRecordId, finalDbStatus, scorePercent)
            
        } catch (e: Exception) {
            Log.e(tag, "Error processing prediction result", e)
        }
    }
    
    private fun updateCallRecordInDatabase(callRecordId: Long?, status: String, confidenceScore: Int) {
        if (callRecordId == null) return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database = ViShieldDatabase.getInstance(context)
                database.callRecordDao().updateStatus(callRecordId, status, confidenceScore)
            } catch (e: Exception) {
                Log.e(tag, "Error updating call record", e)
            }
        }
    }
}
