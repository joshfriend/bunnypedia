package com.fueledbycaffeine.bunnypedia.data

internal interface CardCatalog {
  fun forEachRow(sql: String, parameters: List<String>, read: (CatalogRow) -> Unit)

  fun close()
}

internal interface CatalogRow {
  fun text(index: Int): String?

  fun int(index: Int): Int?
}

internal expect suspend fun openCardCatalog(
  catalogUri: () -> String,
  readCatalog: suspend () -> ByteArray,
): CardCatalog
