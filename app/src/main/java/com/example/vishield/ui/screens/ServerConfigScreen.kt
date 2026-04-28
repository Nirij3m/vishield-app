package com.example.vishield.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vishield.config.ServerConfig
import com.example.vishield.network.HealthResponse
import com.example.vishield.network.ViShieldApiClient
import com.example.vishield.ui.theme.AppColors
import com.example.vishield.MainActivity
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerConfigScreen(
    onComplete: () -> Unit, 
    isFirstRun: Boolean = false,
    viewModel: DashboardViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    
    var ip by remember { mutableStateOf(ServerConfig.getServerIp(context)) }
    var port by remember { mutableStateOf(ServerConfig.getServerPort(context)) }
    
    var isLoading by remember { mutableStateOf(false) }
    var healthResult by remember { mutableStateOf<HealthResponse?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(48.dp))
        
        if (!isFirstRun) {
            IconButton(onClick = onComplete) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AppColors.Zinc400)
            }
        }

        Text(
            text = "Server Configuration",
            color = AppColors.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )
        
        Text(
            text = "Configure the processing server for AI analysis",
            color = AppColors.Zinc400,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(Modifier.height(32.dp))

        // Input Fields
        OutlinedTextField(
            value = ip,
            onValueChange = { ip = it },
            label = { Text("Server IP Address") },
            placeholder = { Text("e.g. 192.168.1.50") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = AppColors.White,
                unfocusedTextColor = AppColors.White,
                focusedBorderColor = AppColors.Emerald500,
                unfocusedBorderColor = AppColors.Zinc700,
                focusedLabelColor = AppColors.Emerald500,
                unfocusedLabelColor = AppColors.Zinc500
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = port,
            onValueChange = { port = it },
            label = { Text("Server Port") },
            placeholder = { Text("e.g. 8000") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = AppColors.White,
                unfocusedTextColor = AppColors.White,
                focusedBorderColor = AppColors.Emerald500,
                unfocusedBorderColor = AppColors.Zinc700,
                focusedLabelColor = AppColors.Emerald500,
                unfocusedLabelColor = AppColors.Zinc500
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(Modifier.height(32.dp))

        // Action Buttons
        Button(
            onClick = {
                keyboardController?.hide()
                isLoading = true
                healthResult = null
                errorMessage = null
                
                scope.launch {
                    try {
                        val tempClient = ViShieldApiClient.createTemporary(context, ip, port)
                        val response = tempClient.getHealth()
                        
                        if (response.status == "ok") {
                            ServerConfig.setServerAddress(context, ip, port)
                            ServerConfig.setServerValidated(context, true)
                            healthResult = response
                            // Force immediate update of dashboard status
                            viewModel.refreshServerStatus()
                        } else {
                            ServerConfig.setServerValidated(context, false)
                            errorMessage = "Server returned invalid status: ${response.status}"
                            viewModel.refreshServerStatus()
                        }
                    } catch (e: Exception) {
                        ServerConfig.setServerValidated(context, false)
                        errorMessage = "Connection Failed: ${e.message}"
                        viewModel.refreshServerStatus()
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Emerald600),
            shape = RoundedCornerShape(16.dp),
            enabled = !isLoading && ip.isNotBlank() && port.isNotBlank()
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AppColors.White)
            } else {
                Text("Validate Connection", fontWeight = FontWeight.SemiBold)
            }
        }

        if (isFirstRun) {
            TextButton(
                onClick = {
                    ServerConfig.setServerValidated(context, false)
                    viewModel.refreshServerStatus()
                    onComplete()
                },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                enabled = !isLoading
            ) {
                Text("Skip for now", color = AppColors.Zinc500)
            }
        }

        Spacer(Modifier.height(32.dp))

        // Results Section
        if (healthResult != null) {
            SuccessCard(healthResult!!)
            if (isFirstRun) {
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onComplete,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Get Started", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (errorMessage != null) {
            ErrorCard(errorMessage!!)
        }

        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun SuccessCard(health: HealthResponse) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(AppColors.Emerald950Alpha, AppColors.Zinc900)))
            .border(1.dp, AppColors.Emerald950Alpha, RoundedCornerShape(16.dp))
            .padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = AppColors.Emerald400)
            Spacer(Modifier.width(12.dp))
            Text("Connected Successfully", color = AppColors.White, fontWeight = FontWeight.Bold)
        }
        
        Spacer(Modifier.height(20.dp))
        
        InfoRow("Server Name", health.serverName)
        InfoRow("AI Model", health.modelName)
        InfoRow("STT Engine", health.sttModel)
    }
}

@Composable
private fun ErrorCard(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF2D0A0A))
            .border(1.dp, Color(0xFF450A0A), RoundedCornerShape(16.dp))
            .padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Error, contentDescription = null, tint = Color.Red)
            Spacer(Modifier.width(12.dp))
            Text("Connection Failed", color = AppColors.White, fontWeight = FontWeight.Bold)
        }
        
        Spacer(Modifier.height(12.dp))
        
        Text(
            text = message,
            color = AppColors.Zinc400,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = AppColors.Zinc500, fontSize = 12.sp)
        Text(text = value, color = AppColors.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
