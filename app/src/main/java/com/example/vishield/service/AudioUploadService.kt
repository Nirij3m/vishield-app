package com.example.vishield.service

import android.content.Context
import android.util.Log
import com.example.vishield.network.AudioUploadResponse
import com.example.vishield.network.ViShieldApiClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class AudioUploadService(private val context: Context) {
    
    private val tag = "AudioUploadService"
    private val apiClient = ViShieldApiClient(context)
    
    // State to ensure no audio data is skipped between uploads
    private var lastProcessedFilePath: String? = null
    private var lastReadPosition: Int = 44 // Start after WAV header
    private val overlapSeconds = 5 // Context overlap for the AI model

    suspend fun uploadAudioFile(audioFile: File): AudioUploadResponse {
        return try {
            if (!audioFile.exists()) {
                throw IllegalArgumentException("Audio file does not exist: ${audioFile.absolutePath}")
            }

            // Reset pointer if it's a new file (new call)
            if (lastProcessedFilePath != audioFile.absolutePath) {
                Log.d(tag, "New audio file detected: resetting byte pointer.")
                lastProcessedFilePath = audioFile.absolutePath
                lastReadPosition = 44
            }

            // Read full file content
            val audioBytes = audioFile.readBytes()
            if (audioBytes.size < 44) {
                throw IllegalArgumentException("File too small to be a valid WAV")
            }

            // Extract metadata from header
            val header = audioBytes.take(44).toByteArray()
            val byteRate = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN).getInt(28)
            
            val windowBytes = byteRate * 30
            val overlapBytes = byteRate * overlapSeconds
            val currentFileSize = audioBytes.size

            // CALCULATE WINDOW: 
            // We start from where we left off (minus overlap) to ensure continuity
            val startOffset = (lastReadPosition - overlapBytes).coerceAtLeast(44)
            val endOffset = (startOffset + windowBytes).coerceAtMost(currentFileSize)
            
            // Construct payload: Header + the selected slice
            val slicedData = audioBytes.copyOfRange(startOffset, endOffset)
            val finalPayload = header + slicedData

            // UPDATE POINTER: next upload will start relative to this end position
            lastReadPosition = endOffset

            val fileSizeInKB = finalPayload.size / 1024
            Log.d(tag, "Uploading window [${startOffset/byteRate}s to ${endOffset/byteRate}s]. Total file: ${currentFileSize/byteRate}s | Size: $fileSizeInKB KB")
            
            val requestBody = finalPayload.toRequestBody("audio/wav".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("file", audioFile.name, requestBody)
            
            val response = apiClient.uploadAudioFile(body)
            
            Log.d(tag, "Audio upload successful. Response: $response")
            response
            
        } catch (e: Exception) {
            Log.e(tag, "Error uploading audio sliding window: ${audioFile.name}", e)
            throw e
        }
    }
}
