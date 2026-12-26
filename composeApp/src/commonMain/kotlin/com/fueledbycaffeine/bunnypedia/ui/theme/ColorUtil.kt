package com.fueledbycaffeine.bunnypedia.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

fun Color.contrastColor(): Color {
  return if (luminance() > 0.5f) Color.Black else Color.White
}

/** Slightly darker shade of this color, like Android's automatic status bar tint. */
fun Color.statusBarShade(): Color = copy(red = red * 0.8f, green = green * 0.8f, blue = blue * 0.8f)
