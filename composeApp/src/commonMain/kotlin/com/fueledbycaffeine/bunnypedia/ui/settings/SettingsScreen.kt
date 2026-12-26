package com.fueledbycaffeine.bunnypedia.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.fueledbycaffeine.bunnypedia.model.Deck
import com.fueledbycaffeine.bunnypedia.ui.cardlist.ViewType
import com.fueledbycaffeine.bunnypedia.ui.components.AppIcons
import com.fueledbycaffeine.bunnypedia.ui.components.SetStatusBarIconContrast
import com.fueledbycaffeine.bunnypedia.ui.components.ToolbarIconButton
import com.fueledbycaffeine.bunnypedia.ui.components.isDesktopChrome
import com.fueledbycaffeine.bunnypedia.ui.components.toolbarHeight
import com.fueledbycaffeine.bunnypedia.ui.components.toolbarLeadingInset
import com.fueledbycaffeine.bunnypedia.ui.theme.color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  appSettings: AppSettings,
  onBack: () -> Unit,
  onResetCardDatabase: () -> Unit,
) {
  val boosterDecks by appSettings.boosterDecks.collectAsState()
  val viewType by appSettings.viewType.collectAsState()
  var showBoosterDecksDialog by remember { mutableStateOf(false) }
  var showViewTypeDialog by remember { mutableStateOf(false) }

  SetStatusBarIconContrast(MaterialTheme.colorScheme.background)

  if (showBoosterDecksDialog) {
    BoosterDecksDialog(
      initialSelection = boosterDecks,
      onConfirm = { decks ->
        appSettings.setBoosterDecks(decks)
        showBoosterDecksDialog = false
      },
      onDismiss = { showBoosterDecksDialog = false },
    )
  }

  if (showViewTypeDialog) {
    ViewTypeDialog(
      selected = viewType,
      onSelect = { type ->
        appSettings.setViewType(type)
        showViewTypeDialog = false
      },
      onDismiss = { showViewTypeDialog = false },
    )
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Text(
            "Settings",
            style =
              if (isDesktopChrome()) MaterialTheme.typography.titleSmall
              else MaterialTheme.typography.titleLarge,
          )
        },
        expandedHeight = toolbarHeight(),
        modifier = Modifier.padding(start = toolbarLeadingInset()),
        navigationIcon = {
          ToolbarIconButton(
            if (isDesktopChrome()) AppIcons.ChevronLeft else AppIcons.ArrowBack,
            contentDescription = "Back",
            onClick = onBack,
          )
        },
        colors =
          TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
      )
    },
  ) { padding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(padding)
          .background(MaterialTheme.colorScheme.background)
          .verticalScroll(rememberScrollState())
    ) {
      PreferenceCategory("Available Booster Decks")
      Preference(
        title = "Booster Decks",
        summary = "Choose which booster decks you have (if any)",
        onClick = { showBoosterDecksDialog = true },
      )

      HorizontalDivider()
      PreferenceCategory("View Settings")
      Preference(
        title = "Cards View",
        summary = "How would you like to view the list of cards.",
        onClick = { showViewTypeDialog = true },
      )

      HorizontalDivider()
      PreferenceCategory("Reset Data")
      Preference(
        title = "Card Database",
        summary =
          "If you experience issues with the database, like no cards showing up, use this option.",
        onClick = onResetCardDatabase,
      )
    }
  }
}

@Composable
private fun PreferenceCategory(title: String) {
  Text(
    title,
    style = MaterialTheme.typography.titleSmall,
    color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp),
  )
}

@Composable
private fun Preference(title: String, summary: String, onClick: () -> Unit) {
  ListItem(
    headlineContent = { Text(title) },
    supportingContent = { Text(summary) },
    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.background),
    modifier = Modifier.clickable(onClick = onClick),
  )
}

/** Multi-select dialog matching the legacy `MultiSelectListPreference` (commits on OK). */
@Composable
private fun BoosterDecksDialog(
  initialSelection: Set<Deck>,
  onConfirm: (Set<Deck>) -> Unit,
  onDismiss: () -> Unit,
) {
  var selection by remember { mutableStateOf(AppSettings.availableDecks(initialSelection)) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Booster Decks") },
    text = {
      LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
        items(Deck.entries) { deck ->
          // The Blue starter deck is always available, so it can't be deselected.
          val enabled = deck != Deck.BLUE
          val toggle = {
            selection = if (deck in selection) selection - deck else selection + deck
          }
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable(enabled = enabled, onClick = toggle)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Checkbox(
              checked = deck in selection,
              onCheckedChange = { toggle() },
              enabled = enabled,
            )
            Box(
              modifier =
                Modifier.size(16.dp).background(deck.color, MaterialTheme.shapes.extraSmall)
            )
            Text(deck.description)
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = { onConfirm(selection) }) { Text("OK") } },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

/** Single-choice dialog matching the legacy `ListPreference` (commits on selection). */
@Composable
private fun ViewTypeDialog(
  selected: ViewType,
  onSelect: (ViewType) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Cards View") },
    text = {
      Column {
        ViewType.entries.forEach { type ->
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .selectable(
                  selected = type == selected,
                  onClick = { onSelect(type) },
                  role = Role.RadioButton,
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            RadioButton(selected = type == selected, onClick = null)
            Text(type.label)
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

private val ViewType.label: String
  get() =
    when (this) {
      ViewType.LIST -> "List"
      ViewType.GRID -> "Grid"
    }

/** Deck names as shown in the legacy app's booster deck preference. */
private val Deck.description: String
  get() =
    when (this) {
      Deck.BLUE -> "Blue Starter"
      Deck.YELLOW -> "Yellow Booster"
      Deck.RED -> "Red Booster"
      Deck.VIOLET -> "Violet Booster"
      Deck.ORANGE -> "Orange Booster"
      Deck.GREEN -> "Green Booster"
      Deck.KINDER_SKY_BLUE -> "KinderBunnies Sky Blue Starter"
      Deck.KINDER_SUNSHINE_YELLOW -> "KinderBunnies Sunshine Yellow Booster"
      Deck.TWILIGHT_WHITE -> "Twilight White Booster"
      Deck.STAINLESS_STEEL -> "Stainless Steel Booster"
      Deck.PERFECTLY_PINK -> "Perfectly Pink Booster"
      Deck.WACKY_KHAKI -> "Wacky Khaki Booster"
      Deck.OMINOUS_ONYX -> "Ominous Onyx Booster"
      Deck.CHOCOLATE -> "Chocolate Booster"
      Deck.CONQUEST_BLUE -> "Conquest Blue Starter"
      Deck.CONQUEST_YELLOW -> "Conquest Yellow Booster"
      Deck.CONQUEST_RED -> "Conquest Red Booster"
      Deck.CONQUEST_VIOLET -> "Conquest Violet Booster"
      Deck.FANTASTIC -> "Fantastic Booster"
      Deck.CARAMEL_SWIRL -> "Caramel Swirl Booster"
      Deck.CREATURE_FEATURE -> "Creature Feature Booster"
      Deck.PUMPKIN_SPICE -> "Pumpkin Spice Booster"
      Deck.LA_DI_DA_LONDON -> "La-Di-Da London Booster"
      Deck.CAKE_BATTER -> "Cake Batter Booster"
      Deck.RADIOACTIVE_ROBOTS -> "Radioactive Robots"
      Deck.ALMOND_CRISP -> "Almond Crisp"
      Deck.KINDER_RUBY_RED -> "KinderBunnies Ruby Red Starter"
      Deck.KINDER_PESKY_PURPLE -> "KinderBunnies Pesky Purple Booster"
    }
