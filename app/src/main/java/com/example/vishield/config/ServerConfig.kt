package com.example.vishield.config

import android.content.Context

object ServerConfig {
    private const val PREFS_NAME = "vishield_prefs"
    private const val KEY_SERVER_IP = "server_ip"
    private const val KEY_SERVER_PORT = "server_port"
    private const val KEY_SERVER_VALIDATED = "server_validated"
    
    private const val FALLBACK_IP = "10.24.207.30"
    private const val FALLBACK_PORT = "8000"

    fun getBaseUrl(context: Context): String {
        val ip = getServerIp(context).ifBlank { FALLBACK_IP }
        val port = getServerPort(context).ifBlank { FALLBACK_PORT }
        return "http://$ip:$port"
    }

    fun setServerAddress(context: Context, ip: String, port: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SERVER_IP, ip)
            .putString(KEY_SERVER_PORT, port)
            .apply()
    }

    fun getServerIp(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SERVER_IP, "") ?: ""
    }

    fun getServerPort(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SERVER_PORT, "") ?: ""
    }

    fun isServerValidated(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SERVER_VALIDATED, false)
    }

    fun setServerValidated(context: Context, isValidated: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SERVER_VALIDATED, isValidated)
            .apply()
    }
    
    // Audio file configuration
    const val AUDIO_FILE_PATH = "/storage/emulated/0/Documents/voix"
    const val AUDIO_FILE_EXTENSION = ".wav.crtemp"
    
    // Upload intervals
    const val AUDIO_UPLOAD_INTERVAL_MS = 2000L
    
    // Network timeouts
    const val CONNECT_TIMEOUT_SECONDS = 10L
    const val READ_TIMEOUT_SECONDS = 30L
    const val WRITE_TIMEOUT_SECONDS = 30L
}
