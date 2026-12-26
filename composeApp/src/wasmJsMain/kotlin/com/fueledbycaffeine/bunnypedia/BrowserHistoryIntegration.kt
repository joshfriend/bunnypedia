package com.fueledbycaffeine.bunnypedia

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.toRoute
import kotlinx.browser.window

@Composable
fun BrowserHistoryIntegration(navController: NavHostController) {
  val backStackEntry = navController.currentBackStackEntryAsState().value

  // Sync Compose nav → browser URL
  LaunchedEffect(backStackEntry?.id) {
    if (backStackEntry == null) return@LaunchedEffect
    val route = backStackEntry.destination.route ?: return@LaunchedEffect

    val path =
      if (route == "cards") {
        "/cards"
      } else {
        try {
          val detail = backStackEntry.toRoute<CardDetailRoute>()
          "/cards/${detail.cardId}"
        } catch (_: Exception) {
          "/cards"
        }
      }

    if (window.location.pathname != path) {
      window.history.pushState(null, "", path)
    }
  }

  // Browser back/forward → Compose nav
  DisposableEffect(navController) {
    val popStateHandler: (org.w3c.dom.events.Event) -> Unit = {
      val path = window.location.pathname
      when {
        path.startsWith("/cards/") -> {
          val cardId = path.removePrefix("/cards/")
          if (cardId.isNotEmpty()) {
            navController.navigate(CardDetailRoute(cardId)) {
              launchSingleTop = true
            }
          }
        }
        path == "/cards" || path == "/" -> {
          if (navController.previousBackStackEntry != null) {
            navController.popBackStack("cards", inclusive = false)
          }
        }
      }
    }
    window.addEventListener("popstate", popStateHandler)
    onDispose {
      window.removeEventListener("popstate", popStateHandler)
    }
  }

  // Handle initial deep link on page load
  LaunchedEffect(Unit) {
    val path = window.location.pathname
    if (path.startsWith("/cards/")) {
      val cardId = path.removePrefix("/cards/")
      if (cardId.isNotEmpty()) {
        navController.navigate(CardDetailRoute(cardId))
      }
    }
  }
}
