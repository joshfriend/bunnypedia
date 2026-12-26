package com.fueledbycaffeine.bunnypedia.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fueledbycaffeine.bunnypedia.model.Die
import com.fueledbycaffeine.bunnypedia.model.Pawn

// ── Die shape-only icons (no text baked in) ─────────────────────────────

/** d12 — rounded square */
val DieD12Shape: ImageVector by lazy {
  ImageVector.Builder("d12shape", 24.dp, 24.dp, 24f, 24f)
    .apply {
      path(fill = SolidColor(Color.White)) {
        // Pentagon (dodecahedron face)
        moveTo(12f, 1f)
        lineTo(22f, 8f)
        lineTo(19f, 20f)
        lineTo(5f, 20f)
        lineTo(2f, 8f)
        close()
      }
    }
    .build()
}

/** d20 icosahedron outline (hexagonal) */
val DieD20Shape: ImageVector by lazy {
  ImageVector.Builder("d20shape", 24.dp, 24.dp, 24f, 24f)
    .apply {
      path(fill = SolidColor(Color.White)) {
        moveTo(12f, 2f)
        lineTo(21f, 7.5f)
        lineTo(21f, 16.5f)
        lineTo(12f, 22f)
        lineTo(3f, 16.5f)
        lineTo(3f, 7.5f)
        close()
      }
    }
    .build()
}

/** d10 diamond outline */
val DieD10Shape: ImageVector by lazy {
  ImageVector.Builder("d10shape", 24.dp, 24.dp, 24f, 24f)
    .apply {
      path(fill = SolidColor(Color.White)) {
        moveTo(12f, 2f)
        lineTo(22f, 12f)
        lineTo(12f, 22f)
        lineTo(2f, 12f)
        close()
      }
    }
    .build()
}

/** Pentagon shape (for zodiac/chinese zodiac dice) */
val DiePentagonShape: ImageVector by lazy {
  ImageVector.Builder("pentShape", 24.dp, 24.dp, 24f, 24f)
    .apply {
      path(fill = SolidColor(Color.White)) {
        moveTo(12f, 1f)
        lineTo(22.5f, 8.64f)
        lineTo(18.5f, 21f)
        lineTo(5.5f, 21f)
        lineTo(1.5f, 8.64f)
        close()
      }
    }
    .build()
}

/** Get the right shape icon and label for a die type */
private fun dieShapeAndLabel(die: Die): Pair<ImageVector, String> =
  when (die) {
    Die.ORANGE_D10,
    Die.YELLOW_D10,
    Die.GREEN_D10,
    Die.BLUE_D10,
    Die.VIOLET_D10 -> DieD10Shape to "d10"
    Die.CLEAR -> DieD20Shape to "d20"
    Die.ZODIAC -> DiePentagonShape to "Z"
    Die.CHINESE_ZODIAC -> DiePentagonShape to "C"
    else -> DieD12Shape to "d12"
  }

/** Render a die with its proper shape in color and contrasting label text */
@Composable
fun DieIcon(die: Die, size: Dp = 28.dp) {
  val color = dieColor(die)
  val textColor =
    when (die) {
      Die.YELLOW,
      Die.YELLOW_D10,
      Die.CLEAR -> Color.Black
      else -> Color.White
    }
  val (shape, label) = dieShapeAndLabel(die)
  Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
    Image(
      imageVector = shape,
      contentDescription = null,
      modifier = Modifier.size(size),
      colorFilter = ColorFilter.tint(color),
    )
    Text(
      label,
      color = textColor,
      fontSize = (size.value * 0.32f).sp,
      fontWeight = FontWeight.ExtraBold,
      lineHeight = (size.value * 0.32f).sp,
    )
  }
}

// ── Toolbar icons ───────────────────────────────────────────────────────

object AppIcons {
  val ArrowBack: ImageVector by lazy {
    ImageVector.Builder("ArrowBack", 24.dp, 24.dp, 24f, 24f)
      .apply {
        path(fill = SolidColor(Color.Black)) {
          moveTo(20f, 11f)
          horizontalLineTo(7.83f)
          lineToRelative(5.59f, -5.59f)
          lineTo(12f, 4f)
          lineToRelative(-8f, 8f)
          lineToRelative(8f, 8f)
          lineToRelative(1.41f, -1.41f)
          lineTo(7.83f, 13f)
          horizontalLineTo(20f)
          verticalLineToRelative(-2f)
          close()
        }
      }
      .build()
  }

