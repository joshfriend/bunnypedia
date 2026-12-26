package com.fueledbycaffeine.bunnypedia

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import java.awt.Desktop
import java.awt.Toolkit
import java.awt.event.AWTEventListener
import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import java.awt.event.MouseEvent

fun main() {
  System.setProperty("compose.interop.blending", "true")
  System.setProperty("apple.awt.application.name", "Bunnypedia")
  installAppMenuHandlers()

  application {
    Window(
      onCloseRequest = ::exitApplication,
      title = "Bunnypedia",
      state = rememberWindowState(width = 1100.dp, height = 750.dp),
    ) {
      window.rootPane.putClientProperty("apple.awt.fullWindowContent", true)
      window.rootPane.putClientProperty("apple.awt.transparentTitleBar", true)
      window.rootPane.putClientProperty("apple.awt.windowTitleVisible", false)

      // Global listener for back navigation from any source
      androidx.compose.runtime.DisposableEffect(Unit) {
        val mouseListener = AWTEventListener { event ->
          // Mouse button 4 = back button (some mice / trackpad configs)
          if (event is MouseEvent && event.id == MouseEvent.MOUSE_PRESSED && event.button == 4) {
            BackNavigationBus.requestBack()
          }
        }
        val keyListener = AWTEventListener { event ->
          if (event is KeyEvent && event.id == KeyEvent.KEY_PRESSED) {
            val meta = (event.modifiersEx and InputEvent.META_DOWN_MASK) != 0
            val alt = (event.modifiersEx and InputEvent.ALT_DOWN_MASK) != 0
            // Cmd+[ or Cmd+Left (macOS back gestures send these)
            val isBack =
              (event.keyCode == KeyEvent.VK_OPEN_BRACKET && meta) ||
                (event.keyCode == KeyEvent.VK_LEFT && meta) ||
                (event.keyCode == KeyEvent.VK_LEFT && alt)
            if (isBack) {
              BackNavigationBus.requestBack()
              event.consume()
            }
          }
        }
        val toolkit = Toolkit.getDefaultToolkit()
        toolkit.addAWTEventListener(mouseListener, java.awt.AWTEvent.MOUSE_EVENT_MASK)
        toolkit.addAWTEventListener(keyListener, java.awt.AWTEvent.KEY_EVENT_MASK)
        onDispose {
          toolkit.removeAWTEventListener(mouseListener)
          toolkit.removeAWTEventListener(keyListener)
        }
      }

      App()
    }
  }
}

/** Hooks the native app menu's About and Settings… (Cmd+,) items up to the app. */
private fun installAppMenuHandlers() {
  if (!Desktop.isDesktopSupported()) return
  val desktop = Desktop.getDesktop()
  if (desktop.isSupported(Desktop.Action.APP_ABOUT)) {
    desktop.setAboutHandler { AppCommandBus.send(AppCommand.SHOW_ABOUT) }
  }
  if (desktop.isSupported(Desktop.Action.APP_PREFERENCES)) {
    desktop.setPreferencesHandler { AppCommandBus.send(AppCommand.SHOW_SETTINGS) }
  }
}
