package com.example.vishield.service

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.ForegroundInfo
import androidx.core.app.NotificationCompat
import com.example.vishield.R

class CallDetectionWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val phoneNumber = inputData.getString(CallDetectionService.EXTRA_PHONE_NUMBER)
        val callRecordId = inputData.getLong(CallDetectionService.EXTRA_CALL_RECORD_ID, -1L)
        val startMonitoring = inputData.getBoolean(CallDetectionService.EXTRA_START_MONITORING, false)

        Log.d("CallDetectionWorker", "Starting service via Worker bridge for: $phoneNumber")

        val intent = Intent(applicationContext, CallDetectionService::class.java).apply {
            putExtra(CallDetectionService.EXTRA_PHONE_NUMBER, phoneNumber)
            putExtra(CallDetectionService.EXTRA_CALL_RECORD_ID, callRecordId)
            putExtra(CallDetectionService.EXTRA_START_MONITORING, startMonitoring)
        }

        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                applicationContext.startForegroundService(intent)
            } else {
                applicationContext.startService(intent)
            }
        } catch (e: Exception) {
            Log.e("CallDetectionWorker", "Failed to start service from worker", e)
            return Result.failure()
        }

        return Result.success()
    }

    // Required for expedited work
    override suspend fun getForegroundInfo(): ForegroundInfo {
        val notification = NotificationCompat.Builder(applicationContext, CallDetectionService.NOTIFICATION_CHANNEL_ID)
            .setContentTitle("ViShield")
            .setContentText("Initializing protection...")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()
        return ForegroundInfo(CallDetectionService.NOTIFICATION_ID + 100, notification)
    }
}
