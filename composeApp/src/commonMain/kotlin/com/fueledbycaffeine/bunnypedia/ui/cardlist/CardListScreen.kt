package com.fueledbycaffeine.bunnypedia.ui.cardlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fueledbycaffeine.bunnypedia.data.CardRepository
import com.fueledbycaffeine.bunnypedia.model.Card
import com.fueledbycaffeine.bunnypedia.model.Deck
import com.fueledbycaffeine.bunnypedia.ui.about.AboutDialog
import com.fueledbycaffeine.bunnypedia.ui.components.AppIcons
import com.fueledbycaffeine.bunnypedia.ui.components.CardImage
import com.fueledbycaffeine.bunnypedia.ui.components.ScrollbarContainer
import com.fueledbycaffeine.bunnypedia.ui.components.SetStatusBarIconContrast
import com.fueledbycaffeine.bunnypedia.ui.components.ToolbarIconButton
import com.fueledbycaffeine.bunnypedia.ui.components.ToolbarSearchField
import com.fueledbycaffeine.bunnypedia.ui.components.isDesktopChrome
import com.fueledbycaffeine.bunnypedia.ui.components.toolbarHeight
import com.fueledbycaffeine.bunnypedia.ui.components.toolbarLeadingInset
import com.fueledbycaffeine.bunnypedia.ui.settings.AppSettings
import com.fueledbycaffeine.bunnypedia.ui.theme.color
import com.fueledbycaffeine.bunnypedia.ui.theme.contrastColor

