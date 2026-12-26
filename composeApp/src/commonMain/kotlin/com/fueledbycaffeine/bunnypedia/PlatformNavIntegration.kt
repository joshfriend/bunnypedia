package com.fueledbycaffeine.bunnypedia

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController

/**
 * Platform hook called after navController is created. Web uses this for browser history
 * integration.
 */
@Composable expect fun PlatformNavIntegration(navController: NavHostController)
