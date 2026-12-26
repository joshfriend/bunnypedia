package com.fueledbycaffeine.bunnypedia.model

enum class BunnyRequirement(val displayName: String, val emoji: String) {
  NO("No", "🚫"),
  PLAY("Yes", "🐰"),
  PLAY_X2("Two Required", "🐰🐰"),
  PLAY_AND_SAVE("Play & Save", "🐰"),
}
