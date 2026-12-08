package com.candysplash.quest.ui.main

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import com.candysplash.quest.game.BeamKind
import com.candysplash.quest.game.BoardCell
import com.candysplash.quest.game.BoosterTool
import com.candysplash.quest.game.CandyTile
import com.candysplash.quest.game.CandyType
import com.candysplash.quest.game.GridPos
import com.candysplash.quest.game.ObstacleType
import com.candysplash.quest.game.ParticleBurst
import com.candysplash.quest.game.SpecialBeamEffect
import com.candysplash.quest.game.SpecialPower
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun CandyBoardCanvas(
  board: List<List<BoardCell>>,
  selectedCell: GridPos?,
  hintMove: Pair<GridPos, GridPos>?,
  activeBursts: List<ParticleBurst>,
  activeBeams: List<SpecialBeamEffect> = emptyList(),
  activeBooster: BoosterTool = BoosterTool.NONE,
  invalidSwapPair: Pair<GridPos, GridPos>? = null,
  invalidSwapTick: Int = 0,
  boardShakeTick: Int = 0,
  accentBorderColor: Color = Color(0xFFF472B6),
  onCellTapped: (GridPos) -> Unit,
  onCellSwiped: (GridPos, GridPos) -> Unit,
  modifier: Modifier = Modifier,
) {
  val rows = board.size.coerceAtLeast(1)
  val cols = (board.firstOrNull()?.size ?: 1).coerceAtLeast(1)
  val haptics = LocalHapticFeedback.current

  val infiniteTransition = rememberInfiniteTransition(label = "candyBoardAnim")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 0.94f,
    targetValue = 1.07f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 620, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulseScale",
  )

  val sparkleAngle by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3600, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "sparkleAngle",
  )

  val blinkPhase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3400, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "blinkPhase",
  )
  val isBlinking = blinkPhase in 0.93f..0.98f

  // Track previous tile positions by tile ID for smooth swap & gravity interpolation
  var previousTilePositions by remember { mutableStateOf<Map<Long, Pair<Float, Float>>>(emptyMap()) }
  var animatingFromPositions by remember { mutableStateOf<Map<Long, Pair<Float, Float>>>(emptyMap()) }
  val tileTransition = remember { Animatable(1f) }

  LaunchedEffect(board) {
    val currentPositions = buildMap<Long, Pair<Float, Float>> {
      for (r in board.indices) {
        for (c in board[r].indices) {
          val candy = board[r][c].candy ?: continue
          put(candy.id, r.toFloat() to c.toFloat())
        }
      }
    }
    if (previousTilePositions.isNotEmpty()) {
      animatingFromPositions = previousTilePositions
      tileTransition.snapTo(0f)
      tileTransition.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 165, easing = FastOutSlowInEasing),
      )
    } else {
      animatingFromPositions = currentPositions
      tileTransition.snapTo(1f)
    }
    previousTilePositions = currentPositions
  }

  // Animated particle burst progress (0f -> 1f)
  val burstProgress = remember { Animatable(0f) }
  LaunchedEffect(activeBursts) {
    if (activeBursts.isNotEmpty()) {
      burstProgress.snapTo(0f)
      burstProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
      )
    }
  }

  // Animated special laser & rainbow arc progress (0f -> 1f)
  val beamProgress = remember { Animatable(0f) }
  LaunchedEffect(activeBeams) {
    if (activeBeams.isNotEmpty()) {
      beamProgress.snapTo(0f)
      beamProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
      )
    }
  }

  // Invalid swap wiggle animation
  val wiggleAnim = remember { Animatable(0f) }
  LaunchedEffect(invalidSwapTick) {
    if (invalidSwapTick > 0) {
      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      wiggleAnim.snapTo(0f)
      wiggleAnim.animateTo(1f, animationSpec = tween(durationMillis = 220, easing = LinearEasing))
      wiggleAnim.snapTo(0f)
    }
  }

  // Subtle impact board shake on combos & boosters
  val shakeAnim = remember { Animatable(0f) }
  LaunchedEffect(boardShakeTick) {
    if (boardShakeTick > 0) {
      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      shakeAnim.snapTo(1f)
      shakeAnim.animateTo(0f, animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing))
    }
  }

  // Reusable native Paints for floating score popups
  val popupStrokePaint = remember {
    Paint().apply {
      isAntiAlias = true
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      style = Paint.Style.STROKE
      strokeJoin = Paint.Join.ROUND
    }
  }
  val popupFillPaint = remember {
    Paint().apply {
      isAntiAlias = true
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      style = Paint.Style.FILL
    }
  }

  val shakeOffsetX = sin(shakeAnim.value * PI * 6).toFloat() * 7f * shakeAnim.value
  val shakeOffsetY = cos(shakeAnim.value * PI * 5).toFloat() * 4f * shakeAnim.value

  BoxWithConstraints(
    modifier = modifier.graphicsLayer {
      translationX = shakeOffsetX
      translationY = shakeOffsetY
    },
    contentAlignment = Alignment.Center,
  ) {
    val density = LocalDensity.current
    val maxW = with(density) { maxWidth.toPx() }
    val maxH = with(density) { maxHeight.toPx() }

    val cellSizePx = min(maxW / cols, maxH / rows)
    val boardWidthDp = with(density) { (cellSizePx * cols).toDp() }
    val boardHeightDp = with(density) { (cellSizePx * rows).toDp() }

    var dragStartCell by remember { mutableStateOf<GridPos?>(null) }
    var dragAccumulated by remember { mutableStateOf(Offset.Zero) }
    var swipeTriggered by remember { mutableStateOf(false) }

    val dragTargetCell: GridPos? = remember(dragStartCell, dragAccumulated, rows, cols, cellSizePx) {
      val start = dragStartCell ?: return@remember null
      val minPreview = cellSizePx * 0.12f
      if (abs(dragAccumulated.x) < minPreview && abs(dragAccumulated.y) < minPreview) {
        null
      } else if (abs(dragAccumulated.x) > abs(dragAccumulated.y)) {
        val dc = if (dragAccumulated.x > 0) 1 else -1
        GridPos(start.row, (start.col + dc).coerceIn(0, cols - 1)).takeIf { it != start }
      } else {
        val dr = if (dragAccumulated.y > 0) 1 else -1
        GridPos((start.row + dr).coerceIn(0, rows - 1), start.col).takeIf { it != start }
      }
    }

    Canvas(
      modifier = Modifier
        .size(boardWidthDp, boardHeightDp)
        .clipToBounds()
        .pointerInput(rows, cols, cellSizePx) {
          detectTapGestures { offset ->
            val c = (offset.x / cellSizePx).toInt().coerceIn(0, cols - 1)
            val r = (offset.y / cellSizePx).toInt().coerceIn(0, rows - 1)
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onCellTapped(GridPos(r, c))
          }
        }
        .pointerInput(rows, cols, cellSizePx) {
          detectDragGestures(
            onDragStart = { offset ->
              val c = (offset.x / cellSizePx).toInt().coerceIn(0, cols - 1)
              val r = (offset.y / cellSizePx).toInt().coerceIn(0, rows - 1)
              dragStartCell = GridPos(r, c)
              dragAccumulated = Offset.Zero
              swipeTriggered = false
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
            onDrag = { change, dragAmount ->
              change.consume()
              val start = dragStartCell ?: return@detectDragGestures
              if (swipeTriggered) return@detectDragGestures
              dragAccumulated += dragAmount
              val threshold = cellSizePx * 0.30f
              if (abs(dragAccumulated.x) > threshold || abs(dragAccumulated.y) > threshold) {
                val target = if (abs(dragAccumulated.x) > abs(dragAccumulated.y)) {
                  val dc = if (dragAccumulated.x > 0) 1 else -1
                  GridPos(start.row, (start.col + dc).coerceIn(0, cols - 1))
                } else {
                  val dr = if (dragAccumulated.y > 0) 1 else -1
                  GridPos((start.row + dr).coerceIn(0, rows - 1), start.col)
                }
                if (target != start) {
                  swipeTriggered = true
                  dragStartCell = null
                  dragAccumulated = Offset.Zero
                  onCellSwiped(start, target)
                }
              }
            },
            onDragEnd = {
              dragStartCell = null
              dragAccumulated = Offset.Zero
              swipeTriggered = false
            },
            onDragCancel = {
              dragStartCell = null
              dragAccumulated = Offset.Zero
              swipeTriggered = false
            },
          )
        }
    ) {
      // 1. Outer glossy candy board frame
      val frameRadius = CornerRadius(cellSizePx * 0.32f, cellSizePx * 0.32f)
      drawRoundRect(
        brush = Brush.verticalGradient(
          colors = listOf(
            Color(0xFF2D105A).copy(alpha = 0.88f),
            Color(0xFF1A073B).copy(alpha = 0.94f),
          )
        ),
        topLeft = Offset.Zero,
        size = size,
        cornerRadius = frameRadius,
      )

      val activeFrameColor = when (activeBooster) {
        BoosterTool.LOLLIPOP_HAMMER -> Color(0xFFFF4081)
        BoosterTool.COLOR_BOMB_DROP -> Color(0xFFFFEA00)
        BoosterTool.NONE -> accentBorderColor
      }
      val frameStroke = if (activeBooster != BoosterTool.NONE) 7f * pulseScale else 4.5f
      drawRoundRect(
        color = activeFrameColor.copy(alpha = 0.92f),
        topLeft = Offset(2f, 2f),
        size = Size(size.width - 4f, size.height - 4f),
        cornerRadius = frameRadius,
        style = Stroke(width = frameStroke),
      )

      // 2. Pass 1: Board tiles, jelly, highlights, and waffle crates
      for (r in 0 until rows) {
        for (c in 0 until cols) {
          val cell = board.getOrNull(r)?.getOrNull(c) ?: continue
          val topLeft = Offset(c * cellSizePx, r * cellSizePx)
          val center = Offset(topLeft.x + cellSizePx * 0.5f, topLeft.y + cellSizePx * 0.5f)
          val pad = cellSizePx * 0.055f

          val isEven = (r + c) % 2 == 0
          val tileBg = if (isEven) {
            Color(0xFF6D28D9).copy(alpha = 0.48f)
          } else {
            Color(0xFF4C1D95).copy(alpha = 0.48f)
          }
          drawRoundRect(
            color = tileBg,
            topLeft = Offset(topLeft.x + pad, topLeft.y + pad),
            size = Size(cellSizePx - pad * 2, cellSizePx - pad * 2),
            cornerRadius = CornerRadius(cellSizePx * 0.22f, cellSizePx * 0.22f),
          )

          if (cell.hasJelly) {
            drawRoundRect(
              brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF59D), Color(0xFFFFB300)),
                center = center,
                radius = cellSizePx * 0.48f,
              ),
              topLeft = Offset(topLeft.x + pad * 1.3f, topLeft.y + pad * 1.3f),
              size = Size(cellSizePx - pad * 2.6f, cellSizePx - pad * 2.6f),
              cornerRadius = CornerRadius(cellSizePx * 0.23f, cellSizePx * 0.23f),
            )
            drawRoundRect(
              color = Color(0xFFFFFDE7),
              topLeft = Offset(topLeft.x + pad * 1.45f, topLeft.y + pad * 1.45f),
              size = Size(cellSizePx - pad * 2.9f, cellSizePx - pad * 2.9f),
              cornerRadius = CornerRadius(cellSizePx * 0.23f, cellSizePx * 0.23f),
              style = Stroke(width = 3f),
            )
          }

          val isSelected = selectedCell?.row == r && selectedCell.col == c
          val isHinted = (hintMove?.first?.row == r && hintMove.first.col == c) ||
            (hintMove?.second?.row == r && hintMove.second.col == c)
          val isDragTarget = dragTargetCell?.row == r && dragTargetCell.col == c

          if (isSelected || isHinted || isDragTarget) {
            val highlightColor = when {
              isSelected -> Color(0xFF00F5D4)
              isDragTarget -> Color(0xFF38BDF8)
              else -> Color(0xFFFFEA00)
            }
            drawRoundRect(
              color = highlightColor.copy(alpha = 0.20f),
              topLeft = Offset(topLeft.x + pad * 0.8f, topLeft.y + pad * 0.8f),
              size = Size(cellSizePx - pad * 1.6f, cellSizePx - pad * 1.6f),
              cornerRadius = CornerRadius(cellSizePx * 0.24f, cellSizePx * 0.24f),
            )
            drawRoundRect(
              color = highlightColor,
              topLeft = Offset(topLeft.x + pad * 0.8f, topLeft.y + pad * 0.8f),
              size = Size(cellSizePx - pad * 1.6f, cellSizePx - pad * 1.6f),
              cornerRadius = CornerRadius(cellSizePx * 0.24f, cellSizePx * 0.24f),
              style = Stroke(width = if (isDragTarget) 4.5f else 5.5f * pulseScale),
            )
          }

          if (cell.obstacle == ObstacleType.WAFFLE_CRATE) {
            drawWaffleCrate(topLeft, cellSizePx)
          }
        }
      }

      // 3. Pass 2: Smoothly interpolated candies
      val t = tileTransition.value
      for (r in 0 until rows) {
        for (c in 0 until cols) {
          val cell = board.getOrNull(r)?.getOrNull(c) ?: continue
          val candy = cell.candy ?: continue
          if (cell.obstacle == ObstacleType.WAFFLE_CRATE) continue

          val fromPos = animatingFromPositions[candy.id]
          val startRow = fromPos?.first ?: (r - 1.8f)
          val startCol = fromPos?.second ?: c.toFloat()

          val interpRow = startRow + (r - startRow) * t
          val interpCol = startCol + (c - startCol) * t

          var cx = (interpCol + 0.5f) * cellSizePx
          var cy = (interpRow + 0.5f) * cellSizePx

          val isBeingDragged = dragStartCell?.row == r && dragStartCell?.col == c && !swipeTriggered
          if (isBeingDragged) {
            val maxPull = cellSizePx * 0.36f
            if (abs(dragAccumulated.x) > abs(dragAccumulated.y)) {
              cx += dragAccumulated.x.coerceIn(-maxPull, maxPull)
            } else {
              cy += dragAccumulated.y.coerceIn(-maxPull, maxPull)
            }
          }

          val isInvalidCell = invalidSwapPair != null && (
            (invalidSwapPair.first.row == r && invalidSwapPair.first.col == c) ||
              (invalidSwapPair.second.row == r && invalidSwapPair.second.col == c)
            )
          if (isInvalidCell && wiggleAnim.value > 0f) {
            val wiggle = sin(wiggleAnim.value * PI * 6).toFloat() * (1f - wiggleAnim.value) * cellSizePx * 0.14f
            cx += wiggle
          }

          val isSelected = selectedCell?.row == r && selectedCell.col == c
          val isHinted = (hintMove?.first?.row == r && hintMove.first.col == c) ||
            (hintMove?.second?.row == r && hintMove.second.col == c)

          val scale = when {
            isBeingDragged -> 1.12f
            isSelected || isHinted -> pulseScale
            fromPos == null && t < 1f -> 0.85f + 0.15f * t
            else -> 1f
          }

          drawCuteCandy(
            candy = candy,
            center = Offset(cx, cy),
            radius = cellSizePx * 0.37f * scale,
            sparkleAngle = sparkleAngle,
            isBlinking = isBlinking && !isSelected && !isBeingDragged,
            isExcited = isSelected || isHinted || isBeingDragged,
          )
        }
      }

      // 4. Pass 3: Frosty Ice overlays & Booster targeting reticles
      for (r in 0 until rows) {
        for (c in 0 until cols) {
          val cell = board.getOrNull(r)?.getOrNull(c) ?: continue
          val topLeft = Offset(c * cellSizePx, r * cellSizePx)
          if (cell.iceLayers > 0) {
            drawFrostyIceOverlay(topLeft, cellSizePx)
          }
          if (activeBooster != BoosterTool.NONE) {
            val canTarget = activeBooster == BoosterTool.LOLLIPOP_HAMMER ||
              (activeBooster == BoosterTool.COLOR_BOMB_DROP && cell.candy != null)
            if (canTarget) {
              val pad = cellSizePx * 0.14f
              drawRoundRect(
                color = activeFrameColor.copy(alpha = 0.28f * pulseScale),
                topLeft = Offset(topLeft.x + pad, topLeft.y + pad),
                size = Size(cellSizePx - pad * 2, cellSizePx - pad * 2),
                cornerRadius = CornerRadius(cellSizePx * 0.2f, cellSizePx * 0.2f),
                style = Stroke(width = 2.5f),
              )
            }
          }
        }
      }

      // 5. Pass 4: Special-Candy Laser Beams & Rainbow Lightning Arcs
      val mp = beamProgress.value
      val beamAlpha = (1f - mp * 0.55f).coerceIn(0f, 1f)
      for (beam in activeBeams) {
        val beamColor = Color(beam.colorHex)
        val startOffset = Offset(
          (beam.fromCol + 0.5f) * cellSizePx,
          (beam.fromRow + 0.5f) * cellSizePx,
        )
        val endOffset = Offset(
          (beam.toCol + 0.5f) * cellSizePx,
          (beam.toRow + 0.5f) * cellSizePx,
        )

        when (beam.kind) {
          BeamKind.ROW_LASER -> {
            val y = startOffset.y
            drawLine(
              color = beamColor.copy(alpha = beamAlpha * 0.55f),
              start = Offset(0f, y),
              end = Offset(size.width, y),
              strokeWidth = cellSizePx * 0.52f * (1f - mp * 0.35f),
              cap = StrokeCap.Round,
            )
            drawLine(
              color = Color.White.copy(alpha = beamAlpha * 0.95f),
              start = Offset(0f, y),
              end = Offset(size.width, y),
              strokeWidth = cellSizePx * 0.16f * (1f - mp * 0.3f),
              cap = StrokeCap.Round,
            )
          }
          BeamKind.COL_LASER -> {
            val x = startOffset.x
            drawLine(
              color = beamColor.copy(alpha = beamAlpha * 0.55f),
              start = Offset(x, 0f),
              end = Offset(x, size.height),
              strokeWidth = cellSizePx * 0.52f * (1f - mp * 0.35f),
              cap = StrokeCap.Round,
            )
            drawLine(
              color = Color.White.copy(alpha = beamAlpha * 0.95f),
              start = Offset(x, 0f),
              end = Offset(x, size.height),
              strokeWidth = cellSizePx * 0.16f * (1f - mp * 0.3f),
              cap = StrokeCap.Round,
            )
          }
          BeamKind.RAINBOW_ARC -> {
            // Outer neon arc + crisp white core connecting Rainbow Star to target candy
            drawLine(
              color = beamColor.copy(alpha = beamAlpha * 0.72f),
              start = startOffset,
              end = endOffset,
              strokeWidth = cellSizePx * 0.24f * (1f - mp * 0.3f),
              cap = StrokeCap.Round,
            )
            drawLine(
              color = Color.White.copy(alpha = beamAlpha),
              start = startOffset,
              end = endOffset,
              strokeWidth = cellSizePx * 0.08f,
              cap = StrokeCap.Round,
            )
            drawCircle(
              color = beamColor.copy(alpha = beamAlpha * 0.85f),
              radius = cellSizePx * 0.26f * (0.7f + 0.5f * mp),
              center = endOffset,
            )
            drawCircle(
              color = Color.White.copy(alpha = beamAlpha),
              radius = cellSizePx * 0.13f,
              center = endOffset,
            )
          }
        }
      }

      // 6. Pass 5: Exploding Confetti Particle Bursts, Shockwave Rings & Floating Score Popups
      val bp = burstProgress.value
      val burstAlpha = (1f - bp * 0.85f).coerceIn(0f, 1f)
      for (burst in activeBursts) {
        val cx = (burst.col + 0.5f) * cellSizePx
        val cy = (burst.row + 0.5f) * cellSizePx
        val burstColor = Color(burst.colorHex)

        drawCircle(
          color = Color.White.copy(alpha = burstAlpha * 0.7f),
          radius = cellSizePx * (0.20f + 0.52f * bp),
          center = Offset(cx, cy),
          style = Stroke(width = (5f * (1f - bp)).coerceAtLeast(1f)),
        )

        for (i in 0 until 10) {
          val angle = (i * 36f + sparkleAngle * 1.4f) * (PI / 180.0)
          val dist = cellSizePx * (0.14f + 0.56f * bp)
          val px = cx + (cos(angle) * dist).toFloat()
          val py = cy + (sin(angle) * dist).toFloat()
          val pRadius = cellSizePx * 0.085f * (1f - bp * 0.45f)
          drawCircle(
            color = burstColor.copy(alpha = burstAlpha),
            radius = pRadius,
            center = Offset(px, py),
          )
          drawCircle(
            color = Color.White.copy(alpha = burstAlpha),
            radius = pRadius * 0.48f,
            center = Offset(px, py),
          )
        }
      }

      // Draw rising floating score popups on top of particles so numbers stay crisp and readable
      val textAlphaInt = ((1f - bp * 0.35f).coerceIn(0f, 1f) * 255).toInt()
      for (burst in activeBursts) {
        val popup = burst.textPopup ?: continue
        val cx = (burst.col + 0.5f) * cellSizePx
        val cy = (burst.row + 0.5f) * cellSizePx - cellSizePx * 0.45f * bp
        val textSize = if (popup.length > 5) cellSizePx * 0.22f else cellSizePx * 0.27f

        popupStrokePaint.textSize = textSize
        popupStrokePaint.strokeWidth = cellSizePx * 0.06f
        popupStrokePaint.color = Color(0xFF1E1B4B).copy(alpha = textAlphaInt / 255f).toArgb()

        popupFillPaint.textSize = textSize
        popupFillPaint.color = if (popup.contains("POWER") || popup.contains("CRUNCH")) {
          Color(0xFFFFEA00).copy(alpha = textAlphaInt / 255f).toArgb()
        } else {
          Color.White.copy(alpha = textAlphaInt / 255f).toArgb()
        }

        val nativeCanvas = drawContext.canvas.nativeCanvas
        nativeCanvas.drawText(popup, cx, cy, popupStrokePaint)
        nativeCanvas.drawText(popup, cx, cy, popupFillPaint)
      }
    }
  }
}

