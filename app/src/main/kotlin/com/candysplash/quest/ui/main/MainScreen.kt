package com.candysplash.quest.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.candysplash.quest.data.SharedPrefsCandyProgressStorage
import com.candysplash.quest.game.BoosterTool
import com.candysplash.quest.game.CandyGameUiState
import com.candysplash.quest.game.CandyGameViewModel
import com.candysplash.quest.game.CandyTile
import com.candysplash.quest.game.CandyType
import com.candysplash.quest.game.GAME_LEVELS
import com.candysplash.quest.game.GameScreenMode
import com.candysplash.quest.game.GridPos
import com.candysplash.quest.game.LevelPlayStatus
import com.candysplash.quest.game.SpecialPower
import com.candysplash.quest.ui.theme.CandySplashQuestTheme
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class WorldVisualTheme(
  val emoji: String,
  val bgTop: Color,
  val bgMid: Color,
  val bgBottom: Color,
  val accent: Color,
  val panelBg: Color,
)

private fun worldThemeFor(levelIndex: Int): WorldVisualTheme = when (levelIndex % 12) {
  0 -> WorldVisualTheme("🍓", Color(0xFF4A044E), Color(0xFF86198F), Color(0xFFBE185D), Color(0xFFF472B6), Color(0xFF2E1065))
  1 -> WorldVisualTheme("❄️", Color(0xFF0C4A6E), Color(0xFF1D4ED8), Color(0xFF4338CA), Color(0xFF38BDF8), Color(0xFF172554))
  2 -> WorldVisualTheme("🧇", Color(0xFF451A03), Color(0xFF92400E), Color(0xFF701A75), Color(0xFFFBBF24), Color(0xFF3B1508))
  3 -> WorldVisualTheme("🎪", Color(0xFF3B0764), Color(0xFF7E22CE), Color(0xFFDB2777), Color(0xFFFFEA00), Color(0xFF2E1065))
  4 -> WorldVisualTheme("🏰", Color(0xFF31105E), Color(0xFF9D174D), Color(0xFFEA580C), Color(0xFFFFD54F), Color(0xFF2A0D4E))
  5 -> WorldVisualTheme("🍋", Color(0xFF164E63), Color(0xFF0E7490), Color(0xFF047857), Color(0xFFFDE047), Color(0xFF083344))
  6 -> WorldVisualTheme("🧊", Color(0xFF1E1B4B), Color(0xFF1E40AF), Color(0xFF0369A1), Color(0xFF7DD3FC), Color(0xFF0F172A))
  7 -> WorldVisualTheme("🍯", Color(0xFF431407), Color(0xFFB45309), Color(0xFF9A3412), Color(0xFFFCD34D), Color(0xFF2E1206))
  8 -> WorldVisualTheme("🫐", Color(0xFF1E1B4B), Color(0xFF4338CA), Color(0xFF6D28D9), Color(0xFF93C5FD), Color(0xFF1E1B4B))
  9 -> WorldVisualTheme("🐻", Color(0xFF064E3B), Color(0xFF15803D), Color(0xFF0F766E), Color(0xFFA3E635), Color(0xFF052E16))
  10 -> WorldVisualTheme("🌌", Color(0xFF0F172A), Color(0xFF3B0764), Color(0xFF701A75), Color(0xFFE879F9), Color(0xFF1E1B4B))
  else -> WorldVisualTheme("👑", Color(0xFF4C0519), Color(0xFF9F1239), Color(0xFFB45309), Color(0xFFFFEA00), Color(0xFF3B0764))
}

private val blitzTheme = WorldVisualTheme(
  emoji = "⚡",
  bgTop = Color(0xFF3B0764),
  bgMid = Color(0xFFBE185D),
  bgBottom = Color(0xFFEA580C),
  accent = Color(0xFFFFEA00),
  panelBg = Color(0xFF2E1065),
)

@Composable
fun MainScreen(
  onItemClick: (NavKey) -> Unit = {},
  modifier: Modifier = Modifier,
  gameViewModel: CandyGameViewModel = run {
    val appContext = LocalContext.current.applicationContext
    viewModel { CandyGameViewModel(SharedPrefsCandyProgressStorage(appContext)) }
  },
) {
  val state by gameViewModel.uiState.collectAsStateWithLifecycle()
  CandySplashGameContent(
    state = state,
    onPlayWorld = gameViewModel::enterCampaignMode,
    onPlayBlitz = gameViewModel::enterSugarBlitzMode,
    onReturnHome = gameViewModel::returnToHome,
    onSelectLevel = gameViewModel::startLevel,
    onCellTapped = gameViewModel::onCellTapped,
    onCellSwiped = gameViewModel::onCellSwiped,
    onSelectBooster = gameViewModel::selectBooster,
    onCancelBooster = gameViewModel::cancelActiveBooster,
    onShuffle = gameViewModel::triggerShuffleBooster,
    onHint = gameViewModel::showHint,
    onToggleMute = gameViewModel::toggleMute,
    onToggleMusicMute = gameViewModel::toggleMusicMute,
    onToggleGuide = gameViewModel::toggleGuideModal,
    onToggleWorldMap = gameViewModel::toggleWorldMapModal,
    onAddBonusMoves = gameViewModel::addBonusMoves,
    modifier = modifier,
  )
}

