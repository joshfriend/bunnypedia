package com.fueledbycaffeine.bunnypedia.ui.components

import androidx.compose.runtime.compositionLocalOf

/**
 * When false, [SetStatusBarIconContrast] is ignored. Used by layouts that own the status bar
 * appearance themselves, e.g. the two-pane layout where both panes sit under one status bar.
 */
val LocalStatusBarIconContrastEnabled = compositionLocalOf { true }
