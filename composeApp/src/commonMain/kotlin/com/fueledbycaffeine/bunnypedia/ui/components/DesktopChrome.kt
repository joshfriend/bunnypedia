package com.fueledbycaffeine.bunnypedia.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * True when running inside a desktop window with a unified (transparent) title bar, where toolbars
 * should look like native compact window toolbars rather than Material app bars.
 */
@Composable fun isDesktopChrome(): Boolean = trafficLightPadding() > 0.dp

/** Height of a toolbar: compact on desktop, the standard Material app bar height elsewhere. */
@Composable
fun toolbarHeight(): Dp =
  if (isDesktopChrome()) 52.dp else TopAppBarDefaults.TopAppBarExpandedHeight

/**
 * Overrides the leading space a toolbar reserves for the window's traffic lights. Panes that don't
 * sit at the window's left edge provide `0.dp`.
 */
val LocalTrafficLightInset = compositionLocalOf<Dp?> { null }

@Composable fun toolbarLeadingInset(): Dp = LocalTrafficLightInset.current ?: trafficLightPadding()

/** Toolbar action: a small borderless button with a hover highlight on desktop. */
@Composable
fun ToolbarIconButton(
  icon: ImageVector,
  contentDescription: String?,
  onClick: () -> Unit,
  tint: Color = LocalContentColor.current,
) {
  if (!isDesktopChrome()) {
    IconButton(onClick = onClick) { Icon(icon, contentDescription, tint = tint) }
    return
  }
  val interactionSource = remember { MutableInteractionSource() }
  val hovered by interactionSource.collectIsHoveredAsState()
  val pressed by interactionSource.collectIsPressedAsState()
  val highlight =
    when {
      pressed -> tint.copy(alpha = 0.2f)
      hovered -> tint.copy(alpha = 0.1f)
      else -> Color.Transparent
    }
  Box(
    modifier =
      Modifier.size(30.dp)
        .clip(RoundedCornerShape(6.dp))
        .background(highlight)
        .hoverable(interactionSource)
        .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(18.dp))
  }
}

/** Compact rounded search field for desktop toolbars. */
@Composable
fun ToolbarSearchField(
  value: TextFieldValue,
  onValueChange: (TextFieldValue) -> Unit,
  onSearch: () -> Unit,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  BasicTextField(
    value = value,
    onValueChange = onValueChange,
    singleLine = true,
    textStyle = MaterialTheme.typography.bodyMedium.copy(color = contentColor),
    cursorBrush = SolidColor(contentColor),
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    keyboardActions = KeyboardActions(onSearch = { onSearch() }),
    modifier = modifier,
    decorationBox = { innerTextField ->
      Row(
        modifier =
          Modifier.fillMaxHeight()
            .clip(RoundedCornerShape(6.dp))
            .background(contentColor.copy(alpha = 0.1f))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          AppIcons.Search,
          contentDescription = null,
          tint = contentColor.copy(alpha = 0.6f),
          modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(6.dp))
        Box(Modifier.weight(1f)) {
          if (value.text.isEmpty()) {
            Text(
              "Search",
              style = MaterialTheme.typography.bodyMedium,
              color = contentColor.copy(alpha = 0.5f),
            )
          }
          innerTextField()
        }
        if (value.text.isNotEmpty()) {
          Text(
            "✕",
            style = MaterialTheme.typography.bodySmall,
            color = contentColor.copy(alpha = 0.6f),
            modifier =
              Modifier.clip(RoundedCornerShape(4.dp))
                .clickable { onValueChange(TextFieldValue("")) }
                .padding(2.dp),
          )
        }
      }
    },
  )
}
