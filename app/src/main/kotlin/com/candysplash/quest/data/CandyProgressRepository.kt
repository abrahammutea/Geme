package com.candysplash.quest.data

import android.content.Context
import androidx.core.content.edit

data class SavedGameProgress(
  val unlockedLevelIndex: Int = 0,
  val starsPerLevel: Map<Int, Int> = emptyMap(),
  val highScorePerLevel: Map<Int, Int> = emptyMap(),
  val blitzHighScore: Int = 0,
  val isSfxMuted: Boolean = false,
  val isMusicMuted: Boolean = false,
)

interface CandyProgressStorage {
  fun load(): SavedGameProgress
  fun save(progress: SavedGameProgress)
}

class InMemoryCandyProgressStorage(
  initial: SavedGameProgress = SavedGameProgress(),
) : CandyProgressStorage {
  private var current: SavedGameProgress = initial

  override fun load(): SavedGameProgress = current

  override fun save(progress: SavedGameProgress) {
    current = progress
  }
}

class SharedPrefsCandyProgressStorage(context: Context) : CandyProgressStorage {
  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  override fun load(): SavedGameProgress {
    val unlocked = prefs.getInt(KEY_UNLOCKED_LEVEL, 0).coerceAtLeast(0)
    val stars = deserializeIntMap(prefs.getString(KEY_STARS_MAP, null))
    val highScores = deserializeIntMap(prefs.getString(KEY_HIGH_SCORES_MAP, null))
    val blitzBest = prefs.getInt(KEY_BLITZ_HIGH_SCORE, 0).coerceAtLeast(0)
    val sfxMuted = prefs.getBoolean(KEY_SFX_MUTED, false)
    val musicMuted = prefs.getBoolean(KEY_MUSIC_MUTED, false)

    return SavedGameProgress(
      unlockedLevelIndex = unlocked,
      starsPerLevel = stars,
      highScorePerLevel = highScores,
      blitzHighScore = blitzBest,
      isSfxMuted = sfxMuted,
      isMusicMuted = musicMuted,
    )
  }

  override fun save(progress: SavedGameProgress) {
    prefs.edit {
      putInt(KEY_UNLOCKED_LEVEL, progress.unlockedLevelIndex)
      putString(KEY_STARS_MAP, serializeIntMap(progress.starsPerLevel))
      putString(KEY_HIGH_SCORES_MAP, serializeIntMap(progress.highScorePerLevel))
      putInt(KEY_BLITZ_HIGH_SCORE, progress.blitzHighScore)
      putBoolean(KEY_SFX_MUTED, progress.isSfxMuted)
      putBoolean(KEY_MUSIC_MUTED, progress.isMusicMuted)
    }
  }

  private fun serializeIntMap(map: Map<Int, Int>): String {
    if (map.isEmpty()) return ""
    return map.entries
      .sortedBy { it.key }
      .joinToString(",") { "${it.key}:${it.value}" }
  }

  private fun deserializeIntMap(raw: String?): Map<Int, Int> {
    if (raw.isNullOrBlank()) return emptyMap()
    val result = mutableMapOf<Int, Int>()
    for (entry in raw.split(",")) {
      val parts = entry.split(":")
      if (parts.size == 2) {
        val k = parts[0].toIntOrNull()
        val v = parts[1].toIntOrNull()
        if (k != null && v != null) {
          result[k] = v
        }
      }
    }
    return result
  }

  companion object {
    private const val PREFS_NAME = "candy_splash_quest_prefs"
    private const val KEY_UNLOCKED_LEVEL = "unlocked_level_index"
    private const val KEY_STARS_MAP = "stars_per_level"
    private const val KEY_HIGH_SCORES_MAP = "high_scores_per_level"
    private const val KEY_BLITZ_HIGH_SCORE = "blitz_high_score"
    private const val KEY_SFX_MUTED = "is_sfx_muted"
    private const val KEY_MUSIC_MUTED = "is_music_muted"
  }
}
