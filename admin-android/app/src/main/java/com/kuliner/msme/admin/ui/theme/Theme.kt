package com.kuliner.msme.admin.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val TampahDaylightColorScheme = lightColorScheme(
    primary = Sambal600,
    onPrimary = PlateWhite,
    primaryContainer = Sambal50,
    onPrimaryContainer = Sambal700,
    secondary = Arang900,
    onSecondary = PlateWhite,
    secondaryContainer = Nasi100,
    onSecondaryContainer = Arang900,
    tertiary = Daun600,
    onTertiary = PlateWhite,
    tertiaryContainer = Daun100,
    onTertiaryContainer = Daun700,
    background = Nasi100,
    onBackground = Arang900,
    surface = PlateWhite,
    surfaceTint = PlateWhite,
    onSurface = Arang900,
    surfaceVariant = Nasi50,
    onSurfaceVariant = Arang700,
    outline = Nasi300,
    outlineVariant = Nasi200,
    error = Cabai800,
    onError = PlateWhite,
    errorContainer = Cabai100,
    onErrorContainer = Cabai800
)

@Composable
fun KulinerAdminTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = PlateWhite.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = PlateWhite.toArgb()
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = true
                controller.isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = TampahDaylightColorScheme,
        typography = Typography,
        content = content
    )
}
