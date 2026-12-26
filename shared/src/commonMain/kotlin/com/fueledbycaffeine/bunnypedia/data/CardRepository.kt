package com.fueledbycaffeine.bunnypedia.data

import com.fueledbycaffeine.bunnypedia.model.BunnyRequirement
import com.fueledbycaffeine.bunnypedia.model.Card
import com.fueledbycaffeine.bunnypedia.model.CardType
import com.fueledbycaffeine.bunnypedia.model.Deck
import com.fueledbycaffeine.bunnypedia.model.Die
import com.fueledbycaffeine.bunnypedia.model.Pawn
import com.fueledbycaffeine.bunnypedia.model.Psi
import com.fueledbycaffeine.bunnypedia.model.Rank
import com.fueledbycaffeine.bunnypedia.model.Rule
import com.fueledbycaffeine.bunnypedia.model.SpecialSeries
import com.fueledbycaffeine.bunnypedia.model.Symbol
import com.fueledbycaffeine.bunnypedia.model.ZodiacAnimal
import com.fueledbycaffeine.bunnypedia.model.ZodiacSign
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Reads the bundled SQLite catalog. The browser fetches its URI; other targets read its bytes. */
class CardRepository(
  private val catalogUri: () -> String,
  private val readCatalog: suspend () -> ByteArray,
) {
  private val mutex = Mutex()
  private var catalog: CardCatalog? = null
  private var closed = false

  suspend fun getAllCards(): List<Card> = searchCards("", emptySet())

  suspend fun getCard(id: String): Card? =
    readCards(
        "$CARD_ROWS WHERE C.id = ? ORDER BY R.id",
        listOf(id),
      )
      .singleOrNull()

  suspend fun searchCards(query: String, selectedDecks: Set<Deck>): List<Card> {
    val search = query.trim()
    val parameters = mutableListOf<String>()
    val predicates = mutableListOf<String>()
    val sql = buildString {
      if (search.isNotEmpty()) {
        val ftsTerm = ftsExpression(search) ?: return emptyList()
        append(FTS_MATCHES)
        parameters += ftsTerm
        parameters += ftsTerm
        predicates += "C.pk IN (SELECT cardPk FROM Matches)"
      }
      append(CARD_ROWS)
      if (selectedDecks.isNotEmpty()) {
        val placeholders = selectedDecks.joinToString(", ") { "?" }
        predicates += "C.deck IN ($placeholders)"
        parameters += selectedDecks.map { it.name }
      }
      if (predicates.isNotEmpty()) append(predicates.joinToString(" AND ", prefix = "WHERE "))
      append(" ORDER BY ")
      if (search.isNotEmpty()) {
        append("C.id <> ?, ")
        parameters += search
      }
      append("C.pk, R.id")
    }
    return readCards(sql, parameters)
  }

  suspend fun getDecksWithCounts(): Map<Deck, Int> = withCatalog {
    buildMap {
      forEachRow("SELECT deck, COUNT(*) FROM Card GROUP BY deck ORDER BY MIN(pk)", emptyList()) {
        put(Deck.valueOf(it.requiredText(0)), requireNotNull(it.int(1)))
      }
    }
  }

  suspend fun close() {
    withContext(NonCancellable + Dispatchers.Default) {
      mutex.withLock {
        closed = true
        val openCatalog = catalog
        catalog = null
        openCatalog?.close()
      }
    }
  }

  private suspend fun <T> withCatalog(read: CardCatalog.() -> T): T =
    withContext(Dispatchers.Default) {
      mutex.withLock {
        check(!closed) { "The card catalog is closed" }
        val openCatalog = catalog ?: openCardCatalog(catalogUri, readCatalog).also { catalog = it }
        openCatalog.read()
      }
    }

  private suspend fun readCards(sql: String, parameters: List<String>): List<Card> = withCatalog {
    val cards = linkedMapOf<String, Pair<Card, MutableList<Rule>>>()
    forEachRow(sql, parameters) { row ->
      val id = row.requiredText(0)
      val (_, rules) = cards.getOrPut(id) { row.readCard(id) to mutableListOf() }
      row.text(21)?.let { title -> rules.add(Rule(title, row.requiredText(22))) }
    }
    cards.values.map { (card, rules) -> card.copy(rules = rules.toList()) }
  }
}

private const val FTS_MATCHES =
  """
  WITH Matches(cardPk) AS (
    SELECT docid FROM CardFts WHERE CardFts MATCH ?
    UNION
    SELECT Rule.cardPk FROM RuleFts JOIN Rule ON Rule.id = RuleFts.docid WHERE RuleFts MATCH ?
  )
"""

private const val CARD_ROWS =
  """
  SELECT C.id, C.title, C.deck, C.type, C.canonicalId, C.rank, C.zodiacSign, C.zodiacAnimal,
         C.bunnyRequirement, C.dice, C.symbols, C.pawn, C.weaponLevel, C.psi, C.specialSeries,
         C.bundergroundStop, C.bundergroundLine, C.cabbage, C.radish, C.water, C.milk,
         R.title, R.text
  FROM Card C LEFT JOIN Rule R ON R.cardPk = C.pk
"""

private fun ftsExpression(search: String): String? {
  if (search.length < 4 && search.all { it in '0'..'9' }) {
    // Card IDs can have different widths, so match the raw and zero-padded prefixes.
    return (search.length..4).joinToString(" OR ") { "${search.padStart(it, '0')}*" }
  }
  val phrase = search.replace('"', ' ').replace('*', ' ').trimEnd { !it.isLetterOrDigit() }
  return if (phrase.isBlank()) null else "\"$phrase*\""
}

private fun CatalogRow.readCard(id: String) =
  Card(
    id = id,
    title = requiredText(1),
    deck = parseEnum<Deck>(id, "deck", requiredText(2)),
    type = parseEnum<CardType>(id, "type", requiredText(3)),
    canonicalId = text(4),
    rank = text(5)?.let { parseEnum<Rank>(id, "rank", it) },
    zodiacSign = text(6)?.let { parseEnum<ZodiacSign>(id, "zodiacSign", it) },
    zodiacAnimal = text(7)?.let { parseEnum<ZodiacAnimal>(id, "zodiacAnimal", it) },
    bunnyRequirement = text(8)?.let { parseEnum<BunnyRequirement>(id, "bunnyRequirement", it) },
    dice = text(9)?.split(',')?.map { parseEnum<Die>(id, "dice", it) }.orEmpty(),
    symbols = text(10)?.split(',')?.map { parseEnum<Symbol>(id, "symbols", it) }.orEmpty(),
    pawn = text(11)?.let { parseEnum<Pawn>(id, "pawn", it) },
    weaponLevel = text(12),
    psi = text(13)?.let { parseEnum<Psi>(id, "psi", it) },
    specialSeries = text(14)?.let { parseEnum<SpecialSeries>(id, "specialSeries", it) },
    bundergroundStop = int(15),
    bundergroundLine = text(16)?.let { parseEnum<Die>(id, "bundergroundLine", it) },
    cabbage = requireNotNull(int(17)),
    radish = requireNotNull(int(18)),
    water = requireNotNull(int(19)),
    milk = requireNotNull(int(20)),
  )

private inline fun <reified T : Enum<T>> parseEnum(id: String, field: String, value: String): T =
  try {
    enumValueOf<T>(value)
  } catch (e: IllegalArgumentException) {
    throw IllegalArgumentException("Card $id has unknown $field value '$value'", e)
  }

private fun CatalogRow.requiredText(index: Int): String =
  requireNotNull(text(index)) { "Missing catalog value in column $index" }
