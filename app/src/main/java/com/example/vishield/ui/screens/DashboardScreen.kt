package com.example.vishield.ui.screens

import android.text.format.DateUtils
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShieldMoon
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vishield.config.ServerConfig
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
fun DashboardScreen(
    onNavigateToThreats: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToThreatDetails: () -> Unit,
    viewModel: DashboardViewModel
) {
    val calls by viewModel.calls.collectAsState()
    val totalCalls by viewModel.totalCalls.collectAsState()
    val threatsBlocked by viewModel.threatsBlocked.collectAsState()
    val isServerValidated by viewModel.isServerValidated.collectAsState()

    Scaffold(
        containerColor = AppColors.Background,
        bottomBar = {
            NavigationBar(
                containerColor = AppColors.Background,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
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
                    selected = false,
                    onClick = onNavigateToThreats,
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Header
            item {
                Column(modifier = Modifier.padding(top = 48.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Vishield",
                            color = AppColors.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = onNavigateToSettings,
                            modifier = Modifier
                                .size(40.dp)
                                .background(AppColors.Zinc800.copy(alpha = 0.8f), CircleShape)
                        ) {
                            Icon(
                                Icons.Filled.Tune,
                                contentDescription = "Settings",
                                tint = AppColors.Zinc400,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "AI-powered call protection",
                        color = AppColors.Zinc400,
                        fontSize = 14.sp
                    )
                }
            }

            // Status Card
            item { 
                StatusCard(
                    totalCalls = totalCalls, 
                    threatsBlocked = threatsBlocked,
                    isActive = isServerValidated
                ) 
            }

            // Quick Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionButton(
                        icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = AppColors.Zinc400, modifier = Modifier.size(20.dp)) },
                        label = "View Threats",
                        onClick = onNavigateToThreats,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Recent Activity Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Activity",
                        color = AppColors.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "View All",
                        color = AppColors.Zinc400,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (calls.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(AppColors.Zinc900)
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No calls recorded yet",
                            color = AppColors.Zinc500,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                itemsIndexed(calls) { _, call ->
                    CallActivityItem(
                        call = call,
                        onClick = {
                            viewModel.selectCall(call)
                            onNavigateToThreatDetails()
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun StatusCard(totalCalls: Int, threatsBlocked: Int, isActive: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val cardColor = if (isActive) AppColors.Zinc900 else Color(0xFF2D1E05) // Dark Amber background if inactive
    val accentColor = if (isActive) AppColors.Emerald500 else AppColors.Amber500
    val statusText = if (isActive) "Active" else "Inactive"
    val titleText = if (isActive) "Status: Protected" else "Status: Unprotected"
    val subtitleText = if (isActive) 
        "All calls are being monitored" 
    else 
        "Check server configuration in settings"
    val icon = if (isActive) Icons.Filled.Shield else Icons.Filled.ShieldMoon

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(colors = listOf(cardColor, AppColors.Zinc800)))
    ) {
        // Decorative halo in the background using a radial gradient
        Box(
            modifier = Modifier
                .size(220.dp)
                .align(Alignment.TopEnd)
                .offset(x = 80.dp, y = (-80).dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.15f), Color.Transparent)
                    )
                )
        )

        // Main content column with adjusted bottom padding to bring scores closer to edge
        Column(modifier = Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(accentColor.copy(alpha = pulseAlpha), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = statusText,
                            color = accentColor.copy(alpha = 0.8f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = titleText, color = AppColors.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = subtitleText, color = AppColors.Zinc400, fontSize = 14.sp)
                }

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(accentColor.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = statusText, tint = accentColor, modifier = Modifier.size(28.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(AppColors.Zinc700.copy(alpha = 0.5f)))
            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Calls Analyzed", color = AppColors.Zinc500, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "$totalCalls", color = AppColors.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Threats Blocked", color = AppColors.Zinc500, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "$threatsBlocked", color = AppColors.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Zinc900)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        icon()
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = label, color = AppColors.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun CallActivityItem(call: CallRecord, onClick: () -> Unit) {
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
                
                val statusIcon = when {
                    call.status == "safe" -> Icons.Filled.CheckCircle
                    call.status.startsWith("uncertain") -> Icons.AutoMirrored.Filled.Help
                    else -> Icons.Filled.Warning
                }
                
                Icon(
                    imageVector = statusIcon,
                    contentDescription = call.status,
                    tint = when {
                        call.status == "safe" -> AppColors.Emerald500
                        call.status.startsWith("uncertain") -> AppColors.Amber500
                        else -> AppColors.Amber500
                    },
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = call.phoneNumber, color = AppColors.Zinc500, fontSize = 12.sp)
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(text = callTime, color = AppColors.Zinc500, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            
            val statusLabel = when {
                call.status == "safe" -> "Safe"
                call.status == "uncertain_safe" -> "Uncertain (Safe)"
                call.status == "uncertain_suspicious" -> "Uncertain (Susp.)"
                else -> "Suspicious"
            }
            
            Text(
                text = statusLabel,
                color = when {
                    call.status == "safe" -> AppColors.Emerald400
                    call.status.startsWith("uncertain") -> AppColors.Amber400
                    else -> AppColors.Amber400
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .background(
                        when {
                            call.status == "safe" -> AppColors.Emerald500.copy(alpha = 0.2f)
                            call.status.startsWith("uncertain") -> AppColors.Amber500.copy(alpha = 0.2f)
                            else -> AppColors.Amber500.copy(alpha = 0.2f)
                        },
                        RoundedCornerShape(50)
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = AppColors.Zinc600, modifier = Modifier.size(20.dp))
    }
}
