package com.fueledbycaffeine.bunnypedia.ui.preview

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import com.fueledbycaffeine.bunnypedia.data.rememberCardRepository
import com.fueledbycaffeine.bunnypedia.model.BunnyRequirement
import com.fueledbycaffeine.bunnypedia.model.Card
import com.fueledbycaffeine.bunnypedia.model.CardType
import com.fueledbycaffeine.bunnypedia.model.Deck
import com.fueledbycaffeine.bunnypedia.model.Die
import com.fueledbycaffeine.bunnypedia.model.Rule
import com.fueledbycaffeine.bunnypedia.model.Symbol
import com.fueledbycaffeine.bunnypedia.ui.carddetail.CardDetailScreen
import com.fueledbycaffeine.bunnypedia.ui.cardlist.CardListScreen
import com.fueledbycaffeine.bunnypedia.ui.settings.AppSettings
import com.fueledbycaffeine.bunnypedia.ui.theme.BunnypediaTheme

val sampleCards =
  listOf(
    Card(
      id = "0001",
      title = "Blue Congenial Bunny",
      deck = Deck.BLUE,
      type = CardType.RUN,
      rules =
        listOf(
          Rule(
            "Card Text",
            "Players that have three bunnies in The Bunny Circle of the same color or kinds may play two cards per turn.",
          ),
          Rule(
            "Basic Bunny Rules",
            "In the dynamic world of the Killer Bunnies card game, strategic gameplay revolves around The Bunny Circle.",
          ),
        ),
    ),
    Card(
      id = "0132",
      title = "Miniature Black Hole",
      deck = Deck.YELLOW,
      type = CardType.RUN,
      dice = listOf(Die.BLACK),
      symbols = listOf(Symbol.JUPITER),
      bunnyRequirement = BunnyRequirement.PLAY,
      weaponLevel = "11",
      rules =
        listOf(Rule("Card Text", "May be placed on any bunny which must roll 12 to survive.")),
    ),
    Card(
      id = "0500",
      title = "Senator Salamander",
      deck = Deck.ORANGE,
      type = CardType.SENATOR,
      rules = listOf(Rule("Card Text", "A senator card that provides political power.")),
    ),
  )

@Preview
@Composable
fun CardListScreenPreview() {
  BunnypediaTheme(darkTheme = true) {
    Surface {
      CardListScreen(
        repository = rememberCardRepository(),
        appSettings = remember { AppSettings() },
        onCardClick = {},
        onSettingsClick = {},
      )
    }
  }
}

@Preview
@Composable
fun CardDetailScreenPreview() {
  BunnypediaTheme(darkTheme = true) {
    Surface {
      CardDetailScreen(
        cardId = "0001",
        repository = rememberCardRepository(),
        onBack = {},
        onCardLink = {},
      )
    }
  }
}

@Preview
@Composable
fun CardListScreenLightPreview() {
  BunnypediaTheme(darkTheme = false) {
    Surface {
      CardListScreen(
        repository = rememberCardRepository(),
        appSettings = remember { AppSettings() },
        onCardClick = {},
        onSettingsClick = {},
      )
    }
  }
}