@Composable
fun CandySplashGameContent(
  state: CandyGameUiState,
  onPlayWorld: (Int) -> Unit,
  onPlayBlitz: () -> Unit,
  onReturnHome: () -> Unit,
  onSelectLevel: (Int) -> Unit,
  onCellTapped: (GridPos) -> Unit,
  onCellSwiped: (GridPos, GridPos) -> Unit,
  onSelectBooster: (BoosterTool) -> Unit,
  onCancelBooster: () -> Unit,
  onShuffle: () -> Unit,
  onHint: () -> Unit,
  onToggleMute: () -> Unit,
  onToggleMusicMute: () -> Unit,
  onToggleGuide: (Boolean) -> Unit,
  onToggleWorldMap: (Boolean) -> Unit,
  onAddBonusMoves: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val theme = remember(state.levelIndex, state.screenMode) {
    if (state.screenMode == GameScreenMode.SUGAR_BLITZ) blitzTheme else worldThemeFor(state.levelIndex)
  }

  Box(modifier = modifier.fillMaxSize()) {
    WorldAnimatedBackdrop(theme = theme)

    if (state.screenMode == GameScreenMode.HOME) {
      CandyHomeScreen(
        state = state,
        theme = theme,
        onPlayWorld = onPlayWorld,
        onPlayBlitz = onPlayBlitz,
        onOpenWorldMap = { onToggleWorldMap(true) },
        onToggleMute = onToggleMute,
        onToggleMusicMute = onToggleMusicMute,
        onOpenGuide = { onToggleGuide(true) },
      )
    } else {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .safeDrawingPadding()
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        PortraitTopHud(
          state = state,
          theme = theme,
          onReturnHome = onReturnHome,
          onOpenWorldMap = { onToggleWorldMap(true) },
          onToggleMute = onToggleMute,
          onToggleMusicMute = onToggleMusicMute,
          onOpenGuide = { onToggleGuide(true) },
          onRestartLevel = {
            if (state.screenMode == GameScreenMode.SUGAR_BLITZ) onPlayBlitz() else onSelectLevel(state.levelIndex)
          },
        )

        InteractiveCheerBanner(
          cheerText = state.cheerBanner,
          activeBooster = state.activeBooster,
          accentColor = theme.accent,
          onCancelBooster = onCancelBooster,
        )

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          CandyBoardCanvas(
            board = state.board,
            selectedCell = state.selectedCell,
            hintMove = state.hintMove,
            activeBursts = state.activeBursts,
            activeBeams = state.activeBeams,
            activeBooster = state.activeBooster,
            invalidSwapPair = state.invalidSwapPair,
            invalidSwapTick = state.invalidSwapTick,
            boardShakeTick = state.boardShakeTick,
            accentBorderColor = theme.accent,
            onCellTapped = onCellTapped,
            onCellSwiped = onCellSwiped,
            modifier = Modifier.fillMaxSize(),
          )

          androidx.compose.animation.AnimatedVisibility(
            visible = state.comboBurstText != null,
            enter = scaleIn(
              animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
              )
            ) + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier.align(Alignment.Center),
          ) {
            ComboCalloutBadge(text = state.comboBurstText.orEmpty())
          }
        }

        PortraitBottomBoosterDock(
          state = state,
          theme = theme,
          onSelectBooster = onSelectBooster,
          onShuffle = onShuffle,
          onHint = onHint,
        )
      }
    }

    // World Map Modal (12 Worlds)
    AnimatedVisibility(
      visible = state.showWorldMapModal,
      enter = fadeIn() + scaleIn(initialScale = 0.92f),
      exit = fadeOut() + scaleOut(targetScale = 0.92f),
    ) {
      WorldMapModal(
        state = state,
        onSelectWorld = onPlayWorld,
        onDismiss = { onToggleWorldMap(false) },
      )
    }

    // How-to-Play Guide Modal
    AnimatedVisibility(
      visible = state.showGuideModal,
      enter = fadeIn() + scaleIn(initialScale = 0.92f),
      exit = fadeOut() + scaleOut(targetScale = 0.92f),
    ) {
      HowToPlayModal(
        onDismiss = { onToggleGuide(false) },
      )
    }

    // Victory / Time's Up / Out-of-Moves Overlay
    AnimatedVisibility(
      visible = state.screenMode != GameScreenMode.HOME && state.playStatus != LevelPlayStatus.PLAYING,
      enter = fadeIn() + scaleIn(initialScale = 0.9f),
      exit = fadeOut(),
    ) {
      LevelResultOverlay(
        state = state,
        onReplay = {
          if (state.screenMode == GameScreenMode.SUGAR_BLITZ) onPlayBlitz() else onSelectLevel(state.levelIndex)
        },
        onNextLevel = {
          val nextIdx = (state.levelIndex + 1) % GAME_LEVELS.size
          onSelectLevel(nextIdx)
        },
        onReturnHome = onReturnHome,
        onAddBonusMoves = onAddBonusMoves,
      )
    }
  }
}

