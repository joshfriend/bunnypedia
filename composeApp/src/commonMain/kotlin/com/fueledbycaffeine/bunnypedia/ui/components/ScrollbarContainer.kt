package com.fueledbycaffeine.bunnypedia.ui.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable

@Composable
expect fun ScrollbarContainer(
  listState: LazyListState? = null,
  gridState: LazyGridState? = null,
  content: @Composable () -> Unit,
)