private fun DrawScope.drawWaffleCrate(topLeft: Offset, cellSize: Float) {
  val pad = cellSize * 0.10f
  val crateLeft = topLeft.x + pad
  val crateTop = topLeft.y + pad
  val crateSize = cellSize - pad * 2

  drawRoundRect(
    brush = Brush.linearGradient(
      colors = listOf(Color(0xFFE79948), Color(0xFFA85B15)),
      start = Offset(crateLeft, crateTop),
      end = Offset(crateLeft + crateSize, crateTop + crateSize),
    ),
    topLeft = Offset(crateLeft, crateTop),
    size = Size(crateSize, crateSize),
    cornerRadius = CornerRadius(cellSize * 0.18f, cellSize * 0.18f),
  )

  val third = crateSize / 3f
  for (i in 1..2) {
    drawLine(
      color = Color(0xFF6E3809),
      start = Offset(crateLeft + third * i, crateTop + 6f),
      end = Offset(crateLeft + third * i, crateTop + crateSize - 6f),
      strokeWidth = 4f,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = Color(0xFF6E3809),
      start = Offset(crateLeft + 6f, crateTop + third * i),
      end = Offset(crateLeft + crateSize - 6f, crateTop + third * i),
      strokeWidth = 4f,
      cap = StrokeCap.Round,
    )
  }

  drawRoundRect(
    color = Color(0xFFFFE5B4),
    topLeft = Offset(crateLeft, crateTop),
    size = Size(crateSize, crateSize),
    cornerRadius = CornerRadius(cellSize * 0.18f, cellSize * 0.18f),
    style = Stroke(width = 3.5f),
  )
}

