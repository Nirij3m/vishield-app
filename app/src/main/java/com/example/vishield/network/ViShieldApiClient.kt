package com.example.vishield.network

import android.content.Context
import com.example.vishield.config.ServerConfig
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

interface ViShieldApiService {
    @POST("/number")
    suspend fun checkPhoneNumber(@Body request: NumberCheckRequest): NumberCheckResponse
    
    @Multipart
    @POST("/send_audio/")
    suspend fun uploadAudioFile(@Part file: MultipartBody.Part): AudioUploadResponse

    @GET("/get_health/")
    suspend fun getHealth(): HealthResponse
}

class ViShieldApiClient(private val context: Context) {
    
    private var cachedService: ViShieldApiService? = null
    private var cachedBaseUrl: String? = null
    
    private fun getService(): ViShieldApiService {
        val currentUrl = ServerConfig.getBaseUrl(context)
        if (cachedService == null || currentUrl != cachedBaseUrl) {
            cachedBaseUrl = currentUrl
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.HEADERS
            }
            
            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .connectTimeout(ServerConfig.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(ServerConfig.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(ServerConfig.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build()
            
            val retrofit = Retrofit.Builder()
                .baseUrl(currentUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            
            cachedService = retrofit.create(ViShieldApiService::class.java)
        }
        return cachedService!!
    }
    
    suspend fun checkPhoneNumber(request: NumberCheckRequest): NumberCheckResponse {
        return getService().checkPhoneNumber(request)
    }
    
    suspend fun uploadAudioFile(filePart: MultipartBody.Part): AudioUploadResponse {
        return getService().uploadAudioFile(filePart)
    }

    suspend fun getHealth(): HealthResponse {
        return getService().getHealth()
    }

    companion object {
        fun createTemporary(context: Context, ip: String, port: String): ViShieldApiService {
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.HEADERS
            }
            val client = OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .connectTimeout(5, TimeUnit.SECONDS)
                .build()
            
            return Retrofit.Builder()
                .baseUrl("http://$ip:$port")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ViShieldApiService::class.java)
        }
    }
}
