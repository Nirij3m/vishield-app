package com.example.vishield.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import com.example.vishield.ui.theme.AppColors.Amber500
import com.example.vishield.ui.theme.AppColors.Background
import com.example.vishield.ui.theme.AppColors.Emerald500
import com.example.vishield.ui.theme.AppColors.Red500
import com.example.vishield.ui.theme.AppColors.SurfaceDark
import com.example.vishield.ui.theme.AppColors.White
import com.example.vishield.ui.theme.AppColors.Zinc400
import com.example.vishield.ui.theme.AppColors.Zinc700
import com.example.vishield.ui.theme.AppColors.Zinc800

private val ViShieldColorScheme = darkColorScheme(
    primary = Emerald500,
    onPrimary = White,
    secondary = Zinc400,
    onSecondary = White,
    tertiary = Amber500,
    background = Background,
    onBackground = White,
    surface = SurfaceDark,
    onSurface = White,
    surfaceVariant = Zinc800,
    onSurfaceVariant = Zinc400,
    error = Red500,
    onError = White,
    outline = Zinc700,
    outlineVariant = Zinc800,
)

@Composable
fun ViShieldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ViShieldColorScheme,
        typography = AppTypography,
        content = content
    )
}
