package com.example.boxshell.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.boxshell.core.LevelDefinition
import com.example.boxshell.core.LevelSnapshot
import com.example.boxshell.core.MoveDirection
import com.example.boxshell.shells.ShellRegistry
import com.example.ui.theme.MatteCharcoal
import com.example.ui.theme.MidGraphite
import com.example.ui.theme.SoftPillLight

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

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(MidGraphite)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 540.dp)
          .padding(horizontal = 20.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Cabecera suave estilo BoxShell
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        SoftSquircleButton(
          onClick = onBack,
          contentDescription = stringResource(R.string.hud_back),
          tag = "back_to_home_button",
          visualSize = 30.dp,
          cornerRadius = 9.dp,
          showCloseIcon = true,
        )

        SoftPillBar(
          text = "${level.order.toString().padStart(2, '0')} · ${level.title}",
          height = 28.dp,
          color = MatteCharcoal,
          textColor = SoftPillLight,
        )

        SoftPillBar(
          text = "${snapshot.moveCount}",
          height = 28.dp,
          color = SoftPillLight,
          textColor = MatteCharcoal,
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Contenedor Shell principal
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        shellModule.RenderViewport(
          level = level,
          snapshot = snapshot,
          ruleBreakEffectKey = ruleBreakEffectKey,
          onDirectionInput = onMove,
          modifier = Modifier.widthIn(max = 400.dp),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Controles suaves redondeados (Deshacer / Reiniciar)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(50))
              .background(if (canUndo) SoftPillLight else SoftPillLight.copy(alpha = 0.45f))
              .noRippleClickable(enabled = canUndo, onClick = onUndo)
              .testTag("undo_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text =
              if (historyDepth > 0) "${stringResource(R.string.hud_undo)} ($historyDepth)"
              else stringResource(R.string.hud_undo),
            color = MatteCharcoal,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }

        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(50))
              .background(MatteCharcoal)
              .noRippleClickable(onClick = onReset)
              .testTag("reset_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.hud_reset),
            color = SoftPillLight,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      TouchDPad(onDirection = onMove)
    }

    AnimatedVisibility(
      visible = isLevelCompleted,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(MatteCharcoal.copy(alpha = 0.86f))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          modifier =
            Modifier
              .widthIn(max = 360.dp)
              .fillMaxWidth()
              .clip(RoundedCornerShape(28.dp))
              .background(MatteCharcoal)
              .padding(24.dp)
              .testTag("level_complete_dialog"),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.level_complete_title),
            style = MaterialTheme.typography.headlineSmall,
            color = SoftPillLight,
          )
          Text(
            text = stringResource(R.string.level_complete_moves, snapshot.moveCount),
            style = MaterialTheme.typography.bodyMedium,
            color = SoftPillLight.copy(alpha = 0.8f),
          )
          Spacer(modifier = Modifier.height(4.dp))
          if (hasNextLevel) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .clip(RoundedCornerShape(50))
                  .background(SoftPillLight)
                  .noRippleClickable(onClick = onNextLevel)
                  .testTag("next_level_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(R.string.level_next),
                color = MatteCharcoal,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(50))
                .background(MidGraphite)
                .noRippleClickable(onClick = onBack),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.level_to_menu),
              color = SoftPillLight,
              fontWeight = FontWeight.SemiBold,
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
    verticalArrangement = Arrangement.spacedBy(8.dp),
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
  Box(
    modifier =
      Modifier
        .size(54.dp)
        .clip(CircleShape)
        .background(MatteCharcoal)
        .noRippleClickable(onClick = onClick)
        .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = SoftPillLight,
      modifier = Modifier.size(26.dp),
    )
  }
}