@Composable
private fun CandyHomeScreen(
  state: CandyGameUiState,
  theme: WorldVisualTheme,
  onPlayWorld: (Int) -> Unit,
  onPlayBlitz: () -> Unit,
  onOpenWorldMap: () -> Unit,
  onToggleMute: () -> Unit,
  onToggleMusicMute: () -> Unit,
  onOpenGuide: () -> Unit,
) {
  val infinite = rememberInfiniteTransition(label = "homeMascots")
  val bounce by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (2 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2600, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "mascotBounce",
  )
  val sparkleAngle by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3600, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "mascotSparkle",
  )

  val mascots = remember {
    listOf(
      CandyTile(1L, CandyType.STRAWBERRY),
      CandyTile(2L, CandyType.LEMON),
      CandyTile(3L, CandyType.BLUEBERRY, SpecialPower.RAINBOW_STAR),
      CandyTile(4L, CandyType.APPLE),
      CandyTile(5L, CandyType.TANGERINE),
    )
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .safeDrawingPadding()
      .padding(horizontal = 20.dp, vertical = 14.dp)
      .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Top Quick Audio & Guide Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.End,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        RoundIconAction(
          icon = if (state.isMuted) "🔇" else "🔊",
          bgColor = Color(0xFF7E22CE),
          onClick = onToggleMute,
        )
        RoundIconAction(
          icon = if (state.isMusicMuted) "🔕" else "🎵",
          bgColor = Color(0xFF2563EB),
          onClick = onToggleMusicMute,
        )
        RoundIconAction(
          icon = "❓",
          bgColor = Color(0xFF059669),
          onClick = onOpenGuide,
        )
      }
    }

    // Animated Mascots & Title Logo
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(92.dp)
      ) {
        val spacing = size.width / (mascots.size + 1)
        val baseY = size.height * 0.56f
        val rad = minOf(spacing * 0.36f, size.height * 0.36f)
        mascots.forEachIndexed { idx, candy ->
          val cx = spacing * (idx + 1)
          val cy = baseY + sin(bounce + idx * 0.9f) * 10f
          drawCuteCandy(
            candy = candy,
            center = Offset(cx, cy),
            radius = rad,
            sparkleAngle = sparkleAngle,
            isBlinking = false,
            isExcited = idx == 2,
          )
        }
      }

      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(24.dp))
          .background(
            Brush.verticalGradient(
              colors = listOf(Color(0xFF6B21A8).copy(alpha = 0.9f), Color(0xFF3B0764).copy(alpha = 0.95f))
            )
          )
          .border(2.5.dp, Color(0xFFFFEA00), RoundedCornerShape(24.dp))
          .padding(horizontal = 24.dp, vertical = 14.dp),
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "CANDY SPLASH",
            color = Color(0xFFFFEA00),
            fontWeight = FontWeight.Black,
            fontSize = 30.sp,
            style = TextStyle(
              shadow = Shadow(
                color = Color(0xFF9D174D),
                offset = Offset(2f, 4f),
                blurRadius = 6f,
              )
            ),
          )
          Text(
            text = "✨ QUEST ✨",
            color = Color(0xFFFBCFE8),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            letterSpacing = 4.sp,
          )
        }
      }
    }

    // Player Trophy Card
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(theme.panelBg.copy(alpha = 0.86f))
        .border(2.dp, theme.accent.copy(alpha = 0.78f), RoundedCornerShape(20.dp))
        .padding(horizontal = 12.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      StatBadge(
        label = "STARS",
        value = "⭐ ${state.totalStarsEarned}/${GAME_LEVELS.size * 3}",
        accentColor = Color(0xFFFFEA00),
        modifier = Modifier.weight(1f),
      )
      StatBadge(
        label = "WORLD",
        value = "${state.unlockedLevelIndex + 1}/${GAME_LEVELS.size}",
        accentColor = Color(0xFF4ADE80),
        modifier = Modifier.weight(0.9f),
      )
      StatBadge(
        label = "BLITZ BEST",
        value = "⚡ ${state.blitzHighScore}",
        accentColor = Color(0xFF38BDF8),
        modifier = Modifier.weight(1f),
      )
    }

    // Primary Mode Buttons
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      GlossyCardButton(
        bgTop = Color(0xFF4ADE80),
        bgBottom = Color(0xFF16A34A),
        borderColor = Color(0xFFFFF9C4),
        onClick = { onPlayWorld(state.unlockedLevelIndex) },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp, horizontal = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "▶ PLAY WORLD ${state.unlockedLevelIndex + 1}",
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
          )
          Text(
            text = GAME_LEVELS[state.unlockedLevelIndex].title,
            color = Color(0xFFDCFCE7),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
          )
        }
      }

      GlossyCardButton(
        bgTop = Color(0xFFFF5C93),
        bgBottom = Color(0xFFD81B60),
        borderColor = Color(0xFFFFEA00),
        onClick = onPlayBlitz,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "⚡ SUGAR BLITZ (60s)",
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 17.sp,
          )
          Text(
            text = "Fast arcade rush! Beat your high score!",
            color = Color(0xFFFCE7F3),
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
          )
        }
      }

      GlossyCardButton(
        bgTop = Color(0xFF8B5CF6),
        bgBottom = Color(0xFF5B21B6),
        borderColor = Color(0xFFDDD6FE),
        onClick = onOpenWorldMap,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "🗺️ WORLD MAP (${GAME_LEVELS.size} WORLDS)",
          color = Color.White,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 15.sp,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        )
      }
    }
  }
}

@Composable
private fun WorldAnimatedBackdrop(theme: WorldVisualTheme) {
  val infinite = rememberInfiniteTransition(label = "backdropFloat")
  val phase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (2 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 9000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "floatPhase",
  )

  Canvas(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(theme.bgTop, theme.bgMid, theme.bgBottom),
        )
      )
  ) {
    val w = size.width
    val h = size.height
    val orbs = listOf(
      Triple(0.14f, 0.14f, 52f),
      Triple(0.86f, 0.18f, 64f),
      Triple(0.20f, 0.52f, 58f),
      Triple(0.84f, 0.58f, 48f),
      Triple(0.16f, 0.86f, 60f),
      Triple(0.82f, 0.88f, 54f),
    )
    orbs.forEachIndexed { idx, (fx, fy, rad) ->
      val dx = cos(phase + idx * 1.1f) * 16f
      val dy = sin(phase + idx * 0.9f) * 14f
      val cx = w * fx + dx
      val cy = h * fy + dy
      drawCircle(
        color = theme.accent.copy(alpha = 0.12f),
        radius = rad,
        center = Offset(cx, cy),
      )
      drawCircle(
        color = Color.White.copy(alpha = 0.08f),
        radius = rad * 0.45f,
        center = Offset(cx - rad * 0.2f, cy - rad * 0.2f),
      )
    }
  }
}

