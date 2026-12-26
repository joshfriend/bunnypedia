package com.fueledbycaffeine.bunnypedia

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.fueledbycaffeine.bunnypedia.data.rememberCardRepository
import com.fueledbycaffeine.bunnypedia.ui.ListDetailLayout
import com.fueledbycaffeine.bunnypedia.ui.about.AboutDialog
import com.fueledbycaffeine.bunnypedia.ui.carddetail.CardDetailScreen
import com.fueledbycaffeine.bunnypedia.ui.cardlist.CardListScreen
import com.fueledbycaffeine.bunnypedia.ui.settings.AppSettings
import com.fueledbycaffeine.bunnypedia.ui.settings.SettingsScreen
import com.fueledbycaffeine.bunnypedia.ui.theme.BunnypediaTheme
import kotlinx.serialization.Serializable

@Serializable data class CardDetailRoute(val cardId: String)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun App() {
  val appSettings = remember { AppSettings() }
  // Bumping this reopens the bundled catalog (Settings → Reset Data).
  var cardDataGeneration by remember { mutableIntStateOf(0) }
  val repository = rememberCardRepository(cardDataGeneration)
  val navController = rememberNavController()

  // Two-pane state: history of cards shown in the detail pane (top = visible) and settings overlay.
  var isExpandedScreen by remember { mutableStateOf(false) }
  val cardHistory = remember { mutableStateListOf<String>() }
  var showSettings by remember { mutableStateOf(false) }
  val canGoBackInTwoPane = showSettings || cardHistory.isNotEmpty()
  fun goBackInTwoPane() {
    if (showSettings) showSettings = false else cardHistory.removeLastOrNull()
  }
  fun showCardInTwoPane(id: String) {
    showSettings = false
    if (cardHistory.lastOrNull() != id) cardHistory.add(id)
  }

  // Listen for platform-level back navigation triggers (3-finger swipe, Cmd+[, mouse back)
  LaunchedEffect(Unit) {
    BackNavigationBus.events.collect {
      if (isExpandedScreen) {
        goBackInTwoPane()
      } else if (navController.previousBackStackEntry != null) {
        navController.popBackStack()
      }
    }
  }

  var showAbout by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    AppCommandBus.commands.collect { command ->
      when (command) {
        AppCommand.SHOW_ABOUT -> showAbout = true
        AppCommand.SHOW_SETTINGS ->
          if (isExpandedScreen) showSettings = true
          else if (navController.currentDestination?.route != "settings") {
            navController.navigate("settings")
          }
      }
    }
  }

  // Platform-specific nav integration (browser URL routing on web)
  PlatformNavIntegration(navController)

  BunnypediaTheme {
    Surface(
      modifier = Modifier.fillMaxSize(),
      color = MaterialTheme.colorScheme.background,
    ) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val expanded = maxWidth >= 840.dp
        SideEffect { isExpandedScreen = expanded }

        if (expanded) {
          // Two-pane adaptive layout for foldables/tablets/desktop
          BackHandler(enabled = canGoBackInTwoPane) { goBackInTwoPane() }
          ListDetailLayout(
            repository = repository,
            appSettings = appSettings,
            onCardClick = ::showCardInTwoPane,
            selectedCardId = cardHistory.lastOrNull(),
            onBack = ::goBackInTwoPane,
            onCardLink = ::showCardInTwoPane,
            showSettings = showSettings,
            onSettingsClick = { showSettings = true },
            onCloseSettings = { showSettings = false },
            onResetCardDatabase = {
              cardDataGeneration++
              cardHistory.clear()
              showSettings = false
            },
          )
        } else {
          // Single-pane navigation for phones
          NavHost(
            navController,
            startDestination = "cards",
            modifier = Modifier.fillMaxSize(),
            enterTransition = { slideInHorizontally(tween(300)) { it } },
            exitTransition = { slideOutHorizontally(tween(300)) { -it / 4 } },
            popEnterTransition = { slideInHorizontally(tween(300)) { -it / 4 } },
            popExitTransition = { slideOutHorizontally(tween(300)) { it } },
            predictivePopEnterTransition = { slideInHorizontally(tween(300)) { -it / 4 } },
            predictivePopExitTransition = { slideOutHorizontally(tween(300)) { it } },
          ) {
            composable("cards") {
              CardListScreen(
                repository = repository,
                appSettings = appSettings,
                onCardClick = { id -> navController.navigate(CardDetailRoute(id)) },
                onSettingsClick = { navController.navigate("settings") },
              )
            }
            composable("settings") {
              SettingsScreen(
                appSettings = appSettings,
                onBack = { navController.popBackStack() },
                onResetCardDatabase = {
                  cardDataGeneration++
                  navController.popBackStack("cards", inclusive = false)
                },
              )
            }
            composable<CardDetailRoute> { backStackEntry ->
              val route = backStackEntry.toRoute<CardDetailRoute>()
              CardDetailScreen(
                cardId = route.cardId,
                repository = repository,
                onBack = { navController.popBackStack() },
                onCardLink = { linkedId -> navController.navigate(CardDetailRoute(linkedId)) },
              )
            }
          }
        }
      }
      if (showAbout) AboutDialog(onDismiss = { showAbout = false })
    } // Surface
  }
}
