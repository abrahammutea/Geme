package com.candysplash.quest.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.candysplash.quest.data.CandyProgressStorage
import com.candysplash.quest.data.InMemoryCandyProgressStorage
import com.candysplash.quest.data.SavedGameProgress
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LevelPlayStatus {
  PLAYING,
  WON,
  OUT_OF_MOVES,
}

enum class GameScreenMode {
  HOME,
  CAMPAIGN,
  SUGAR_BLITZ,
}

data class CandyGameUiState(
  val screenMode: GameScreenMode = GameScreenMode.HOME,
  val levelIndex: Int = 0,
  val levelConfig: LevelConfig = GAME_LEVELS.first(),
  val board: List<List<BoardCell>> = emptyList(),
  val selectedCell: GridPos? = null,
  val hintMove: Pair<GridPos, GridPos>? = null,
  val invalidSwapPair: Pair<GridPos, GridPos>? = null,
  val invalidSwapTick: Int = 0,
  val boardShakeTick: Int = 0,
  val lastPointsGained: Int = 0,
  val scorePopupTick: Int = 0,
  val comboBurstText: String? = null,
  val score: Int = 0,
  val highScore: Int = 0,
  val blitzHighScore: Int = 0,
  val highScorePerLevel: Map<Int, Int> = emptyMap(),
  val movesLeft: Int = 20,
  val blitzSecondsLeft: Int = 60,
  val isSugarRushActive: Boolean = false,
  val jellyRemaining: Int = 0,
  val iceRemaining: Int = 0,
  val cratesRemaining: Int = 0,
  val comboChain: Int = 0,
  val cheerBanner: String? = "Tap or swipe candies to match 3! 🍬",
  val activeBursts: List<ParticleBurst> = emptyList(),
  val activeBeams: List<SpecialBeamEffect> = emptyList(),
  val activeBooster: BoosterTool = BoosterTool.NONE,
  val hammerCount: Int = 3,
  val shuffleCount: Int = 3,
  val rainbowBoosterCount: Int = 2,
  val isAnimating: Boolean = false,
  val isMuted: Boolean = false,
  val isMusicMuted: Boolean = false,
  val showGuideModal: Boolean = false,
  val showWorldMapModal: Boolean = false,
  val playStatus: LevelPlayStatus = LevelPlayStatus.PLAYING,
  val unlockedLevelIndex: Int = 0,
  val starsPerLevel: Map<Int, Int> = emptyMap(),
) {
  val starsEarned: Int
    get() = when {
      score >= (levelConfig.targetScore * 1.6).toInt() -> 3
      score >= (levelConfig.targetScore * 1.15).toInt() -> 2
      score >= levelConfig.targetScore -> 1
      else -> 0
    }

  val totalStarsEarned: Int
    get() = starsPerLevel.values.sum()
}