@Composable
private fun PortraitTopHud(
  state: CandyGameUiState,
  theme: WorldVisualTheme,
  onReturnHome: () -> Unit,
  onOpenWorldMap: () -> Unit,
  onToggleMute: () -> Unit,
  onToggleMusicMute: () -> Unit,
  onOpenGuide: () -> Unit,
  onRestartLevel: () -> Unit,
) {
  val isBlitz = state.screenMode == GameScreenMode.SUGAR_BLITZ
  val animatedScore by animateIntAsState(
    targetValue = state.score,
    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
    label = "animatedScore",
  )

  var showScoreDelta by remember { mutableStateOf(false) }
  LaunchedEffect(state.scorePopupTick) {
    if (state.scorePopupTick > 0 && state.lastPointsGained > 0) {
      showScoreDelta = true
      delay(650)
      showScoreDelta = false
    }
  }

  val lowTimeOrMoves = if (isBlitz) state.blitzSecondsLeft <= 10 else state.movesLeft <= 5
  val lowMovesPulse = rememberInfiniteTransition(label = "lowMoves")
  val movesScale by lowMovesPulse.animateFloat(
    initialValue = 1f,
    targetValue = if (lowTimeOrMoves) 1.07f else 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(420, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "movesScale",
  )

  val goalDenominator = if (isBlitz) maxOf(3000, state.blitzHighScore).toFloat() else state.levelConfig.targetScore.toFloat()
  val targetProgress = (state.score.toFloat() / goalDenominator).coerceIn(0f, 1f)
  val animatedProgress by animateFloatAsState(
    targetValue = targetProgress,
    animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
    label = "starProgress",
  )

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(theme.panelBg.copy(alpha = 0.85f))
      .border(2.dp, theme.accent.copy(alpha = 0.72f), RoundedCornerShape(20.dp))
      .padding(horizontal = 10.dp, vertical = 9.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Row 1: Home + World Picker / Blitz Badge + Audio + Guide + Reset
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      RoundIconAction(
        icon = "🏠",
        bgColor = Color(0xFFDB2777),
        size = 30.dp,
        onClick = onReturnHome,
      )

      GlossyCardButton(
        bgTop = Color(0xFF7E22CE),
        bgBottom = Color(0xFF581C87),
        borderColor = theme.accent,
        onClick = { if (!isBlitz) onOpenWorldMap() },
        modifier = Modifier.weight(1f),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 5.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (isBlitz) {
              "⚡ SUGAR BLITZ 60s"
            } else {
              "${theme.emoji} W${state.levelConfig.levelNumber}: ${state.levelConfig.title}"
            },
            color = Color(0xFFFFF59D),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          if (!isBlitz) {
            Text(text = "🗺️", fontSize = 12.sp)
          }
        }
      }

      RoundIconAction(
        icon = if (state.isMuted) "🔇" else "🔊",
        bgColor = Color(0xFF7E22CE),
        size = 30.dp,
        onClick = onToggleMute,
      )
      RoundIconAction(
        icon = if (state.isMusicMuted) "🔕" else "🎵",
        bgColor = Color(0xFF2563EB),
        size = 30.dp,
        onClick = onToggleMusicMute,
      )
      RoundIconAction(
        icon = "❓",
        bgColor = Color(0xFF059669),
        size = 30.dp,
        onClick = onOpenGuide,
      )
      RoundIconAction(
        icon = "🔄",
        bgColor = Color(0xFF475569),
        size = 30.dp,
        onClick = onRestartLevel,
      )
    }

    // Row 2: Moves or Timer, Rolling Score & Obstacle Target Chips
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      StatBadge(
        label = if (isBlitz) "TIME" else "MOVES",
        value = if (isBlitz) "⏱️ ${state.blitzSecondsLeft}s" else "${state.movesLeft}",
        accentColor = if (lowTimeOrMoves) Color(0xFFFF5252) else Color(0xFF00E676),
        modifier = Modifier
          .weight(0.95f)
          .scale(movesScale),
      )

      Box(modifier = Modifier.weight(1.25f)) {
        StatBadge(
          label = "SCORE",
          value = "$animatedScore",
          accentColor = Color(0xFFFFEA00),
          modifier = Modifier.fillMaxWidth(),
        )
        androidx.compose.animation.AnimatedVisibility(
          visible = showScoreDelta,
          enter = fadeIn() + slideInVertically { it / 2 },
          exit = fadeOut() + slideOutVertically { -it / 2 },
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(end = 5.dp, top = 2.dp),
        ) {
          Text(
            text = "+${state.lastPointsGained}",
            color = Color(0xFF4ADE80),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
          )
        }
      }

      if (!isBlitz && state.levelConfig.targetJelly > 0) {
        ObstacleGoalChip(
          icon = "🟨",
          name = "Jelly",
          remaining = state.jellyRemaining,
          modifier = Modifier.weight(0.75f),
        )
      }
      if (!isBlitz && state.levelConfig.targetIce > 0) {
        ObstacleGoalChip(
          icon = "🧊",
          name = "Ice",
          remaining = state.iceRemaining,
          modifier = Modifier.weight(0.75f),
        )
      }
      if (!isBlitz && state.levelConfig.targetCrates > 0) {
        ObstacleGoalChip(
          icon = "🧇",
          name = "Waffle",
          remaining = state.cratesRemaining,
          modifier = Modifier.weight(0.75f),
        )
      }
      if (isBlitz) {
        StatBadge(
          label = "BEST",
          value = "${maxOf(state.blitzHighScore, state.score)}",
          accentColor = Color(0xFF38BDF8),
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Row 3: Animated Star / Blitz Progress Bar
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = if (isBlitz) "⚡ Best ${state.blitzHighScore}" else "Goal ${state.levelConfig.targetScore}",
        color = Color(0xFFE9D5FF),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
      )
      Box(
        modifier = Modifier
          .weight(1f)
          .height(9.dp)
          .clip(RoundedCornerShape(5.dp))
          .background(Color.Black.copy(alpha = 0.35f))
          .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(5.dp)),
      ) {
        Box(
          modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(animatedProgress)
            .clip(RoundedCornerShape(5.dp))
            .background(
              Brush.horizontalGradient(
                colors = listOf(Color(0xFFFFA000), Color(0xFFFFEA00), Color(0xFFFFF59D))
              )
            ),
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (starIdx in 1..3) {
          val earned = state.starsEarned >= starIdx
          val starScale by animateFloatAsState(
            targetValue = if (earned) 1.18f else 0.88f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "star$starIdx",
          )
          Text(
            text = if (earned) "⭐" else "☆",
            fontSize = 13.sp,
            color = if (earned) Color(0xFFFFEA00) else Color(0xFF94A3B8),
            modifier = Modifier.scale(starScale),
          )
        }
      }
    }
  }
}

