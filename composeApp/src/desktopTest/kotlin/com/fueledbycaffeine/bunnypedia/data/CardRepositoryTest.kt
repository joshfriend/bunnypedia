package com.fueledbycaffeine.bunnypedia.data

import com.fueledbycaffeine.bunnypedia.model.Deck
import com.fueledbycaffeine.bunnypedia.model.Die
import com.fueledbycaffeine.bunnypedia.model.Symbol
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class CardRepositoryTest {
  @Test
  fun readsThePackagedCatalogAndTypedCardDetails() = withRepository { repository ->
    val cards = repository.getAllCards()
    assertTrue(cards.isNotEmpty())
    assertEquals(Deck.entries.toSet(), repository.getDecksWithCounts().keys)
    assertEquals(cards.size, repository.getDecksWithCounts().values.sum())

    val minilith = assertNotNull(repository.getCard("0183"))
    assertEquals(Deck.RED, minilith.deck)
    assertEquals(
      listOf(Die.VIOLET, Die.ORANGE, Die.GREEN, Die.YELLOW, Die.BLUE, Die.BLACK, Die.RED),
      minilith.dice,
    )
    assertEquals(listOf(Symbol.JUPITER), minilith.symbols)
    assertEquals("0016", repository.getCard("0017")?.imageId)
    assertNull(repository.getCard("missing"))
  }

  @Test
  fun matchesTitlePrefixesAndIndexedRuleTextWithinTheSelectedDecks() =
    withRepository { repository ->
      val blue = setOf(Deck.BLUE)
      val titleMatches = repository.searchCards("blue cong", blue)
      assertEquals(listOf("0001"), titleMatches.map { it.id })
      assertTrue(repository.searchCards("blue cong", setOf(Deck.RED)).isEmpty())
      assertTrue(repository.searchCards("ongenial", blue).none { it.id == "0001" })

      val ruleMatches = repository.searchCards("the bunny cir", blue)
      val bunny = ruleMatches.single { it.id == "0001" }
      assertEquals(listOf("Card Text", "Basic Bunny Rules"), bunny.rules.map { it.title })
      assertEquals(ruleMatches.size, ruleMatches.map { it.id }.toSet().size)
    }

  @Test
  fun supportsPaddedIdsAndTreatsFtsOperatorsAsSearchText() = withRepository { repository ->
    val ids = repository.searchCards("13", emptySet()).map { it.id }
    assertContains(ids, "0013")
    assertContains(ids, "013")
    assertContains(ids, "0132")
    assertEquals("0013", repository.searchCards("0013", emptySet()).first().id)
    assertTrue(repository.searchCards("\"*())\"", emptySet()).isEmpty())
    assertEquals(
      listOf("0001"),
      repository.searchCards("\"blue cong", setOf(Deck.BLUE)).map { it.id },
    )
  }

  private fun withRepository(test: suspend (CardRepository) -> Unit) = runBlocking {
    val repository = bundledCardRepository()
    try {
      test(repository)
    } finally {
      repository.close()
    }
  }
}
