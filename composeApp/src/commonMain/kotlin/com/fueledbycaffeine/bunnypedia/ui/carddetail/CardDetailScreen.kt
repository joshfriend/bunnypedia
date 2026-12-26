package com.fueledbycaffeine.bunnypedia.ui.carddetail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fueledbycaffeine.bunnypedia.data.CardRepository
import com.fueledbycaffeine.bunnypedia.model.Card
import com.fueledbycaffeine.bunnypedia.model.Pawn
import com.fueledbycaffeine.bunnypedia.model.Rank
import com.fueledbycaffeine.bunnypedia.model.Rule
import com.fueledbycaffeine.bunnypedia.ui.components.AppIcons
import com.fueledbycaffeine.bunnypedia.ui.components.CardImage
import com.fueledbycaffeine.bunnypedia.ui.components.DieIcon
import com.fueledbycaffeine.bunnypedia.ui.components.SetStatusBarIconContrast
import com.fueledbycaffeine.bunnypedia.ui.components.ToolbarIconButton
import com.fueledbycaffeine.bunnypedia.ui.components.insignia
import com.fueledbycaffeine.bunnypedia.ui.components.isDesktopChrome
import com.fueledbycaffeine.bunnypedia.ui.components.pawnColor
import com.fueledbycaffeine.bunnypedia.ui.components.toolbarHeight
import com.fueledbycaffeine.bunnypedia.ui.components.toolbarLeadingInset
import com.fueledbycaffeine.bunnypedia.ui.theme.color
import com.fueledbycaffeine.bunnypedia.ui.theme.contrastColor
import com.fueledbycaffeine.bunnypedia.ui.theme.statusBarShade
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailScreen(
  cardId: String,
  repository: CardRepository,
  onBack: () -> Unit,
  onCardLink: (String) -> Unit,
) {
  var card by remember { mutableStateOf<Card?>(null) }
  var isLoading by remember { mutableStateOf(true) }

  LaunchedEffect(cardId, repository) {
    card = repository.getCard(cardId)
    isLoading = false
  }

  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    // Toolbar — deck-colored like original Android app
    val deckColor = card?.deck?.color ?: MaterialTheme.colorScheme.primary
    val textOnDeck = deckColor.contrastColor()

    // Tint system status bar to match deck color
    SetStatusBarIconContrast(deckColor)

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    // Darken the status bar area slightly like original Android
    val darkenedDeckColor = deckColor.statusBarShade()
    Column(modifier = Modifier.fillMaxWidth().background(deckColor)) {
      // Darkened status bar area
      Spacer(modifier = Modifier.fillMaxWidth().height(statusBarTop).background(darkenedDeckColor))
      // Actual toolbar content
      val desktop = isDesktopChrome()
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .height(toolbarHeight())
            .padding(start = toolbarLeadingInset() + if (desktop) 8.dp else 0.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ToolbarIconButton(
          if (desktop) AppIcons.ChevronLeft else AppIcons.ArrowBack,
          contentDescription = "Back",
          onClick = onBack,
          tint = textOnDeck,
        )
        if (desktop) Spacer(Modifier.width(8.dp))
        card?.let { c ->
          Column(modifier = Modifier.weight(1f)) {
            Text(
              c.title,
              color = textOnDeck,
              style =
                if (desktop) MaterialTheme.typography.titleSmall
                else MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              "#${c.id} – ${c.deck.displayName}",
              color = textOnDeck.copy(alpha = 0.8f),
              style =
                if (desktop) MaterialTheme.typography.labelSmall
                else MaterialTheme.typography.bodySmall,
            )
          }
        }
      }
    } // end toolbar Column

    when {
      isLoading -> {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      }
      card == null -> {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text("Card not found")
        }
      }
      else -> {
        val c = card!!
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          if (maxWidth >= 720.dp) WideCardDetail(c, onCardLink) else NarrowCardDetail(c, onCardLink)
        }
      }
    }
  }
}

// ── Wide layout: image left, info+rules right ───────────────────────────

