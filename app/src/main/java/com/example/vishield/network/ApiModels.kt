package com.example.vishield.network

import com.google.gson.annotations.SerializedName

data class NumberCheckRequest(
    @SerializedName("number")
    val number: String
)

data class NumberCheckResponse(
    @SerializedName("isSuspicious")
    val isSuspicious: Boolean
)

data class AudioUploadResponse(
    @SerializedName("label")
    val label: String,
    
    @SerializedName("id")
    val id: Int,

    @SerializedName("confidence")
    val confidence: Double
)

data class HealthResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("server_name")
    val serverName: String,
    @SerializedName("model_name")
    val modelName: String,
    @SerializedName("stt_model")
    val sttModel: String
)
