package com.example.boxshell.core

import android.content.Context
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Persistencia 100% local y sin conexión en filesDir (equivalente a user://boxshell_progress.json).
 */
class LocalProgressStore(private val filesDir: File) {

  constructor(context: Context) : this(context.filesDir)

  private val saveFile: File
    get() = File(filesDir, "boxshell_progress.json")

  suspend fun load(): SaveProgress =
    withContext(Dispatchers.IO) {
      if (!saveFile.exists()) {
        return@withContext SaveProgress()
      }
      runCatching {
        val raw = saveFile.readText(Charsets.UTF_8)
        parseProgressJson(raw)
      }.getOrDefault(SaveProgress())
    }

  suspend fun recordLevelCompletion(
    levelId: String,
    levelOrder: Int,
    moves: Int,
    totalLevels: Int,
  ): SaveProgress =
    withContext(Dispatchers.IO) {
      val current = if (saveFile.exists()) {
        runCatching { parseProgressJson(saveFile.readText(Charsets.UTF_8)) }
          .getOrDefault(SaveProgress())
      } else {
        SaveProgress()
      }

      val existing = current.records[levelId]
      val best =
        if (existing?.bestMoves == null) moves else minOf(existing.bestMoves, moves)
      val updatedRecords = current.records + (levelId to LevelRecord(completed = true, bestMoves = best))
      val nextUnlocked = maxOf(current.unlockedOrder, minOf(levelOrder + 1, totalLevels))
      val updated = SaveProgress(unlockedOrder = nextUnlocked, records = updatedRecords)

      writeAtomically(serializeProgressJson(updated))
      updated
    }

  suspend fun clearAllProgress(): SaveProgress =
    withContext(Dispatchers.IO) {
      if (saveFile.exists()) {
        saveFile.delete()
      }
      SaveProgress()
    }

  private fun writeAtomically(content: String) {
    if (!filesDir.exists()) filesDir.mkdirs()
    val tmp = File(filesDir, "boxshell_progress.json.tmp")
    tmp.writeText(content, Charsets.UTF_8)
    if (!tmp.renameTo(saveFile)) {
      saveFile.writeText(content, Charsets.UTF_8)
      tmp.delete()
    }
  }

  companion object {
    fun parseProgressJson(raw: String): SaveProgress {
      val obj = JSONObject(raw)
      val unlocked = obj.optInt("unlockedOrder", 1).coerceAtLeast(1)
      val recordsObj = obj.optJSONObject("records") ?: JSONObject()
      val records = mutableMapOf<String, LevelRecord>()
      val keys = recordsObj.keys()
      while (keys.hasNext()) {
        val key = keys.next()
        val rec = recordsObj.getJSONObject(key)
        val completed = rec.optBoolean("completed", false)
        val best = if (rec.has("bestMoves") && !rec.isNull("bestMoves")) rec.getInt("bestMoves") else null
        records[key] = LevelRecord(completed = completed, bestMoves = best)
      }
      return SaveProgress(unlockedOrder = unlocked, records = records)
    }

    fun serializeProgressJson(progress: SaveProgress): String {
      val root = JSONObject()
      root.put("unlockedOrder", progress.unlockedOrder)
      val recordsObj = JSONObject()
      progress.records.forEach { (id, record) ->
        val recObj = JSONObject()
        recObj.put("completed", record.completed)
        if (record.bestMoves != null) {
          recObj.put("bestMoves", record.bestMoves)
        }
        recordsObj.put(id, recObj)
      }
      root.put("records", recordsObj)
      return root.toString(2)
    }
  }
}