@Composable
private fun PortraitBottomBoosterDock(
  state: CandyGameUiState,
  theme: WorldVisualTheme,
  onSelectBooster: (BoosterTool) -> Unit,
  onShuffle: () -> Unit,
  onHint: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(theme.panelBg.copy(alpha = 0.86f))
      .border(2.dp, Color(0xFF38BDF8).copy(alpha = 0.72f), RoundedCornerShape(20.dp))
      .padding(horizontal = 8.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(7.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    PortraitBoosterTile(
      icon = "🔨",
      title = "Hammer",
      count = state.hammerCount,
      isSelected = state.activeBooster == BoosterTool.LOLLIPOP_HAMMER,
      topColor = Color(0xFFFF5C93),
      bottomColor = Color(0xFFD81B60),
      onClick = { onSelectBooster(BoosterTool.LOLLIPOP_HAMMER) },
      modifier = Modifier.weight(1f),
    )

    PortraitBoosterTile(
      icon = "🌈",
      title = "Rainbow",
      count = state.rainbowBoosterCount,
      isSelected = state.activeBooster == BoosterTool.COLOR_BOMB_DROP,
      topColor = Color(0xFFC084FC),
      bottomColor = Color(0xFF7E22CE),
      onClick = { onSelectBooster(BoosterTool.COLOR_BOMB_DROP) },
      modifier = Modifier.weight(1f),
    )

    PortraitBoosterTile(
      icon = "🌀",
      title = "Shuffle",
      count = state.shuffleCount,
      isSelected = false,
      topColor = Color(0xFF38BDF8),
      bottomColor = Color(0xFF0284C7),
      onClick = onShuffle,
      modifier = Modifier.weight(1f),
    )

    GlossyCardButton(
      bgTop = Color(0xFFFACC15),
      bgBottom = Color(0xFFCA8A04),
      borderColor = Color(0xFFFFF9C4),
      onClick = onHint,
      modifier = Modifier.weight(0.88f),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        Text(text = "💡", fontSize = 18.sp)
        Text(
          text = "Hint",
          color = Color(0xFF1E1B4B),
          fontWeight = FontWeight.Black,
          fontSize = 11.5.sp,
        )
      }
    }
  }
}

@Composable
private fun PortraitBoosterTile(
  icon: String,
  title: String,
  count: Int,
  isSelected: Boolean,
  topColor: Color,
  bottomColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val activePulse = rememberInfiniteTransition(label = "boosterPulse")
  val pulseScale by activePulse.animateFloat(
    initialValue = 1f,
    targetValue = if (isSelected) 1.06f else 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(420, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "boosterPulseScale",
  )

  val borderColor = if (isSelected) Color(0xFFFFEA00) else Color.White.copy(alpha = 0.55f)
  val alpha = if (count > 0 || isSelected) 1f else 0.5f

  GlossyCardButton(
    bgTop = topColor.copy(alpha = alpha),
    bgBottom = bottomColor.copy(alpha = alpha),
    borderColor = borderColor,
    onClick = onClick,
    modifier = modifier.scale(pulseScale),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 6.dp, horizontal = 4.dp),
    ) {
      Column(
        modifier = Modifier.align(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        Text(text = icon, fontSize = 18.sp)
        Text(
          text = title,
          color = Color.White,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 11.sp,
          maxLines = 1,
        )
      }
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .clip(CircleShape)
          .background(Color.Black.copy(alpha = 0.42f))
          .padding(horizontal = 5.dp, vertical = 1.dp),
      ) {
        Text(
          text = "$count",
          color = Color(0xFFFFEA00),
          fontWeight = FontWeight.Black,
          fontSize = 10.sp,
        )
      }
    }
  }
}