class CandyGameViewModel(
  private val storage: CandyProgressStorage = InMemoryCandyProgressStorage(),
) : ViewModel() {
  private val engine = CandyGameEngine()
  private val sfx = CandySoundEffects()

  private val _uiState = MutableStateFlow(CandyGameUiState())
  val uiState: StateFlow<CandyGameUiState> = _uiState.asStateFlow()

  private var idleHintJob: Job? = null
  private var blitzTimerJob: Job? = null
  private var gameplayJob: Job? = null

  init {
    val saved = storage.load()
    val startIdx = saved.unlockedLevelIndex.coerceIn(0, GAME_LEVELS.lastIndex)
    sfx.isSfxMuted = saved.isSfxMuted
    sfx.updateMusicMute(saved.isMusicMuted)

    val config = GAME_LEVELS[startIdx]
    var initialBoard = engine.createInitialBoard(config)
    if (engine.findBestHintMove(initialBoard) == null) {
      initialBoard = engine.shuffleBoard(initialBoard)
    }
    val (jellyCount, iceCount, crateCount) = countBoardObstacles(initialBoard)

    _uiState.value = CandyGameUiState(
      screenMode = GameScreenMode.HOME,
      levelIndex = startIdx,
      levelConfig = config,
      board = initialBoard,
      movesLeft = config.maxMoves,
      jellyRemaining = jellyCount,
      iceRemaining = iceCount,
      cratesRemaining = crateCount,
      highScore = saved.highScorePerLevel[startIdx] ?: 0,
      blitzHighScore = saved.blitzHighScore,
      highScorePerLevel = saved.highScorePerLevel,
      unlockedLevelIndex = startIdx,
      starsPerLevel = saved.starsPerLevel,
      isMuted = saved.isSfxMuted,
      isMusicMuted = saved.isMusicMuted,
      cheerBanner = "World ${config.levelNumber}: ${config.subtitle}",
    )
    sfx.startBackgroundMusic()
  }

  override fun onCleared() {
    super.onCleared()
    idleHintJob?.cancel()
    blitzTimerJob?.cancel()
    gameplayJob?.cancel()
    sfx.release()
  }

  fun enterCampaignMode(levelIndex: Int = _uiState.value.unlockedLevelIndex) {
    _uiState.update { it.copy(screenMode = GameScreenMode.CAMPAIGN) }
    startLevel(levelIndex)
    sfx.startBackgroundMusic()
  }

  fun enterSugarBlitzMode() {
    idleHintJob?.cancel()
    blitzTimerJob?.cancel()
    gameplayJob?.cancel()

    var initialBoard = engine.createInitialBoard(SUGAR_BLITZ_CONFIG)
    if (engine.findBestHintMove(initialBoard) == null) {
      initialBoard = engine.shuffleBoard(initialBoard)
    }

    _uiState.update { prev ->
      prev.copy(
        screenMode = GameScreenMode.SUGAR_BLITZ,
        levelConfig = SUGAR_BLITZ_CONFIG,
        board = initialBoard,
        selectedCell = null,
        hintMove = null,
        invalidSwapPair = null,
        comboBurstText = null,
        lastPointsGained = 0,
        score = 0,
        highScore = prev.blitzHighScore,
        movesLeft = SUGAR_BLITZ_CONFIG.maxMoves,
        blitzSecondsLeft = 60,
        isSugarRushActive = false,
        jellyRemaining = 0,
        iceRemaining = 0,
        cratesRemaining = 0,
        comboChain = 0,
        cheerBanner = "⚡ 60-Second Sugar Blitz! Match fast!",
        activeBursts = emptyList(),
        activeBeams = emptyList(),
        activeBooster = BoosterTool.NONE,
        hammerCount = 3,
        shuffleCount = 3,
        rainbowBoosterCount = 2,
        isAnimating = false,
        showWorldMapModal = false,
        showGuideModal = false,
        playStatus = LevelPlayStatus.PLAYING,
      )
    }

    sfx.startBackgroundMusic()
    startBlitzCountdown()
    scheduleIdleHint()
  }

  fun returnToHome() {
    idleHintJob?.cancel()
    blitzTimerJob?.cancel()
    gameplayJob?.cancel()
    _uiState.update {
      it.copy(
        screenMode = GameScreenMode.HOME,
        showGuideModal = false,
        showWorldMapModal = false,
        activeBooster = BoosterTool.NONE,
        activeBursts = emptyList(),
        activeBeams = emptyList(),
        comboBurstText = null,
        isAnimating = false,
        isSugarRushActive = false,
      )
    }
  }

  fun startLevel(index: Int) {
    idleHintJob?.cancel()
    blitzTimerJob?.cancel()
    gameplayJob?.cancel()

    val safeIndex = index.coerceIn(0, GAME_LEVELS.lastIndex)
    val config = GAME_LEVELS[safeIndex]
    var initialBoard = engine.createInitialBoard(config)
    if (engine.findBestHintMove(initialBoard) == null) {
      initialBoard = engine.shuffleBoard(initialBoard)
    }

    val (jellyCount, iceCount, crateCount) = countBoardObstacles(initialBoard)

    _uiState.update { prev ->
      prev.copy(
        screenMode = GameScreenMode.CAMPAIGN,
        levelIndex = safeIndex,
        levelConfig = config,
        board = initialBoard,
        selectedCell = null,
        hintMove = null,
        invalidSwapPair = null,
        comboBurstText = null,
        lastPointsGained = 0,
        score = 0,
        highScore = prev.highScorePerLevel[safeIndex] ?: 0,
        movesLeft = config.maxMoves,
        isSugarRushActive = false,
        jellyRemaining = jellyCount,
        iceRemaining = iceCount,
        cratesRemaining = crateCount,
        comboChain = 0,
        cheerBanner = "World ${config.levelNumber}: ${config.subtitle}",
        activeBursts = emptyList(),
        activeBeams = emptyList(),
        activeBooster = BoosterTool.NONE,
        hammerCount = 3,
        shuffleCount = 3,
        rainbowBoosterCount = 2,
        isAnimating = false,
        showWorldMapModal = false,
        showGuideModal = false,
        playStatus = LevelPlayStatus.PLAYING,
      )
    }
    scheduleIdleHint()
  }

  fun toggleMute() {
    val newMuted = !_uiState.value.isMuted
    sfx.isSfxMuted = newMuted
    _uiState.update { it.copy(isMuted = newMuted) }
    persistProgress()
  }

  fun toggleMusicMute() {
    val newMuted = !_uiState.value.isMusicMuted
    sfx.updateMusicMute(newMuted)
    _uiState.update { it.copy(isMusicMuted = newMuted) }
    persistProgress()
  }

  fun toggleGuideModal(show: Boolean) {
    _uiState.update { it.copy(showGuideModal = show, showWorldMapModal = false) }
  }

  fun toggleWorldMapModal(show: Boolean) {
    _uiState.update { it.copy(showWorldMapModal = show, showGuideModal = false) }
  }

  fun cancelActiveBooster() {
    _uiState.update {
      it.copy(
        activeBooster = BoosterTool.NONE,
        cheerBanner = "Booster ready whenever you need it! 🍬",
      )
    }
    scheduleIdleHint()
  }

  fun selectBooster(tool: BoosterTool) {
    val state = _uiState.value
    if (state.isAnimating || state.playStatus != LevelPlayStatus.PLAYING) return
    scheduleIdleHint()

    if (state.activeBooster == tool) {
      _uiState.update {
        it.copy(
          activeBooster = BoosterTool.NONE,
          cheerBanner = "Booster cancelled. Keep matching! 🍬",
        )
      }
      return
    }

    when (tool) {
      BoosterTool.LOLLIPOP_HAMMER -> {
        if (state.hammerCount > 0) {
          _uiState.update {
            it.copy(
              activeBooster = BoosterTool.LOLLIPOP_HAMMER,
              selectedCell = null,
              cheerBanner = "Tap ANY candy or waffle crate to smash it! 🔨",
            )
          }
        } else {
          _uiState.update { it.copy(cheerBanner = "No Lollipop Hammers left this round!") }
        }
      }
      BoosterTool.COLOR_BOMB_DROP -> {
        if (state.rainbowBoosterCount > 0) {
          _uiState.update {
            it.copy(
              activeBooster = BoosterTool.COLOR_BOMB_DROP,
              selectedCell = null,
              cheerBanner = "Tap any candy to turn it into a Rainbow Star! 🌈",
            )
          }
        } else {
          _uiState.update { it.copy(cheerBanner = "No Rainbow Stars left this round!") }
        }
      }
      BoosterTool.NONE -> {
        _uiState.update { it.copy(activeBooster = BoosterTool.NONE) }
      }
    }
  }

  fun triggerShuffleBooster() {
    val state = _uiState.value
    if (state.isAnimating || state.playStatus != LevelPlayStatus.PLAYING) return
    if (state.shuffleCount <= 0) {
      _uiState.update { it.copy(cheerBanner = "No Shuffles left!") }
      return
    }

    sfx.playPop(2)
    val shuffled = engine.shuffleBoard(state.board)
    _uiState.update {
      it.copy(
        board = shuffled,
        shuffleCount = (it.shuffleCount - 1).coerceAtLeast(0),
        selectedCell = null,
        hintMove = null,
        activeBooster = BoosterTool.NONE,
        cheerBanner = "Board Shuffled! Fresh candies incoming! 🌀",
      )
    }
    scheduleIdleHint()
  }

  fun showHint() {
    val state = _uiState.value
    if (state.isAnimating || state.playStatus != LevelPlayStatus.PLAYING) return
    val hint = engine.findBestHintMove(state.board)
    if (hint != null) {
      sfx.playPop(1)
      _uiState.update {
        it.copy(
          hintMove = hint,
          cheerBanner = "Try swapping the glowing candies! 💡",
        )
      }
    } else {
      val shuffled = engine.shuffleBoard(state.board)
      _uiState.update {
        it.copy(
          board = shuffled,
          cheerBanner = "No moves left — Auto-Shuffled for free! 🌀",
        )
      }
    }
    scheduleIdleHint()
  }

  fun addBonusMoves() {
    _uiState.update {
      it.copy(
        movesLeft = it.movesLeft + 5,
        playStatus = LevelPlayStatus.PLAYING,
        cheerBanner = "+5 Bonus Moves! You can do it! 🌟",
      )
    }
    scheduleIdleHint()
  }

  fun onCellTapped(pos: GridPos) {
    val state = _uiState.value
    if (state.isAnimating || state.playStatus != LevelPlayStatus.PLAYING) return
    scheduleIdleHint()

    if (state.activeBooster == BoosterTool.LOLLIPOP_HAMMER) {
      applyHammerOnCell(pos)
      return
    }
    if (state.activeBooster == BoosterTool.COLOR_BOMB_DROP) {
      applyRainbowBoosterOnCell(pos)
      return
    }

    val cell = state.board.getOrNull(pos.row)?.getOrNull(pos.col) ?: return
    if (cell.obstacle != ObstacleType.NONE || cell.candy == null) {
      _uiState.update {
        it.copy(
          selectedCell = null,
          cheerBanner = "Match candies next to Waffle Crates to break them! 🧇",
        )
      }
      return
    }

    val currentSelected = state.selectedCell
    if (currentSelected == null) {
      sfx.playPop(1)
      _uiState.update { it.copy(selectedCell = pos, hintMove = null) }
    } else if (currentSelected == pos) {
      if (cell.candy.special != SpecialPower.NONE) {
        triggerDirectSpecialCandy(pos)
      } else {
        _uiState.update { it.copy(selectedCell = null) }
      }
    } else if (engine.areAdjacent(currentSelected, pos)) {
      attemptSwap(currentSelected, pos)
    } else {
      sfx.playPop(1)
      _uiState.update { it.copy(selectedCell = pos, hintMove = null) }
    }
  }

  fun onCellSwiped(from: GridPos, to: GridPos) {
    val state = _uiState.value
    if (state.isAnimating || state.playStatus != LevelPlayStatus.PLAYING) return
    if (!engine.areAdjacent(from, to)) return
    scheduleIdleHint()
    attemptSwap(from, to)
  }

  private fun startBlitzCountdown() {
    blitzTimerJob?.cancel()
    blitzTimerJob = viewModelScope.launch {
      while (_uiState.value.blitzSecondsLeft > 0 &&
        _uiState.value.screenMode == GameScreenMode.SUGAR_BLITZ &&
        _uiState.value.playStatus == LevelPlayStatus.PLAYING
      ) {
        delay(1000)
        if (_uiState.value.screenMode != GameScreenMode.SUGAR_BLITZ) return@launch
        val nextSec = (_uiState.value.blitzSecondsLeft - 1).coerceAtLeast(0)
        _uiState.update { it.copy(blitzSecondsLeft = nextSec) }
        if (nextSec == 0 && !_uiState.value.isAnimating) {
          finishBlitzRound()
          return@launch
        }
      }
    }
  }

  private fun finishBlitzRound() {
    idleHintJob?.cancel()
    blitzTimerJob?.cancel()
    sfx.playLevelWin()
    _uiState.update { prev ->
      val newBlitzBest = maxOf(prev.blitzHighScore, prev.score)
      prev.copy(
        blitzHighScore = newBlitzBest,
        highScore = newBlitzBest,
        isAnimating = false,
        activeBursts = emptyList(),
        activeBeams = emptyList(),
        comboBurstText = null,
        playStatus = LevelPlayStatus.WON,
        cheerBanner = "TIME'S UP! Awesome Sugar Blitz Score! ⚡🏆",
      )
    }
    persistProgress()
  }

  private fun scheduleIdleHint() {
    idleHintJob?.cancel()
    val state = _uiState.value
    if (state.screenMode == GameScreenMode.HOME || state.playStatus != LevelPlayStatus.PLAYING) {
      return
    }
    idleHintJob = viewModelScope.launch {
      delay(5500)
      val current = _uiState.value
      if (current.screenMode != GameScreenMode.HOME &&
        current.playStatus == LevelPlayStatus.PLAYING &&
        !current.isAnimating &&
        current.hintMove == null &&
        !current.showGuideModal &&
        !current.showWorldMapModal
      ) {
        val hint = engine.findBestHintMove(current.board)
        if (hint != null) {
          _uiState.update { it.copy(hintMove = hint) }
        }
      }
    }
  }

  private fun applyHammerOnCell(pos: GridPos) {
    idleHintJob?.cancel()
    gameplayJob = viewModelScope.launch {
      _uiState.update { it.copy(isAnimating = true, activeBooster = BoosterTool.NONE, hintMove = null) }
      sfx.playSpecialBlast()
      val smashRes = engine.smashSingleCell(_uiState.value.board, pos)
      val refilled = engine.applyGravityAndRefill(smashRes.board, _uiState.value.levelConfig.candyTypesCount)
      val (jelly, ice, crates) = countBoardObstacles(refilled)

      _uiState.update { prev ->
        val newScore = prev.score + smashRes.pointsEarned
        prev.copy(
          board = refilled,
          score = newScore,
          highScore = maxOf(prev.highScore, newScore),
          lastPointsGained = smashRes.pointsEarned,
          scorePopupTick = prev.scorePopupTick + 1,
          boardShakeTick = prev.boardShakeTick + 1,
          comboBurstText = "SMASH! 🔨",
          hammerCount = (prev.hammerCount - 1).coerceAtLeast(0),
          jellyRemaining = jelly,
          iceRemaining = ice,
          cratesRemaining = crates,
          activeBursts = smashRes.bursts,
          activeBeams = smashRes.beamEffects,
          cheerBanner = smashRes.cheerWord ?: "SMASHED! 🔨",
        )
      }
      delay(280)
      runCascadeLoop(initialCombo = 1)
    }
  }

  private fun applyRainbowBoosterOnCell(pos: GridPos) {
    val state = _uiState.value
    val cell = state.board.getOrNull(pos.row)?.getOrNull(pos.col) ?: return
    if (cell.candy == null) return

    sfx.playSpecialBlast()
    val upgraded = engine.upgradeCellToRainbow(state.board, pos)
    _uiState.update {
      it.copy(
        board = upgraded,
        rainbowBoosterCount = (it.rainbowBoosterCount - 1).coerceAtLeast(0),
        activeBooster = BoosterTool.NONE,
        selectedCell = null,
        boardShakeTick = it.boardShakeTick + 1,
        cheerBanner = "Rainbow Star ready! Swap it with any candy! 🌈",
      )
    }
    scheduleIdleHint()
  }

  private fun triggerDirectSpecialCandy(pos: GridPos) {
    val neighbor = listOf(
      GridPos(pos.row, pos.col + 1),
      GridPos(pos.row, pos.col - 1),
      GridPos(pos.row + 1, pos.col),
      GridPos(pos.row - 1, pos.col),
    ).firstOrNull { n ->
      engine.canSwap(_uiState.value.board, pos, n)
    } ?: return
    attemptSwap(pos, neighbor, forceSpecialTrigger = true)
  }

  private fun attemptSwap(a: GridPos, b: GridPos, forceSpecialTrigger: Boolean = false) {
    val state = _uiState.value
    if (!engine.canSwap(state.board, a, b)) {
      sfx.playInvalidMove()
      _uiState.update {
        it.copy(
          selectedCell = null,
          invalidSwapPair = a to b,
          invalidSwapTick = it.invalidSwapTick + 1,
        )
      }
      return
    }

    idleHintJob?.cancel()
    gameplayJob = viewModelScope.launch {
      _uiState.update {
        it.copy(
          isAnimating = true,
          selectedCell = null,
          hintMove = null,
          invalidSwapPair = null,
          comboBurstText = null,
          activeBooster = BoosterTool.NONE,
        )
      }

      val isRainbowOrDualSpecial = engine.isRainbowSwap(state.board, a, b)
      val swappedBoard = engine.swapCandies(state.board, a, b)
      _uiState.update { it.copy(board = swappedBoard) }
      delay(180)

      val hasMatch = isRainbowOrDualSpecial || forceSpecialTrigger || engine.hasAnyMatch(swappedBoard)
      if (!hasMatch) {
        sfx.playInvalidMove()
        val reverted = engine.swapCandies(swappedBoard, a, b)
        _uiState.update {
          it.copy(
            board = reverted,
            invalidSwapPair = a to b,
            invalidSwapTick = it.invalidSwapTick + 1,
            cheerBanner = "Oops! Try matching 3 of the same candy! 🍬",
          )
        }
        delay(220)
        _uiState.update { it.copy(isAnimating = false, invalidSwapPair = null) }
        scheduleIdleHint()
        return@launch
      }

      if (_uiState.value.screenMode == GameScreenMode.CAMPAIGN) {
        _uiState.update { it.copy(movesLeft = (it.movesLeft - 1).coerceAtLeast(0)) }
      }

      val firstStep = engine.resolveSpecialSwapAndMatches(
        board = swappedBoard,
        swapA = a,
        swapB = b,
        comboMultiplier = 1,
      )

      if (firstStep.hadMatches) {
        if (isRainbowOrDualSpecial || firstStep.beamEffects.isNotEmpty()) {
          sfx.playSpecialBlast()
        } else {
          sfx.playPop(1)
        }
        applyStepToUi(firstStep, combo = 1, forceShake = isRainbowOrDualSpecial || firstStep.beamEffects.isNotEmpty())
        delay(260)
        val afterGravity = engine.applyGravityAndRefill(
          firstStep.board,
          _uiState.value.levelConfig.candyTypesCount,
        )
        _uiState.update { it.copy(board = afterGravity, activeBursts = emptyList(), activeBeams = emptyList()) }
        delay(200)
      }

      runCascadeLoop(initialCombo = 2)
    }
  }

  private suspend fun runCascadeLoop(initialCombo: Int) {
    var combo = initialCombo
    while (true) {
      val currentBoard = _uiState.value.board
      val step = engine.resolveSpecialSwapAndMatches(
        board = currentBoard,
        comboMultiplier = combo,
      )
      if (!step.hadMatches) break

      if (step.beamEffects.isNotEmpty()) sfx.playSpecialBlast() else sfx.playPop(combo)
      applyStepToUi(step, combo, forceShake = combo >= 2 || step.beamEffects.isNotEmpty())
      delay(260)

      val refilled = engine.applyGravityAndRefill(
        step.board,
        _uiState.value.levelConfig.candyTypesCount,
      )
      _uiState.update { it.copy(board = refilled, activeBursts = emptyList(), activeBeams = emptyList()) }
      delay(200)
      combo++
    }

    // Ensure at least one valid move exists; if not, auto-shuffle
    var finalBoard = _uiState.value.board
    if (engine.findBestHintMove(finalBoard) == null) {
      finalBoard = engine.shuffleBoard(finalBoard)
    }

    val currentState = _uiState.value

    if (currentState.screenMode == GameScreenMode.SUGAR_BLITZ) {
      if (currentState.blitzSecondsLeft <= 0) {
        finishBlitzRound()
        return
      }
      _uiState.update {
        it.copy(
          board = finalBoard,
          activeBursts = emptyList(),
          activeBeams = emptyList(),
          comboBurstText = null,
          isAnimating = false,
        )
      }
      scheduleIdleHint()
      return
    }

    val (jellyLeft, iceLeft, cratesLeft) = countBoardObstacles(finalBoard)
    val allGoalsCleared = jellyLeft == 0 && iceLeft == 0 && cratesLeft == 0 &&
      currentState.score >= currentState.levelConfig.targetScore

    if (allGoalsCleared && currentState.movesLeft > 0) {
      finalBoard = runSugarRushFinale(finalBoard)
    }

    val finalCheckState = _uiState.value
    val (finalJelly, finalIce, finalCrates) = countBoardObstacles(finalBoard)
    val newStatus = when {
      allGoalsCleared -> LevelPlayStatus.WON
      finalCheckState.movesLeft <= 0 -> LevelPlayStatus.OUT_OF_MOVES
      else -> LevelPlayStatus.PLAYING
    }

    if (newStatus == LevelPlayStatus.WON) {
      sfx.playLevelWin()
    }

    _uiState.update { prev ->
      val earnedStars = maxOf(1, prev.starsEarned)
      val updatedStars = if (newStatus == LevelPlayStatus.WON) {
        val oldStars = prev.starsPerLevel[prev.levelIndex] ?: 0
        prev.starsPerLevel + (prev.levelIndex to maxOf(oldStars, earnedStars))
      } else {
        prev.starsPerLevel
      }
      val updatedLevelHighs = if (newStatus == LevelPlayStatus.WON) {
        val oldHigh = prev.highScorePerLevel[prev.levelIndex] ?: 0
        prev.highScorePerLevel + (prev.levelIndex to maxOf(oldHigh, prev.score))
      } else {
        prev.highScorePerLevel
      }
      val newUnlocked = if (newStatus == LevelPlayStatus.WON) {
        maxOf(prev.unlockedLevelIndex, (prev.levelIndex + 1).coerceAtMost(GAME_LEVELS.lastIndex))
      } else {
        prev.unlockedLevelIndex
      }

      prev.copy(
        board = finalBoard,
        jellyRemaining = finalJelly,
        iceRemaining = finalIce,
        cratesRemaining = finalCrates,
        activeBursts = emptyList(),
        activeBeams = emptyList(),
        comboBurstText = null,
        isSugarRushActive = false,
        isAnimating = false,
        playStatus = newStatus,
        unlockedLevelIndex = newUnlocked,
        starsPerLevel = updatedStars,
        highScorePerLevel = updatedLevelHighs,
        cheerBanner = when (newStatus) {
          LevelPlayStatus.WON -> "LEVEL COMPLETE! Super Sweet Victory! 🏆🎉"
          LevelPlayStatus.OUT_OF_MOVES -> "Out of moves! Grab +5 Bonus Moves or Try Again! 💪"
          LevelPlayStatus.PLAYING -> prev.cheerBanner
        },
      )
    }

    if (newStatus == LevelPlayStatus.WON) {
      persistProgress()
    } else if (newStatus == LevelPlayStatus.PLAYING) {
      scheduleIdleHint()
    }
  }

  private suspend fun runSugarRushFinale(startBoard: List<List<BoardCell>>): List<List<BoardCell>> {
    var board = startBoard
    val totalMoves = _uiState.value.movesLeft
    val animatedBlasts = minOf(totalMoves, 8)

    _uiState.update {
      it.copy(
        isSugarRushActive = true,
        cheerBanner = "🎉 SUGAR RUSH! Bonus Moves Blast! 🎉",
        comboBurstText = "SUGAR RUSH! 🚀",
      )
    }

    for (i in 0 until animatedBlasts) {
      val rushStep = engine.triggerSugarRushMove(board)
      sfx.playSugarRushTick(i)
      _uiState.update { prev ->
        val updatedScore = prev.score + rushStep.pointsEarned
        prev.copy(
          board = rushStep.board,
          movesLeft = (prev.movesLeft - 1).coerceAtLeast(0),
          score = updatedScore,
          highScore = maxOf(prev.highScore, updatedScore),
          lastPointsGained = rushStep.pointsEarned,
          scorePopupTick = prev.scorePopupTick + 1,
          boardShakeTick = prev.boardShakeTick + 1,
          activeBursts = rushStep.bursts,
          activeBeams = rushStep.beamEffects,
        )
      }
      delay(200)
      board = engine.applyGravityAndRefill(rushStep.board, _uiState.value.levelConfig.candyTypesCount)
      _uiState.update {
        it.copy(
          board = board,
          activeBursts = emptyList(),
          activeBeams = emptyList(),
        )
      }
      delay(140)
    }

    val remaining = _uiState.value.movesLeft
    if (remaining > 0) {
      val extraBonus = remaining * 350
      _uiState.update { prev ->
        val updatedScore = prev.score + extraBonus
        prev.copy(
          movesLeft = 0,
          score = updatedScore,
          highScore = maxOf(prev.highScore, updatedScore),
          lastPointsGained = extraBonus,
          scorePopupTick = prev.scorePopupTick + 1,
        )
      }
    }

    return board
  }

  private fun applyStepToUi(step: MatchStepResult, combo: Int, forceShake: Boolean = false) {
    val (jellyLeft, iceLeft, cratesLeft) = countBoardObstacles(step.board)
    _uiState.update { prev ->
      val updatedScore = prev.score + step.pointsEarned
      val shouldShake = forceShake || step.bursts.size >= 5 || combo >= 2
      val burstCallout = when {
        combo >= 3 -> "${combo}x MEGA COMBO! 🔥"
        combo == 2 -> "2x SWEET COMBO! ✨"
        step.beamEffects.size >= 3 -> step.cheerWord ?: "MEGA BLAST! 💥"
        step.bursts.size >= 5 -> step.cheerWord ?: "SUGAR BLAST! 💥"
        else -> null
      }
      prev.copy(
        board = step.board,
        score = updatedScore,
        highScore = maxOf(prev.highScore, updatedScore),
        lastPointsGained = step.pointsEarned,
        scorePopupTick = prev.scorePopupTick + 1,
        boardShakeTick = if (shouldShake) prev.boardShakeTick + 1 else prev.boardShakeTick,
        comboBurstText = burstCallout,
        jellyRemaining = jellyLeft,
        iceRemaining = iceLeft,
        cratesRemaining = cratesLeft,
        comboChain = combo,
        activeBursts = step.bursts,
        activeBeams = step.beamEffects,
        cheerBanner = if (combo > 1) "${step.cheerWord ?: "SWEET!"} (${combo}x COMBO!)" else step.cheerWord,
      )
    }
  }

  private fun persistProgress() {
    val state = _uiState.value
    storage.save(
      SavedGameProgress(
        unlockedLevelIndex = state.unlockedLevelIndex,
        starsPerLevel = state.starsPerLevel,
        highScorePerLevel = state.highScorePerLevel,
        blitzHighScore = state.blitzHighScore,
        isSfxMuted = state.isMuted,
        isMusicMuted = state.isMusicMuted,
      )
    )
  }

  private fun countBoardObstacles(board: List<List<BoardCell>>): Triple<Int, Int, Int> {
    var jelly = 0
    var ice = 0
    var crates = 0
    for (row in board) {
      for (cell in row) {
        if (cell.hasJelly) jelly++
        if (cell.iceLayers > 0) ice++
        if (cell.obstacle == ObstacleType.WAFFLE_CRATE) crates++
      }
    }
    return Triple(jelly, ice, crates)
  }
}
