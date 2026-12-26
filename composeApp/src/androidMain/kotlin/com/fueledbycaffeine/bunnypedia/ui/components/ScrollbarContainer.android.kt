package com.fueledbycaffeine.bunnypedia.ui.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable

@Composable
actual fun ScrollbarContainer(
  listState: LazyListState?,
  gridState: LazyGridState?,
  content: @Composable () -> Unit,
) = content()
