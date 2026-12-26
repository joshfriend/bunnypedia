package com.fueledbycaffeine.bunnypedia

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

/**
 * Global back navigation event bus. Platform code (desktop AWT listeners) emits events here, and
 * App.kt collects them to call navController.popBackStack().
 */
object BackNavigationBus {
  private val _events = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
  val events: SharedFlow<Unit> = _events

  fun requestBack() {
    _events.tryEmit(Unit)
  }
}
