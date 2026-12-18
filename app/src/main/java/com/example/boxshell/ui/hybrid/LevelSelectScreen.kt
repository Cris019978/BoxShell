package com.example.boxshell.ui.hybrid

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.boxshell.data.LevelCatalogItem
import com.example.boxshell.ui.components.CapsuleBadge
import com.example.boxshell.ui.components.KaTopBar
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CompletedTint
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DisabledInk
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.PureBlack
import com.example.ui.theme.StrongBorder
import com.example.ui.theme.SubtleBorder

/**
 * Selector de niveles escalable a 50+ cápsulas con filtros por modo y estado local.
 */
@Composable
fun LevelSelectScreen(
  levels: List<LevelCatalogItem>,
  activeFilter: GameMode?,
  onSelectFilter: (GameMode?) -> Unit,
  onSelectLevel: (LevelCatalogItem) -> Unit,
  onBack: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val completedCount = levels.count { it.isCompleted }
  val filtered = if (activeFilter == null) levels else levels.filter { it.mode == activeFilter }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(PureBlack)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .testTag("level_select_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 680.dp)
          .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      KaTopBar(
        title = stringResource(R.string.levels_title),
        onBackClick = onBack,
        onSettingsClick = onOpenSettings,
      )

      // Barra compacta de progreso en cápsula
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        CapsuleBadge(
          text = stringResource(R.string.levels_progress_format, completedCount, levels.size),
          leadingDotColor = CrispWhite,
          contentColor = CrispWhite,
        )
        CapsuleBadge(
          text = stringResource(R.string.tagline_offline),
        )
      }

      // Filtro por modo en cápsulas
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterPill(
          label = stringResource(R.string.levels_filter_all),
          selected = activeFilter == null,
          tag = "filter_all",
          onClick = { onSelectFilter(null) },
        )
        GameMode.entries.forEach { mode ->
          FilterPill(
            label = mode.label,
            selected = activeFilter == mode,
            tag = "filter_${mode.name.lowercase()}",
            onClick = { onSelectFilter(mode) },
          )
        }
      }

      // Cuadrícula adaptable para 50+ niveles
      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        modifier = Modifier.fillMaxSize().weight(1f),
        contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(items = filtered, key = { it.id }) { item ->
          LevelGridCard(
            item = item,
            onClick = { onSelectLevel(item) },
          )
        }
      }
    }
  }
}

@Composable
private fun FilterPill(
  label: String,
  selected: Boolean,
  tag: String,
  onClick: () -> Unit,
) {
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
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 10.dp)
        .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = if (selected) PureBlack else MutedSteel,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
    )
  }
}

@Composable
private fun LevelGridCard(
  item: LevelCatalogItem,
  onClick: () -> Unit,
) {
  val bgColor =
    when {
      item.isCompleted -> CompletedTint
      item.isUnlocked -> CarbonSurface
      else -> PureBlack
    }
  val borderColor =
    when {
      item.isCompleted -> StrongBorder
      item.isUnlocked -> SubtleBorder
      else -> SubtleBorder.copy(alpha = 0.5f)
    }

  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(126.dp)
        .clip(RoundedCornerShape(22.dp))
        .background(bgColor)
        .border(1.dp, borderColor, RoundedCornerShape(22.dp))
        .clickable(enabled = item.isUnlocked, onClick = onClick)
        .padding(14.dp)
        .testTag("level_card_${item.id}"),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = item.order.toString().padStart(2, '0'),
        fontFamily = JetBrainsMonoFamily,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = if (item.isUnlocked) CrispWhite else DisabledInk,
      )

      Box(
        modifier =
          Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(
              when {
                item.isCompleted -> CrispWhite
                item.isUnlocked -> ElevatedCarbon
                else -> PureBlack
              },
            )
            .border(1.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector =
            when {
              item.isCompleted -> Icons.Rounded.Check
              item.isUnlocked -> Icons.Rounded.PlayArrow
              else -> Icons.Rounded.Lock
            },
          contentDescription = null,
          tint =
            when {
              item.isCompleted -> PureBlack
              item.isUnlocked -> CrispWhite
              else -> DisabledInk
            },
          modifier = Modifier.size(14.dp),
        )
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = item.mode.label,
        style = MaterialTheme.typography.labelMedium,
        color = if (item.isUnlocked) MutedSteel else DisabledInk,
        maxLines = 1,
      )

      val statusText =
        when {
          item.isCompleted && item.bestElapsedMs != null ->
            formatElapsed(item.bestElapsedMs)
          item.isCompleted -> stringResource(R.string.levels_status_completed)
          item.isUnlocked -> stringResource(R.string.levels_status_unlocked)
          else -> stringResource(R.string.levels_status_locked)
        }
      Text(
        text = statusText,
        style = MaterialTheme.typography.labelMedium,
        color = if (item.isCompleted) CrispWhite else if (item.isUnlocked) MutedSteel else DisabledInk,
        maxLines = 1,
      )
    }
  }
}

private fun formatElapsed(ms: Long): String {
  val totalSeconds = (ms / 1000L).coerceAtLeast(1L)
  val minutes = totalSeconds / 60L
  val seconds = totalSeconds % 60L
  return if (minutes > 0) "${minutes}m ${seconds.toString().padStart(2, '0')}s"
  else "${seconds}s"
}
