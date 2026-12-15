package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.boxshell.core.ActiveRule
import com.example.boxshell.core.LevelStateManager
import com.example.boxshell.core.LocalLevelLoader
import com.example.boxshell.core.LocalProgressStore
import com.example.boxshell.core.MoveDirection
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BoxShellCoreTest {

  @Test
  fun `loads all three local levels from assets`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val levels = LocalLevelLoader(context).loadAllLevels()
    assertEquals(3, levels.size)
    assertEquals(listOf("level_01", "level_02", "level_03"), levels.map { it.id })
  }

  @Test
  fun `level 01 solves cleanly in 6 moves`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val level = LocalLevelLoader(context).loadAllLevels().first { it.id == "level_01" }
    val manager = LevelStateManager(level)

    listOf(
        MoveDirection.DOWN,
        MoveDirection.RIGHT,
        MoveDirection.RIGHT,
        MoveDirection.UP,
        MoveDirection.RIGHT,
        MoveDirection.DOWN,
      )
      .forEach { manager.applyMove(it) }

    assertTrue(manager.isCompleted)
    assertEquals(6, manager.current.moveCount)
  }

  @Test
  fun `level 02 breaks controls at move 3, restores cleanly on undo and reset, and is solvable`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val level = LocalLevelLoader(context).loadAllLevels().first { it.id == "level_02" }
    val manager = LevelStateManager(level)

    assertTrue(manager.applyMove(MoveDirection.DOWN).moved)
    assertTrue(manager.applyMove(MoveDirection.DOWN).moved)
    assertFalse(manager.current.isRuleBroken)

    val breakOutcome = manager.applyMove(MoveDirection.RIGHT)
    assertTrue(breakOutcome.ruleJustBroke)
    assertTrue(manager.current.isRuleBroken)
    assertEquals(ActiveRule.INVERT_CONTROLS, manager.current.activeRule)

    // Undo restores prior unbroken rule cleanly
    assertTrue(manager.undo())
    assertFalse(manager.current.isRuleBroken)
    assertEquals(ActiveRule.NORMAL, manager.current.activeRule)

    // Re-trigger rule break and test Reset
    assertTrue(manager.applyMove(MoveDirection.RIGHT).ruleJustBroke)
    assertTrue(manager.current.isRuleBroken)
    manager.reset()
    assertFalse(manager.current.isRuleBroken)
    assertEquals(0, manager.current.moveCount)
    assertFalse(manager.canUndo)

    // Full solve of level_02 (remember inputs invert after move 3!)
    val moves =
      listOf(
        MoveDirection.DOWN,
        MoveDirection.DOWN,
        MoveDirection.RIGHT, // Move 3 -> INVERT_CONTROLS active
        // Inverted inputs: RIGHT->LEFT, DOWN->UP, LEFT->RIGHT, UP->DOWN
        MoveDirection.RIGHT, // moves LEFT to (1,3)
        MoveDirection.DOWN,  // moves UP to (1,2)
        MoveDirection.DOWN,  // moves UP to (1,1)
        MoveDirection.LEFT,  // moves RIGHT to (2,1)
        MoveDirection.UP,    // moves DOWN pushing box to (2,3)
        MoveDirection.UP,    // moves DOWN pushing box to (2,4)
        MoveDirection.RIGHT, // moves LEFT to (1,3)
        MoveDirection.UP,    // moves DOWN to (1,4)
        MoveDirection.LEFT,  // moves RIGHT pushing box to (3,4)
        MoveDirection.LEFT,  // moves RIGHT pushing box to (4,4)
        MoveDirection.LEFT,  // moves RIGHT pushing box to (5,4) Goal!
      )
    moves.forEach { assertTrue(manager.applyMove(it).moved) }
    assertTrue(manager.isCompleted)
  }

  @Test
  fun `level 03 unlocks phase barriers on trigger tile and is solvable`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val level = LocalLevelLoader(context).loadAllLevels().first { it.id == "level_03" }
    val manager = LevelStateManager(level)

    // Reach trigger tile T(3,3)
    listOf(
        MoveDirection.RIGHT, // (2,1)
        MoveDirection.RIGHT, // (3,1)
        MoveDirection.DOWN,  // (3,2)
        MoveDirection.DOWN,  // (3,3) -> triggers PHASE_BARRIERS
      )
      .forEach { assertTrue(manager.applyMove(it).moved) }

    assertTrue(manager.current.isRuleBroken)
    assertEquals(ActiveRule.PHASE_BARRIERS, manager.current.activeRule)

    // Route back to push box through permeable barrier W(4,3) into Goal(5,3)
    val solveMoves =
      listOf(
        MoveDirection.UP,
        MoveDirection.UP,
        MoveDirection.LEFT,  // (2,1)
        MoveDirection.DOWN,  // pushes box (2,2) -> (2,3)
        MoveDirection.LEFT,  // (1,2)
        MoveDirection.DOWN,  // (1,3)
        MoveDirection.RIGHT, // pushes box -> (3,3)
        MoveDirection.RIGHT, // pushes box -> (4,3) through W!
        MoveDirection.RIGHT, // pushes box -> (5,3) Goal!
      )
    solveMoves.forEach { assertTrue(manager.applyMove(it).moved) }
    assertTrue(manager.isCompleted)
  }

  @Test
  fun `local progress store persists completion records offline`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val store = LocalProgressStore(context.filesDir)
    store.clearAllProgress()

    val saved = store.recordLevelCompletion("level_01", 1, 6, 3)
    assertEquals(2, saved.unlockedOrder)
    assertEquals(6, saved.records["level_01"]?.bestMoves)

    val reloaded = store.load()
    assertEquals(2, reloaded.unlockedOrder)
    assertTrue(reloaded.records["level_01"]?.completed == true)
    assertEquals(6, reloaded.records["level_01"]?.bestMoves)
  }
}
