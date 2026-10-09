package com.apols.shopapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext


val Primary_Light = Color(0xFF75CB92).copy(0.5f)
val Secondary_Light = Color(0xFFA787B4).copy(0.5f)
val PrimaryContainer_Light = Color(0x8AECF5F3).copy(0.5f)
val OnPrimary_Light = Color(0xFFEFBC94).copy(0.5f)
val OnPrimaryContainer_Light = Color(0xFF242A2A).copy(0.5f)
val OnSecondary_Light = Color(0xFFF4F8F8).copy(0.5f)
val SecondaryContainer_Light = Color(0xFFF7F8F8).copy(0.5f)
val OnSecondaryContainer_Light = Color(0xFF4B4D4D).copy(0.5f)
val BackGround_Light = Color(0xC6F4F4F5).copy(0.5f)
val OnBackGround_Light = Color(0xFAFAFCFC)

private val LightColors = lightColorScheme(
    primary = Primary_Light,
    secondary = Secondary_Light,
    primaryContainer = PrimaryContainer_Light,
    onPrimary = OnPrimary_Light,
    onPrimaryContainer = OnPrimaryContainer_Light,
    onSecondary = OnSecondary_Light,
    secondaryContainer = SecondaryContainer_Light,
    onSecondaryContainer = OnSecondaryContainer_Light,
    background = BackGround_Light,
    onBackground = OnBackGround_Light
)

val Primary_Dark = Color(0xFF5B8C6A).copy(0.5f)
val Secondary_Dark = Color(0xFF57445E).copy(0.5f)
val PrimaryContainer_Dark = Color(0x8A263F39).copy(0.5f)
val OnPrimary_Dark = Color(0xFF645A51).copy(0.5f)
val OnPrimaryContainer_Dark = Color(0xFF242A2A).copy(0.5f)
val OnSecondary_Dark = Color(0xFFF5F6F6).copy(0.5f)
val SecondaryContainer_Dark = Color(0xFFF7F8F8).copy(0.5f)
val OnSecondaryContainer_Dark = Color(0xFF4B4D4D).copy(0.5f)
val BackGround_Dark = Color(0xFF2D2C2B) .copy(0.5f)
val OnBackGround_Dark = Color(0xAEFCFDFD).copy(0.5f)

private val DarkColors = darkColorScheme(
    primary = Primary_Dark,
    secondary = Secondary_Dark,
    primaryContainer = PrimaryContainer_Dark,
    onPrimary = OnPrimary_Dark,
    onPrimaryContainer = OnPrimaryContainer_Dark,
    onSecondary = OnSecondary_Dark,
    secondaryContainer = SecondaryContainer_Dark,
    onSecondaryContainer = OnSecondaryContainer_Dark,
    background = BackGround_Dark,
    onBackground = OnBackGround_Dark
)

@Composable
fun ShopManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(colorScheme = colors, content = content)
}
