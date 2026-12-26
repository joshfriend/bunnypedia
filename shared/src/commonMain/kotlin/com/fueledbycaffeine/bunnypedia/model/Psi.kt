package com.fueledbycaffeine.bunnypedia.model

enum class Psi(val type: Type, val color: Color) {
  PSI01(Type.KITE, Color.BLUE),
  PSI02(Type.ARROW, Color.YELLOW),
  PSI03(Type.ARROW, Color.VIOLET),
  PSI04(Type.KITE, Color.GREEN),
  PSI05(Type.KITE, Color.RED),
  PSI06(Type.ARROW, Color.ORANGE),
  PSI07(Type.ARROW, Color.BLUE),
  PSI08(Type.KITE, Color.YELLOW),
  PSI09(Type.ARROW, Color.RED),
  PSI10(Type.ARROW, Color.GREEN),
  PSI11(Type.KITE, Color.VIOLET),
  PSI12(Type.KITE, Color.ORANGE);

  val emoji: String
    get() = "🔮"

  enum class Type(val displayName: String) {
    ARROW("Arrow"),
    KITE("Kite"),
  }

  enum class Color(val displayName: String) {
    RED("Red"),
    ORANGE("Orange"),
    YELLOW("Yellow"),
    GREEN("Green"),
    BLUE("Blue"),
    VIOLET("Violet"),
  }
}
