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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.boxshell.data.GameMode
import com.example.boxshell.ui.components.CapsuleBadge
import com.example.boxshell.ui.components.FlatGeometricEmblem
import com.example.boxshell.ui.components.KaTopBar
import com.example.boxshell.ui.components.ModeSelectorPillRow
import com.example.boxshell.ui.components.PrimaryCapsuleButton
import com.example.boxshell.ui.components.SecondaryCapsuleButton
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.PureBlack
import com.example.ui.theme.SubtleBorder

/**
 * Portada principal en Jetpack Compose (modo oscuro puro `#000000`).
 * Emblema geométrico plano + badges en cápsula + selector de modos + botón Entrar.
 */
@Composable
fun HomeScreen(
  selectedMode: GameMode,
  completedCount: Int,
  totalLevels: Int,
  onSelectMode: (GameMode) -> Unit,
  onEnterClick: () -> Unit,
  onOpenLevelsClick: () -> Unit,
  onOpenSettingsClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(PureBlack)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .testTag("home_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 520.dp)
          .padding(horizontal = 24.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Barra superior con monograma KA y acceso a ajustes
      KaTopBar(onSettingsClick = onOpenSettingsClick)

      // Sección central: badges, emblema plano y título
      Column(
        modifier = Modifier.fillMaxWidth().weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          CapsuleBadge(
            text = stringResource(R.string.tagline_offline),
            leadingDotColor = CrispWhite,
            contentColor = CrispWhite,
          )
          CapsuleBadge(
            text = stringResource(R.string.studio_name),
          )
        }

        Spacer(modifier = Modifier.height(34.dp))

        // Contenedor sutil en carbón alrededor del emblema geométrico plano
        Box(
          modifier =
            Modifier
              .clip(RoundedCornerShape(36.dp))
              .background(CarbonSurface)
              .border(1.dp, SubtleBorder, RoundedCornerShape(36.dp))
              .padding(28.dp),
          contentAlignment = Alignment.Center,
        ) {
          FlatGeometricEmblem(size = 196.dp)
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.displaySmall,
          color = CrispWhite,
          fontSize = 38.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = (-1).sp,
        )

        Spacer(modifier = Modifier.height(10.dp))

        CapsuleBadge(
          text = stringResource(R.string.levels_progress_format, completedCount, totalLevels),
          containerColor = CarbonSurface,
          contentColor = MutedSteel,
        )
      }

      // Controles inferiores: selector de modos en cápsula + botón principal Entrar
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ModeSelectorPillRow(
          selectedMode = selectedMode,
          onSelectMode = onSelectMode,
        )

        Spacer(modifier = Modifier.height(2.dp))

        PrimaryCapsuleButton(
          text = stringResource(R.string.home_enter_cta),
          onClick = onEnterClick,
          tag = "home_enter_button",
        )

        SecondaryCapsuleButton(
          text = stringResource(R.string.home_levels_cta),
          onClick = onOpenLevelsClick,
          tag = "home_levels_button",
        )
      }
    }
  }
}
