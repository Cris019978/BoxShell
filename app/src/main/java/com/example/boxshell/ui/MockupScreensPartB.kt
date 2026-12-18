package com.example.boxshell.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.boxshell.core.LevelDefinition
import com.example.boxshell.core.SaveProgress
import com.example.ui.theme.MatteCharcoal
import com.example.ui.theme.MidGraphite
import com.example.ui.theme.SoftPillLight

/**
 * Pantalla 4 (Imagen 1, izquierda): Hub principal redondeado de BoxShell sin recuadros al tocar.
 */
@Composable
fun MainHubScreen(
  levels: List<LevelDefinition>,
  selectedIndex: Int,
  selectedCategoryIndex: Int,
  progress: SaveProgress,
  onSelectCategory: (Int) -> Unit,
  onOpenIntro: () -> Unit,
  onOpenOverview: () -> Unit,
  onOpenDetail: () -> Unit,
  onOpenConfig: () -> Unit,
  onPlayCurrent: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val currentLevel = levels.getOrNull(selectedIndex) ?: levels.firstOrNull()
  val completedCount = progress.records.values.count { it.completed }
  val categories = listOf("2D", "3D", "Óptica", "Todo")

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(MidGraphite)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .testTag("main_hub_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 540.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        SoftSquircleButton(
          onClick = onOpenOverview,
          contentDescription = "Vista general",
          tag = "hub_top_left_btn",
          visualSize = 30.dp,
          cornerRadius = 9.dp,
        )

        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(22.dp))
              .background(MatteCharcoal)
              .noRippleClickable(onClick = onOpenConfig)
              .padding(horizontal = 20.dp, vertical = 22.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SoftPillBar(text = "BOXSHELL", height = 20.dp, modifier = Modifier.widthIn(min = 88.dp))
          SoftPillBar(
            text = "Veyra Team · $completedCount/${levels.size}",
            height = 22.dp,
            modifier = Modifier.widthIn(min = 172.dp),
          )
          SoftPillBar(text = "Sin conexión", height = 22.dp, modifier = Modifier.widthIn(min = 114.dp))
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          categories.forEachIndexed { idx, label ->
            val selected = idx == selectedCategoryIndex
            SoftPillBar(
              text = label,
              height = 24.dp,
              color = if (selected) SoftPillLight else SoftPillLight.copy(alpha = 0.72f),
              modifier = Modifier.weight(1f),
              onClick = { onSelectCategory(idx) },
            )
          }
        }

        Box(
          modifier = Modifier.fillMaxWidth().weight(1f),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier
                .widthIn(max = 310.dp)
                .fillMaxWidth(0.86f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(MatteCharcoal)
                .noRippleClickable(onClick = onOpenConfig)
                .padding(start = 20.dp, end = 22.dp, top = 20.dp),
          ) {
            Box(
              modifier =
                Modifier
                  .size(24.dp)
                  .clip(CircleShape)
                  .background(SoftPillLight)
                  .align(Alignment.TopStart),
            )

            Column(
              modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 22.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              SoftPillBar(
                text = currentLevel?.title ?: "Primera Cápsula",
                height = 20.dp,
                modifier = Modifier.widthIn(min = 136.dp),
              )
              SoftPillBar(
                text = "Nivel ${currentLevel?.order ?: 1}",
                height = 20.dp,
                modifier = Modifier.widthIn(min = 76.dp),
              )
            }

            Box(
              modifier =
                Modifier
                  .align(Alignment.BottomEnd)
                  .width(38.dp)
                  .height(64.dp)
                  .clip(RoundedCornerShape(topStart = 19.dp, topEnd = 19.dp))
                  .background(SoftPillLight),
              contentAlignment = Alignment.TopCenter,
            ) {
              Box(
                modifier =
                  Modifier
                    .padding(top = 6.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(MatteCharcoal)
                    .border(2.dp, SoftPillLight, CircleShape),
              )
            }
          }
        }
      }

      Box(
        modifier = Modifier.fillMaxWidth().height(76.dp),
        contentAlignment = Alignment.BottomCenter,
      ) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(66.dp)
              .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
              .background(MatteCharcoal)
              .padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SoftCircleButton(onClick = onOpenIntro, tag = "dock_intro_btn", visualSize = 22.dp)
            SoftCircleButton(onClick = onOpenOverview, tag = "dock_overview_btn", visualSize = 22.dp)
          }

          Spacer(modifier = Modifier.width(76.dp))

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SoftCircleButton(onClick = onOpenDetail, tag = "dock_detail_btn", visualSize = 22.dp)
            SoftCircleButton(onClick = onOpenConfig, tag = "dock_config_btn", visualSize = 22.dp)
          }
        }

        Box(
          modifier =
            Modifier
              .offset(y = (-24).dp)
              .size(62.dp)
              .clip(CircleShape)
              .background(SoftPillLight)
              .noRippleClickable(onClick = onPlayCurrent)
              .testTag("dock_play_btn"),
        )
      }
    }
  }
}

