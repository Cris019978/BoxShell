package com.example.boxshell.shells

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.boxshell.core.ActiveRule
import com.example.boxshell.core.LevelDefinition
import com.example.boxshell.core.LevelSnapshot
import com.example.boxshell.core.MoveDirection
import com.example.boxshell.core.ShellMode
import com.example.boxshell.core.TileType
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Módulo Shell 2D básico con soporte táctil (gestos swipe), animación fluida de entidades
 * y efecto visual de fractura cuando una regla cambia a mitad del puzzle.
 */
object Shell2DModule : PuzzleShellModule {
  override val mode: ShellMode = ShellMode.MODE_2D
  override val badgeLabel: String = "SHELL 2D"
  override val summary: String =
    "Grilla táctica 2D con empuje de núcleos, gestos táctiles y soporte para reglas dinámicas."
  override val isImplemented: Boolean = true

  @Composable
  override fun RenderViewport(
    level: LevelDefinition,
    snapshot: LevelSnapshot,
    ruleBreakEffectKey: Int,
    onDirectionInput: (MoveDirection) -> Unit,
    modifier: Modifier,
  ) {
    val glitchFlash = remember { Animatable(0f) }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(ruleBreakEffectKey) {
      if (ruleBreakEffectKey > 0) {
        glitchFlash.snapTo(1f)
        shakeOffset.snapTo(14f)
        shakeOffset.animateTo(
          targetValue = 0f,
          animationSpec = spring(dampingRatio = 0.25f, stiffness = 700f),
        )
        glitchFlash.animateTo(
          targetValue = 0f,
          animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        )
      }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "shell2d_pulse")
    val pulse by
      infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec =
          infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
          ),
        label = "pulse_alpha",
      )

    val animatedPlayerX by
      animateFloatAsState(
        targetValue = snapshot.player.x.toFloat(),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 620f),
        label = "player_x",
      )
    val animatedPlayerY by
      animateFloatAsState(
        targetValue = snapshot.player.y.toFloat(),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 620f),
        label = "player_y",
      )

    val aspectRatio =
      if (level.height > 0) level.width.toFloat() / level.height.toFloat() else 1f

    val borderColor =
      if (snapshot.isRuleBroken) MaterialTheme.colorScheme.tertiary
      else MaterialTheme.colorScheme.outline

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLowest

    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }
    var dragConsumed by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
      modifier =
        modifier
          .fillMaxWidth()
          .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
          .testTag("shell_2d_viewport"),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(20.dp))
            .background(surfaceColor)
            .border(
              width = if (snapshot.isRuleBroken) 2.dp else 1.dp,
              color = borderColor,
              shape = RoundedCornerShape(20.dp),
            )
            .pointerInput(level.id, snapshot.moveCount, snapshot.isRuleBroken) {
              detectDragGestures(
                onDragStart = {
                  dragAccumX = 0f
                  dragAccumY = 0f
                  dragConsumed = 0f
                },
                onDrag = { change, dragAmount ->
                  change.consume()
                  if (dragConsumed > 0f) return@detectDragGestures
                  dragAccumX += dragAmount.x
                  dragAccumY += dragAmount.y
                  val threshold = 44f
                  if (abs(dragAccumX) > threshold || abs(dragAccumY) > threshold) {
                    val dir =
                      if (abs(dragAccumX) > abs(dragAccumY)) {
                        if (dragAccumX > 0f) MoveDirection.RIGHT else MoveDirection.LEFT
                      } else {
                        if (dragAccumY > 0f) MoveDirection.DOWN else MoveDirection.UP
                      }
                    dragConsumed = 1f
                    onDirectionInput(dir)
                  }
                },
              )
            }
            .padding(10.dp),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cellW = size.width / level.width
          val cellH = size.height / level.height
          val cellSize = minOf(cellW, cellH)
          val boardW = cellSize * level.width
          val boardH = cellSize * level.height
          val originX = (size.width - boardW) / 2f
          val originY = (size.height - boardH) / 2f

          // 1. Dibujar celdas del tablero
          for (y in 0 until level.height) {
            for (x in 0 until level.width) {
              val tile = level.tiles[y][x]
              val left = originX + x * cellSize
              val top = originY + y * cellSize
              val pad = cellSize * 0.06f

              // Suelo base sutil
              drawRoundRect(
                color = Color(0xFF121318),
                topLeft = Offset(left + pad, top + pad),
                size = Size(cellSize - pad * 2, cellSize - pad * 2),
                cornerRadius = CornerRadius(cellSize * 0.14f),
              )

              when (tile) {
                TileType.WALL -> {
                  drawRoundRect(
                    color = Color(0xFF232530),
                    topLeft = Offset(left + pad, top + pad),
                    size = Size(cellSize - pad * 2, cellSize - pad * 2),
                    cornerRadius = CornerRadius(cellSize * 0.16f),
                  )
                  drawRoundRect(
                    color = Color(0xFF3A3D4D),
                    topLeft = Offset(left + pad, top + pad),
                    size = Size(cellSize - pad * 2, cellSize - pad * 2),
                    cornerRadius = CornerRadius(cellSize * 0.16f),
                    style = Stroke(width = 1.5f),
                  )
                }
                TileType.GOAL -> {
                  val center = Offset(left + cellSize / 2f, top + cellSize / 2f)
                  val radius = cellSize * 0.30f
                  drawCircle(
                    color = secondaryColor.copy(alpha = 0.20f * pulse),
                    radius = radius * 1.25f,
                    center = center,
                  )
                  drawCircle(
                    color = secondaryColor,
                    radius = radius,
                    center = center,
                    style = Stroke(width = cellSize * 0.08f),
                  )
                  drawCircle(
                    color = secondaryColor.copy(alpha = 0.85f),
                    radius = cellSize * 0.09f,
                    center = center,
                  )
                }
                TileType.TRIGGER_NODE -> {
                  val center = Offset(left + cellSize / 2f, top + cellSize / 2f)
                  val activeColor =
                    if (snapshot.isRuleBroken) tertiaryColor else secondaryColor
                  val diamond =
                    Path().apply {
                      val r = cellSize * 0.28f
                      moveTo(center.x, center.y - r)
                      lineTo(center.x + r, center.y)
                      lineTo(center.x, center.y + r)
                      lineTo(center.x - r, center.y)
                      close()
                    }
                  drawPath(
                    path = diamond,
                    color = activeColor.copy(alpha = 0.22f * pulse),
                  )
                  drawPath(
                    path = diamond,
                    color = activeColor,
                    style = Stroke(width = cellSize * 0.07f),
                  )
                }
                TileType.PHASE_BARRIER -> {
                  val isPermeable = snapshot.activeRule == ActiveRule.PHASE_BARRIERS
                  val barrierColor =
                    if (isPermeable) secondaryColor.copy(alpha = 0.45f)
                    else Color(0xFFFFB020)
                  drawRoundRect(
                    color = barrierColor.copy(alpha = if (isPermeable) 0.10f else 0.22f),
                    topLeft = Offset(left + pad * 1.5f, top + pad * 1.5f),
                    size = Size(cellSize - pad * 3f, cellSize - pad * 3f),
                    cornerRadius = CornerRadius(cellSize * 0.14f),
                  )
                  drawRoundRect(
                    color = barrierColor,
                    topLeft = Offset(left + pad * 1.5f, top + pad * 1.5f),
                    size = Size(cellSize - pad * 3f, cellSize - pad * 3f),
                    cornerRadius = CornerRadius(cellSize * 0.14f),
                    style =
                      Stroke(
                        width = if (isPermeable) 2.5f else 4f,
                        pathEffect =
                          if (isPermeable) {
                            PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                          } else {
                            null
                          },
                      ),
                  )
                }
                TileType.FLOOR -> Unit
              }
            }
          }

          // 2. Dibujar Cajas Núcleo (B)
          snapshot.boxes.forEach { box ->
            val onGoal = box in level.goals
            val left = originX + box.x * cellSize
            val top = originY + box.y * cellSize
            val boxPad = cellSize * 0.14f
            val boxSize = cellSize - boxPad * 2f
            val boxFill = if (onGoal) secondaryColor else primaryColor
            val innerColor = Color(0xFF0A0A0D)

            drawRoundRect(
              color = boxFill,
              topLeft = Offset(left + boxPad, top + boxPad),
              size = Size(boxSize, boxSize),
              cornerRadius = CornerRadius(cellSize * 0.20f),
            )
            // Detalle interno geométrico estilo BoxShell
            drawRoundRect(
              color = innerColor,
              topLeft = Offset(left + cellSize * 0.34f, top + cellSize * 0.34f),
              size = Size(cellSize * 0.32f, cellSize * 0.32f),
              cornerRadius = CornerRadius(cellSize * 0.08f),
              style = Stroke(width = cellSize * 0.06f),
            )
          }

          // 3. Dibujar Jugador (emblema hexagonal BoxShell)
          val px = originX + (animatedPlayerX + 0.5f) * cellSize
          val py = originY + (animatedPlayerY + 0.5f) * cellSize
          val playerRadius = cellSize * 0.34f
          val playerColor =
            if (snapshot.activeRule == ActiveRule.INVERT_CONTROLS) tertiaryColor
            else Color.White
          drawHexagonPlayer(
            center = Offset(px, py),
            radius = playerRadius,
            fillColor = playerColor,
            accentColor = Color(0xFF09090C),
          )

          // 4. Efecto visual de fractura de regla ("Glitch" + onda expansiva)
          val flashAlpha = glitchFlash.value
          if (flashAlpha > 0.01f) {
            drawRect(
              brush =
                Brush.linearGradient(
                  colors =
                    listOf(
                      tertiaryColor.copy(alpha = 0.35f * flashAlpha),
                      secondaryColor.copy(alpha = 0.25f * flashAlpha),
                      Color.Transparent,
                    ),
                ),
            )
            val scanCount = 6
            for (i in 0 until scanCount) {
              val yPos = size.height * ((i + 0.5f) / scanCount)
              drawLine(
                color =
                  (if (i % 2 == 0) tertiaryColor else secondaryColor).copy(
                    alpha = 0.7f * flashAlpha,
                  ),
                start = Offset(0f, yPos),
                end = Offset(size.width, yPos),
                strokeWidth = 3f,
              )
            }
          }
        }
      }
    }
  }
}

