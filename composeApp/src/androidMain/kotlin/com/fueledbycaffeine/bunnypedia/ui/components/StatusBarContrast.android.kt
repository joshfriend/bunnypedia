package com.fueledbycaffeine.bunnypedia.ui.components

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat

/** Set status bar icon color (light or dark) based on background color luminance */
@Composable
actual fun SetStatusBarIconContrast(color: Color) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val activity = view.context as? Activity ?: return@SideEffect
      val controller = WindowInsetsControllerCompat(activity.window, view)
      // Light backgrounds need dark icons, dark backgrounds need light icons
      controller.isAppearanceLightStatusBars = color.luminance() > 0.5f
    }
  }
}