private fun DrawScope.drawFrostyIceOverlay(topLeft: Offset, cellSize: Float) {
  val pad = cellSize * 0.075f
  val iceLeft = topLeft.x + pad
  val iceTop = topLeft.y + pad
  val iceSize = cellSize - pad * 2

  drawRoundRect(
    brush = Brush.linearGradient(
      colors = listOf(
        Color(0xFFB3E5FC).copy(alpha = 0.56f),
        Color(0xFF4FC3F7).copy(alpha = 0.42f),
      ),
      start = Offset(iceLeft, iceTop),
      end = Offset(iceLeft + iceSize, iceTop + iceSize),
    ),
    topLeft = Offset(iceLeft, iceTop),
    size = Size(iceSize, iceSize),
    cornerRadius = CornerRadius(cellSize * 0.22f, cellSize * 0.22f),
  )

  drawRoundRect(
    color = Color(0xFFE1F5FE),
    topLeft = Offset(iceLeft, iceTop),
    size = Size(iceSize, iceSize),
    cornerRadius = CornerRadius(cellSize * 0.22f, cellSize * 0.22f),
    style = Stroke(width = 4f),
  )

  drawLine(
    color = Color.White.copy(alpha = 0.85f),
    start = Offset(iceLeft + iceSize * 0.2f, iceTop + iceSize * 0.35f),
    end = Offset(iceLeft + iceSize * 0.45f, iceTop + iceSize * 0.18f),
    strokeWidth = 4f,
    cap = StrokeCap.Round,
  )
}

