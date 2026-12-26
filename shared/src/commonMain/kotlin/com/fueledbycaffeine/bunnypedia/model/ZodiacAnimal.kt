package com.fueledbycaffeine.bunnypedia.model

// These appear in the order they are numbered in the game.
// The ordinal value of this enum + 1 is the "zodiac animal number".
enum class ZodiacAnimal(val yearIndex: Int, val displayName: String, val emoji: String) {
  SNAKE(9, "Snake", "🐍"),
  HORSE(10, "Horse", "🐎"),
  GOAT(11, "Goat", "🐐"),
  MONKEY(0, "Monkey", "🐒"),
  ROOSTER(1, "Rooster", "🐓"),
  DOG(2, "Dog", "🐕"),
  PIG(3, "Pig", "🐖"),
  RAT(4, "Rat", "🐀"),
  OX(5, "Ox", "🐂"),
  TIGER(6, "Tiger", "🐅"),
  RABBIT(7, "Rabbit", "🐇"),
  DRAGON(8, "Dragon", "🐉"),
}
