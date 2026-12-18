package com.example.boxshell.bridge

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.boxshell.core.LevelStateManager
import com.example.boxshell.core.LocalLevelLoader
import com.example.boxshell.data.LevelExitReason
import com.example.boxshell.data.LevelLaunchRequest
import com.example.boxshell.data.LevelResult
import com.example.boxshell.ui.ShellContainerScreen
import com.example.boxshell.ui.components.CapsuleBadge
import com.example.boxshell.ui.components.FlatGeometricEmblem
import com.example.boxshell.ui.components.PrimaryCapsuleButton
import com.example.boxshell.ui.components.SecondaryCapsuleButton
import com.example.ui.theme.BoxShellTheme
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.PureBlack
import com.example.ui.theme.SubtleBorder
import kotlin.random.Random

/**
 * Actividad aislada encargada únicamente de ejecutar un nivel dentro del motor Godot 4.
 *
 * IMPORTANTE (Arquitectura Híbrida - Kayrox Studios):
 * - NO renderiza portada, menús, selector de niveles ni ajustes.
 * - Recibe `levelId`, `mode`, `audioEnabled` y `vibrationEnabled` vía Intent.
 * - Devuelve `completed`, `elapsedMs`, `moves` y `exitReason` al finalizar.
 *
 * ============================================================================
 * HOOK PARA INTEGRAR GODOT 4 ANDROID (.aar):
 * ============================================================================
 * 1. Añade `godot-lib.aar` en `app/libs/` y `implementation(files("libs/godot-lib.aar"))`.
 * 2. Cambia esta clase para extender `FragmentActivity` (o `ComponentActivity` con FragmentManager)
 *    e implementa `GodotHost` (org.godotengine.godot.GodotHost).
 * 3. Al inicializar en `onCreate`:
 *    ```kotlin
 *    val args = GodotEngineContract.buildGodotUserArgs(request)
 *    val godotFragment = GodotFragment()
 *    // Pasa `args` mediante `getCommandLine()` en GodotHost.
 *    supportFragmentManager.beginTransaction()
 *      .replace(R.id.godot_container, godotFragment)
 *      .commitNowAllowingStateLoss()
 *    ```
 * 4. Registra un `GodotPlugin` mínimo que llame a `onEngineEvent(EngineEvent.Completed(...))`
 *    o `onEngineEvent(EngineEvent.Exited(...))` para disparar `finishWithResult(...)`.
 * ============================================================================
 */
class GodotLevelActivity : ComponentActivity(), EngineEventListener {

