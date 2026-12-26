package com.fueledbycaffeine.bunnypedia.model

data class Card(
  val id: String,
  val title: String,
  val deck: Deck,
  val type: CardType,
  val canonicalId: String? = null,
  val rank: Rank? = null,
  val zodiacSign: ZodiacSign? = null,
  val zodiacAnimal: ZodiacAnimal? = null,
  val bunnyRequirement: BunnyRequirement? = null,
  val dice: List<Die> = emptyList(),
  val symbols: List<Symbol> = emptyList(),
  val pawn: Pawn? = null,
  val weaponLevel: String? = null,
  val psi: Psi? = null,
  val specialSeries: SpecialSeries? = null,
  val bundergroundStop: Int? = null,
  val bundergroundLine: Die? = null,
  val cabbage: Int = 0,
  val radish: Int = 0,
  val water: Int = 0,
  val milk: Int = 0,
  val rules: List<Rule> = emptyList(),
) {
  val imageId: String
    get() = canonicalId ?: id

  val hasFeedTheBunny: Boolean
    get() = cabbage > 0 || radish > 0 || water > 0 || milk > 0

  val feedTheBunnyDescription: String
    get() = buildList {
      if (cabbage > 0) add("Cabbage: $cabbage")
      if (radish > 0) add("Radish: $radish")
      if (water > 0) add("Water: $water")
      if (milk > 0) add("Milk: $milk")
    }
      .joinToString(", ")
}

data class Rule(
  val title: String,
  val text: String,
)
