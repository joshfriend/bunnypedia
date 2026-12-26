package com.fueledbycaffeine.bunnypedia.ui.components

import com.fueledbycaffeine.bunnypedia.model.Rank
import com.fueledbycaffeine.bunnypedia.resources.Res
import com.fueledbycaffeine.bunnypedia.resources.rank_e1
import com.fueledbycaffeine.bunnypedia.resources.rank_e2
import com.fueledbycaffeine.bunnypedia.resources.rank_e3
import com.fueledbycaffeine.bunnypedia.resources.rank_e4
import com.fueledbycaffeine.bunnypedia.resources.rank_e5
import com.fueledbycaffeine.bunnypedia.resources.rank_e6
import com.fueledbycaffeine.bunnypedia.resources.rank_e7
import com.fueledbycaffeine.bunnypedia.resources.rank_e8
import com.fueledbycaffeine.bunnypedia.resources.rank_e9
import com.fueledbycaffeine.bunnypedia.resources.rank_o1
import com.fueledbycaffeine.bunnypedia.resources.rank_o2
import com.fueledbycaffeine.bunnypedia.resources.rank_o3
import com.fueledbycaffeine.bunnypedia.resources.rank_o4
import com.fueledbycaffeine.bunnypedia.resources.rank_o5
import com.fueledbycaffeine.bunnypedia.resources.rank_o6
import com.fueledbycaffeine.bunnypedia.resources.rank_o7
import com.fueledbycaffeine.bunnypedia.resources.rank_o8
import com.fueledbycaffeine.bunnypedia.resources.rank_o9
import org.jetbrains.compose.resources.DrawableResource

val Rank.insignia: DrawableResource
  get() =
    when (this) {
      Rank.E1 -> Res.drawable.rank_e1
      Rank.E2 -> Res.drawable.rank_e2
      Rank.E3 -> Res.drawable.rank_e3
      Rank.E4 -> Res.drawable.rank_e4
      Rank.E5 -> Res.drawable.rank_e5
      Rank.E6 -> Res.drawable.rank_e6
      Rank.E7 -> Res.drawable.rank_e7
      Rank.E8 -> Res.drawable.rank_e8
      Rank.E9 -> Res.drawable.rank_e9
      Rank.O1 -> Res.drawable.rank_o1
      Rank.O2 -> Res.drawable.rank_o2
      Rank.O3 -> Res.drawable.rank_o3
      Rank.O4 -> Res.drawable.rank_o4
      Rank.O5 -> Res.drawable.rank_o5
      Rank.O6 -> Res.drawable.rank_o6
      Rank.O7 -> Res.drawable.rank_o7
      Rank.O8 -> Res.drawable.rank_o8
      Rank.O9 -> Res.drawable.rank_o9
    }
