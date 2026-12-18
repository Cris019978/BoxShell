package com.example.boxshell.ui.hybrid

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.boxshell.data.BoxShellSettings
import com.example.boxshell.ui.components.CapsuleBadge
import com.example.boxshell.ui.components.KaTopBar
import com.example.boxshell.ui.components.SecondaryCapsuleButton
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.PureBlack
import com.example.ui.theme.RuleBreakCrimson
import com.example.ui.theme.SubtleBorder

/**
 * Ajustes básicos 100% locales: audio, vibración y gestión de progreso en el dispositivo.
 */
@Composable
fun SettingsScreen(
  settings: BoxShellSettings,
  completedCount: Int,
  totalLevels: Int,
  onToggleAudio: (Boolean) -> Unit,
  onToggleVibration: (Boolean) -> Unit,
  onResetProgress: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var confirmReset by remember { mutableStateOf(false) }
  var resetDone by remember { mutableStateOf(false) }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(PureBlack)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .testTag("settings_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 520.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      KaTopBar(
        title = stringResource(R.string.settings_title),
        onBackClick = onBack,
      )

      Spacer(modifier = Modifier.height(4.dp))

      // Audio
      SettingToggleCard(
        title = stringResource(R.string.settings_audio),
        subtitle = stringResource(R.string.settings_audio_desc),
        checked = settings.audioEnabled,
        onCheckedChange = onToggleAudio,
        tag = "settings_audio_switch",
      )

      // Vibración
      SettingToggleCard(
        title = stringResource(R.string.settings_vibration),
        subtitle = stringResource(R.string.settings_vibration_desc),
        checked = settings.vibrationEnabled,
        onCheckedChange = onToggleVibration,
        tag = "settings_vibration_switch",
      )

      // Datos locales
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CarbonSurface)
            .border(1.dp, SubtleBorder, RoundedCornerShape(24.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.settings_local_data),
            style = MaterialTheme.typography.titleMedium,
            color = CrispWhite,
          )
          CapsuleBadge(
            text = stringResource(R.string.levels_progress_format, completedCount, totalLevels),
          )
        }
        Text(
          text = stringResource(R.string.settings_local_data_desc),
          style = MaterialTheme.typography.bodyMedium,
          color = MutedSteel,
        )

        if (resetDone) {
          CapsuleBadge(
            text = stringResource(R.string.settings_reset_done),
            contentColor = CrispWhite,
          )
        }

        if (!confirmReset) {
          SecondaryCapsuleButton(
            text = stringResource(R.string.settings_reset_button),
            onClick = {
              resetDone = false
              confirmReset = true
            },
            tag = "settings_reset_btn",
            contentColor = RuleBreakCrimson,
            borderColor = RuleBreakCrimson.copy(alpha = 0.55f),
          )
        } else {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            SecondaryCapsuleButton(
              text = stringResource(R.string.settings_reset_cancel),
              onClick = { confirmReset = false },
              tag = "settings_reset_cancel_btn",
              modifier = Modifier.weight(1f),
            )
            SecondaryCapsuleButton(
              text = stringResource(R.string.settings_reset_confirm),
              onClick = {
                onResetProgress()
                confirmReset = false
                resetDone = true
              },
              tag = "settings_reset_confirm_btn",
              contentColor = RuleBreakCrimson,
              borderColor = RuleBreakCrimson,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Información del motor híbrido y estudio
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CarbonSurface)
            .border(1.dp, SubtleBorder, RoundedCornerShape(24.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(R.string.settings_engine_bridge),
          style = MaterialTheme.typography.titleMedium,
          color = CrispWhite,
        )
        Text(
          text = stringResource(R.string.settings_engine_bridge_desc),
          style = MaterialTheme.typography.bodyMedium,
          color = MutedSteel,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          CapsuleBadge(text = stringResource(R.string.studio_name))
          CapsuleBadge(text = stringResource(R.string.tagline_offline))
        }
      }
    }
  }
}

@Composable
private fun SettingToggleCard(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  tag: String,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(CarbonSurface)
        .border(1.dp, SubtleBorder, RoundedCornerShape(24.dp))
        .padding(horizontal = 20.dp, vertical = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(
      modifier = Modifier.weight(1f).padding(end = 16.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = CrispWhite,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MutedSteel,
      )
    }

    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(tag),
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = PureBlack,
          checkedTrackColor = CrispWhite,
          checkedBorderColor = CrispWhite,
          uncheckedThumbColor = MutedSteel,
          uncheckedTrackColor = ElevatedCarbon,
          uncheckedBorderColor = SubtleBorder,
        ),
    )
  }
}