@Composable
private fun InteractiveCheerBanner(
  cheerText: String?,
  activeBooster: BoosterTool,
  accentColor: Color,
  onCancelBooster: () -> Unit,
) {
  val isBoosterArmed = activeBooster != BoosterTool.NONE
  val borderCol = if (isBoosterArmed) Color(0xFFFFEA00) else accentColor.copy(alpha = 0.85f)
  val bgCol = if (isBoosterArmed) Color(0xFF9D174D) else Color(0xFF2E1065).copy(alpha = 0.88f)

  Row(
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .background(bgCol)
      .border(1.5.dp, borderCol, RoundedCornerShape(50))
      .padding(horizontal = 12.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    AnimatedContent(
      targetState = cheerText ?: "Swipe or tap candies to match 3! 🍭",
      transitionSpec = {
        (fadeIn(tween(180)) + slideInVertically { it / 2 })
          .togetherWith(fadeOut(tween(140)) + slideOutVertically { -it / 2 })
      },
      label = "cheerTextAnim",
      modifier = Modifier.weight(1f, fill = false),
    ) { text ->
      Text(
        text = text,
        color = Color(0xFFFFFDE7),
        fontWeight = FontWeight.ExtraBold,
        fontSize = 12.5.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    if (isBoosterArmed) {
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(Color.Black.copy(alpha = 0.35f))
          .clickable { onCancelBooster() }
          .padding(horizontal = 8.dp, vertical = 2.dp),
      ) {
        Text(
          text = "✕ Cancel",
          color = Color(0xFFFFEA00),
          fontWeight = FontWeight.ExtraBold,
          fontSize = 11.sp,
        )
      }
    }
  }
}

@Composable
private fun ComboCalloutBadge(text: String) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(24.dp))
      .background(
        Brush.horizontalGradient(
          colors = listOf(Color(0xFFFF3B6B), Color(0xFFFF8600), Color(0xFFFFD600))
        )
      )
      .border(3.dp, Color.White, RoundedCornerShape(24.dp))
      .padding(horizontal = 20.dp, vertical = 8.dp),
  ) {
    Text(
      text = text,
      color = Color.White,
      fontWeight = FontWeight.Black,
      fontSize = 20.sp,
      style = TextStyle(
        shadow = Shadow(
          color = Color.Black.copy(alpha = 0.6f),
          offset = Offset(2f, 3f),
          blurRadius = 6f,
        )
      ),
    )
  }
}

@Composable
private fun GlossyCardButton(
  bgTop: Color,
  bgBottom: Color,
  borderColor: Color,
  enabled: Boolean = true,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val haptics = LocalHapticFeedback.current
  val scale by animateFloatAsState(
    targetValue = if (isPressed && enabled) 0.93f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessHigh,
    ),
    label = "btnPressScale",
  )

  Box(
    modifier = modifier
      .scale(scale)
      .clip(RoundedCornerShape(14.dp))
      .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
      .border(1.8.dp, borderColor, RoundedCornerShape(14.dp))
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        enabled = enabled,
      ) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onClick()
      },
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp)
        .background(Color.White.copy(alpha = 0.22f))
        .align(Alignment.TopCenter),
    )
    content()
  }
}

@Composable
private fun RoundIconAction(
  icon: String,
  bgColor: Color,
  size: Dp = 34.dp,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val haptics = LocalHapticFeedback.current
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.88f else 1f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "roundIconScale",
  )

  Box(
    modifier = Modifier
      .size(size)
      .scale(scale)
      .clip(CircleShape)
      .background(bgColor)
      .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
      ) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onClick()
      },
    contentAlignment = Alignment.Center,
  ) {
    Text(text = icon, fontSize = if (size <= 30.dp) 13.sp else 15.sp)
  }
}

@Composable
private fun StatBadge(
  label: String,
  value: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(13.dp))
      .background(Color(0xFF4C1D95).copy(alpha = 0.82f))
      .border(1.5.dp, accentColor.copy(alpha = 0.78f), RoundedCornerShape(13.dp))
      .padding(vertical = 5.dp, horizontal = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      color = Color(0xFFE9D5FF),
      fontSize = 9.5.sp,
      fontWeight = FontWeight.ExtraBold,
      letterSpacing = 0.5.sp,
    )
    Text(
      text = value,
      color = accentColor,
      fontSize = 15.5.sp,
      fontWeight = FontWeight.Black,
      maxLines = 1,
    )
  }
}

