package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KashiDarkColorScheme =
  darkColorScheme(
    primary = KashiAccent,
    secondary = KashiAccent2,
    background = KashiBg,
    surface = KashiCard,
    onBackground = KashiText,
    onSurface = KashiText,
    onPrimary = Color.White,
    onSecondary = Color.White,
    outline = KashiBorder,
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = KashiDarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