  val ViewList: ImageVector by lazy {
    ImageVector.Builder("ViewList", 24.dp, 24.dp, 24f, 24f)
      .apply {
        path(fill = SolidColor(Color.Black)) {
          moveTo(4f, 14f)
          horizontalLineTo(8f)
          verticalLineToRelative(-4f)
          horizontalLineTo(4f)
          verticalLineToRelative(4f)
          close()
          moveTo(4f, 19f)
          horizontalLineTo(8f)
          verticalLineToRelative(-4f)
          horizontalLineTo(4f)
          verticalLineToRelative(4f)
          close()
          moveTo(4f, 9f)
          horizontalLineTo(8f)
          verticalLineTo(5f)
          horizontalLineTo(4f)
          verticalLineToRelative(4f)
          close()
          moveTo(9f, 14f)
          horizontalLineTo(21f)
          verticalLineToRelative(-4f)
          horizontalLineTo(9f)
          verticalLineToRelative(4f)
          close()
          moveTo(9f, 19f)
          horizontalLineTo(21f)
          verticalLineToRelative(-4f)
          horizontalLineTo(9f)
          verticalLineToRelative(4f)
          close()
          moveTo(9f, 5f)
          verticalLineToRelative(4f)
          horizontalLineTo(21f)
          verticalLineTo(5f)
          horizontalLineTo(9f)
          close()
        }
      }
      .build()
  }

  val ViewGrid: ImageVector by lazy {
    ImageVector.Builder("ViewGrid", 24.dp, 24.dp, 24f, 24f)
      .apply {
        path(fill = SolidColor(Color.Black)) {
          moveTo(4f, 11f)
          horizontalLineTo(9f)
          verticalLineTo(5f)
          horizontalLineTo(4f)
          verticalLineToRelative(6f)
          close()
          moveTo(4f, 18f)
          horizontalLineTo(9f)
          verticalLineToRelative(-6f)
          horizontalLineTo(4f)
          verticalLineToRelative(6f)
          close()
          moveTo(10f, 18f)
          horizontalLineTo(15f)
          verticalLineToRelative(-6f)
          horizontalLineTo(10f)
          verticalLineToRelative(6f)
          close()
          moveTo(16f, 18f)
          horizontalLineTo(21f)
          verticalLineToRelative(-6f)
          horizontalLineTo(16f)
          verticalLineToRelative(6f)
          close()
          moveTo(10f, 11f)
          horizontalLineTo(15f)
          verticalLineTo(5f)
          horizontalLineTo(10f)
          verticalLineToRelative(6f)
          close()
          moveTo(16f, 5f)
          verticalLineToRelative(6f)
          horizontalLineTo(21f)
          verticalLineTo(5f)
          horizontalLineTo(16f)
          close()
        }
      }
      .build()
  }

  val FilterList: ImageVector by lazy {
    ImageVector.Builder("FilterList", 24.dp, 24.dp, 24f, 24f)
      .apply {
        path(fill = SolidColor(Color.Black)) {
          moveTo(10f, 18f)
          horizontalLineTo(14f)
          verticalLineToRelative(-2f)
          horizontalLineTo(10f)
          verticalLineToRelative(2f)
          close()
          moveTo(3f, 6f)
          verticalLineToRelative(2f)
          horizontalLineTo(21f)
          verticalLineTo(6f)
          horizontalLineTo(3f)
          close()
          moveTo(6f, 13f)
          horizontalLineTo(18f)
          verticalLineToRelative(-2f)
          horizontalLineTo(6f)
          verticalLineToRelative(2f)
          close()
        }
      }
      .build()
  }

  val Search: ImageVector by lazy {
    ImageVector.Builder("Search", 24.dp, 24.dp, 24f, 24f)
      .apply {
        path(fill = SolidColor(Color.Black)) {
          moveTo(15.5f, 14f)
          horizontalLineToRelative(-0.79f)
          lineToRelative(-0.28f, -0.27f)
          curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
          curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
          reflectiveCurveTo(3f, 5.91f, 3f, 9.5f)
          reflectiveCurveTo(5.91f, 16f, 9.5f, 16f)
          curveToRelative(1.61f, 0f, 3.09f, -0.59f, 4.23f, -1.57f)
          lineToRelative(0.27f, 0.28f)
          verticalLineToRelative(0.79f)
          lineToRelative(5f, 4.99f)
          lineTo(20.49f, 19f)
          lineToRelative(-4.99f, -5f)
          close()
          moveTo(9.5f, 14f)
          curveTo(7.01f, 14f, 5f, 11.99f, 5f, 9.5f)
          reflectiveCurveTo(7.01f, 5f, 9.5f, 5f)
          reflectiveCurveTo(14f, 7.01f, 14f, 9.5f)
          reflectiveCurveTo(11.99f, 14f, 9.5f, 14f)
          close()
        }
      }
      .build()
  }