internal fun DrawScope.drawCuteCandy(
  candy: CandyTile,
  center: Offset,
  radius: Float,
  sparkleAngle: Float,
  isBlinking: Boolean,
  isExcited: Boolean,
) {
  val type = candy.type
  val primary = Color(type.primaryHex)
  val secondary = Color(type.secondaryHex)
  val accent = Color(type.accentHex)

  if (candy.special == SpecialPower.RAINBOW_STAR) {
    drawRainbowStarCandy(center, radius, sparkleAngle)
    return
  }

  drawCircle(
    color = Color.Black.copy(alpha = 0.28f),
    radius = radius * 0.96f,
    center = Offset(center.x, center.y + radius * 0.13f),
  )

  val bodyBrush = Brush.radialGradient(
    colors = listOf(secondary, primary),
    center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
    radius = radius * 1.25f,
  )

  when (type) {
    CandyType.STRAWBERRY -> {
      drawCircle(brush = bodyBrush, radius = radius, center = center)
      drawCircle(
        color = Color(0xFF4ADE80),
        radius = radius * 0.24f,
        center = Offset(center.x - radius * 0.18f, center.y - radius * 0.88f),
      )
      drawCircle(
        color = Color(0xFF22C55E),
        radius = radius * 0.24f,
        center = Offset(center.x + radius * 0.18f, center.y - radius * 0.88f),
      )
    }
    CandyType.LEMON -> {
      drawRoundRect(
        brush = bodyBrush,
        topLeft = Offset(center.x - radius, center.y - radius * 0.88f),
        size = Size(radius * 2f, radius * 1.76f),
        cornerRadius = CornerRadius(radius * 0.85f, radius * 0.85f),
      )
    }
    CandyType.BLUEBERRY -> {
      drawCircle(brush = bodyBrush, radius = radius, center = center)
    }
    CandyType.APPLE -> {
      drawRoundRect(
        brush = bodyBrush,
        topLeft = Offset(center.x - radius * 0.92f, center.y - radius * 0.92f),
        size = Size(radius * 1.84f, radius * 1.84f),
        cornerRadius = CornerRadius(radius * 0.48f, radius * 0.48f),
      )
    }
    CandyType.GRAPE -> {
      val path = Path().apply {
        moveTo(center.x, center.y - radius * 1.05f)
        lineTo(center.x + radius * 1.05f, center.y)
        lineTo(center.x, center.y + radius * 1.05f)
        lineTo(center.x - radius * 1.05f, center.y)
        close()
      }
      drawPath(path = path, brush = bodyBrush)
      drawPath(path = path, color = accent, style = Stroke(width = 3f))
    }
    CandyType.TANGERINE -> {
      drawCircle(
        color = primary,
        radius = radius * 0.36f,
        center = Offset(center.x - radius * 0.62f, center.y - radius * 0.62f),
      )
      drawCircle(
        color = primary,
        radius = radius * 0.36f,
        center = Offset(center.x + radius * 0.62f, center.y - radius * 0.62f),
      )
      drawCircle(brush = bodyBrush, radius = radius * 0.95f, center = center)
    }
  }

  drawCircle(
    color = Color.White.copy(alpha = 0.65f),
    radius = radius * 0.25f,
    center = Offset(center.x - radius * 0.36f, center.y - radius * 0.36f),
  )
  drawCircle(
    color = Color.White.copy(alpha = 0.45f),
    radius = radius * 0.11f,
    center = Offset(center.x - radius * 0.14f, center.y - radius * 0.54f),
  )

  val eyeOffsetX = radius * 0.32f
  val eyeY = center.y - radius * 0.04f
  val eyeRadius = radius * (if (isExcited) 0.14f else 0.12f)

  if (isBlinking) {
    drawLine(
      color = Color(0xFF1E1B4B),
      start = Offset(center.x - eyeOffsetX - eyeRadius, eyeY),
      end = Offset(center.x - eyeOffsetX + eyeRadius, eyeY),
      strokeWidth = 3f,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = Color(0xFF1E1B4B),
      start = Offset(center.x + eyeOffsetX - eyeRadius, eyeY),
      end = Offset(center.x + eyeOffsetX + eyeRadius, eyeY),
      strokeWidth = 3f,
      cap = StrokeCap.Round,
    )
  } else {
    drawCircle(
      color = Color(0xFF1E1B4B),
      radius = eyeRadius,
      center = Offset(center.x - eyeOffsetX, eyeY),
    )
    drawCircle(
      color = Color(0xFF1E1B4B),
      radius = eyeRadius,
      center = Offset(center.x + eyeOffsetX, eyeY),
    )
    drawCircle(
      color = Color.White,
      radius = eyeRadius * 0.44f,
      center = Offset(center.x - eyeOffsetX - eyeRadius * 0.24f, eyeY - eyeRadius * 0.24f),
    )
    drawCircle(
      color = Color.White,
      radius = eyeRadius * 0.44f,
      center = Offset(center.x + eyeOffsetX - eyeRadius * 0.24f, eyeY - eyeRadius * 0.24f),
    )
  }

  drawCircle(
    color = Color(0xFFFF80AB).copy(alpha = if (isExcited) 0.8f else 0.58f),
    radius = radius * 0.115f,
    center = Offset(center.x - radius * 0.48f, eyeY + radius * 0.18f),
  )
  drawCircle(
    color = Color(0xFFFF80AB).copy(alpha = if (isExcited) 0.8f else 0.58f),
    radius = radius * 0.115f,
    center = Offset(center.x + radius * 0.48f, eyeY + radius * 0.18f),
  )

  if (isExcited) {
    drawCircle(
      color = Color(0xFF1E1B4B),
      radius = radius * 0.13f,
      center = Offset(center.x, eyeY + radius * 0.27f),
    )
    drawCircle(
      color = Color(0xFFFF5C8A),
      radius = radius * 0.07f,
      center = Offset(center.x, eyeY + radius * 0.30f),
    )
  } else {
    drawLine(
      color = Color(0xFF1E1B4B),
      start = Offset(center.x - radius * 0.14f, eyeY + radius * 0.22f),
      end = Offset(center.x, eyeY + radius * 0.31f),
      strokeWidth = 3f,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = Color(0xFF1E1B4B),
      start = Offset(center.x, eyeY + radius * 0.31f),
      end = Offset(center.x + radius * 0.14f, eyeY + radius * 0.22f),
      strokeWidth = 3f,
      cap = StrokeCap.Round,
    )
  }

  when (candy.special) {
    SpecialPower.STRIPED_HORIZONTAL -> {
      for (dy in listOf(-0.42f, 0f, 0.42f)) {
        drawLine(
          color = Color.White.copy(alpha = 0.92f),
          start = Offset(center.x - radius * 0.78f, center.y + radius * dy),
          end = Offset(center.x + radius * 0.78f, center.y + radius * dy),
          strokeWidth = 5f,
          cap = StrokeCap.Round,
        )
      }
      drawCircle(
        color = Color.White,
        radius = radius * 1.02f,
        center = center,
        style = Stroke(width = 3.5f),
      )
    }
    SpecialPower.STRIPED_VERTICAL -> {
      for (dx in listOf(-0.42f, 0f, 0.42f)) {
        drawLine(
          color = Color.White.copy(alpha = 0.92f),
          start = Offset(center.x + radius * dx, center.y - radius * 0.78f),
          end = Offset(center.x + radius * dx, center.y + radius * 0.78f),
          strokeWidth = 5f,
          cap = StrokeCap.Round,
        )
      }
      drawCircle(
        color = Color.White,
        radius = radius * 1.02f,
        center = center,
        style = Stroke(width = 3.5f),
      )
    }
    SpecialPower.BOMB_3X3 -> {
      drawCircle(
        color = Color(0xFFFFEA00),
        radius = radius * 1.08f,
        center = center,
        style = Stroke(width = 6f),
      )
      drawCircle(
        color = Color.White,
        radius = radius * 0.92f,
        center = center,
        style = Stroke(width = 3f),
      )
    }
    else -> {}
  }
}

