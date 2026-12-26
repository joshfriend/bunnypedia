package com.fueledbycaffeine.bunnypedia.model

enum class Die(val sides: Int) {
  RED(12),
  ORANGE(12),
  YELLOW(12),
  GREEN(12),
  BLUE(12),
  VIOLET(12),
  PINK(12),
  BLACK(12),
  BROWN(12),
  CLEAR(20),

  // Zodiacs
  ZODIAC(12),
  CHINESE_ZODIAC(12),

  // Dice from Kinder Bunnies
  ORANGE_D10(10),
  YELLOW_D10(10),
  GREEN_D10(10),
  BLUE_D10(10),
  VIOLET_D10(10),
}