  val MoreVert: ImageVector by lazy {
    materialIcon(
      "MoreVert",
      "M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,16c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z",
    )
  }

  val Settings: ImageVector by lazy {
    materialIcon(
      "Settings",
      "M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94c0,-0.32 -0.02,-0.64 -0.07,-0.94l2.03,-1.58c0.18,-0.14 0.23,-0.41 0.12,-0.61l-1.92,-3.32c-0.12,-0.22 -0.37,-0.29 -0.59,-0.22l-2.39,0.96c-0.5,-0.38 -1.03,-0.7 -1.62,-0.94L14.4,2.81c-0.04,-0.24 -0.24,-0.41 -0.48,-0.41h-3.84c-0.24,0 -0.43,0.17 -0.47,0.41L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33c-0.22,-0.08 -0.47,0 -0.59,0.22L2.74,8.87C2.62,9.08 2.66,9.34 2.86,9.48l2.03,1.58C4.84,11.36 4.8,11.69 4.8,12s0.02,0.64 0.07,0.94l-2.03,1.58c-0.18,0.14 -0.23,0.41 -0.12,0.61l1.92,3.32c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.5,0.38 1.03,0.7 1.62,0.94l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.44,-0.17 0.47,-0.41l0.36,-2.54c0.59,-0.24 1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22l1.92,-3.32c0.12,-0.22 0.07,-0.47 -0.12,-0.61L19.14,12.94zM12,15.6c-1.98,0 -3.6,-1.62 -3.6,-3.6s1.62,-3.6 3.6,-3.6s3.6,1.62 3.6,3.6S13.98,15.6 12,15.6z",
    )
  }

  val ChevronLeft: ImageVector by lazy {
    materialIcon("ChevronLeft", "M15.41,7.41L14,6l-6,6 6,6 1.41,-1.41L10.83,12z")
  }

  val Info: ImageVector by lazy {
    materialIcon(
      "Info",
      "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM13,17h-2v-6h2v6zM13,9h-2L11,7h2v2z",
    )
  }

  private fun materialIcon(name: String, pathData: String): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
      .addPath(addPathNodes(pathData), fill = SolidColor(Color.Black))
      .build()
}

// ── Color helpers ───────────────────────────────────────────────────────

fun dieColor(die: Die): Color =
  when (die) {
    Die.RED -> Color(0xFFF44336)
    Die.ORANGE,
    Die.ORANGE_D10 -> Color(0xFFFF9800)
    Die.YELLOW,
    Die.YELLOW_D10 -> Color(0xFFFFEB3B)
    Die.GREEN,
    Die.GREEN_D10 -> Color(0xFF4CAF50)
    Die.BLUE,
    Die.BLUE_D10 -> Color(0xFF2196F3)
    Die.VIOLET,
    Die.VIOLET_D10 -> Color(0xFF9C27B0)
    Die.PINK -> Color(0xFFE91E63)
    Die.BLACK -> Color(0xFF424242)
    Die.BROWN -> Color(0xFF795548)
    Die.CLEAR -> Color(0xFFBDBDBD)
    Die.ZODIAC,
    Die.CHINESE_ZODIAC -> Color(0xFF9E9E9E)
  }

fun pawnColor(pawn: Pawn): Color =
  when (pawn) {
    Pawn.RED -> Color(0xFFF44336)
    Pawn.ORANGE -> Color(0xFFFF9800)
    Pawn.YELLOW -> Color(0xFFFFEB3B)
    Pawn.GREEN -> Color(0xFF4CAF50)
    Pawn.BLUE -> Color(0xFF2196F3)
    Pawn.VIOLET -> Color(0xFF9C27B0)
    Pawn.PINK -> Color(0xFFE91E63)
    Pawn.BLACK -> Color(0xFF212121)
    Pawn.BROWN -> Color(0xFF795548)
  }
