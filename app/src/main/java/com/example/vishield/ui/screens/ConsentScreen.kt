package com.example.vishield.ui.screens

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vishield.MainActivity
import com.example.vishield.ui.theme.AppColors

@Composable
fun ConsentScreen(onAccept: () -> Unit) {
    val context = LocalContext.current
    var agreed by remember { mutableStateOf(false) }
    var launched by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { launched = true }

    val shieldScale by animateFloatAsState(
        targetValue = if (launched) 1f else 0.5f,
        animationSpec = tween(durationMillis = 500),
        label = "shieldScale"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (launched) 1f else 0f,
        animationSpec = tween(durationMillis = 600, delayMillis = 150),
        label = "contentAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(64.dp))

        Box(
            modifier = Modifier
                .size(80.dp)
                .scale(shieldScale)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(AppColors.Emerald600, AppColors.Emerald500))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = "ViShield",
                tint = AppColors.White,
                modifier = Modifier.size(44.dp)
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Welcome to ViShield",
            color = AppColors.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.alpha(contentAlpha)
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "AI-powered protection against voice phishing and suspicious calls in real-time",
            color = AppColors.Zinc400,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
            modifier = Modifier.alpha(contentAlpha)
        )

        Spacer(Modifier.height(32.dp))

        Column(
            modifier = Modifier
                .alpha(contentAlpha)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(AppColors.Zinc900)
                .border(1.dp, AppColors.Zinc800, RoundedCornerShape(16.dp))
                .padding(24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(50))
                        .background(AppColors.Zinc800),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = null,
                        tint = AppColors.Emerald400,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Data Privacy Notice",
                    color = AppColors.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "To provide real-time vishing protection, ViShield needs to analyze your call data. We will request permissions for Microphone and Call Logs to detect threats.",
                color = AppColors.Zinc400,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(20.dp))

            DataPointItem(
                icon = Icons.Filled.Phone,
                title = "Call Metadata",
                description = "Phone numbers and timestamps to identify callers"
            )
            Spacer(Modifier.height(16.dp))
            DataPointItem(
                icon = Icons.Filled.Mic,
                title = "Microphone Access",
                description = "Real-time voice analysis to detect vishing patterns"
            )
            Spacer(Modifier.height(16.dp))
            DataPointItem(
                icon = Icons.Filled.History,
                title = "Call Logs",
                description = "Required to identify incoming numbers and block threats"
            )
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .alpha(contentAlpha)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF2D0A0A))
                .border(1.dp, Color(0xFF450A0A), RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            Text(
                text = "Permissions Required",
                color = AppColors.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))
            RightItem("Microphone: Used ONLY during active calls for analysis")
            Spacer(Modifier.height(8.dp))
            RightItem("Call Logs: Used to display caller ID and history")
            Spacer(Modifier.height(8.dp))
            RightItem("Phone State: Used to detect when a call starts")
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .alpha(contentAlpha)
                .fillMaxWidth()
                .clickable { agreed = !agreed },
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (agreed) AppColors.Emerald600 else AppColors.Zinc900)
                    .border(2.dp, if (agreed) AppColors.Emerald600 else AppColors.Zinc700, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (agreed) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = AppColors.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "I understand and consent to ViShield collecting and analyzing my call data to provide AI-powered vishing protection services.",
                color = AppColors.Zinc400,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                context.getSharedPreferences("vishield_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("consent_given", true)
                    .apply()
                
                // Request permissions immediately after consent
                (context as? MainActivity)?.requestAppPermissions()

                onAccept()
            },
            enabled = agreed,
            modifier = Modifier
                .alpha(contentAlpha)
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.Emerald600,
                disabledContainerColor = AppColors.Zinc800,
                contentColor = AppColors.White,
                disabledContentColor = AppColors.Zinc500
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Continue to ViShield",
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "By continuing, you agree to our Terms of Service and Privacy Policy",
            color = AppColors.Zinc600,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp,
            modifier = Modifier.alpha(contentAlpha)
        )

        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun DataPointItem(icon: ImageVector, title: String, description: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AppColors.Zinc800),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = AppColors.Zinc400,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.padding(top = 4.dp)) {
            Text(
                text = title,
                color = AppColors.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = description,
                color = AppColors.Zinc500,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun RightItem(text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = AppColors.Emerald400,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            color = AppColors.Zinc400,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    }
}