private fun DrawScope.drawRainbowStarCandy(
  center: Offset,
  radius: Float,
  sparkleAngle: Float,
) {
  val rainbowColors = listOf(
    Color(0xFFFF3B6B),
    Color(0xFFFF8600),
    Color(0xFFFFEA00),
    Color(0xFF58CC02),
    Color(0xFF1CB0F6),
    Color(0xFFA560E8),
    Color(0xFFFF3B6B),
  )

  drawCircle(
    brush = Brush.sweepGradient(colors = rainbowColors, center = center),
    radius = radius * 1.06f,
    center = center,
  )

  drawCircle(
    color = Color.White,
    radius = radius * 1.06f,
    center = center,
    style = Stroke(width = 4f),
  )

  for (i in 0 until 6) {
    val angleRad = ((i * 60f) + sparkleAngle) * (PI / 180.0)
    val endX = center.x + (cos(angleRad) * radius * 0.85f).toFloat()
    val endY = center.y + (sin(angleRad) * radius * 0.85f).toFloat()
    drawLine(
      color = Color.White,
      start = center,
      end = Offset(endX, endY),
      strokeWidth = 5f,
      cap = StrokeCap.Round,
    )
  }

  drawCircle(
    color = Color(0xFFFFF59D),
    radius = radius * 0.38f,
    center = center,
  )
}
