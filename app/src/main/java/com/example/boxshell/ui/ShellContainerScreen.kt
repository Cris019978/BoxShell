package com.example.boxshell.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.boxshell.core.LevelDefinition
import com.example.boxshell.core.LevelSnapshot
import com.example.boxshell.core.MoveDirection
import com.example.boxshell.shells.ShellRegistry

@Composable
fun ShellContainerScreen(
  level: LevelDefinition,
  snapshot: LevelSnapshot,
  canUndo: Boolean,
  historyDepth: Int,
  isLevelCompleted: Boolean,
  hasNextLevel: Boolean,
  ruleBreakEffectKey: Int,
  onMove: (MoveDirection) -> Unit,
  onUndo: () -> Unit,
  onReset: () -> Unit,
  onNextLevel: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val shellModule = ShellRegistry.resolve(level.shellMode)

  val ruleBorderColor by
    animateColorAsState(
      targetValue =
        if (snapshot.isRuleBroken) MaterialTheme.colorScheme.tertiary
        else MaterialTheme.colorScheme.outline,
      label = "rule_border",
    )

  val ruleText =
    if (snapshot.isRuleBroken && level.ruleBreak != null) {
      level.ruleBreak.description
    } else {
      level.baseRuleDescription
    }

  val ruleBadge =
    if (snapshot.isRuleBroken && level.ruleBreak != null) {
      level.ruleBreak.headline
    } else {
      stringResource(R.string.rule_normal_badge)
    }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 560.dp)
          .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Barra superior del Shell
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.size(48.dp).testTag("back_to_home_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.hud_back),
            tint = MaterialTheme.colorScheme.onBackground,
          )
        }

        Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
          Text(
            text = "${level.order.toString().padStart(2, '0')} · ${level.title}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = shellModule.badgeLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
          )
        }

        Surface(
          color = MaterialTheme.colorScheme.surfaceContainer,
          shape = RoundedCornerShape(12.dp),
        ) {
          Text(
            text = stringResource(R.string.hud_moves, snapshot.moveCount),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Indicador de regla activa / fractura de regla
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
              if (snapshot.isRuleBroken) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
              else MaterialTheme.colorScheme.surfaceContainerLow,
            )
            .border(1.dp, ruleBorderColor, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("rule_status_banner"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.Bolt,
          contentDescription = null,
          tint =
            if (snapshot.isRuleBroken) MaterialTheme.colorScheme.tertiary
            else MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = ruleBadge,
            style = MaterialTheme.typography.labelLarge,
            color =
              if (snapshot.isRuleBroken) MaterialTheme.colorScheme.tertiary
              else MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = ruleText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Contenedor Shell principal (reemplazable entre 2D, 3D e ilusiones ópticas)
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        shellModule.RenderViewport(
          level = level,
          snapshot = snapshot,
          ruleBreakEffectKey = ruleBreakEffectKey,
          onDirectionInput = onMove,
          modifier = Modifier.widthIn(max = 420.dp),
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Controles de historial (Undo / Reset) y D-Pad táctil
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onUndo,
          enabled = canUndo,
          modifier = Modifier.weight(1f).height(48.dp).testTag("undo_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(imageVector = Icons.AutoMirrored.Filled.Undo, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text =
              if (historyDepth > 0) "${stringResource(R.string.hud_undo)} ($historyDepth)"
              else stringResource(R.string.hud_undo),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        OutlinedButton(
          onClick = onReset,
          modifier = Modifier.weight(1f).height(48.dp).testTag("reset_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(imageVector = Icons.Filled.Refresh, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.hud_reset),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      TouchDPad(onDirection = onMove)

      Spacer(modifier = Modifier.height(4.dp))
    }

    // Superposición de victoria
    AnimatedVisibility(
      visible = isLevelCompleted,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.84f))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          modifier =
            Modifier
              .widthIn(max = 380.dp)
              .fillMaxWidth()
              .clip(RoundedCornerShape(24.dp))
              .background(MaterialTheme.colorScheme.surfaceContainerLow)
              .border(1.5.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(24.dp))
              .padding(24.dp)
              .testTag("level_complete_dialog"),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.level_complete_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = stringResource(R.string.level_complete_moves, snapshot.moveCount),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(4.dp))
          if (hasNextLevel) {
            Button(
              onClick = onNextLevel,
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("next_level_button"),
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.secondary,
                  contentColor = MaterialTheme.colorScheme.onSecondary,
                ),
            ) {
              Text(
                text = stringResource(R.string.level_next),
                style = MaterialTheme.typography.titleMedium,
              )
            }
          }
          OutlinedButton(
            onClick = onReset,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
          ) {
            Text(
              text = stringResource(R.string.level_replay),
              style = MaterialTheme.typography.labelLarge,
            )
          }
          OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
          ) {
            Text(
              text = stringResource(R.string.level_to_menu),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TouchDPad(
  onDirection: (MoveDirection) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    DPadKey(
      icon = Icons.Filled.KeyboardArrowUp,
      contentDescription = stringResource(R.string.dpad_up),
      tag = "dpad_up",
      onClick = { onDirection(MoveDirection.UP) },
    )
    Row(
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      DPadKey(
        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
        contentDescription = stringResource(R.string.dpad_left),
        tag = "dpad_left",
        onClick = { onDirection(MoveDirection.LEFT) },
      )
      DPadKey(
        icon = Icons.Filled.KeyboardArrowDown,
        contentDescription = stringResource(R.string.dpad_down),
        tag = "dpad_down",
        onClick = { onDirection(MoveDirection.DOWN) },
      )
      DPadKey(
        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = stringResource(R.string.dpad_right),
        tag = "dpad_right",
        onClick = { onDirection(MoveDirection.RIGHT) },
      )
    }
  }
}

@Composable
private fun DPadKey(
  icon: ImageVector,
  contentDescription: String,
  tag: String,
  onClick: () -> Unit,
) {
  FilledTonalIconButton(
    onClick = onClick,
    modifier = Modifier.size(56.dp).testTag(tag),
    shape = RoundedCornerShape(16.dp),
    colors =
      IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
      ),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      modifier = Modifier.size(28.dp),
    )
  }
}
