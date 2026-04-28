package com.example.vishield.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vishield.data.db.CallRecord
import com.example.vishield.ui.theme.AppColors

private fun formatDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%d:%02d".format(m, s)
}

@Composable
fun ThreatDetailsScreen(call: CallRecord?, onBack: () -> Unit, onNavigateToSettings: () -> Unit) {
    Scaffold(
        containerColor = AppColors.Background,
        bottomBar = {
            NavigationBar(
                containerColor = AppColors.Background,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = false,
                    onClick = onBack,
                    icon = { Icon(Icons.Filled.Shield, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AppColors.Emerald500,
                        selectedTextColor = AppColors.Emerald500,
                        unselectedIconColor = AppColors.Zinc500,
                        unselectedTextColor = AppColors.Zinc500,
                        indicatorColor = AppColors.Transparent
                    )
                )
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Filled.Warning, contentDescription = "Threats") },
                    label = { Text("Threats", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AppColors.Emerald500,
                        selectedTextColor = AppColors.Emerald500,
                        unselectedIconColor = AppColors.Zinc500,
                        unselectedTextColor = AppColors.Zinc500,
                        indicatorColor = AppColors.Transparent
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToSettings,
                    icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
                    label = { Text("Settings", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AppColors.Emerald500,
                        selectedTextColor = AppColors.Emerald500,
                        unselectedIconColor = AppColors.Zinc500,
                        unselectedTextColor = AppColors.Zinc500,
                        indicatorColor = AppColors.Transparent
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Column(modifier = Modifier.padding(start = 8.dp, end = 24.dp, top = 48.dp, bottom = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AppColors.Zinc400)
                    }
                    Text(text = "Back to Dashboard", color = AppColors.Zinc400, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.height(16.dp))
                
                val titleText = when {
                    call?.status == "safe" -> "Safe Call"
                    call?.status?.startsWith("uncertain") == true -> "Inconclusive Analysis"
                    else -> "Threat Analysis"
                }

                Text(
                    text = titleText,
                    color = AppColors.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 16.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "AI-powered detection results",
                    color = AppColors.Zinc400,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                if (call == null) {
                    NoThreatCard()
                } else {
                    OverallAssessmentCard(
                        confidence = call.confidenceScore,
                        protectionLevel = call.protectionLevel,
                        status = call.status
                    )
                    CallInformationCard(call)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun NoThreatCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Zinc900)
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(AppColors.Emerald500.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = AppColors.Emerald500, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "No threats detected", color = AppColors.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "No suspicious calls have been recorded yet. Threat details will appear here when a suspicious call is detected.",
            color = AppColors.Zinc500,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun OverallAssessmentCard(confidence: Int, protectionLevel: String, status: String) {
    val isUncertain = status.startsWith("uncertain")
    
    val bgColor = when {
        status == "safe" -> AppColors.Emerald950Alpha
        isUncertain -> Color(0xFF332100) // Dark Amber/Brown
        else -> AppColors.Red900Alpha
    }
    
    val icon = when {
        status == "safe" -> Icons.Filled.CheckCircle
        isUncertain -> Icons.Default.Help
        else -> Icons.Filled.Warning
    }
    
    val iconTint = when {
        status == "safe" -> AppColors.Emerald400
        isUncertain -> AppColors.Amber400
        else -> AppColors.Red400
    }
    
    val iconBg = when {
        status == "safe" -> AppColors.Emerald500.copy(alpha = 0.2f)
        isUncertain -> AppColors.Amber500.copy(alpha = 0.2f)
        else -> AppColors.Red500.copy(alpha = 0.2f)
    }
    
    val title = when {
        status == "safe" -> "Safe Conversation"
        status == "uncertain_suspicious" -> "Uncertain (Suspicion)"
        status == "uncertain_safe" -> "Uncertain (Safe)"
        else -> "Critical Threat"
    }
    
    val description = when {
        status == "safe" -> "No vishing indicators detected. This conversation appears to be secure and legitimate."
        status == "uncertain_suspicious" -> "The AI detected potential fraud patterns, but the confidence score ($confidence%) is below your $protectionLevel protection threshold."
        status == "uncertain_safe" -> "The AI considers this call safe, but the confidence score ($confidence%) is below your $protectionLevel protection threshold."
        else -> "Multiple vishing indicators detected. This call exhibits classic fraud patterns."
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(colors = listOf(bgColor, AppColors.Zinc900)))
            .padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(iconBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = AppColors.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = description,
                    color = AppColors.Zinc400,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(AppColors.Zinc800))
        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Confidence", color = AppColors.Zinc500, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "$confidence%", color = AppColors.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Risk Level", color = AppColors.Zinc500, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = protectionLevel, color = AppColors.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CallInformationCard(call: CallRecord) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Zinc900)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Phone, contentDescription = null, tint = AppColors.Zinc400, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "Call Information", color = AppColors.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(16.dp))

        val relativeTime = DateUtils.getRelativeTimeSpanString(
            call.timestamp,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS
        ).toString()

        CallInfoRow("Call ID", "#${call.id}")
        Spacer(modifier = Modifier.height(12.dp))
        CallInfoRow("Phone Number", call.phoneNumber.ifBlank { "Unknown" })
        Spacer(modifier = Modifier.height(12.dp))
        CallInfoRow("Duration", if (call.durationSeconds > 0) formatDuration(call.durationSeconds) else "—")
        Spacer(modifier = Modifier.height(12.dp))
        CallInfoRow("Timestamp", relativeTime)
    }
}

@Composable
private fun CallInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = AppColors.Zinc400, fontSize = 14.sp)
        Text(text = value, color = AppColors.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
