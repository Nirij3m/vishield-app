package com.example.vishield.ui.screens

import android.content.Context
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vishield.ui.theme.AppColors

@Composable
fun AdminSettingsScreen(onBack: () -> Unit, onNavigateToServerConfig: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("vishield_prefs", Context.MODE_PRIVATE) }
    
    var protectionLevel by remember { mutableIntStateOf(prefs.getInt("protection_level", 1)) }
    var notifications by remember { mutableStateOf(prefs.getBoolean("notifications", true)) }
    var showInfoDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Column(modifier = Modifier.padding(start = 8.dp, end = 24.dp, top = 48.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = AppColors.Zinc400
                    )
                }
                Text(
                    text = "Back",
                    color = AppColors.Zinc400,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Settings",
                color = AppColors.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Manage your protection preferences",
                color = AppColors.Zinc400,
                fontSize = 14.sp,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Security Score
            SecurityScoreCard()

            // Protection Level
            ProtectionLevelCard(
                selected = protectionLevel, 
                onSelect = { 
                    protectionLevel = it 
                    prefs.edit().putInt("protection_level", it).apply()
                },
                onShowInfo = { showInfoDialog = true }
            )

            // Toggle Settings
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ToggleSettingCard(
                    icon = Icons.Filled.Notifications,
                    title = "Threat Notifications",
                    subtitle = "Get alerts for suspicious activity",
                    checked = notifications,
                    onToggle = { 
                        notifications = it 
                        prefs.edit().putBoolean("notifications", it).apply()
                    }
                )
            }

            // Server Connection Settings Tab
            ServerTab(onClick = onNavigateToServerConfig)

            // About
            AboutCard()

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showInfoDialog) {
        ProtectionInfoDialog(onDismiss = { showInfoDialog = false })
    }
}

@Composable
private fun ProtectionInfoDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Zinc900,
        titleContentColor = AppColors.White,
        textContentColor = AppColors.Zinc400,
        tonalElevation = 8.dp,
        icon = {
            Icon(Icons.Filled.Info, contentDescription = null, tint = AppColors.Emerald500)
        },
        title = {
            Text(text = "Protection Thresholds", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "The protection level determines the minimum confidence score required from the AI model to flag an entry.",
                    fontSize = 14.sp
                )
                
                ThresholdRow("Low", "80%", "Higher detection rate, but more false positives.")
                ThresholdRow("Medium", "90%", "Balanced setting for most users (Recommended).")
                ThresholdRow("High", "97%", "Extremely strict. Only alerts on high-certainty threats.")

                Text(
                    text = "If the AI's confidence is below these thresholds, the result is categorized as 'Uncertain'.",
                    fontSize = 12.sp,
                    color = AppColors.Zinc500,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Understood", color = AppColors.Emerald500, fontWeight = FontWeight.Bold)
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun ThresholdRow(label: String, value: String, desc: String) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = AppColors.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(text = value, color = AppColors.Emerald400, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Text(text = desc, fontSize = 12.sp, color = AppColors.Zinc500)
    }
}

@Composable
private fun ServerTab(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Zinc900)
            .clickable(onClick = onClick)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(AppColors.Zinc800, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Dns,
                contentDescription = null,
                tint = AppColors.Zinc400,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Server Configuration",
                color = AppColors.White,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Change processing server IP and port",
                color = AppColors.Zinc500,
                fontSize = 12.sp
            )
        }
        Icon(
            Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = AppColors.Zinc600,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SecurityScoreCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(AppColors.Emerald950Alpha, AppColors.Zinc900)
                )
            )
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Shield,
                        contentDescription = null,
                        tint = AppColors.Emerald400,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Security Score",
                        color = AppColors.Emerald400,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "—",
                    color = AppColors.Zinc400,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Not enough data yet",
                    color = AppColors.Zinc500,
                    fontSize = 14.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(AppColors.Emerald500.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = null,
                    tint = AppColors.Emerald400,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        LinearProgressIndicator(
            progress = { 0f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = AppColors.Emerald500,
            trackColor = AppColors.Zinc800,
            strokeCap = StrokeCap.Round,
        )
    }
}

@Composable
private fun ProtectionLevelCard(selected: Int, onSelect: (Int) -> Unit, onShowInfo: () -> Unit) {
    val levels = listOf("Low", "Medium", "High")
    val descriptions = listOf(
        "Basic protection with minimal false positives",
        "Balanced protection for most users",
        "Maximum security with aggressive filtering"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Zinc900)
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    Icons.Filled.Shield,
                    contentDescription = null,
                    tint = AppColors.Zinc400,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Protection Level",
                        color = AppColors.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Adjust sensitivity of threat detection",
                        color = AppColors.Zinc500,
                        fontSize = 14.sp
                    )
                }
            }
            
            IconButton(
                onClick = onShowInfo,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    Icons.Filled.Info,
                    contentDescription = "Threshold Information",
                    tint = AppColors.Zinc500,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            levels.forEachIndexed { index, level ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected == index) AppColors.Emerald600 else AppColors.Zinc800
                        )
                        .clickable { onSelect(index) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = level,
                        color = if (selected == index) AppColors.White else AppColors.Zinc400,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = descriptions[selected],
            color = AppColors.Zinc500,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun ToggleSettingCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Zinc900)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(AppColors.Zinc800, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = AppColors.Zinc400,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = AppColors.White,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = AppColors.Zinc500,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        CustomSwitch(checked = checked, onCheckedChange = onToggle)
    }
}

@Composable
private fun CustomSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 21.dp else 3.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "thumbOffset"
    )

    Box(
        modifier = Modifier
            .width(48.dp)
            .height(28.dp)
            .clip(RoundedCornerShape(50))
            .background(if (checked) AppColors.Emerald600 else AppColors.Zinc700)
            .clickable { onCheckedChange(!checked) }
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .offset(x = thumbOffset, y = 3.dp)
                .background(AppColors.White, CircleShape)
        )
    }
}


@Composable
private fun AboutCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Zinc900)
            .padding(24.dp)
    ) {
        Text(
            text = "About Vishield",
            color = AppColors.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp
        )
        Spacer(modifier = Modifier.height(16.dp))

        AboutRow("Version", "2.1.0")
        Spacer(modifier = Modifier.height(8.dp))
        AboutRow("AI Model", "RoBERTa (fine-tuned)")
        Spacer(modifier = Modifier.height(8.dp))
        AboutRow("Last Updated", "Feb 7, 2026")
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = AppColors.Zinc400, fontSize = 14.sp)
        Text(text = value, color = AppColors.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
