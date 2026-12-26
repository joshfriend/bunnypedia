package com.fueledbycaffeine.bunnypedia.data

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.driver.bundled.SQLITE_OPEN_READONLY
import kotlin.uuid.Uuid
import okio.FileSystem

internal actual suspend fun openCardCatalog(
  catalogUri: () -> String,
  readCatalog: suspend () -> ByteArray,
): CardCatalog {
  val bytes = readCatalog()
  val file = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "bunnypedia-${Uuid.random()}.sqlite3"
  val fileSystem = FileSystem.SYSTEM
  val connection =
    try {
      fileSystem.write(file, mustCreate = true) { write(bytes) }
      BundledSQLiteDriver().open(file.toString(), SQLITE_OPEN_READONLY)
    } catch (e: Exception) {
      try {
        fileSystem.delete(file)
      } catch (cleanupError: okio.IOException) {
        e.addSuppressed(cleanupError)
      }
      throw e
    }
  return object : CardCatalog {
    override fun forEachRow(sql: String, parameters: List<String>, read: (CatalogRow) -> Unit) {
      connection.prepare(sql).use { statement ->
        parameters.forEachIndexed { index, term -> statement.bindText(index + 1, term) }
        val row =
          object : CatalogRow {
            override fun text(index: Int): String? =
              if (statement.isNull(index)) null else statement.getText(index)

            override fun int(index: Int): Int? =
              if (statement.isNull(index)) null else statement.getInt(index)
          }
        while (statement.step()) read(row)
      }
    }

    override fun close() {
      try {
        connection.close()
      } finally {
        fileSystem.delete(file)
      }
    }
  }
}
