package com.fueledbycaffeine.bunnypedia.model

enum class ZodiacSign(
  val element: ZodiacElement,
  val number: Int,
  val displayName: String,
  val emoji: String,
) {
  ARIES(ZodiacElement.FIRE, 1, "Aries", "♈"),
  LEO(ZodiacElement.FIRE, 5, "Leo", "♌"),
  SAGITTARIUS(ZodiacElement.FIRE, 9, "Sagittarius", "♐"),
  TAURUS(ZodiacElement.EARTH, 2, "Taurus", "♉"),
  VIRGO(ZodiacElement.EARTH, 6, "Virgo", "♍"),
  CAPRICORN(ZodiacElement.EARTH, 10, "Capricorn", "♑"),
  GEMINI(ZodiacElement.AIR, 3, "Gemini", "♊"),
  LIBRA(ZodiacElement.AIR, 7, "Libra", "♎"),
  AQUARIUS(ZodiacElement.AIR, 11, "Aquarius", "♒"),
  CANCER(ZodiacElement.WATER, 4, "Cancer", "♋"),
  SCORPIO(ZodiacElement.WATER, 8, "Scorpio", "♏"),
  PISCES(ZodiacElement.WATER, 12, "Pisces", "♓"),
}
