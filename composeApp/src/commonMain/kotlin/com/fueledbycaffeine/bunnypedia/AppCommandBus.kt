package com.fueledbycaffeine.bunnypedia

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

enum class AppCommand {
  SHOW_SETTINGS,
  SHOW_ABOUT,
}

/** Commands from platform menus (e.g. the macOS app menu) for App.kt to handle. */
object AppCommandBus {
  private val _commands = MutableSharedFlow<AppCommand>(extraBufferCapacity = 1)
  val commands: SharedFlow<AppCommand> = _commands

  fun send(command: AppCommand) {
    _commands.tryEmit(command)
  }
}