@Composable
private fun WideCardDetail(card: Card, onCardLink: (String) -> Unit) {
  Row(modifier = Modifier.fillMaxSize()) {
    // Left: card image, centered
    Box(
      modifier = Modifier.weight(0.35f).fillMaxHeight().padding(24.dp),
      contentAlignment = Alignment.TopCenter,
    ) {
      Card(
        modifier = Modifier.widthIn(max = 360.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
      ) {
        CardImage(
          card = card,
          modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f),
        )
      }
    }

    // Right: title, properties, rules
    LazyColumn(
      modifier = Modifier.weight(0.65f).fillMaxHeight(),
      contentPadding = PaddingValues(top = 24.dp, end = 24.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item { CardTypeLabel(card) }
      if (hasProperties(card)) {
        item { CardPropertiesSection(card) }
      }
      items(card.rules) { rule -> RuleSection(rule, onCardLink) }
    }
  }
}

// ── Narrow layout: stacked ──────────────────────────────────────────────

@Composable
private fun NarrowCardDetail(card: Card, onCardLink: (String) -> Unit) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Card image + mini stats side by side (like original Android app)
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Card image on the left
        CardImage(
          card = card,
          modifier = Modifier.weight(0.45f).aspectRatio(3f / 4f),
        )

        // Mini stats on the right — caption/value style like original
        Column(
          modifier = Modifier.weight(0.55f),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          CaptionValue("Card Type", card.type.displayName)
          if (card.dice.isNotEmpty()) {
            Text(
              "Dice",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              card.dice.forEach { die -> DieIcon(die, size = 28.dp) }
            }
          }
          card.weaponLevel?.let { CaptionValue("Weapon Level", it) }
          card.bunnyRequirement?.let { req ->
            CaptionValue(
              "Requires Bunny",
              req.displayName,
            )
          }
          if (card.hasFeedTheBunny) {
            Text(
              "Feed the Bunny",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FeedTheBunnyRow(card)
          }
          card.pawn?.let { pawn ->
            Text(
              "Pawn",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(pawnColor(pawn)))
              Text(
                pawn.displayName,
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
          card.rank?.let { rank ->
            Text(
              "Rank",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            RankLabel(rank, MaterialTheme.typography.bodyMedium)
          }
          card.zodiacSign?.let {
            Text(
              "${it.emoji} ${it.displayName}",
              style = MaterialTheme.typography.bodySmall,
            )
          }
          card.zodiacAnimal?.let {
            Text(
              "${it.emoji} ${it.displayName}",
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
      }
    }

    // Rules below
    items(card.rules) { rule -> RuleSection(rule, onCardLink) }
  }
}

// ── Shared components ───────────────────────────────────────────────────

/** Caption label above value text — matching original Android app's property style */
@Composable
private fun CaptionValue(caption: String, value: String) {
  Column {
    Text(
      caption,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(value, style = MaterialTheme.typography.bodyMedium)
  }
}

/** Rank insignia followed by e.g. "Seaman Apprentice (E-2)". */
@Composable
private fun RankLabel(rank: Rank, style: TextStyle) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Image(painterResource(rank.insignia), contentDescription = null, Modifier.size(32.dp))
    Text(rank.displayName, style = style)
  }
}

/** Feed the Bunny display with emoji + count */
@Composable
private fun FeedTheBunnyRow(card: Card) {
  Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    if (card.cabbage > 0) Text("🥬 ${card.cabbage}", style = MaterialTheme.typography.bodyMedium)
    if (card.radish > 0) Text("🫜 ${card.radish}", style = MaterialTheme.typography.bodyMedium)
    if (card.water > 0) Text("💧 ${card.water}", style = MaterialTheme.typography.bodyMedium)
    if (card.milk > 0) Text("🥛 ${card.milk}", style = MaterialTheme.typography.bodyMedium)
  }
}

@Composable
private fun CardTitleRow(card: Card) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Surface(color = card.deck.color, shape = RoundedCornerShape(6.dp)) {
      Text(
        "#${card.id}",
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        color = card.deck.color.contrastColor(),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
      )
    }
    Text(card.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
  }
}

@Composable
private fun CardTypeLabel(card: Card) {
  Text(
    "${card.deck.displayName} · ${card.type.displayName}",
    style = MaterialTheme.typography.bodyLarge,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

private fun hasProperties(card: Card): Boolean =
  card.dice.isNotEmpty() ||
    card.pawn != null ||
    card.weaponLevel != null ||
    card.bunnyRequirement != null ||
    card.hasFeedTheBunny ||
    card.rank != null ||
    card.zodiacSign != null ||
    card.zodiacAnimal != null ||
    card.psi != null ||
    card.specialSeries != null ||
    card.bundergroundStop != null ||
    card.symbols.isNotEmpty()

@Composable
private fun CardPropertiesSection(card: Card) {
  Card(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      // Dice
      if (card.dice.isNotEmpty()) {
        PropertyRow("Dice") {
          Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.wrapContentWidth(),
          ) {
            card.dice.forEach { die -> DieIcon(die, size = 36.dp) }
          }
        }
      }

      // Pawn — colored circle + name
      card.pawn?.let { pawn ->
        PropertyRow("Pawn") {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier =
                Modifier.size(22.dp)
                  .clip(CircleShape)
                  .background(pawnColor(pawn))
                  .then(
                    if (pawn == Pawn.BLACK) Modifier.border(1.dp, Color.Gray, CircleShape)
                    else Modifier
                  )
            )
            Text(
              pawn.displayName,
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      }

      // Weapon level
      card.weaponLevel?.let {
        PropertyRow("Weapon") {
          Text(
            "⚔ Level $it",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      // Bunny requirement
      card.bunnyRequirement?.let { req ->
        PropertyRow("Bunny Req.") {
          Text(
            "${req.emoji} ${req.displayName}",
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }

      // Feed the Bunny
      if (card.hasFeedTheBunny) {
        PropertyRow("Feed") {
          FeedTheBunnyRow(card)
        }
      }

      // Rank
      card.rank?.let {
        PropertyRow("Rank") { RankLabel(it, MaterialTheme.typography.bodyMedium) }
      }

      // Zodiac
      card.zodiacSign?.let { sign ->
        PropertyRow("Zodiac") {
          Text(
            "${sign.emoji} ${sign.displayName}",
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }

      // Chinese Zodiac
      card.zodiacAnimal?.let { animal ->
        PropertyRow("Chinese Zodiac") {
          Text(
            "${animal.emoji} ${animal.displayName}",
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }

      // Psi
      card.psi?.let {
        PropertyRow("Psi") {
          Text("${it.emoji} ${it.name}", style = MaterialTheme.typography.bodyMedium)
        }
      }

      // Special series
      card.specialSeries?.let {
        PropertyRow("Series") {
          Text(
            "${it.symbol} ${it.displayName}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
          )
        }
      }

      // Symbols
      if (card.symbols.isNotEmpty()) {
        PropertyRow("Symbols") {
          Text(
            card.symbols.joinToString(", ") { it.displayName },
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }

      // Bunderground
      card.bundergroundStop?.let { stop ->
        PropertyRow("Bunderground") {
          Text(
            "🚇 Stop #$stop" + (card.bundergroundLine?.let { " · ${it.name} line" } ?: ""),
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }
    }
  }
}

@Composable
private fun PropertyRow(label: String, content: @Composable () -> Unit) {
  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Text(
      label,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.width(110.dp),
    )
    Box(modifier = Modifier.weight(1f)) { content() }
  }
}

// ── Rules ───────────────────────────────────────────────────────────────

@Composable
private fun RuleSection(rule: Rule, onCardLink: (String) -> Unit) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Text(
      rule.title,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val annotated = parseHtmlToAnnotatedString(rule.text, onCardLink)
    Text(
      text = annotated,
      style =
        MaterialTheme.typography.bodyMedium.copy(
          color = MaterialTheme.colorScheme.onSurface,
          lineHeight = 22.sp,
        ),
    )
  }
}

// ── Helpers ─────────────────────────────────────────────────────────────

// ── HTML parser ─────────────────────────────────────────────────────────

fun parseHtmlToAnnotatedString(
  html: String,
  onCardLink: ((String) -> Unit)? = null,
): AnnotatedString = buildAnnotatedString {
  val linkColor = Color(0xFF64B5F6)
  // Pre-process: convert list markup to plain text with bullet/number prefixes
  val preprocessed = preprocessLists(html)
  var i = 0
  while (i < preprocessed.length) {
    when {
      preprocessed.startsWith("<br>", i, true) ||
        preprocessed.startsWith("<br/>", i, true) ||
        preprocessed.startsWith("<br />", i, true) -> {
        append('\n')
        i = preprocessed.indexOf('>', i) + 1
      }
      preprocessed.startsWith("<a ", i, true) -> {
        val m = Regex("""href="([^"]*)"[^>]*>""", RegexOption.IGNORE_CASE).find(preprocessed, i)
        if (m != null) {
          val href = m.groupValues[1]
          val close = preprocessed.indexOf("</a>", m.range.last + 1, true)
          if (close != -1) {
            val lt = preprocessed.substring(m.range.last + 1, close)
            val cid = Regex("""bunnypedia://cards/(\w+)""").find(href)?.groupValues?.get(1)
            val linkStyle = SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline)
            if (cid != null && onCardLink != null) {
              val link = LinkAnnotation.Clickable("card_link") { onCardLink(cid) }
              pushLink(link)
              withStyle(linkStyle) { append(stripTags(lt)) }
              pop()
            } else {
              withStyle(linkStyle) { append(stripTags(lt)) }
            }
            i = close + 4
          } else {
            append(stripTags(preprocessed.substring(m.range.last + 1)))
            i = preprocessed.length
          }
        } else i++
      }
      preprocessed.startsWith("<b>", i, true) || preprocessed.startsWith("<strong>", i, true) -> {
        val isB = preprocessed.startsWith("<b>", i, true)
        val te = preprocessed.indexOf('>', i)
        val ct = preprocessed.indexOf(if (isB) "</b>" else "</strong>", te + 1, true)
        if (ct != -1) {
          withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
            append(stripTags(preprocessed.substring(te + 1, ct)))
          }
          i = ct + if (isB) 4 else 9
        } else i = te + 1
      }
      preprocessed.startsWith("<i>", i, true) || preprocessed.startsWith("<em>", i, true) -> {
        val isI = preprocessed.startsWith("<i>", i, true)
        val te = preprocessed.indexOf('>', i)
        val ct = preprocessed.indexOf(if (isI) "</i>" else "</em>", te + 1, true)
        if (ct != -1) {
          withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
            append(stripTags(preprocessed.substring(te + 1, ct)))
          }
          i = ct + if (isI) 4 else 5
        } else i = te + 1
      }
      preprocessed[i] == '<' -> {
        val end = preprocessed.indexOf('>', i)
        i = if (end != -1) end + 1 else i + 1
      }
      preprocessed.startsWith("&amp;", i) -> {
        append('&')
        i += 5
      }
      preprocessed.startsWith("&lt;", i) -> {
        append('<')
        i += 4
      }
      preprocessed.startsWith("&gt;", i) -> {
        append('>')
        i += 4
      }
      preprocessed.startsWith("&quot;", i) -> {
        append('"')
        i += 6
      }
      preprocessed.startsWith("&#39;", i) -> {
        append('\'')
        i += 5
      }
      preprocessed.startsWith("&nbsp;", i) -> {
        append(' ')
        i += 6
      }
      else -> {
        append(preprocessed[i])
        i++
      }
    }
  }
}

/** Convert <ul>/<ol>/<li> to plain text with bullet/number prefixes before parsing */
private fun preprocessLists(html: String): String {
  var result = html
  // Handle ordered lists: number each <li>
  val olRegex =
    Regex("""<ol[^>]*>(.*?)</ol>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
  result =
    olRegex.replace(result) { match ->
      var counter = 0
      val inner =
        Regex(
            """<li[^>]*>(.*?)</li>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
          )
          .replace(match.groupValues[1]) { li ->
            counter++
            "\n$counter. ${li.groupValues[1].trim()}"
          }
      "\n$inner\n"
    }
  // Handle unordered lists: bullet each <li>
  val ulRegex =
    Regex("""<ul[^>]*>(.*?)</ul>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
  result =
    ulRegex.replace(result) { match ->
      val inner =
        Regex(
            """<li[^>]*>(.*?)</li>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
          )
          .replace(match.groupValues[1]) { li ->
            "\n  • ${li.groupValues[1].trim()}"
          }
      "\n$inner\n"
    }
  return result
}

private fun stripTags(text: String): String = text.replace(Regex("<[^>]*>"), "")
