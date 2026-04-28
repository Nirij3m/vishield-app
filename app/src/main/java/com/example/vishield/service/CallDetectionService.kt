package com.example.vishield.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.vishield.R
import com.example.vishield.config.ServerConfig
import kotlinx.coroutines.*
import java.io.File

class CallDetectionService : Service() {
    
    companion object {
        const val EXTRA_PHONE_NUMBER = "extra_phone_number"
        const val EXTRA_CALL_RECORD_ID = "call_record_id"
        const val EXTRA_START_MONITORING = "extra_start_monitoring"
        const val NOTIFICATION_CHANNEL_ID = "call_detection_channel"
        const val NOTIFICATION_ID = 1001
    }
    
    private val tag = "CallDetectionService"
    private var serviceScope: CoroutineScope? = null
    private var audioUploadJob: Job? = null
    private var phoneNumber: String? = null
    private var callRecordId: Long? = null
    private lateinit var audioUploadService: AudioUploadService
    private lateinit var predictionHandler: PredictionHandler
    
    override fun onCreate() {
        super.onCreate()
        audioUploadService = AudioUploadService(this)
        predictionHandler = PredictionHandler(this)
        createNotificationChannel()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        phoneNumber = intent.getStringExtra(EXTRA_PHONE_NUMBER)
        callRecordId = intent.getLongExtra(EXTRA_CALL_RECORD_ID, -1L).takeIf { it != -1L }
        val shouldStartMonitoring = intent.getBooleanExtra(EXTRA_START_MONITORING, false)
        
        // Start foreground service with the appropriate type for Android 14+
        val notification = createNotification()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            Log.e(tag, "Failed to start foreground service", e)
        }
        
        if (shouldStartMonitoring) {
            Log.d(tag, "Start monitoring signal received for call: $callRecordId")
            startAudioMonitoring()
        } else {
            Log.d(tag, "Service standby (waiting for OFFHOOK)")
        }
        
        return START_NOT_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    private fun startAudioMonitoring() {
        if (audioUploadJob?.isActive == true) return

        serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        
        audioUploadJob = serviceScope?.launch {
            delay(10000) // Context delay
            while (isActive) {
                try {
                    uploadAudioFiles()
                    delay(ServerConfig.AUDIO_UPLOAD_INTERVAL_MS)
                } catch (e: Exception) {
                    Log.e(tag, "Error in audio monitoring loop", e)
                    delay(2000)
                }
            }
        }
    }
    
    private suspend fun uploadAudioFiles() {
        try {
            val audioDir = File(ServerConfig.AUDIO_FILE_PATH)
            if (!audioDir.exists()) return
            
            val audioFiles = audioDir.listFiles { file ->
                file.name.endsWith(ServerConfig.AUDIO_FILE_EXTENSION)
            }?.toList() ?: emptyList()
            
            audioFiles.forEach { audioFile ->
                if (audioFile.length() < 10240) return@forEach
                try {
                    val predictionResult = audioUploadService.uploadAudioFile(audioFile)
                    predictionHandler.handlePredictionResult(predictionResult, phoneNumber, callRecordId)
                } catch (e: Exception) {
                    Log.e(tag, "Error uploading audio file: ${audioFile.name}", e)
                }
            }
        } catch (e: Exception) {
            Log.e(tag, "Error scanning audio directory", e)
        }
    }
    
    private fun cleanupAudioFiles() {
        try {
            val audioDir = File(ServerConfig.AUDIO_FILE_PATH)
            if (audioDir.exists()) {
                val audioFiles = audioDir.listFiles { file ->
                    file.name.endsWith(ServerConfig.AUDIO_FILE_EXTENSION)
                }
                audioFiles?.forEach { it.delete() }
                Log.d(tag, "Cleaned up audio files")
            }
        } catch (e: Exception) {
            Log.e(tag, "Error cleaning up", e)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Call Detection Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitors calls for vishing detection"
                setShowBadge(false)
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("ViShield Protection Active")
            .setContentText("Monitoring current call...")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }
    
    override fun onDestroy() {
        Log.d(tag, "CallDetectionService destroying - Stopping monitoring and cleaning up")
        audioUploadJob?.cancel()
        serviceScope?.cancel()
        cleanupAudioFiles()
        ActiveCallManager.clearCall() // Clear the floating UI panel
        super.onDestroy()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        stopSelf()
    }
}