enum class ViewType {
  LIST,
  GRID,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardListScreen(
  repository: CardRepository,
  appSettings: AppSettings,
  onCardClick: (String) -> Unit,
  onSettingsClick: () -> Unit,
  toolbarColor: Color? = null,
  collapsibleToolbar: Boolean = true,
) {
  var searchFieldValue by remember { mutableStateOf(TextFieldValue("")) }
  val searchQuery = searchFieldValue.text
  var selectedDecks by remember { mutableStateOf(emptySet<Deck>()) }
  val viewType by appSettings.viewType.collectAsState()
  val boosterDecks by appSettings.boosterDecks.collectAsState()
  val availableDecks = remember(boosterDecks) { AppSettings.availableDecks(boosterDecks) }
  var showDeckFilter by remember { mutableStateOf(false) }
  var showOverflowMenu by remember { mutableStateOf(false) }
  var showAbout by remember { mutableStateOf(false) }
  var cards by remember { mutableStateOf<List<Card>>(emptyList()) }
  var isLoading by remember { mutableStateOf(true) }
  val scope = rememberCoroutineScope()

  // Drop filter selections for decks the user no longer owns.
  LaunchedEffect(availableDecks) { selectedDecks = selectedDecks intersect availableDecks }

  LaunchedEffect(repository, searchQuery, selectedDecks, availableDecks) {
    isLoading = cards.isEmpty()
    val decks = (selectedDecks intersect availableDecks).ifEmpty { availableDecks }
    cards = repository.searchCards(searchQuery, decks)
    isLoading = false
  }

  if (showAbout) {
    AboutDialog(onDismiss = { showAbout = false })
  }

  if (showDeckFilter) {
    DeckFilterDialog(
      decks = Deck.entries.filter { it in availableDecks },
      selectedDecks = selectedDecks,
      onDeckToggled = { deck ->
        selectedDecks =
          if (deck in selectedDecks) {
            selectedDecks - deck
          } else {
            selectedDecks + deck
          }
      },
      onSelectAll = { selectedDecks = availableDecks },
      onSelectNone = { selectedDecks = emptySet() },
      onDismiss = { showDeckFilter = false },
    )
  }

  var showSearch by remember { mutableStateOf(false) }
  val focusRequester = remember { FocusRequester() }
  val listState = rememberLazyListState()
  val gridState = rememberLazyGridState()
  val isDesktop = isDesktopChrome()
  val scrollBehavior =
    if (isDesktop || !collapsibleToolbar) null else TopAppBarDefaults.enterAlwaysScrollBehavior()

  // Handle Enter in search → navigate to card by ID if exact match
  fun onSearchSubmit() {
    val q = searchQuery.trim()
    if (q.isNotEmpty()) {
      val match = cards.find { it.id == q || it.id == q.padStart(4, '0') }
      if (match != null) {
        onCardClick(match.id)
      }
    }
  }

  // Reset status bar icons for dark background
  SetStatusBarIconContrast(MaterialTheme.colorScheme.background)

  val containerFocusRequester = remember { FocusRequester() }

  LaunchedEffect(Unit) {
    containerFocusRequester.requestFocus()
  }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .focusRequester(containerFocusRequester)
        .focusable()
        .onPreviewKeyEvent { event ->
          if (event.type == KeyEventType.KeyDown) {
            when {
              // Cmd/Ctrl+F toggles search
              event.key == Key.F && (event.isMetaPressed || event.isCtrlPressed) -> {
                showSearch = !showSearch
                if (!showSearch) searchFieldValue = TextFieldValue("")
                true
              }
              // Escape closes search
              event.key == Key.Escape && showSearch -> {
                showSearch = false
                searchFieldValue = TextFieldValue("")
                true
              }
              // Type to search: any letter/digit opens search (when not already focused on search)
              !showSearch &&
                !event.isMetaPressed &&
                !event.isCtrlPressed &&
                !event.isAltPressed &&
                event.key != Key.Enter &&
                event.key != Key.Tab &&
                event.key != Key.Escape &&
                event.utf16CodePoint in 0x20..0xFFFF -> {
                val ch = Char(event.utf16CodePoint).toString()
                if (ch.first().isLetterOrDigit()) {
                  searchFieldValue = TextFieldValue(ch, selection = TextRange(ch.length))
                  showSearch = true
                  true
                } else false
              }
              else -> false
            }
          } else false
        }
  ) {
    Scaffold(
      modifier =
        if (scrollBehavior != null) Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
        else Modifier,
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        val containerColor = toolbarColor ?: MaterialTheme.colorScheme.background
        val onToolbar = toolbarColor?.contrastColor() ?: MaterialTheme.colorScheme.onSurfaceVariant
        TopAppBar(
          title = {},
          scrollBehavior = scrollBehavior,
          expandedHeight = toolbarHeight(),
          modifier = Modifier.background(containerColor).padding(start = toolbarLeadingInset()),
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = containerColor,
              scrolledContainerColor = containerColor,
              actionIconContentColor = onToolbar,
            ),
          actions = {
            if (isDesktop) {
              ToolbarSearchField(
                value = searchFieldValue,
                onValueChange = { searchFieldValue = it },
                onSearch = ::onSearchSubmit,
                contentColor = onToolbar,
                modifier =
                  Modifier.width(220.dp)
                    .height(28.dp)
                    .focusRequester(focusRequester)
                    .onFocusChanged { if (it.isFocused) showSearch = true }
                    .onPreviewKeyEvent { event ->
                      if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                        onSearchSubmit()
                        true
                      } else if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                        showSearch = false
                        searchFieldValue = TextFieldValue("")
                        containerFocusRequester.requestFocus()
                        true
                      } else false
                    },
              )
              LaunchedEffect(showSearch) { if (showSearch) focusRequester.requestFocus() }
              Spacer(Modifier.width(8.dp))
              ToolbarIconButton(
                AppIcons.FilterList,
                contentDescription = "Filter decks",
                onClick = { showDeckFilter = true },
              )
              ToolbarIconButton(
                if (viewType == ViewType.LIST) AppIcons.ViewGrid else AppIcons.ViewList,
                contentDescription = "Toggle view",
                onClick = {
                  appSettings.setViewType(
                    if (viewType == ViewType.LIST) ViewType.GRID else ViewType.LIST
                  )
                },
              )
              Spacer(Modifier.width(8.dp))
            } else {
              if (showSearch) {
                OutlinedTextField(
                  value = searchFieldValue,
                  onValueChange = { searchFieldValue = it },
                  placeholder = { Text("Search...") },
                  colors =
                    toolbarColor?.contrastColor()?.let { onToolbar ->
                      OutlinedTextFieldDefaults.colors(
                        focusedTextColor = onToolbar,
                        unfocusedTextColor = onToolbar,
                        focusedBorderColor = onToolbar,
                        unfocusedBorderColor = onToolbar.copy(alpha = 0.6f),
                        focusedPlaceholderColor = onToolbar.copy(alpha = 0.7f),
                        unfocusedPlaceholderColor = onToolbar.copy(alpha = 0.7f),
                        focusedTrailingIconColor = onToolbar,
                        unfocusedTrailingIconColor = onToolbar,
                        cursorColor = onToolbar,
                      )
                    } ?: OutlinedTextFieldDefaults.colors(),
                  modifier =
                    Modifier.widthIn(max = 300.dp)
                      .focusRequester(focusRequester)
                      .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                          onSearchSubmit()
                          true
                        } else if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                          showSearch = false
                          searchFieldValue = TextFieldValue("")
                          true
                        } else false
                      },
                  singleLine = true,
                  trailingIcon = {
                    IconButton(
                      onClick = {
                        showSearch = false
                        searchFieldValue = TextFieldValue("")
                      }
                    ) {
                      Text("✕", style = MaterialTheme.typography.bodyMedium)
                    }
                  },
                )
                LaunchedEffect(Unit) { focusRequester.requestFocus() }
              }
              IconButton(
                onClick = {
                  showSearch = !showSearch
                  if (!showSearch) searchFieldValue = TextFieldValue("")
                }
              ) {
                Icon(AppIcons.Search, contentDescription = "Search")
              }
              IconButton(onClick = { showDeckFilter = true }) {
                Icon(AppIcons.FilterList, contentDescription = "Filter decks")
              }
              IconButton(
                onClick = {
                  appSettings.setViewType(
                    if (viewType == ViewType.LIST) ViewType.GRID else ViewType.LIST
                  )
                }
              ) {
                Icon(
                  if (viewType == ViewType.LIST) AppIcons.ViewGrid else AppIcons.ViewList,
                  contentDescription = "Toggle view",
                )
              }
              Box {
                IconButton(onClick = { showOverflowMenu = true }) {
                  Icon(AppIcons.MoreVert, contentDescription = "More options")
                }
                DropdownMenu(
                  expanded = showOverflowMenu,
                  onDismissRequest = { showOverflowMenu = false },
                ) {
                  DropdownMenuItem(
                    text = { Text("Settings") },
                    leadingIcon = { Icon(AppIcons.Settings, contentDescription = null) },
                    onClick = {
                      showOverflowMenu = false
                      onSettingsClick()
                    },
                  )
                  DropdownMenuItem(
                    text = { Text("About") },
                    leadingIcon = { Icon(AppIcons.Info, contentDescription = null) },
                    onClick = {
                      showOverflowMenu = false
                      showAbout = true
                    },
                  )
                }
              }
            }
          },
        )
      },
    ) { padding ->
      Column(modifier = Modifier.fillMaxSize().padding(padding)) {
        // Deck filter chips
        if (selectedDecks.isNotEmpty() && selectedDecks.size < availableDecks.size) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            selectedDecks.take(5).forEach { deck ->
              SuggestionChip(
                onClick = { selectedDecks = selectedDecks - deck },
                label = { Text(deck.displayName, fontSize = 11.sp) },
                colors =
                  SuggestionChipDefaults.suggestionChipColors(
                    containerColor = deck.color.copy(alpha = 0.3f)
                  ),
              )
            }
            if (selectedDecks.size > 5) {
              SuggestionChip(
                onClick = { showDeckFilter = true },
                label = { Text("+${selectedDecks.size - 5}", fontSize = 11.sp) },
              )
            }
          }
        }

        if (isLoading) {
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        } else {
          when (viewType) {
            ViewType.LIST -> CardListView(cards, listState, onCardClick)
            ViewType.GRID -> CardGridView(cards, gridState, onCardClick)
          }
        }
      }
    }
  }
}

