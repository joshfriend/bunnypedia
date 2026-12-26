package com.fueledbycaffeine.bunnypedia.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Set status bar icon color for contrast against the given background. No-op on non-mobile. */
@Composable expect fun SetStatusBarIconContrast(color: Color)
