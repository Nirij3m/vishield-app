package com.example.vishield.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import android.util.Log
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import com.example.vishield.data.db.CallRecord
import com.example.vishield.data.db.ViShieldDatabase
import com.example.vishield.service.CallDetectionService
import com.example.vishield.service.CallDetectionWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CallReceiver : BroadcastReceiver() {

    companion object {
        private var currentPhoneNumber: String? = null
        private var callStartTime: Long? = null
        private var currentCallRecordId: Long? = null
        private var isProcessingCall = false // Anti-duplicate flag
    }

    private val tag = "CallReceiver"

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        if (intent.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
            val phoneNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)

            Log.d(tag, "Phone state changed: $state, Number: $phoneNumber")

            when (state) {
                TelephonyManager.EXTRA_STATE_RINGING -> {
                    val number = phoneNumber ?: "Unknown"
                    Log.d(tag, ">>> INCOMING CALL: $number")
                    
                    if (isProcessingCall) {
                        if ((currentPhoneNumber == null || currentPhoneNumber == "Unknown") && 
                            number != "Unknown" && currentCallRecordId != null) {
                            Log.d(tag, "Updating record $currentCallRecordId with newly detected number: $number")
                            currentPhoneNumber = number
                            updateCallRecordNumber(context, currentCallRecordId!!, number)
                        }
                        return
                    }

                    isProcessingCall = true
                    currentPhoneNumber = number
                    callStartTime = System.currentTimeMillis()
                    
                    // 1. Create record in DB
                    handleIncomingCall(context, number)
                    
                    // 2. Start Service IMMEDIATELY while ringing to get background start exemption
                    // Use WorkManager as a bridge to avoid ForegroundServiceStartNotAllowedException
                    startCallDetectionServiceViaWorkManager(context, number, false)
                }

                TelephonyManager.EXTRA_STATE_OFFHOOK -> {
                    Log.d(tag, ">>> CALL ANSWERED, starting audio monitoring (recordId=$currentCallRecordId)")
                    val number = currentPhoneNumber ?: "Unknown"
                    // Send second intent to start actual monitoring
                    startCallDetectionServiceViaWorkManager(context, number, true)
                }

                TelephonyManager.EXTRA_STATE_IDLE -> {
                    Log.d(tag, ">>> CALL ENDED, stopping monitoring")
                    stopCallDetectionService(context)
                    updateCallDuration(context)
                    
                    // Reset everything for next call
                    isProcessingCall = false
                    currentPhoneNumber = null
                    callStartTime = null
                    currentCallRecordId = null
                }
            }
        }
    }

    private fun handleIncomingCall(context: Context, phoneNumber: String) {
        CoroutineScope(Dispatchers.IO).launch {
            saveCallRecord(context, phoneNumber, false)
        }
    }

    private suspend fun saveCallRecord(context: Context, phoneNumber: String, isSuspicious: Boolean) {
        try {
            val prefs = context.getSharedPreferences("vishield_prefs", Context.MODE_PRIVATE)
            val protectionLevelIndex = prefs.getInt("protection_level", 1)
            val protectionLevel = when(protectionLevelIndex) {
                0 -> "Low"
                2 -> "High"
                else -> "Medium"
            }

            val database = ViShieldDatabase.getInstance(context)
            val callRecord = CallRecord(
                name = phoneNumber,
                phoneNumber = phoneNumber,
                timestamp = callStartTime ?: System.currentTimeMillis(),
                status = if (isSuspicious) "suspicious" else "safe",
                confidenceScore = if (isSuspicious) 75 else 50,
                durationSeconds = 0,
                protectionLevel = protectionLevel
            )

            val insertedId = database.callRecordDao().insert(callRecord)
            currentCallRecordId = insertedId
            Log.d(tag, "Call record saved with ID: $insertedId")

        } catch (e: Exception) {
            Log.e(tag, "Error saving call record", e)
        }
    }

    private fun updateCallRecordNumber(context: Context, id: Long, number: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database = ViShieldDatabase.getInstance(context)
                database.callRecordDao().updateNumber(id, number)
                Log.d(tag, "Successfully updated record $id with number $number")
            } catch (e: Exception) {
                Log.e(tag, "Error updating call number", e)
            }
        }
    }

    private fun updateCallDuration(context: Context) {
        val startTime = callStartTime ?: return
        val callId = currentCallRecordId ?: return
        val duration = ((System.currentTimeMillis() - startTime) / 1000).toInt()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database = ViShieldDatabase.getInstance(context)
                database.callRecordDao().updateDuration(callId, duration)
                Log.d(tag, "Call duration updated: $duration seconds for call ID: $callId")

            } catch (e: Exception) {
                Log.e(tag, "Error updating call duration", e)
            }
        }
    }

    private fun startCallDetectionServiceViaWorkManager(context: Context, phoneNumber: String, startMonitoring: Boolean) {
        val inputData = Data.Builder()
            .putString(CallDetectionService.EXTRA_PHONE_NUMBER, phoneNumber)
            .putLong(CallDetectionService.EXTRA_CALL_RECORD_ID, currentCallRecordId ?: -1L)
            .putBoolean(CallDetectionService.EXTRA_START_MONITORING, startMonitoring)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<CallDetectionWorker>()
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .setInputData(inputData)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "CallDetectionStarter",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
        
        Log.d(tag, "Enqueued WorkManager request to start service: monitoring=$startMonitoring")
    }

    private fun stopCallDetectionService(context: Context) {
        val serviceIntent = Intent(context, CallDetectionService::class.java)
        context.stopService(serviceIntent)
        Log.d(tag, "CallDetectionService stop signal sent")
    }
}
