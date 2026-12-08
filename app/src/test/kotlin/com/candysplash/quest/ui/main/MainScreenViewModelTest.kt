package com.candysplash.quest.ui.main

import com.candysplash.quest.data.InMemoryCandyProgressStorage
import com.candysplash.quest.data.SavedGameProgress
import com.candysplash.quest.game.BeamKind
import com.candysplash.quest.game.BoardCell
import com.candysplash.quest.game.CandyGameEngine
import com.candysplash.quest.game.CandyGameViewModel
import com.candysplash.quest.game.CandyTile
import com.candysplash.quest.game.CandyType
import com.candysplash.quest.game.GAME_LEVELS
import com.candysplash.quest.game.GameScreenMode
import com.candysplash.quest.game.GridPos
import com.candysplash.quest.game.ObstacleType
import com.candysplash.quest.game.SUGAR_BLITZ_CONFIG
import com.candysplash.quest.game.SpecialPower
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class MainScreenViewModelTest {
  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun createInitialBoard_all12LevelsHaveNoPreExistingMatches_andExactObstacleCounts() {
    val engine = CandyGameEngine(Random(42))
    assertEquals(12, GAME_LEVELS.size)

    for (config in GAME_LEVELS) {
      val board = engine.createInitialBoard(config)
      assertEquals(config.rows, board.size)
      assertEquals(config.cols, board.first().size)
      assertFalse(
        "Level ${config.levelNumber} should not have pre-existing matches",
        engine.hasAnyMatch(board),
      )

      val jellyCount = board.sumOf { row -> row.count { it.hasJelly } }
      val iceCount = board.sumOf { row -> row.count { it.iceLayers > 0 } }
      val crateCount = board.sumOf { row -> row.count { it.obstacle == ObstacleType.WAFFLE_CRATE } }

      assertEquals("Level ${config.levelNumber} jelly", config.targetJelly, jellyCount)
      assertEquals("Level ${config.levelNumber} ice", config.targetIce, iceCount)
      assertEquals("Level ${config.levelNumber} crates", config.targetCrates, crateCount)
    }

    val blitzBoard = engine.createInitialBoard(SUGAR_BLITZ_CONFIG)
    assertEquals(SUGAR_BLITZ_CONFIG.rows, blitzBoard.size)
    assertEquals(SUGAR_BLITZ_CONFIG.cols, blitzBoard.first().size)
    assertFalse(engine.hasAnyMatch(blitzBoard))
  }

  @Test
  fun specialMegaCombos_rainbowPlusRainbow_clearsWholeBoardAndEmitsArcs() {
    val engine = CandyGameEngine(Random(7))
    val rows = 5
    val cols = 5
    var id = 1L
    val board = List(rows) { r ->
      List(cols) { c ->
        val special = when {
          r == 2 && c == 2 -> SpecialPower.RAINBOW_STAR
          r == 2 && c == 3 -> SpecialPower.RAINBOW_STAR
          else -> SpecialPower.NONE
        }
        val type = CandyType.entries[(r * 2 + c) % 5]
        BoardCell(r, c, candy = CandyTile(id++, type, special))
      }
    }

    val res = engine.resolveSpecialSwapAndMatches(
      board = board,
      swapA = GridPos(2, 2),
      swapB = GridPos(2, 3),
      comboMultiplier = 1,
    )

    assertTrue(res.hadMatches)
    assertTrue(res.beamEffects.any { it.kind == BeamKind.RAINBOW_ARC })
    assertEquals(25, res.bursts.size)
    assertTrue(res.board.all { row -> row.all { it.candy == null } })
  }

  @Test
  fun specialMegaCombos_stripedPlusBomb_clears3RowAnd3ColCrossAndEmitsLasers() {
    val engine = CandyGameEngine(Random(11))
    val rows = 6
    val cols = 6
    var id = 100L
    val board = List(rows) { r ->
      List(cols) { c ->
        val special = when {
          r == 3 && c == 2 -> SpecialPower.STRIPED_HORIZONTAL
          r == 3 && c == 3 -> SpecialPower.BOMB_3X3
          else -> SpecialPower.NONE
        }
        val type = CandyType.entries[(r * 3 + c) % 5]
        BoardCell(r, c, candy = CandyTile(id++, type, special))
      }
    }

    val res = engine.resolveSpecialSwapAndMatches(
      board = board,
      swapA = GridPos(3, 2),
      swapB = GridPos(3, 3),
      comboMultiplier = 1,
    )

    assertTrue(res.hadMatches)
    assertEquals(3, res.beamEffects.count { it.kind == BeamKind.ROW_LASER })
    assertEquals(3, res.beamEffects.count { it.kind == BeamKind.COL_LASER })
    // Rows 2,3,4 (3*6=18) + Cols 2,3,4 (3*6=18) - 9 overlap = 27 cleared cells
    assertEquals(27, res.bursts.size)
  }

  @Test
  fun triggerSugarRushMove_awardsBonusPointsAndEmitsBursts() {
    val engine = CandyGameEngine(Random(55))
    val board = engine.createInitialBoard(GAME_LEVELS[0])
    val result = engine.triggerSugarRushMove(board)

    assertTrue(result.hadMatches)
    assertTrue(result.pointsEarned >= 350)
    assertTrue(result.bursts.isNotEmpty())
  }

  @Test
  fun smashSingleCell_clearsObstacleAndEarnsPoints() {
    val engine = CandyGameEngine(Random(99))
    val config = GAME_LEVELS[0]
    val board = engine.createInitialBoard(config)
    val pos = GridPos(1, 1)

    val result = engine.smashSingleCell(board, pos)
    assertTrue(result.hadMatches)
    assertEquals(250, result.pointsEarned)
  }

  @Test
  fun viewModel_loadsAndPersistsProgressAndAudioSettings() {
    val storage = InMemoryCandyProgressStorage(
      SavedGameProgress(
        unlockedLevelIndex = 4,
        starsPerLevel = mapOf(0 to 3, 1 to 2, 2 to 3, 3 to 1),
        highScorePerLevel = mapOf(0 to 2500),
        blitzHighScore = 4100,
        isSfxMuted = false,
        isMusicMuted = true,
      )
    )

    val vm = CandyGameViewModel(storage = storage)
    val initial = vm.uiState.value
    assertEquals(GameScreenMode.HOME, initial.screenMode)
    assertEquals(4, initial.unlockedLevelIndex)
    assertEquals(9, initial.totalStarsEarned)
    assertEquals(4100, initial.blitzHighScore)
    assertFalse(initial.isMuted)
    assertTrue(initial.isMusicMuted)

    vm.toggleMute()
    vm.toggleMusicMute()

    val saved = storage.load()
    assertTrue(saved.isSfxMuted)
    assertFalse(saved.isMusicMuted)

    vm.enterCampaignMode(2)
    assertEquals(GameScreenMode.CAMPAIGN, vm.uiState.value.screenMode)
    assertEquals(2, vm.uiState.value.levelIndex)

    vm.enterSugarBlitzMode()
    assertEquals(GameScreenMode.SUGAR_BLITZ, vm.uiState.value.screenMode)
    assertEquals(60, vm.uiState.value.blitzSecondsLeft)

    vm.returnToHome()
    assertEquals(GameScreenMode.HOME, vm.uiState.value.screenMode)
  }
}
