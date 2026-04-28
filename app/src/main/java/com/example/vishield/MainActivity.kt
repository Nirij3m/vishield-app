package com.example.vishield

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.example.vishield.notification.ViShieldNotificationManager
import com.example.vishield.ui.navigation.ViShieldNavGraph
import com.example.vishield.ui.theme.ViShieldTheme

class MainActivity : ComponentActivity() {

    private lateinit var notificationManager: ViShieldNotificationManager

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        results.forEach { (perm, granted) ->
            Log.d("MainActivity", "Permission $perm: ${if (granted) "GRANTED" else "DENIED"}")
        }
        requestManageExternalStorageIfNeeded()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        initializeServices()
        
        val hasConsented = getSharedPreferences("vishield_prefs", Context.MODE_PRIVATE)
            .getBoolean("consent_given", false)
            
        if (hasConsented) {
            requestAppPermissions()
        }

        setContent {
            ViShieldTheme {
                val navController = rememberNavController()
                ViShieldNavGraph(navController = navController)
            }
        }
    }

    private fun initializeServices() {
        notificationManager = ViShieldNotificationManager(this)
        Log.d("MainActivity", "Services initialized")
    }

    fun requestAppPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.RECORD_AUDIO
        )
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        val missing = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isNotEmpty()) {
            requestPermissionsLauncher.launch(missing.toTypedArray())
        } else {
            requestManageExternalStorageIfNeeded()
        }
    }

    private fun requestManageExternalStorageIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            !Environment.isExternalStorageManager()
        ) {
            Log.d("MainActivity", "Requesting MANAGE_EXTERNAL_STORAGE via settings")
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                data = Uri.fromParts("package", packageName, null)
            }
            startActivity(intent)
        } else {
            Log.d("MainActivity", "Storage access OK")
        }
    }
}