private fun DrawScope.drawHexagonPlayer(
  center: Offset,
  radius: Float,
  fillColor: Color,
  accentColor: Color,
) {
  val hex = Path()
  for (i in 0 until 6) {
    val angleRad = Math.toRadians((60.0 * i) - 90.0)
    val x = center.x + (radius * cos(angleRad)).toFloat()
    val y = center.y + (radius * sin(angleRad)).toFloat()
    if (i == 0) hex.moveTo(x, y) else hex.lineTo(x, y)
  }
  hex.close()
  drawPath(path = hex, color = fillColor)

  // Símbolo Y minimalista inspirado en el logo de BoxShell
  val yStroke = radius * 0.18f
  drawLine(
    color = accentColor,
    start = Offset(center.x - radius * 0.36f, center.y - radius * 0.26f),
    end = Offset(center.x, center.y + radius * 0.04f),
    strokeWidth = yStroke,
  )
  drawLine(
    color = accentColor,
    start = Offset(center.x + radius * 0.36f, center.y - radius * 0.26f),
    end = Offset(center.x, center.y + radius * 0.04f),
    strokeWidth = yStroke,
  )
  drawLine(
    color = accentColor,
    start = Offset(center.x, center.y + radius * 0.04f),
    end = Offset(center.x, center.y + radius * 0.44f),
    strokeWidth = yStroke,
  )
}
