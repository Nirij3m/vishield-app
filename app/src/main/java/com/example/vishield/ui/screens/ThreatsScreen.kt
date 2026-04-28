package com.example.vishield.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vishield.data.db.CallRecord
import com.example.vishield.ui.theme.AppColors
import kotlin.math.abs

private val avatarPalette = listOf(
    AppColors.AvatarIndigo, AppColors.AvatarViolet, AppColors.AvatarSky, AppColors.AvatarPink, AppColors.AvatarAmber, AppColors.AvatarGreen
)

private fun initials(name: String): String =
    name.split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }

private fun avatarColor(seed: String) =
    avatarPalette[abs(seed.hashCode()) % avatarPalette.size]

@Composable
fun ThreatsScreen(
    onNavigateToDashboard: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToThreatDetails: () -> Unit,
    viewModel: DashboardViewModel
) {
    val suspiciousCalls by viewModel.suspiciousCalls.collectAsState()

    Scaffold(
        containerColor = AppColors.Background,
        bottomBar = {
            NavigationBar(
                containerColor = AppColors.Background,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToDashboard,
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
                .padding(horizontal = 24.dp)
        ) {
            // Header
            Column(modifier = Modifier.padding(top = 48.dp, bottom = 24.dp)) {
                Text(
                    text = "Security Threats",
                    color = AppColors.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "History of suspicious and flagged calls",
                    color = AppColors.Zinc400,
                    fontSize = 14.sp
                )
            }

            if (suspiciousCalls.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = AppColors.Emerald500.copy(alpha = 0.2f),
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No threats detected yet",
                            color = AppColors.Zinc500,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(suspiciousCalls) { _, call ->
                        ThreatActivityItem(
                            call = call,
                            onClick = {
                                viewModel.selectCall(call)
                                onNavigateToThreatDetails()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThreatActivityItem(call: CallRecord, onClick: () -> Unit) {
    val callInitials = initials(call.name)
    val callAvatarColor = avatarColor(call.phoneNumber)
    val callTime = DateUtils.getRelativeTimeSpanString(
        call.timestamp,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS
    ).toString()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Zinc900)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(callAvatarColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = callInitials, color = AppColors.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = call.name, color = AppColors.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.width(8.dp))
                
                val statusIcon = if (call.status == "suspicious") Icons.Filled.Warning else Icons.AutoMirrored.Filled.Help
                
                Icon(
                    imageVector = statusIcon,
                    contentDescription = call.status,
                    tint = AppColors.Amber500,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = call.phoneNumber, color = AppColors.Zinc500, fontSize = 12.sp)
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(text = callTime, color = AppColors.Zinc500, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            
            val statusLabel = if (call.status == "suspicious") "Suspicious" else "Uncertain"
            
            Text(
                text = statusLabel,
                color = AppColors.Amber400,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .background(AppColors.Amber500.copy(alpha = 0.2f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = AppColors.Zinc600, modifier = Modifier.size(20.dp))
    }
}