/**
 * Pantalla 5 (Imagen 1, derecha): Selector de módulo y nivel con X para salir y sin recuadros al tocar.
 */
@Composable
fun LevelConfigScreen(
  levels: List<LevelDefinition>,
  selectedIndex: Int,
  selectedShellSlot: Int,
  onSelectShellSlot: (Int) -> Unit,
  onSelectLevelIndex: (Int) -> Unit,
  onBack: () -> Unit,
  onOpenDetail: () -> Unit,
  onStartPlay: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val currentLevel = levels.getOrNull(selectedIndex) ?: levels.firstOrNull()
  val shellSlots = listOf("2D", "3D", "Óptica")

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(MidGraphite)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .testTag("level_config_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 540.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Cabecera oscura con recorte escalonado en esquina inferior izquierda
      Box(modifier = Modifier.fillMaxWidth().weight(0.92f)) {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .clip(
                steppedBottomLeftCutoutShape(
                  density = density,
                  cutoutWidthFraction = 0.28f,
                  cutoutHeight = 82.dp,
                  cornerRadius = 24.dp,
                ),
              )
              .background(MatteCharcoal)
              .padding(20.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              SoftSquircleButton(
                onClick = onBack,
                contentDescription = "Salir",
                tag = "config_back_btn",
                visualSize = 30.dp,
                cornerRadius = 9.dp,
                showCloseIcon = true,
              )
              SoftSquircleButton(
                onClick = onOpenDetail,
                contentDescription = "Detalle",
                tag = "config_detail_btn",
                visualSize = 30.dp,
                cornerRadius = 9.dp,
              )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              SoftPillBar(
                text = currentLevel?.title ?: "Cápsula",
                height = 22.dp,
                modifier = Modifier.widthIn(min = 156.dp),
              )
              SoftPillBar(
                text = "Modo ${shellSlots.getOrElse(selectedShellSlot) { "2D" }}",
                height = 18.dp,
                modifier = Modifier.widthIn(min = 90.dp),
              )
            }
          }
        }

        Column(
          modifier = Modifier.align(Alignment.BottomStart).padding(start = 20.dp, bottom = 10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SoftPillBar(
            text = currentLevel?.order?.let { "0$it" } ?: "01",
            height = 16.dp,
            modifier = Modifier.widthIn(min = 42.dp),
          )
          SoftPillBar(
            text = shellSlots.getOrElse(selectedShellSlot) { "2D" },
            height = 20.dp,
            modifier = Modifier.widthIn(min = 56.dp),
          )
        }
      }

      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .weight(1.25f)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SoftPillBar(text = "Regla", height = 18.dp, modifier = Modifier.widthIn(min = 86.dp))
          SoftPillBar(
            text = currentLevel?.baseRuleDescription ?: "Lleva el núcleo al puerto.",
            height = 18.dp,
            modifier = Modifier.fillMaxWidth(),
          )
          SoftPillBar(
            text = currentLevel?.subtitle ?: "Contenedor Shell",
            height = 18.dp,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SoftPillBar(text = "Shell", height = 18.dp, modifier = Modifier.widthIn(min = 82.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            shellSlots.forEachIndexed { idx, label ->
              val isSelected = idx == selectedShellSlot
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .height(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MatteCharcoal)
                    .then(
                      if (isSelected) {
                        Modifier.border(1.5.dp, SoftPillLight, RoundedCornerShape(14.dp))
                      } else {
                        Modifier
                      },
                    )
                    .noRippleClickable { onSelectShellSlot(idx) }
                    .testTag("shell_slot_$idx"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = label,
                  color = if (isSelected) SoftPillLight else SoftPillLight.copy(alpha = 0.55f),
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SoftPillBar(text = "Niveles", height = 18.dp, modifier = Modifier.widthIn(min = 68.dp))
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            val totalSlots = maxOf(6, levels.size)
            for (i in 0 until totalSlots) {
              val exists = i < levels.size
              val isPicked = i == selectedIndex
              Box(
                modifier =
                  Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (exists) MatteCharcoal else MatteCharcoal.copy(alpha = 0.5f))
                    .then(
                      if (isPicked) {
                        Modifier.border(1.5.dp, SoftPillLight, RoundedCornerShape(12.dp))
                      } else {
                        Modifier
                      },
                    )
                    .noRippleClickable(enabled = exists) { onSelectLevelIndex(i) }
                    .testTag("level_square_$i"),
                contentAlignment = Alignment.Center,
              ) {
                if (exists) {
                  Text(
                    text = "${levels[i].order}",
                    color = SoftPillLight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(SoftPillLight)
                .noRippleClickable(onClick = onBack)
                .testTag("config_circle_back_btn"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Salir",
              tint = MatteCharcoal,
              modifier = Modifier.size(22.dp),
            )
          }

          Box(
            modifier =
              Modifier
                .weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(50))
                .background(SoftPillLight)
                .noRippleClickable(onClick = onStartPlay)
                .testTag("config_play_pill_btn"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "Jugar",
              color = MatteCharcoal,
              fontSize = 15.sp,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    }
  }
}
