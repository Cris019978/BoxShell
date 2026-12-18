package com.example.boxshell.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.boxshell.core.LevelDefinition
import com.example.boxshell.core.SaveProgress
import com.example.ui.theme.MatteCharcoal
import com.example.ui.theme.MidGraphite
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftGraphite
import com.example.ui.theme.SoftPillLight
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Pantalla 1 (Imagen 2, izquierda): Intro redondeada con portada del nivel actual en el espacio de imagen.
 */
@Composable
fun IntroHeroScreen(
  featuredLevel: LevelDefinition?,
  onEnterHub: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(MatteCharcoal)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .testTag("intro_hero_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 520.dp).padding(24.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(SoftPillLight))
          SoftPillBar(text = "BOXSHELL", height = 22.dp, modifier = Modifier.widthIn(min = 104.dp))
        }
        SoftPillBar(text = "Veyra Team", height = 24.dp, modifier = Modifier.widthIn(min = 180.dp))
        SoftPillBar(text = "100% Local", height = 22.dp, modifier = Modifier.widthIn(min = 124.dp))
        SoftPillBar(height = 8.dp, modifier = Modifier.width(98.dp))
      }

      // Portada generada del nivel destacado
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(vertical = 20.dp)
            .clip(RoundedCornerShape(24.dp)),
      ) {
        LevelCoverArtwork(
          levelId = featuredLevel?.id,
          contentDescription = featuredLevel?.title ?: "Portada BoxShell",
        )
      }

      // Botón inferior ancho sin ripple visible al tocar
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(50))
            .background(SoftPillLight)
            .noRippleClickable(onClick = onEnterHub)
            .padding(start = 22.dp, end = 10.dp)
            .testTag("intro_continue_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Entrar",
          color = MatteCharcoal,
          fontSize = 15.sp,
          fontWeight = FontWeight.SemiBold,
        )
        Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(MatteCharcoal))
      }
    }
  }
}

/**
 * Pantalla 2 (Imagen 2, centro): Vista general con portada del nivel arriba, X para salir y tarjetas inferiores.
 */
@Composable
fun OverviewHubScreen(
  levels: List<LevelDefinition>,
  selectedIndex: Int,
  progress: SaveProgress,
  onBack: () -> Unit,
  onOpenDetail: () -> Unit,
  onOpenLevelConfig: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val completedCount = progress.records.values.count { it.completed }
  val currentLevel = levels.getOrNull(selectedIndex) ?: levels.firstOrNull()

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(MatteCharcoal)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .testTag("overview_hub_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(modifier = Modifier.fillMaxSize().widthIn(max = 540.dp)) {
      // Mitad superior oscura con portada de nivel y botón X para salir
      Box(modifier = Modifier.fillMaxWidth().weight(1.05f).padding(16.dp)) {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .clip(RoundedCornerShape(24.dp)),
        ) {
          LevelCoverArtwork(
            levelId = currentLevel?.id,
            contentDescription = currentLevel?.title ?: "Portada de nivel",
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          SoftSquircleButton(
            onClick = onBack,
            contentDescription = "Salir",
            tag = "overview_back_btn",
            visualSize = 32.dp,
            cornerRadius = 10.dp,
            color = SoftGraphite.copy(alpha = 0.88f),
            iconColor = SoftPillLight,
            showCloseIcon = true,
          )
          SoftSquircleButton(
            onClick = onOpenDetail,
            contentDescription = "Detalle",
            tag = "overview_detail_btn",
            visualSize = 32.dp,
            cornerRadius = 10.dp,
            color = SoftGraphite.copy(alpha = 0.88f),
          )
        }
      }

      // Mitad inferior en gris medio redondeado
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .weight(1f)
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(MidGraphite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .background(SoftGraphite)
              .border(1.dp, SoftBorder.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
              .noRippleClickable { onOpenLevelConfig(selectedIndex) }
              .padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SoftPillBar(
              text = "BoxShell",
              height = 20.dp,
              modifier = Modifier.widthIn(min = 86.dp),
            )
            SoftPillBar(
              text = "$completedCount/${levels.size}",
              height = 16.dp,
              modifier = Modifier.widthIn(min = 56.dp),
            )
          }

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SoftPillBar(height = 8.dp, modifier = Modifier.width(30.dp))
            SoftPillBar(height = 8.dp, modifier = Modifier.width(18.dp))
          }

          Box(
            modifier =
              Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SoftPillLight),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth().weight(1f),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OverviewPairCard(
            title = "Shell 2D",
            sub = "${levels.size} cápsulas",
            footA = "Activa",
            footB = "Local",
            onClick = { onOpenLevelConfig(selectedIndex) },
            modifier = Modifier.weight(1f).fillMaxHeight(),
          )
          OverviewPairCard(
            title = "Shell 3D",
            sub = "Óptica",
            footA = "Base",
            footB = "Lista",
            onClick = { onOpenLevelConfig(selectedIndex) },
            modifier = Modifier.weight(1f).fillMaxHeight(),
          )
        }
      }
    }
  }
}

