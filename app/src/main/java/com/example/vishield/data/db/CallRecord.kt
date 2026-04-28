package com.example.vishield.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "call_records")
data class CallRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val timestamp: Long,        // epoch ms — used for sorting
    val status: String,         // "safe", "suspicious", "uncertain_safe", "uncertain_suspicious"
    val confidenceScore: Int,   // 0–100 (from server confidence * 100)
    val durationSeconds: Int = 0,
    val protectionLevel: String = "Medium" // Niveau au moment de l'appel
)