@Composable
private fun ObstacleGoalChip(
  icon: String,
  name: String,
  remaining: Int,
  modifier: Modifier = Modifier,
) {
  val done = remaining <= 0
  val scale by animateFloatAsState(
    targetValue = if (done) 1.05f else 1f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "goalChipScale",
  )
  val borderCol = if (done) Color(0xFF4ADE80) else Color(0xFFFBBF24)
  val bgCol = if (done) Color(0xFF14532D).copy(alpha = 0.75f) else Color(0xFF3B0764).copy(alpha = 0.85f)

  Column(
    modifier = modifier
      .scale(scale)
      .clip(RoundedCornerShape(11.dp))
      .background(bgCol)
      .border(1.5.dp, borderCol, RoundedCornerShape(11.dp))
      .padding(vertical = 4.dp, horizontal = 3.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(text = icon, fontSize = 13.sp)
    Text(
      text = if (done) "✔" else "$remaining",
      color = if (done) Color(0xFF4ADE80) else Color.White,
      fontWeight = FontWeight.Black,
      fontSize = 12.sp,
    )
    Text(
      text = name,
      color = Color(0xFFE9D5FF),
      fontSize = 8.5.sp,
      maxLines = 1,
    )
  }
}

@Composable
private fun WorldMapModal(
  state: CandyGameUiState,
  onSelectWorld: (Int) -> Unit,
  onDismiss: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.74f))
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
      ) { onDismiss() },
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth(0.92f)
        .fillMaxHeight(0.78f)
        .clip(RoundedCornerShape(24.dp))
        .background(
          Brush.verticalGradient(listOf(Color(0xFF4C1D95), Color(0xFF2E1065)))
        )
        .border(2.5.dp, Color(0xFFFFEA00), RoundedCornerShape(24.dp))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
        ) {}
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "🗺️ CANDY KINGDOM (${GAME_LEVELS.size} WORLDS)",
            color = Color(0xFFFFEA00),
            fontWeight = FontWeight.Black,
            fontSize = 16.sp,
          )
          Text(
            text = "Total Stars: ⭐ ${state.totalStarsEarned} / ${GAME_LEVELS.size * 3}",
            color = Color(0xFFE9D5FF),
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
          )
        }
        RoundIconAction(icon = "✕", bgColor = Color(0xFFBE185D), onClick = onDismiss)
      }

      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        GAME_LEVELS.forEachIndexed { idx, lvl ->
          val worldTheme = worldThemeFor(idx)
          val isUnlocked = idx <= state.unlockedLevelIndex
          val isCurrent = idx == state.levelIndex && state.screenMode == GameScreenMode.CAMPAIGN
          val earnedStars = state.starsPerLevel[idx] ?: 0
          val bestScore = state.highScorePerLevel[idx] ?: 0

          GlossyCardButton(
            bgTop = if (isUnlocked) worldTheme.bgMid else Color(0xFF334155),
            bgBottom = if (isUnlocked) worldTheme.bgTop else Color(0xFF1E293B),
            borderColor = when {
              isCurrent -> Color(0xFFFFEA00)
              isUnlocked -> worldTheme.accent.copy(alpha = 0.75f)
              else -> Color(0xFF64748B)
            },
            enabled = isUnlocked,
            onClick = { onSelectWorld(idx) },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                Text(text = if (isUnlocked) worldTheme.emoji else "🔒", fontSize = 24.sp)
                Column {
                  Text(
                    text = "World ${lvl.levelNumber}: ${lvl.title}",
                    color = if (isUnlocked) Color.White else Color(0xFF94A3B8),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                  )
                  Text(
                    text = "${lvl.rows}x${lvl.cols} · ${lvl.maxMoves} moves · Best: $bestScore",
                    color = if (isUnlocked) Color(0xFFE9D5FF) else Color(0xFF64748B),
                    fontSize = 11.sp,
                  )
                }
              }
              Column(horizontalAlignment = Alignment.End) {
                if (isUnlocked) {
                  Text(
                    text = "⭐".repeat(earnedStars) + "☆".repeat(3 - earnedStars),
                    color = Color(0xFFFFEA00),
                    fontSize = 13.sp,
                  )
                  Text(
                    text = if (isCurrent) "PLAYING" else "READY",
                    color = if (isCurrent) Color(0xFF4ADE80) else Color(0xFFE9D5FF),
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp,
                  )
                } else {
                  Text(
                    text = "LOCKED",
                    color = Color(0xFF94A3B8),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HowToPlayModal(onDismiss: () -> Unit) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.74f))
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
      ) { onDismiss() },
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth(0.90f)
        .clip(RoundedCornerShape(24.dp))
        .background(
          Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF312E81)))
        )
        .border(2.5.dp, Color(0xFF38BDF8), RoundedCornerShape(24.dp))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
        ) {}
        .padding(16.dp)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "🍬 HOW TO PLAY & MEGA COMBOS",
          color = Color(0xFFFFEA00),
          fontWeight = FontWeight.Black,
          fontSize = 16.5.sp,
        )
        RoundIconAction(icon = "✕", bgColor = Color(0xFFBE185D), onClick = onDismiss)
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(Color.Black.copy(alpha = 0.25f))
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "✨ POWER CANDIES & MEGA COMBOS",
          color = Color(0xFF7DD3FC),
          fontWeight = FontWeight.ExtraBold,
          fontSize = 12.5.sp,
        )
        GuideRow("🚀", "Match 4 in a line", "Creates a Striped Rocket that fires a laser across a row or column!")
        GuideRow("💣", "Match L or T shape", "Creates a 3x3 Candy Bomb for a huge splash!")
        GuideRow("🌈", "Match 5 in a line", "Creates a Rainbow Star! Swap to zap every candy of that color!")
        GuideRow("💥", "Swap 2 Special Candies!", "Striped + Bomb clears a giant 3x3 cross; Rainbow + Striped turns all matching candies into Rockets!")
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(Color.Black.copy(alpha = 0.25f))
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "🎯 OBSTACLES & SUGAR RUSH",
          color = Color(0xFFF472B6),
          fontWeight = FontWeight.ExtraBold,
          fontSize = 12.5.sp,
        )
        GuideRow("🟨", "Golden Jelly", "Match candies on top of golden tiles to clear them.")
        GuideRow("🧊", "Frosty Ice", "Match the frozen candy inside to crack the ice.")
        GuideRow("🧇", "Waffle Crates", "Match right next to crates or use the 🔨 Hammer to smash!")
        GuideRow("🎉", "Sugar Rush Finale", "Finish a world with leftover moves to trigger bonus rocket & bomb blasts!")
      }
    }
  }
}

@Composable
private fun GuideRow(icon: String, title: String, desc: String) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Text(text = icon, fontSize = 16.sp)
    Column {
      Text(
        text = title,
        color = Color(0xFFFFF176),
        fontWeight = FontWeight.ExtraBold,
        fontSize = 12.5.sp,
      )
      Text(
        text = desc,
        color = Color.White.copy(alpha = 0.92f),
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
      )
    }
  }
}