@Composable
private fun CardListView(
  cards: List<Card>,
  listState: LazyListState,
  onCardClick: (String) -> Unit,
) {
  ScrollbarContainer(listState = listState) {
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
      items(cards, key = { it.id }) { card ->
        CardListItem(card, onClick = { onCardClick(card.id) })
      }
    }
  }
}

@Composable
private fun CardListItem(card: Card, onClick: () -> Unit) {
  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
    shape = RoundedCornerShape(12.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth()) {
      // Card image - 3:4 ratio, matching original
      CardImage(
        card = card,
        modifier = Modifier.width(120.dp).aspectRatio(3f / 4f),
      )

      Column(
        modifier =
          Modifier.weight(1f).padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
      ) {
        // Title
        Text(
          card.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        // Card number chip
        Surface(
          color = card.deck.color,
          shape = RoundedCornerShape(4.dp),
          modifier = Modifier.padding(vertical = 4.dp),
        ) {
          Text(
            "#${card.id}",
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            color = card.deck.color.contrastColor(),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
          )
        }
        // Card text preview (first rule, stripped of HTML)
        val preview = card.rules.firstOrNull()?.text?.let { stripHtmlTags(it) } ?: ""
        if (preview.isNotEmpty()) {
          Text(
            preview,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
          )
        }
      }
    }
  }
}

