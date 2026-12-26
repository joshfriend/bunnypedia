package com.fueledbycaffeine.bunnypedia.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import com.fueledbycaffeine.bunnypedia.model.Card
import com.fueledbycaffeine.bunnypedia.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap

@OptIn(ExperimentalResourceApi::class)
@Composable
fun CardImage(
  card: Card,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
) {
  val shape = RoundedCornerShape(percent = 5)
  var bitmap by remember(card.imageId) { mutableStateOf<ImageBitmap?>(null) }
  var failed by remember(card.imageId) { mutableStateOf(false) }

  LaunchedEffect(card.imageId) {
    bitmap = null
    failed = false
    try {
      val bytes = Res.readBytes("files/card_thumbnails/${card.imageId}.webp")
      bitmap = bytes.decodeToImageBitmap()
    } catch (_: Exception) {
      failed = true
    }
  }

  val bmp = bitmap
  if (bmp != null) {
    Image(
      painter = BitmapPainter(bmp),
      contentDescription = card.title,
      modifier = modifier.clip(shape),
      contentScale = contentScale,
    )
  } else {
    Box(
      modifier = modifier.clip(shape).background(MaterialTheme.colorScheme.surfaceVariant),
      contentAlignment = Alignment.Center,
    ) {
      if (failed) {
        Text("#${card.id}", style = MaterialTheme.typography.bodySmall)
      }
    }
  }
}
