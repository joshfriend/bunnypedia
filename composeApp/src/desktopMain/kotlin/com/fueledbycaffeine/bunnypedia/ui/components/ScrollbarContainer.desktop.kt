package com.fueledbycaffeine.bunnypedia.ui.components

import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
actual fun ScrollbarContainer(
  listState: LazyListState?,
  gridState: LazyGridState?,
  content: @Composable () -> Unit,
) {
  Box(modifier = Modifier.fillMaxSize()) {
    content()
    if (listState != null) {
      VerticalScrollbar(
        adapter = rememberScrollbarAdapter(listState),
        modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
      )
    } else if (gridState != null) {
      VerticalScrollbar(
        adapter = rememberScrollbarAdapter(gridState),
        modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
      )
    }
  }
}