private fun stripHtmlTags(html: String): String =
  html
    .replace(Regex("<br\\s*/?>"), " ")
    .replace(Regex("<[^>]*>"), "")
    .replace(Regex("&\\w+;"), " ")
    .replace(Regex("\\s+"), " ")
    .trim()

@Composable
private fun CardGridView(
  cards: List<Card>,
  gridState: LazyGridState,
  onCardClick: (String) -> Unit,
) {
  ScrollbarContainer(gridState = gridState) {
    LazyVerticalGrid(
      state = gridState,
      columns = GridCells.Adaptive(minSize = 160.dp),
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(cards, key = { it.id }) { card ->
        CardGridItem(card, onClick = { onCardClick(card.id) })
      }
    }
  }
}

@Composable
private fun CardGridItem(card: Card, onClick: () -> Unit) {
  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(8.dp),
  ) {
    Column {
      // Card image - 3:4 like original
      CardImage(
        card = card,
        modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f),
      )
      // Deck-colored title bar at bottom (matching original grid view)
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .background(card.deck.color)
            .padding(horizontal = 8.dp, vertical = 6.dp)
      ) {
        Text(
          card.title,
          color = card.deck.color.contrastColor(),
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.Medium,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun DeckFilterDialog(
  decks: List<Deck>,
  selectedDecks: Set<Deck>,
  onDeckToggled: (Deck) -> Unit,
  onSelectAll: () -> Unit,
  onSelectNone: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Filter by Deck") },
    text = {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TextButton(onClick = onSelectAll) { Text("All") }
          TextButton(onClick = onSelectNone) { Text("None") }
        }
        LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
          items(decks) { deck ->
            Row(
              modifier =
                Modifier.fillMaxWidth().clickable { onDeckToggled(deck) }.padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Checkbox(
                checked = deck in selectedDecks,
                onCheckedChange = { onDeckToggled(deck) },
              )
              Box(
                modifier =
                  Modifier.size(16.dp).background(deck.color, MaterialTheme.shapes.extraSmall)
              )
              Text(deck.displayName)
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("Done") }
    },
  )
}