  private lateinit var request: LevelLaunchRequest
  private var sessionStartElapsedMs: Long = 0L
  private var finishedWithResult: Boolean = false

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    request = GodotEngineContract.parseLaunchRequest(intent)
    sessionStartElapsedMs = SystemClock.elapsedRealtime()

    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
    )

    val localLevel =
      runCatching {
        LocalLevelLoader(applicationContext)
          .loadAllLevels()
          .firstOrNull { it.id == request.levelId }
      }.getOrNull()

    setContent {
      BoxShellTheme {
        if (localLevel != null) {
          val manager = remember(localLevel.id) { LevelStateManager(localLevel) }
          var snapshot by remember(localLevel.id) { mutableStateOf(manager.current) }
          var canUndo by remember(localLevel.id) { mutableStateOf(manager.canUndo) }
          var historyDepth by remember(localLevel.id) { mutableIntStateOf(manager.historyDepth) }
          var isCompleted by remember(localLevel.id) { mutableStateOf(manager.isCompleted) }
          var ruleBreakEffectKey by remember(localLevel.id) { mutableIntStateOf(0) }

          ShellContainerScreen(
            level = localLevel,
            snapshot = snapshot,
            canUndo = canUndo,
            historyDepth = historyDepth,
            isLevelCompleted = isCompleted,
            hasNextLevel = false,
            ruleBreakEffectKey = ruleBreakEffectKey,
            onMove = { dir ->
              val outcome = manager.applyMove(dir)
              if (outcome.moved) {
                snapshot = outcome.snapshot
                canUndo = manager.canUndo
                historyDepth = manager.historyDepth
                isCompleted = outcome.levelCompleted
                onEngineEvent(EngineEvent.MoveRecorded(request.levelId, outcome.snapshot.moveCount))

                if (outcome.ruleJustBroke) {
                  val shouldFlash = Random.nextFloat() >= 0.25f
                  if (shouldFlash) {
                    ruleBreakEffectKey += 1
                    triggerLightHaptic()
                  }
                  onEngineEvent(EngineEvent.RuleBroken(request.levelId, silent = !shouldFlash))
                }
                if (outcome.levelCompleted) {
                  onEngineEvent(
                    EngineEvent.Completed(
                      levelId = request.levelId,
                      elapsedMs = currentElapsedMs(),
                      moves = outcome.snapshot.moveCount,
                    ),
                  )
                }
              }
            },
            onUndo = {
              if (manager.undo()) {
                snapshot = manager.current
                canUndo = manager.canUndo
                historyDepth = manager.historyDepth
                isCompleted = manager.isCompleted
              }
            },
            onReset = {
              manager.reset()
              snapshot = manager.current
              canUndo = manager.canUndo
              historyDepth = manager.historyDepth
              isCompleted = manager.isCompleted
              ruleBreakEffectKey = 0
            },
            onNextLevel = {
              finishWithResult(
                completed = true,
                moves = snapshot.moveCount,
                reason = LevelExitReason.COMPLETED,
              )
            },
            onBack = {
              finishWithResult(
                completed = isCompleted,
                moves = snapshot.moveCount,
                reason = if (isCompleted) LevelExitReason.COMPLETED else LevelExitReason.USER_EXIT,
              )
            },
          )
        } else {
          BackHandler {
            finishWithResult(completed = false, moves = 0, reason = LevelExitReason.USER_EXIT)
          }
          GodotHostPlaceholderViewport(
            request = request,
            godotArgs = remember(request) { GodotEngineContract.buildGodotUserArgs(request) },
            onCompleteTest = {
              onEngineEvent(
                EngineEvent.Completed(
                  levelId = request.levelId,
                  elapsedMs = currentElapsedMs(),
                  moves = 12,
                ),
              )
              finishWithResult(completed = true, moves = 12, reason = LevelExitReason.COMPLETED)
            },
            onExit = {
              onEngineEvent(
                EngineEvent.Exited(
                  levelId = request.levelId,
                  reason = LevelExitReason.USER_EXIT,
                  elapsedMs = currentElapsedMs(),
                ),
              )
              finishWithResult(completed = false, moves = 0, reason = LevelExitReason.USER_EXIT)
            },
          )
        }
      }
    }
  }

  override fun onEngineEvent(event: EngineEvent) {
    when (event) {
      is EngineEvent.Error ->
        finishWithResult(
          completed = false,
          moves = 0,
          reason = LevelExitReason.ENGINE_ERROR,
          errorMessage = event.message,
        )
      is EngineEvent.Completed -> Unit
      is EngineEvent.Exited ->
        finishWithResult(completed = false, moves = 0, reason = event.reason)
      is EngineEvent.MoveRecorded,
      is EngineEvent.Ready,
      is EngineEvent.RuleBroken -> Unit
    }
  }

  private fun currentElapsedMs(): Long =
    (SystemClock.elapsedRealtime() - sessionStartElapsedMs).coerceAtLeast(0L)

  private fun finishWithResult(
    completed: Boolean,
    moves: Int,
    reason: LevelExitReason,
    errorMessage: String? = null,
  ) {
    if (finishedWithResult) return
    finishedWithResult = true
    val result =
      LevelResult(
        levelId = request.levelId,
        completed = completed,
        elapsedMs = currentElapsedMs(),
        moves = moves,
        exitReason = reason,
        errorMessage = errorMessage,
      )
    val resultIntent = GodotEngineContract.createResultIntent(result)
    setResult(
      if (completed || reason == LevelExitReason.USER_EXIT) Activity.RESULT_OK
      else Activity.RESULT_CANCELED,
      resultIntent,
    )
    finish()
    @Suppress("DEPRECATION")
    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
  }

  private fun triggerLightHaptic() {
    if (!request.vibrationEnabled) return
    runCatching {
      val vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          val vm = getSystemService(VibratorManager::class.java)
          vm?.defaultVibrator
        } else {
          @Suppress("DEPRECATION")
          getSystemService(VIBRATOR_SERVICE) as? Vibrator
        }
      if (vibrator?.hasVibrator() == true) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          vibrator.vibrate(VibrationEffect.createOneShot(24L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
          @Suppress("DEPRECATION")
          vibrator.vibrate(24L)
        }
      }
    }
  }
}

@Composable
private fun GodotHostPlaceholderViewport(
  request: LevelLaunchRequest,
  godotArgs: List<String>,
  onCompleteTest: () -> Unit,
  onExit: () -> Unit,
) {
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(PureBlack)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(24.dp)
        .testTag("godot_host_viewport"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 460.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(28.dp))
          .background(CarbonSurface)
          .border(1.dp, SubtleBorder, RoundedCornerShape(28.dp))
          .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CapsuleBadge(text = request.mode.label)
        CapsuleBadge(text = request.levelId.uppercase())
      }

      FlatGeometricEmblem(size = 112.dp)

      Text(
        text = stringResource(R.string.godot_hook_label, request.levelId),
        style = MaterialTheme.typography.titleMedium,
        color = CrispWhite,
        textAlign = TextAlign.Center,
      )
      Text(
        text = stringResource(R.string.godot_hook_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MutedSteel,
        textAlign = TextAlign.Center,
      )

      Text(
        text = godotArgs.joinToString("  "),
        color = MutedSteel,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center,
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PureBlack)
            .border(1.dp, SubtleBorder, RoundedCornerShape(16.dp))
            .padding(12.dp),
      )

      Spacer(modifier = Modifier.height(4.dp))

      PrimaryCapsuleButton(
        text = stringResource(R.string.godot_complete_sim),
        onClick = onCompleteTest,
        tag = "godot_complete_btn",
      )
      SecondaryCapsuleButton(
        text = stringResource(R.string.godot_exit_button),
        onClick = onExit,
        tag = "godot_exit_btn",
      )
    }
  }
}
