package com.fueledbycaffeine.bunnypedia.model

enum class Deck(val displayName: String) {
  BLUE("Blue"),
  YELLOW("Yellow"),
  RED("Red"),
  VIOLET("Violet"),
  ORANGE("Orange"),
  GREEN("Green"),
  KINDER_SKY_BLUE("Kinder Sky Blue"),
  KINDER_SUNSHINE_YELLOW("Kinder Sunshine Yellow"),
  TWILIGHT_WHITE("Twilight White"),
  STAINLESS_STEEL("Stainless Steel"),
  PERFECTLY_PINK("Perfectly Pink"),
  WACKY_KHAKI("Wacky Khaki"),
  OMINOUS_ONYX("Ominous Onyx"),
  CHOCOLATE("Chocolate"),
  CONQUEST_BLUE("Conquest Blue"),
  CONQUEST_YELLOW("Conquest Yellow"),
  CONQUEST_RED("Conquest Red"),
  CONQUEST_VIOLET("Conquest Violet"),
  FANTASTIC("Fantastic"),
  CARAMEL_SWIRL("Caramel Swirl"),
  CREATURE_FEATURE("Creature Feature"),
  PUMPKIN_SPICE("Pumpkin Spice"),
  LA_DI_DA_LONDON("La-Di-Da London"),
  CAKE_BATTER("Cake Batter"),
  RADIOACTIVE_ROBOTS("Radioactive Robots"),
  ALMOND_CRISP("Almond Crisp"),
  KINDER_RUBY_RED("Kinder Ruby Red"),
  KINDER_PESKY_PURPLE("Kinder Pesky Purple");

  companion object {
    fun fromString(value: String): Deck? = entries.find { it.name == value }
  }
}
