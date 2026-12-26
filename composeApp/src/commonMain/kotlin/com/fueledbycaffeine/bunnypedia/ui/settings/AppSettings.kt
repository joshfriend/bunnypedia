package com.fueledbycaffeine.bunnypedia.ui.settings

import com.fueledbycaffeine.bunnypedia.model.Deck
import com.fueledbycaffeine.bunnypedia.ui.cardlist.ViewType
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persistent user preferences, ported from the legacy app's `preferences.xml`. Values are exposed
 * as [StateFlow]s so changes apply immediately everywhere they are observed.
 */
class AppSettings(private val settings: Settings = Settings()) {
  private val _boosterDecks = MutableStateFlow(readBoosterDecks())

  /** The decks the user owns, as chosen in settings (defaults to all decks). */
  val boosterDecks: StateFlow<Set<Deck>> = _boosterDecks.asStateFlow()

  private val _viewType = MutableStateFlow(readViewType())

  /** How the card list is displayed. */
  val viewType: StateFlow<ViewType> = _viewType.asStateFlow()

  fun setBoosterDecks(decks: Set<Deck>) {
    settings.putString(KEY_BOOSTER_DECKS, decks.joinToString(SEPARATOR) { it.name })
    _boosterDecks.value = decks
  }

  fun setViewType(viewType: ViewType) {
    settings.putString(KEY_VIEW_TYPE, viewType.name)
    _viewType.value = viewType
  }

  private fun readBoosterDecks(): Set<Deck> {
    val stored = settings.getStringOrNull(KEY_BOOSTER_DECKS) ?: return Deck.entries.toSet()
    return stored.split(SEPARATOR).mapNotNull { Deck.fromString(it) }.toSet()
  }

  private fun readViewType(): ViewType =
    settings.getStringOrNull(KEY_VIEW_TYPE)?.let { stored ->
      ViewType.entries.find { it.name == stored }
    } ?: ViewType.LIST

  companion object {
    const val KEY_BOOSTER_DECKS = "available_booster_decks"
    const val KEY_VIEW_TYPE = "view_type"
    private const val SEPARATOR = ","

    /**
     * The decks whose cards are shown. The Blue starter deck is required to play, so it is always
     * available regardless of the booster deck selection.
     */
    fun availableDecks(boosterDecks: Set<Deck>): Set<Deck> = boosterDecks + Deck.BLUE
  }
}