@Composable
private fun OverviewPairCard(
  title: String,
  sub: String,
  footA: String,
  footB: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(20.dp))
        .background(SoftGraphite)
        .border(1.dp, SoftBorder.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
        .noRippleClickable(onClick = onClick)
        .padding(16.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SoftPillBar(text = title, height = 20.dp, modifier = Modifier.widthIn(min = 86.dp))
      SoftPillBar(text = sub, height = 16.dp, modifier = Modifier.widthIn(min = 68.dp))
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SoftPillBar(text = footA, height = 16.dp, modifier = Modifier.widthIn(min = 68.dp))
      SoftPillBar(text = footB, height = 16.dp, modifier = Modifier.widthIn(min = 68.dp))
    }
  }
}

/**
 * Pantalla 3 (Imagen 2, derecha): Detalle de cápsula con tarjeta recortada en L,
 * portada del nivel generada y gesto deslizar hacia abajo para cerrar.
 */
@Composable
fun CapsuleDetailScreen(
  level: LevelDefinition?,
  levelsCount: Int,
  completedCount: Int,
  onBack: () -> Unit,
  onOpenConfig: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val scope = rememberCoroutineScope()
  val offsetY = remember { Animatable(0f) }
  val dismissThresholdPx = with(density) { 120.dp.toPx() }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(MatteCharcoal)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .testTag("capsule_detail_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 540.dp)
          .offset { IntOffset(0, offsetY.value.roundToInt()) }
          .pointerInput(Unit) {
            detectVerticalDragGestures(
              onVerticalDrag = { change, dragAmount ->
                change.consume()
                val next = (offsetY.value + dragAmount).coerceAtLeast(0f)
                scope.launch { offsetY.snapTo(next) }
              },
              onDragEnd = {
                scope.launch {
                  if (offsetY.value >= dismissThresholdPx) {
                    onBack()
                    offsetY.snapTo(0f)
                  } else {
                    offsetY.animateTo(0f, animationSpec = spring())
                  }
                }
              },
              onDragCancel = {
                scope.launch { offsetY.animateTo(0f, animationSpec = spring()) }
              },
            )
          },
    ) {
      // Franja superior con tirador fino (deslizable hacia abajo para cerrar)
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(48.dp)
            .noRippleClickable(onClick = onBack),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier
              .width(44.dp)
              .height(5.dp)
              .clip(RoundedCornerShape(50))
              .background(SoftBorder),
        )
      }

      // Cuerpo gris medio
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(MidGraphite)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        // Tarjeta oscura superior con recorte en L inferior izquierdo y portada del nivel
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .clip(
                  steppedBottomLeftCutoutShape(
                    density = density,
                    cutoutWidthFraction = 0.34f,
                    cutoutHeight = 82.dp,
                    cornerRadius = 24.dp,
                  ),
                )
                .background(MatteCharcoal),
            contentAlignment = Alignment.Center,
          ) {
            LevelCoverArtwork(
              levelId = level?.id,
              contentDescription = level?.title ?: "Portada de cápsula",
            )
          }

          // Píldoras ubicadas exactamente en el escalón izquierdo recortado
          Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SoftPillBar(
              text = level?.order?.let { "#0$it" } ?: "#01",
              height = 20.dp,
              modifier = Modifier.widthIn(min = 64.dp),
            )
            SoftPillBar(
              text = "Abrir",
              height = 28.dp,
              modifier = Modifier.widthIn(min = 84.dp),
              onClick = onOpenConfig,
            )
          }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Dos columnas de 4 píldoras sin cortes de texto
        val leftLabels = listOf("Núcleo", "Cápsula", "Hechos", "Guardado")
        val rightValues =
          listOf(
            level?.title ?: "Primera Cápsula",
            "#0${level?.order ?: 1}",
            "$completedCount / $levelsCount",
            "Local",
          )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            leftLabels.forEach { lbl ->
              SoftPillBar(text = lbl, height = 22.dp, modifier = Modifier.widthIn(min = 84.dp))
            }
          }
          Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.End,
          ) {
            rightValues.forEach { valStr ->
              SoftPillBar(text = valStr, height = 22.dp, modifier = Modifier.widthIn(min = 104.dp))
            }
          }
        }
      }
    }
  }
}
