package com.example.vishield.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.vishield.MainActivity
import com.example.vishield.R

class ViShieldNotificationManager(private val context: Context) {
    
    companion object {
        const val SUSPICIOUS_NUMBER_CHANNEL_ID = "suspicious_number_channel"
        const val PHISHING_ALERT_CHANNEL_ID = "phishing_alert_channel"
        const val SUSPICIOUS_NUMBER_NOTIFICATION_ID = 2001
        const val PHISHING_ALERT_NOTIFICATION_ID = 2002
    }
    
    private val tag = "ViShieldNotificationManager"
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    init {
        createNotificationChannels()
    }
    
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Suspicious number channel
            val suspiciousNumberChannel = NotificationChannel(
                SUSPICIOUS_NUMBER_CHANNEL_ID,
                "Suspicious Number Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts for suspicious phone numbers"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 500)
            }
            
            // Phishing alert channel - Max importance and aggressive vibration
            val phishingAlertChannel = NotificationChannel(
                PHISHING_ALERT_CHANNEL_ID,
                "Phishing Detection Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical alerts for phishing detection"
                enableVibration(true)
                // Long, aggressive vibration pattern (10 pulses)
                vibrationPattern = longArrayOf(0, 1000, 200, 1000, 200, 1000, 200, 1000, 200, 1000, 200, 1000, 200, 1000, 200, 1000, 200, 1000, 200, 1000)
                setBypassDnd(true) // Break through Do Not Disturb
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            
            notificationManager.createNotificationChannel(suspiciousNumberChannel)
            notificationManager.createNotificationChannel(phishingAlertChannel)
        }
    }
    
    fun showSuspiciousNumberAlert(phoneNumber: String) {
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            
            val pendingIntent = PendingIntent.getActivity(
                context, 
                0, 
                intent, 
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            val notification = NotificationCompat.Builder(context, SUSPICIOUS_NUMBER_CHANNEL_ID)
                .setContentTitle("⚠️ Suspicious Number Detected")
                .setContentText("Incoming call from $phoneNumber may be suspicious")
                .setStyle(NotificationCompat.BigTextStyle()
                    .bigText("⚠️ Suspicious Number Alert\n\nIncoming call from $phoneNumber\n\nThis number has been flagged as potentially suspicious. Exercise caution when answering."))
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setVibrate(longArrayOf(0, 500, 200, 500, 200, 500))
                .setContentIntent(pendingIntent)
                .build()
            
            notificationManager.notify(SUSPICIOUS_NUMBER_NOTIFICATION_ID, notification)
            Log.d(tag, "Suspicious number alert shown for: $phoneNumber")
            
        } catch (e: Exception) {
            Log.e(tag, "Error showing suspicious number alert", e)
        }
    }
    
    fun showPhishingAlert(phoneNumber: String) {
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            
            val pendingIntent = PendingIntent.getActivity(
                context, 
                1, 
                intent, 
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            val notification = NotificationCompat.Builder(context, PHISHING_ALERT_CHANNEL_ID)
                .setContentTitle("🎣 PHISHING DETECTED!")
                .setContentText("Vishing attack detected from $phoneNumber")
                .setStyle(NotificationCompat.BigTextStyle()
                    .bigText("🎣 PHISHING DETECTED!\n\nVishing attack detected from $phoneNumber\n\n⚠️ IMMEDIATE ACTION REQUIRED:\n• DO NOT provide personal information\n• DO NOT share financial details\n• HANG UP immediately\n\nYour safety is our priority!"))
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setPriority(NotificationCompat.PRIORITY_MAX) // Max priority
                .setCategory(NotificationCompat.CATEGORY_ALARM) // Treat as alarm
                .setFullScreenIntent(pendingIntent, true) // Show heads-up even on lockscreen
                .setAutoCancel(false)
                .setOngoing(true) // Cannot be swiped away easily
                .setVibrate(longArrayOf(0, 1000, 200, 1000, 200, 1000, 200, 1000, 200, 1000, 200, 1000, 200, 1000, 200, 1000, 200, 1000, 200, 1000))
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setContentIntent(pendingIntent)
                .build()
            
            notificationManager.notify(PHISHING_ALERT_NOTIFICATION_ID, notification)
            Log.w(tag, "Phishing alert shown for: $phoneNumber")
            
        } catch (e: Exception) {
            Log.e(tag, "Error showing phishing alert", e)
        }
    }
    
    fun dismissSuspiciousNumberAlert() {
        try {
            notificationManager.cancel(SUSPICIOUS_NUMBER_NOTIFICATION_ID)
            Log.d(tag, "Suspicious number alert dismissed")
        } catch (e: Exception) {
            Log.e(tag, "Error dismissing suspicious number alert", e)
        }
    }
    
    fun dismissPhishingAlert() {
        try {
            notificationManager.cancel(PHISHING_ALERT_NOTIFICATION_ID)
            Log.d(tag, "Phishing alert dismissed")
        } catch (e: Exception) {
            Log.e(tag, "Error dismissing phishing alert", e)
        }
    }
}
