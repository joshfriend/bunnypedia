package com.fueledbycaffeine.bunnypedia.ui.about

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink

/** Keep in sync with `versionName` in composeApp/build.gradle.kts. */
internal const val APP_VERSION_NAME = "1.0"

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
  val uriHandler = LocalUriHandler.current
  val linkStyles =
    TextLinkStyles(
      style =
        SpanStyle(
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Medium,
          textDecoration = TextDecoration.Underline,
        )
    )
  val content = aboutContent(uriHandler, linkStyles)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Bunnypedia v$APP_VERSION_NAME 🐰🥕") },
    text = {
      Text(
        text = content,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.verticalScroll(rememberScrollState()),
      )
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("OK") } },
  )
}

private fun aboutContent(uriHandler: UriHandler, linkStyles: TextLinkStyles): AnnotatedString =
  buildAnnotatedString {
    fun link(text: String, url: String) {
      withLink(
        LinkAnnotation.Url(
          url = url,
          styles = linkStyles,
          linkInteractionListener = { uriHandler.openUri(url) },
        )
      ) {
        append(text)
      }
    }

    append("Bunnypedia is created by ")
    link("Josh Friend", "https://github.com/joshfriend/bunnypedia")
    append(".\n\nSpecial thanks to ")
    link("Glenn Davis (TheDavii)", "https://magiccarrot.com")
    append(" and ")
    link(
      "Matthew Lein (Mahobear8)",
      "https://steamcommunity.com/sharedfiles/filedetails/?id=1116936658",
    )
    append(" for their support in creating this app 💖.\n\nCome join other fans of Killer Bunnies ")
    link("on Discord!", "https://discord.gg/WSjq2Fu")
    append(
      "\n\nKiller Bunnies is a registered trademark of Jeffrey Bellinger. All rights reserved. " +
        "All copyrights and trademarks used under license."
    )
  }
