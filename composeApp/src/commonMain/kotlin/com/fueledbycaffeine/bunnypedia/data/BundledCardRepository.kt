package com.fueledbycaffeine.bunnypedia.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.fueledbycaffeine.bunnypedia.resources.Res
import kotlinx.coroutines.awaitCancellation
import org.jetbrains.compose.resources.ExperimentalResourceApi

private const val CATALOG_PATH = "files/cards.sqlite3"

@OptIn(ExperimentalResourceApi::class)
internal fun bundledCardRepository(): CardRepository =
  CardRepository(
    catalogUri = { Res.getUri(CATALOG_PATH) },
    readCatalog = { Res.readBytes(CATALOG_PATH) },
  )

@Composable
internal fun rememberCardRepository(generation: Int = 0): CardRepository {
  val repository = remember(generation) { bundledCardRepository() }
  LaunchedEffect(repository) {
    try {
      awaitCancellation()
    } finally {
      repository.close()
    }
  }
  return repository
}
