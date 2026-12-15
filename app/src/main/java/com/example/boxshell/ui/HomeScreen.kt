package com.example.boxshell.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.boxshell.core.LevelDefinition
import com.example.boxshell.core.SaveProgress
import com.example.boxshell.shells.ShellRegistry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  levels: List<LevelDefinition>,
  progress: SaveProgress,
  showArchitectureSheet: Boolean,
  onContinueClick: () -> Unit,
  onSelectLevel: (LevelDefinition) -> Unit,
  onToggleArchitectureSheet: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val completedCount = progress.records.values.count { it.completed }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors =
              listOf(
                MaterialTheme.colorScheme.surfaceContainerLowest,
                MaterialTheme.colorScheme.background,
              ),
          ),
        )
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        // Cabecera con el logo de BoxShell y branding de Veyra Team
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(24.dp))
              .background(MaterialTheme.colorScheme.surfaceContainerLow)
              .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
              .padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Image(
            painter = painterResource(R.drawable.boxshell_logo),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Crop,
            modifier =
              Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
          )

          Spacer(modifier = Modifier.width(16.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.app_name).uppercase(),
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "${stringResource(R.string.studio_name)} · ${stringResource(R.string.tagline_offline)}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = stringResource(R.string.home_progress_label, completedCount, levels.size),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Button(
            onClick = onContinueClick,
            modifier = Modifier.weight(1f).height(52.dp).testTag("continue_button"),
            shape = RoundedCornerShape(16.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
          ) {
            Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.home_play_continue),
              style = MaterialTheme.typography.titleMedium,
            )
          }

          OutlinedButton(
            onClick = { onToggleArchitectureSheet(true) },
            modifier = Modifier.height(52.dp).testTag("architecture_button"),
            shape = RoundedCornerShape(16.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Layers,
              contentDescription = stringResource(R.string.home_shell_architecture),
              tint = MaterialTheme.colorScheme.secondary,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Shells",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = stringResource(R.string.home_levels_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      items(levels, key = { it.id }) { level ->
        val record = progress.records[level.id]
        val isRecommended = level.order == progress.unlockedOrder
        LevelListCard(
          level = level,
          isCompleted = record?.completed == true,
          bestMoves = record?.bestMoves,
          isRecommended = isRecommended,
          onClick = { onSelectLevel(level) },
        )
      }
    }

    if (showArchitectureSheet) {
      ModalBottomSheet(
        onDismissRequest = { onToggleArchitectureSheet(false) },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.home_shell_architecture),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              "Núcleo local en Kotlin (assets/levels/*.json + filesDir/boxshell_progress.json) desacoplado de los módulos visuales Shell:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          ShellRegistry.allModules().forEach { module ->
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(16.dp))
                  .background(MaterialTheme.colorScheme.surfaceContainer)
                  .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                  .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = module.badgeLabel,
                  style = MaterialTheme.typography.labelLarge,
                  color =
                    if (module.isImplemented) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = module.summary,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Surface(
                color =
                  if (module.isImplemented) MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                  else MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = if (module.isImplemented) "ACTIVO" else "BASE LISTA",
                  style = MaterialTheme.typography.labelMedium,
                  color =
                    if (module.isImplemented) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}

@Composable
private fun LevelListCard(
  level: LevelDefinition,
  isCompleted: Boolean,
  bestMoves: Int?,
  isRecommended: Boolean,
  onClick: () -> Unit,
) {
  val borderColor =
    when {
      isRecommended -> MaterialTheme.colorScheme.secondary
      isCompleted -> MaterialTheme.colorScheme.outline
      else -> MaterialTheme.colorScheme.outline
    }

  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(MaterialTheme.colorScheme.surfaceContainer)
        .border(if (isRecommended) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(20.dp))
        .clickable(onClick = onClick)
        .padding(16.dp)
        .testTag("level_card_${level.id}"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.surfaceContainerHigh),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = level.order.toString().padStart(2, '0'),
        style = MaterialTheme.typography.labelLarge,
        color =
          if (isCompleted) MaterialTheme.colorScheme.secondary
          else MaterialTheme.colorScheme.primary,
      )
    }

    Spacer(modifier = Modifier.width(14.dp))

    Column(modifier = Modifier.weight(1f)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = level.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (level.ruleBreak != null) {
          Icon(
            imageVector = Icons.Outlined.Bolt,
            contentDescription = "Contiene regla mutable",
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(16.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = level.subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (bestMoves != null) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = stringResource(R.string.hud_best, bestMoves),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.secondary,
        )
      }
    }

    Spacer(modifier = Modifier.width(8.dp))

    if (isCompleted) {
      Icon(
        imageVector = Icons.Filled.CheckCircle,
        contentDescription = "Completado",
        tint = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(22.dp),
      )
    } else {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}
