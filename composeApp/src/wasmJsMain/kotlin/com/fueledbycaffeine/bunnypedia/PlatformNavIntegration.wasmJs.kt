package com.fueledbycaffeine.bunnypedia

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController

@Composable
actual fun PlatformNavIntegration(navController: NavHostController) {
  BrowserHistoryIntegration(navController)
}
