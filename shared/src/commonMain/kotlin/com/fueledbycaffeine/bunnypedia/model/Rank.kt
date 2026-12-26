package com.fueledbycaffeine.bunnypedia.model

/** Navy ranks used by the Rank cards. */
enum class Rank(val type: RankType, val grade: Int, val title: String) {
  E1(RankType.ENLISTED, 1, "Seaman Recruit"),
  E2(RankType.ENLISTED, 2, "Seaman Apprentice"),
  E3(RankType.ENLISTED, 3, "Seaman"),
  E4(RankType.ENLISTED, 4, "Petty Officer 3rd Class"),
  E5(RankType.ENLISTED, 5, "Petty Officer 2nd Class"),
  E6(RankType.ENLISTED, 6, "Petty Officer 1st Class"),
  E7(RankType.ENLISTED, 7, "Chief Petty Officer"),
  E8(RankType.ENLISTED, 8, "Senior Chief Petty Officer"),
  E9(RankType.ENLISTED, 9, "Master Chief Petty Officer"),
  O1(RankType.OFFICER, 1, "Ensign"),
  O2(RankType.OFFICER, 2, "Lieutenant JG"),
  O3(RankType.OFFICER, 3, "Lieutenant"),
  O4(RankType.OFFICER, 4, "Lieutenant Commander"),
  O5(RankType.OFFICER, 5, "Commander"),
  O6(RankType.OFFICER, 6, "Captain"),
  O7(RankType.OFFICER, 7, "Lower Rear Admiral"),
  O8(RankType.OFFICER, 8, "Upper Rear Admiral"),
  O9(RankType.OFFICER, 9, "Vice Admiral");

  val payGrade: String
    get() =
      when (type) {
        RankType.ENLISTED -> "E-$grade"
        RankType.OFFICER -> "O-$grade"
      }

  /** e.g. "Seaman Apprentice (E-2)" */
  val displayName: String
    get() = "$title ($payGrade)"
}