@Composable
private fun LevelResultOverlay(
  state: CandyGameUiState,
  onReplay: () -> Unit,
  onNextLevel: () -> Unit,
  onReturnHome: () -> Unit,
  onAddBonusMoves: () -> Unit,
) {
  val isBlitz = state.screenMode == GameScreenMode.SUGAR_BLITZ
  val isWin = state.playStatus == LevelPlayStatus.WON
  val confettiTransition = rememberInfiniteTransition(label = "victoryConfetti")
  val confettiPhase by confettiTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2800, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "confettiPhase",
  )

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.72f)),
    contentAlignment = Alignment.Center,
  ) {
    if (isWin) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val colors = listOf(
          Color(0xFFFF3B6B),
          Color(0xFFFFEA00),
          Color(0xFF00E676),
          Color(0xFF38BDF8),
          Color(0xFFC084FC),
        )
        for (i in 0 until 28) {
          val xFrac = ((i * 37) % 100) / 100f
          val yFrac = (confettiPhase + (i * 0.13f)) % 1f
          val cx = size.width * xFrac + sin(yFrac * PI * 4 + i).toFloat() * 18f
          val cy = size.height * yFrac
          drawCircle(
            color = colors[i % colors.size],
            radius = 7f + (i % 4) * 2f,
            center = Offset(cx, cy),
          )
        }
      }
    }

    Column(
      modifier = Modifier
        .fillMaxWidth(0.86f)
        .clip(RoundedCornerShape(26.dp))
        .background(
          Brush.verticalGradient(
            colors = if (isWin) {
              listOf(Color(0xFF6B21A8), Color(0xFF3B0764))
            } else {
              listOf(Color(0xFF475569), Color(0xFF1E293B))
            }
          )
        )
        .border(3.dp, Color(0xFFFFEA00), RoundedCornerShape(26.dp))
        .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = when {
          isBlitz -> "⚡ TIME'S UP! ⚡"
          isWin -> "🎉 SWEET VICTORY! 🎉"
          else -> "😮 OUT OF MOVES!"
        },
        color = Color(0xFFFFEA00),
        fontWeight = FontWeight.Black,
        fontSize = 22.sp,
        textAlign = TextAlign.Center,
      )

      if (isWin && !isBlitz) {
        val earned = maxOf(1, state.starsEarned)
        Text(
          text = "⭐".repeat(earned),
          fontSize = 36.sp,
        )
      }

      Text(
        text = "Final Score: ${state.score}",
        color = Color.White,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
      )

      if (isBlitz) {
        Text(
          text = "Best Blitz Score: ⚡ ${state.blitzHighScore}",
          color = Color(0xFF38BDF8),
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
        )
      }

      Spacer(modifier = Modifier.height(2.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        GlossyCardButton(
          bgTop = Color(0xFF38BDF8),
          bgBottom = Color(0xFF0284C7),
          borderColor = Color.White.copy(alpha = 0.7f),
          onClick = onReplay,
          modifier = Modifier.weight(1f),
        ) {
          Text(
            text = "🔄 Play Again",
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 10.dp),
          )
        }

        when {
          isBlitz -> {
            GlossyCardButton(
              bgTop = Color(0xFF8B5CF6),
              bgBottom = Color(0xFF5B21B6),
              borderColor = Color(0xFFFFF9C4),
              onClick = onReturnHome,
              modifier = Modifier.weight(1f),
            ) {
              Text(
                text = "🏠 Home",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 10.dp),
              )
            }
          }
          isWin -> {
            GlossyCardButton(
              bgTop = Color(0xFF4ADE80),
              bgBottom = Color(0xFF16A34A),
              borderColor = Color(0xFFFFF9C4),
              onClick = onNextLevel,
              modifier = Modifier.weight(1f),
            ) {
              Text(
                text = "Next World ▶",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 10.dp),
              )
            }
          }
          else -> {
            GlossyCardButton(
              bgTop = Color(0xFFFF5C93),
              bgBottom = Color(0xFFD81B60),
              borderColor = Color(0xFFFFEA00),
              onClick = onAddBonusMoves,
              modifier = Modifier.weight(1f),
            ) {
              Text(
                text = "+5 Moves 🍬",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 10.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Preview(
  name = "Candy Splash Home Portrait",
  showBackground = true,
  widthDp = 412,
  heightDp = 892,
)
@Composable
fun MainScreenHomePreview() {
  val sampleState = CandyGameUiState(
    screenMode = GameScreenMode.HOME,
    unlockedLevelIndex = 2,
    starsPerLevel = mapOf(0 to 3, 1 to 2),
    blitzHighScore = 4250,
  )
  CandySplashQuestTheme {
    CandySplashGameContent(
      state = sampleState,
      onPlayWorld = {},
      onPlayBlitz = {},
      onReturnHome = {},
      onSelectLevel = {},
      onCellTapped = {},
      onCellSwiped = { _, _ -> },
      onSelectBooster = {},
      onCancelBooster = {},
      onShuffle = {},
      onHint = {},
      onToggleMute = {},
      onToggleMusicMute = {},
      onToggleGuide = {},
      onToggleWorldMap = {},
      onAddBonusMoves = {},
    )
  }
}

@Preview(
  name = "Candy Splash Game Portrait",
  showBackground = true,
  widthDp = 412,
  heightDp = 892,
)
@Composable
fun MainScreenPreview() {
  val engine = com.candysplash.quest.game.CandyGameEngine()
  val config = GAME_LEVELS[3]
  val sampleBoard = engine.createInitialBoard(config)
  val sampleState = CandyGameUiState(
    screenMode = GameScreenMode.CAMPAIGN,
    levelIndex = 3,
    levelConfig = config,
    board = sampleBoard,
    score = 1850,
    movesLeft = 18,
    jellyRemaining = 5,
    iceRemaining = 4,
    cratesRemaining = 3,
    cheerBanner = "SUPER SWEET! 🍭 (2x COMBO!)",
  )
  CandySplashQuestTheme {
    CandySplashGameContent(
      state = sampleState,
      onPlayWorld = {},
      onPlayBlitz = {},
      onReturnHome = {},
      onSelectLevel = {},
      onCellTapped = {},
      onCellSwiped = { _, _ -> },
      onSelectBooster = {},
      onCancelBooster = {},
      onShuffle = {},
      onHint = {},
      onToggleMute = {},
      onToggleMusicMute = {},
      onToggleGuide = {},
      onToggleWorldMap = {},
      onAddBonusMoves = {},
    )
  }
}
