package com.example.boxshell.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.MatteCharcoal
import com.example.ui.theme.SoftPillLight

/**
 * Clickable sin recuadro ni efecto ripple visible al tocar:
 * la UI reacciona directamente con su cambio de estado.
 */
fun Modifier.noRippleClickable(
  enabled: Boolean = true,
  onClick: () -> Unit,
): Modifier =
  composed {
    this.clickable(
      enabled = enabled,
      interactionSource = remember { MutableInteractionSource() },
      indication = null,
      onClick = onClick,
    )
  }

/**
 * Forma con recorte escalonado suave en la esquina inferior izquierda,
 * calculada en píxeles reales con Density para evitar deformaciones.
 */
fun steppedBottomLeftCutoutShape(
  density: Density,
  cutoutWidthFraction: Float = 0.28f,
  cutoutHeight: Dp = 84.dp,
  cornerRadius: Dp = 24.dp,
): Shape =
  GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val rawR = with(density) { cornerRadius.toPx() }
    val rawCh = with(density) { cutoutHeight.toPx() }

    val r = rawR.coerceIn(4f, minOf(w, h) * 0.14f)
    val cw = (w * cutoutWidthFraction).coerceIn(r * 2.2f, w - r * 2.2f)
    val ch = rawCh.coerceIn(r * 2.2f, h - r * 2.2f)

    moveTo(r, 0f)
    lineTo(w - r, 0f)
    arcTo(Rect(w - 2 * r, 0f, w, 2 * r), -90f, 90f, false)
    lineTo(w, h - r)
    arcTo(Rect(w - 2 * r, h - 2 * r, w, h), 0f, 90f, false)
    lineTo(cw + r, h)
    arcTo(Rect(cw, h - 2 * r, cw + 2 * r, h), 90f, 90f, false)
    lineTo(cw, h - ch + r)
    arcTo(Rect(cw - 2 * r, h - ch, cw, h - ch + 2 * r), 0f, -90f, false)
    lineTo(r, h - ch)
    arcTo(Rect(0f, h - ch - 2 * r, 2 * r, h - ch), 90f, 90f, false)
    lineTo(0f, r)
    arcTo(Rect(0f, 0f, 2 * r, 2 * r), 180f, 90f, false)
    close()
  }

fun levelCoverDrawableRes(levelId: String?): Int =
  when (levelId) {
    "level_02" -> R.drawable.img_level_02_fractura_1797554597241
    "level_03" -> R.drawable.img_level_03_muro_1797554599824
    else -> R.drawable.img_level_01_capsula_1797554597911
  }

@Composable
fun LevelCoverArtwork(
  levelId: String?,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  Image(
    painter = painterResource(levelCoverDrawableRes(levelId)),
    contentDescription = contentDescription,
    contentScale = ContentScale.Crop,
    modifier = modifier.fillMaxSize(),
  )
}

@Composable
fun SoftPillBar(
  modifier: Modifier = Modifier,
  text: String? = null,
  height: Dp = 16.dp,
  color: Color = SoftPillLight,
  textColor: Color = MatteCharcoal,
  onClick: (() -> Unit)? = null,
) {
  val baseModifier =
    modifier
      .height(height)
      .clip(RoundedCornerShape(50))
      .background(color)
      .then(
        if (onClick != null) {
          Modifier.minimumInteractiveComponentSize().noRippleClickable(onClick = onClick)
        } else {
          Modifier
        },
      )

  Box(
    modifier = baseModifier.padding(horizontal = if (text != null) 12.dp else 0.dp),
    contentAlignment = Alignment.CenterStart,
  ) {
    if (text != null) {
      Text(
        text = text,
        color = textColor,
        fontSize = if (height >= 26.dp) 12.sp else 10.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.labelMedium,
      )
    }
  }
}

@Composable
fun SoftSquircleButton(
  onClick: () -> Unit,
  contentDescription: String,
  tag: String,
  modifier: Modifier = Modifier,
  visualSize: Dp = 28.dp,
  cornerRadius: Dp = 8.dp,
  color: Color = SoftPillLight,
  iconColor: Color = MatteCharcoal,
  showCloseIcon: Boolean = false,
  borderColor: Color? = null,
) {
  Box(
    modifier =
      modifier
        .size(48.dp)
        .noRippleClickable(onClick = onClick)
        .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier
          .size(visualSize)
          .clip(RoundedCornerShape(cornerRadius))
          .background(color)
          .then(
            if (borderColor != null) {
              Modifier.border(1.dp, borderColor, RoundedCornerShape(cornerRadius))
            } else {
              Modifier
            },
          ),
      contentAlignment = Alignment.Center,
    ) {
      if (showCloseIcon) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = contentDescription,
          tint = iconColor,
          modifier = Modifier.size(visualSize * 0.62f),
        )
      }
    }
  }
}

@Composable
fun SoftCircleButton(
  onClick: () -> Unit,
  tag: String,
  modifier: Modifier = Modifier,
  visualSize: Dp = 20.dp,
  color: Color = SoftPillLight,
) {
  Box(
    modifier =
      modifier
        .size(48.dp)
        .noRippleClickable(onClick = onClick)
        .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier.size(visualSize).clip(CircleShape).background(color),
    )
  }
}
