package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = CyberBlue,
    secondary = CyberLime,
    tertiary = CyberPurple,
    background = CyberBlack,
    surface = CyberDarkCard,
    onPrimary = CyberBlack,
    onSecondary = CyberBlack,
    onBackground = Color.White,
    onSurface = Color.White
  )

private val LightColorScheme = DarkColorScheme // Dark theme default for GENZ Premium Look

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Dark theme by default for futuristic PWA-inspired aesthetic
  dynamicColor: Boolean = false, // Disable wallpaper dynamic colors to preserve dark visual branding
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
