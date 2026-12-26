package com.fueledbycaffeine.bunnypedia.ui.theme

import androidx.compose.ui.graphics.Color
import com.fueledbycaffeine.bunnypedia.model.Deck

val Deck.color: Color
  get() =
    when (this) {
      Deck.BLUE -> Color(0xFF158ACD)
      Deck.YELLOW -> Color(0xFFFEF25D)
      Deck.RED -> Color(0xFFEA212D)
      Deck.VIOLET -> Color(0xFF974C9A)
      Deck.ORANGE -> Color(0xFFF59331)
      Deck.GREEN -> Color(0xFF17A554)
      Deck.KINDER_SKY_BLUE -> Color(0xFF158ACD)
      Deck.KINDER_SUNSHINE_YELLOW -> Color(0xFFFEF25D)
      Deck.TWILIGHT_WHITE -> Color(0xFFFFFFFF)
      Deck.STAINLESS_STEEL -> Color(0xFFC6CFD4)
      Deck.PERFECTLY_PINK -> Color(0xFFF089B7)
      Deck.WACKY_KHAKI -> Color(0xFFE3B58A)
      Deck.OMINOUS_ONYX -> Color(0xFF4D4C4D)
      Deck.CHOCOLATE -> Color(0xFF663D1B)
      Deck.CONQUEST_BLUE -> Color(0xFF158ACD)
      Deck.CONQUEST_YELLOW -> Color(0xFFFEF25D)
      Deck.CONQUEST_RED -> Color(0xFFEA212D)
      Deck.CONQUEST_VIOLET -> Color(0xFF974C9A)
      Deck.FANTASTIC -> Color(0xFFF59331)
      Deck.CARAMEL_SWIRL -> Color(0xFF663D1B)
      Deck.CREATURE_FEATURE -> Color(0xFF83BD63)
      Deck.PUMPKIN_SPICE -> Color(0xFFD79240)
      Deck.LA_DI_DA_LONDON -> Color(0xFF158ACD)
      Deck.CAKE_BATTER -> Color(0xFFFEF25D)
      Deck.RADIOACTIVE_ROBOTS -> Color(0xFFC6CFD4)
      Deck.ALMOND_CRISP -> Color(0xFFE3B58A)
      Deck.KINDER_RUBY_RED -> Color(0xFFEA212D)
      Deck.KINDER_PESKY_PURPLE -> Color(0xFF974C9A)
    }
