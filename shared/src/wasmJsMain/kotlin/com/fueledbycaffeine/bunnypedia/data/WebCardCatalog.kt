package com.fueledbycaffeine.bunnypedia.data

import kotlin.js.JsAny
import kotlin.js.JsArray
import kotlin.js.JsModule
import kotlin.js.JsName
import kotlin.js.JsNumber
import kotlin.js.JsString
import kotlin.js.Promise
import kotlin.js.toInt
import kotlin.js.toJsArray
import kotlin.js.toJsString
import kotlinx.coroutines.await

internal actual suspend fun openCardCatalog(
  catalogUri: () -> String,
  readCatalog: suspend () -> ByteArray,
): CardCatalog {
  val sqlite = initSqlJs(sqliteConfig(wasmModuleUrl)).await<JsAny>()
  val bytes = fetchCatalog(catalogUri()).await<JsAny>()
  val database = openDatabase(sqlite, bytes)
  return object : CardCatalog {
    override fun forEachRow(sql: String, parameters: List<String>, read: (CatalogRow) -> Unit) {
      val statement = database.prepare(sql)
      try {
        if (parameters.isNotEmpty()) statement.bind(parameters.map { it.toJsString() }.toJsArray())
        while (statement.step()) {
          val columns = statement.get()
          read(
            object : CatalogRow {
              override fun text(index: Int): String? = columnText(columns, index)

              override fun int(index: Int): Int? = columnNumber(columns, index)?.toInt()
            }
          )
        }
      } finally {
        statement.free()
      }
    }

    override fun close() {
      database.close()
    }
  }
}

@JsModule("sql.js/dist/sql-wasm-browser.js")
@JsName("default")
private external fun initSqlJs(config: JsAny): Promise<JsAny>

@JsModule("sql.js/dist/sql-wasm-browser.wasm")
@JsName("default")
private external val wasmModuleUrl: String

private external interface WebDatabase : JsAny {
  fun prepare(sql: String): WebStatement

  fun close()
}

private external interface WebStatement : JsAny {
  fun bind(parameters: JsArray<JsString>)

  fun step(): Boolean

  fun get(): JsArray<JsAny?>

  fun free()
}

@JsFun("(url) => ({ locateFile: () => url })") private external fun sqliteConfig(url: String): JsAny

@JsFun(
  """async (url) => {
  const response = await fetch(url);
  if (!response.ok) throw new Error('Cannot load the card catalog: HTTP ' + response.status);
  return new Uint8Array(await response.arrayBuffer());
}"""
)
private external fun fetchCatalog(url: String): Promise<JsAny>

@JsFun("(sqlite, bytes) => new sqlite.Database(bytes)")
private external fun openDatabase(sqlite: JsAny, bytes: JsAny): WebDatabase

@JsFun("(columns, index) => columns[index]")
private external fun columnText(columns: JsArray<JsAny?>, index: Int): String?

@JsFun("(columns, index) => columns[index]")
private external fun columnNumber(columns: JsArray<JsAny?>, index: Int): JsNumber?
