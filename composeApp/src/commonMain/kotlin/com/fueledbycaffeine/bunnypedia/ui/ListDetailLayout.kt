package com.fueledbycaffeine.bunnypedia.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.fueledbycaffeine.bunnypedia.data.CardRepository
import com.fueledbycaffeine.bunnypedia.ui.carddetail.CardDetailScreen
import com.fueledbycaffeine.bunnypedia.ui.cardlist.CardListScreen
import com.fueledbycaffeine.bunnypedia.ui.components.LocalStatusBarIconContrastEnabled
import com.fueledbycaffeine.bunnypedia.ui.components.LocalTrafficLightInset
import com.fueledbycaffeine.bunnypedia.ui.components.SetStatusBarIconContrast
import com.fueledbycaffeine.bunnypedia.ui.settings.AppSettings
import com.fueledbycaffeine.bunnypedia.ui.settings.SettingsScreen
import com.fueledbycaffeine.bunnypedia.ui.theme.color
import com.fueledbycaffeine.bunnypedia.ui.theme.statusBarShade

/**
 * Adaptive list-detail layout for foldables and tablets. On wide screens (≥840dp), shows list and
 * detail side by side. On narrow screens, this is not used — regular navigation handles it. When
 * [showSettings] is true, the settings screen replaces the card detail in the detail pane.
 */
@Composable
fun ListDetailLayout(
  repository: CardRepository,
  appSettings: AppSettings,
  onCardClick: (String) -> Unit,
  selectedCardId: String?,
  onBack: () -> Unit,
  onCardLink: (String) -> Unit,
  showSettings: Boolean,
  onSettingsClick: () -> Unit,
  onCloseSettings: () -> Unit,
  onResetCardDatabase: () -> Unit,
) {
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    if (maxWidth >= 840.dp) {
      // Both panes share one status bar, so tint it and the list toolbar with the selected card's
      // deck color to line up with the detail toolbar, and own the icon contrast here instead of
      // letting each pane fight over it.
      val deckColor by
        produceState<Color?>(null, selectedCardId, showSettings, repository) {
          value =
            if (showSettings || selectedCardId == null) null
            else repository.getCard(selectedCardId)?.deck?.color
        }
      val statusBarColor = deckColor?.statusBarShade()
      SetStatusBarIconContrast(statusBarColor ?: MaterialTheme.colorScheme.background)

      CompositionLocalProvider(LocalStatusBarIconContrastEnabled provides false) {
        // Two-pane: list on left, detail on right
        Row(modifier = Modifier.fillMaxSize()) {
          // List pane — 40% width
          Box(modifier = Modifier.weight(0.4f).fillMaxHeight()) {
            CardListScreen(
              repository = repository,
              appSettings = appSettings,
              onCardClick = onCardClick,
              onSettingsClick = onSettingsClick,
              toolbarColor = deckColor,
              // Keep the toolbar aligned with the detail pane's fixed toolbar
              collapsibleToolbar = false,
            )
          }

          VerticalDivider()

          // Detail pane — 60% width
          Box(
            modifier =
              Modifier.weight(0.6f).fillMaxHeight().background(MaterialTheme.colorScheme.background)
          ) {
            // Only the list pane sits under the traffic lights.
            CompositionLocalProvider(LocalTrafficLightInset provides 0.dp) {
              if (showSettings) {
                SettingsScreen(
                  appSettings = appSettings,
                  onBack = onCloseSettings,
                  onResetCardDatabase = onResetCardDatabase,
                )
              } else if (selectedCardId != null) {
                CardDetailScreen(
                  cardId = selectedCardId,
                  repository = repository,
                  onBack = onBack,
                  onCardLink = onCardLink,
                )
              } else {
                // Empty state
                Box(modifier = Modifier.fillMaxSize()) {
                  Text(
                    "Select a card",
                    modifier = Modifier.padding(32.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      statusBarColor?.let { color ->
        Box(
          modifier =
            Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(color)
        )
      }
    }
  }
}
