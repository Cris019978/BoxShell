package com.example.boxshell.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.boxShellDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "boxshell_kayrox_prefs")

/**
 * Almacén 100% local basado en Jetpack DataStore Preferences.
 * Guarda progreso de 50+ niveles (desbloqueo, completados, mejores tiempos y pasos)
 * y ajustes de audio/vibración sin requerir conexión ni base de datos pesada.
 */
class BoxShellPreferencesStore(private val context: Context) {

  private object Keys {
    val AUDIO_ENABLED = booleanPreferencesKey("audio_enabled")
    val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
    val UNLOCKED_ORDER = intPreferencesKey("unlocked_order")
    val COMPLETED_IDS = stringSetPreferencesKey("completed_ids")
    val BEST_TIMES_JSON = stringPreferencesKey("best_times_json")
    val BEST_MOVES_JSON = stringPreferencesKey("best_moves_json")
  }

  val progressFlow: Flow<UserProgressSnapshot> =
    context.boxShellDataStore.data
      .catch { exception ->
        if (exception is IOException) {
          emit(emptyPreferences())
        } else {
          throw exception
        }
      }
      .map { prefs ->
        UserProgressSnapshot(
          unlockedOrder = (prefs[Keys.UNLOCKED_ORDER] ?: 1).coerceAtLeast(1),
          completedIds = prefs[Keys.COMPLETED_IDS] ?: emptySet(),
          bestElapsedByLevel = parseLongMap(prefs[Keys.BEST_TIMES_JSON]),
          bestMovesByLevel = parseIntMap(prefs[Keys.BEST_MOVES_JSON]),
          settings =
            BoxShellSettings(
              audioEnabled = prefs[Keys.AUDIO_ENABLED] ?: true,
              vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            ),
        )
      }

  suspend fun setAudioEnabled(enabled: Boolean) {
    context.boxShellDataStore.edit { prefs ->
      prefs[Keys.AUDIO_ENABLED] = enabled
    }
  }

  suspend fun setVibrationEnabled(enabled: Boolean) {
    context.boxShellDataStore.edit { prefs ->
      prefs[Keys.VIBRATION_ENABLED] = enabled
    }
  }

  suspend fun recordLevelResult(
    levelId: String,
    levelOrder: Int,
    elapsedMs: Long,
    moves: Int,
    totalLevels: Int = LevelCatalog.TOTAL_LEVELS,
  ) {
    context.boxShellDataStore.edit { prefs ->
      val currentUnlocked = (prefs[Keys.UNLOCKED_ORDER] ?: 1).coerceAtLeast(1)
      val nextUnlocked = maxOf(currentUnlocked, minOf(levelOrder + 1, totalLevels))
      prefs[Keys.UNLOCKED_ORDER] = nextUnlocked

      val completed = (prefs[Keys.COMPLETED_IDS] ?: emptySet()).toMutableSet()
      completed.add(levelId)
      prefs[Keys.COMPLETED_IDS] = completed

      if (elapsedMs > 0L) {
        val times = parseLongMap(prefs[Keys.BEST_TIMES_JSON]).toMutableMap()
        val prevTime = times[levelId]
        if (prevTime == null || elapsedMs < prevTime) {
          times[levelId] = elapsedMs
          prefs[Keys.BEST_TIMES_JSON] = serializeLongMap(times)
        }
      }

      if (moves > 0) {
        val movesMap = parseIntMap(prefs[Keys.BEST_MOVES_JSON]).toMutableMap()
        val prevMoves = movesMap[levelId]
        if (prevMoves == null || moves < prevMoves) {
          movesMap[levelId] = moves
          prefs[Keys.BEST_MOVES_JSON] = serializeIntMap(movesMap)
        }
      }
    }
  }

  suspend fun clearAllProgress() {
    context.boxShellDataStore.edit { prefs ->
      prefs.remove(Keys.UNLOCKED_ORDER)
      prefs.remove(Keys.COMPLETED_IDS)
      prefs.remove(Keys.BEST_TIMES_JSON)
      prefs.remove(Keys.BEST_MOVES_JSON)
    }
  }

  private fun parseLongMap(raw: String?): Map<String, Long> {
    if (raw.isNullOrBlank()) return emptyMap()
    return runCatching {
      val obj = JSONObject(raw)
      buildMap {
        val keys = obj.keys()
        while (keys.hasNext()) {
          val k = keys.next()
          put(k, obj.optLong(k, 0L))
        }
      }
    }.getOrDefault(emptyMap())
  }

  private fun parseIntMap(raw: String?): Map<String, Int> {
    if (raw.isNullOrBlank()) return emptyMap()
    return runCatching {
      val obj = JSONObject(raw)
      buildMap {
        val keys = obj.keys()
        while (keys.hasNext()) {
          val k = keys.next()
          put(k, obj.optInt(k, 0))
        }
      }
    }.getOrDefault(emptyMap())
  }

  private fun serializeLongMap(map: Map<String, Long>): String {
    val obj = JSONObject()
    map.forEach { (k, v) -> obj.put(k, v) }
    return obj.toString()
  }

  private fun serializeIntMap(map: Map<String, Int>): String {
    val obj = JSONObject()
    map.forEach { (k, v) -> obj.put(k, v) }
    return obj.toString()
  }
}
