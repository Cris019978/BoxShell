package com.example

import android.app.Activity
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.boxshell.bridge.GodotEngineContract
import com.example.boxshell.data.GameMode
import com.example.boxshell.data.LevelCatalog
import com.example.boxshell.data.LevelExitReason
import com.example.boxshell.data.LevelLaunchRequest
import com.example.boxshell.data.LevelResult
import com.example.boxshell.data.UserProgressSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HybridBridgeContractTest {

  @Test
  fun `catalog supports over 50 levels across all four modes`() {
    val catalog = LevelCatalog.all()
    assertTrue(catalog.size >= 50)
    assertEquals(GameMode.entries.toSet(), catalog.map { it.mode }.toSet())

    val merged =
      LevelCatalog.mergeWithProgress(
        UserProgressSnapshot(
          unlockedOrder = 4,
          completedIds = setOf("level_01", "level_02"),
          bestElapsedByLevel = mapOf("level_01" to 12_500L),
        ),
      )
    assertTrue(merged.first { it.id == "level_01" }.isCompleted)
    assertEquals(12_500L, merged.first { it.id == "level_01" }.bestElapsedMs)
    assertTrue(merged.first { it.id == "level_04" }.isUnlocked)
    assertFalse(merged.first { it.id == "level_05" }.isUnlocked)
  }

  @Test
  fun `godot intent contract round-trips launch request and level result`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val request =
      LevelLaunchRequest(
        levelId = "level_17",
        levelOrder = 17,
        mode = GameMode.MODE_3D,
        audioEnabled = false,
        vibrationEnabled = true,
      )

    val launchIntent = GodotEngineContract.createLaunchIntent(context, request)
    val parsedRequest = GodotEngineContract.parseLaunchRequest(launchIntent)
    assertEquals(request, parsedRequest)

    val args = GodotEngineContract.buildGodotUserArgs(request)
    assertTrue(args.contains("--level-id=level_17"))
    assertTrue(args.contains("--shell-type=3D"))
    assertTrue(args.contains("--audio=0"))
    assertTrue(args.contains("--headless-menus=1"))

    val result =
      LevelResult(
        levelId = "level_17",
        completed = true,
        elapsedMs = 8_420L,
        moves = 11,
        exitReason = LevelExitReason.COMPLETED,
      )
    val resultIntent = GodotEngineContract.createResultIntent(result)
    val parsedResult = GodotEngineContract.parseResult(Activity.RESULT_OK, resultIntent, "level_01")
    assertEquals(result, parsedResult)
  }
}
