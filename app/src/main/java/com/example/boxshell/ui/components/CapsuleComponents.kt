package com.example.boxshell.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.boxshell.data.GameMode
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.PureBlack
import com.example.ui.theme.StrongBorder
import com.example.ui.theme.SubtleBorder

/**
 * Barra superior minimalista con monograma KA de Kayrox Studios.
 */
@Composable
fun KaTopBar(
  title: String? = null,
  onBackClick: (() -> Unit)? = null,
  onSettingsClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (onBackClick != null) {
        IconButton(
          onClick = onBackClick,
          modifier = Modifier.testTag("topbar_back_btn"),
        ) {
          Box(
            modifier =
              Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(CarbonSurface)
                .border(1.dp, SubtleBorder, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.levels_back_cd),
              tint = CrispWhite,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      } else {
        // Monograma KA
        Box(
          modifier =
            Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(CarbonSurface)
              .border(1.dp, StrongBorder, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.monogram_ka),
            color = CrispWhite,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
          )
        }
      }

      if (!title.isNullOrBlank()) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = CrispWhite,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    if (onSettingsClick != null) {
      IconButton(
        onClick = onSettingsClick,
        modifier = Modifier.testTag("topbar_settings_btn"),
      ) {
        Box(
          modifier =
            Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(CarbonSurface)
              .border(1.dp, SubtleBorder, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = stringResource(R.string.home_settings_cd),
            tint = CrispWhite,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    } else if (onBackClick != null) {
      // Monograma KA discreto a la derecha en pantallas internas
      Box(
        modifier =
          Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(CarbonSurface)
            .border(1.dp, SubtleBorder, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.monogram_ka),
          color = MutedSteel,
          fontFamily = JetBrainsMonoFamily,
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

/**
 * Badge en forma de cápsula/píldora de alto contraste.
 */
@Composable
fun CapsuleBadge(
  text: String,
  modifier: Modifier = Modifier,
  containerColor: Color = CarbonSurface,
  borderColor: Color = SubtleBorder,
  contentColor: Color = MutedSteel,
  leadingDotColor: Color? = null,
) {
  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(50))
        .background(containerColor)
        .border(1.dp, borderColor, RoundedCornerShape(50))
        .padding(horizontal = 12.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    if (leadingDotColor != null) {
      Box(
        modifier = Modifier.size(6.dp).clip(CircleShape).background(leadingDotColor),
      )
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = contentColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

/**
 * Selector horizontal de modos de juego en formato cápsula.
 */
@Composable
fun ModeSelectorPillRow(
  selectedMode: GameMode,
  onSelectMode: (GameMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    GameMode.entries.forEach { mode ->
      val selected = mode == selectedMode
      Box(
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(if (selected) CrispWhite else CarbonSurface)
            .border(
              width = 1.dp,
              color = if (selected) CrispWhite else SubtleBorder,
              shape = RoundedCornerShape(50),
            )
            .clickable { onSelectMode(mode) }
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .testTag("mode_pill_${mode.name.lowercase()}"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = mode.label,
          style = MaterialTheme.typography.labelLarge,
          color = if (selected) PureBlack else MutedSteel,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          maxLines = 1,
        )
      }
    }
  }
}

/**
 * Botón principal en forma de cápsula blanca de alto contraste (ej. "Entrar").
 */
@Composable
fun PrimaryCapsuleButton(
  text: String,
  onClick: () -> Unit,
  tag: String,
  modifier: Modifier = Modifier,
  showArrow: Boolean = true,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .height(58.dp)
        .clip(RoundedCornerShape(50))
        .background(CrispWhite)
        .clickable(onClick = onClick)
        .padding(horizontal = 24.dp)
        .testTag(tag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.titleMedium,
      color = PureBlack,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
    )
    if (showArrow) {
      Spacer(modifier = Modifier.width(10.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
        contentDescription = null,
        tint = PureBlack,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

/**
 * Botón secundario en forma de cápsula carbón con borde sutil.
 */
@Composable
fun SecondaryCapsuleButton(
  text: String,
  onClick: () -> Unit,
  tag: String,
  modifier: Modifier = Modifier,
  contentColor: Color = CrispWhite,
  borderColor: Color = SubtleBorder,
) {
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(52.dp)
        .clip(RoundedCornerShape(50))
        .background(ElevatedCarbon)
        .border(1.dp, borderColor, RoundedCornerShape(50))
        .clickable(onClick = onClick)
        .padding(horizontal = 20.dp)
        .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      color = contentColor,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
    )
  }
}

/**
 * Emblema geométrico plano: cuadrado blanco central + anillos concéntricos finos.
 * Sin efectos 3D, sin degradados pesados ni sombras difusas.
 */
@Composable
fun FlatGeometricEmblem(
  modifier: Modifier = Modifier,
  size: Dp = 208.dp,
) {
  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(size)) {
      val cx = this.size.width / 2f
      val cy = this.size.height / 2f
      val maxRadius = minOf(this.size.width, this.size.height) * 0.48f

      // Anillos concéntricos finos de alto contraste
      drawCircle(
        color = SubtleBorder,
        radius = maxRadius,
        center = Offset(cx, cy),
        style = Stroke(width = 1.dp.toPx()),
      )
      drawCircle(
        color = StrongBorder,
        radius = maxRadius * 0.74f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.25.dp.toPx()),
      )
      drawCircle(
        color = CrispWhite.copy(alpha = 0.28f),
        radius = maxRadius * 0.50f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.25.dp.toPx()),
      )

      // Cuadrado blanco plano central (BoxShell)
      val sqSize = maxRadius * 0.56f
      drawRoundRect(
        color = CrispWhite,
        topLeft = Offset(cx - sqSize / 2f, cy - sqSize / 2f),
        size = Size(sqSize, sqSize),
        cornerRadius = CornerRadius(sqSize * 0.14f, sqSize * 0.14f),
      )

      // Núcleo negro interior mínimo
      val innerSize = sqSize * 0.34f
      drawRoundRect(
        color = PureBlack,
        topLeft = Offset(cx - innerSize / 2f, cy - innerSize / 2f),
        size = Size(innerSize, innerSize),
        cornerRadius = CornerRadius(innerSize * 0.18f, innerSize * 0.18f),
      )
    }
  }
}
