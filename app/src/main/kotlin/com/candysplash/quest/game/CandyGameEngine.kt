package com.candysplash.quest.game

import kotlin.math.abs
import kotlin.random.Random

enum class CandyType(
  val displayName: String,
  val primaryHex: Long,
  val secondaryHex: Long,
  val accentHex: Long,
) {
  STRAWBERRY("Berry", 0xFFFF3B6B, 0xFFFF85A2, 0xFFFFD1DC),
  LEMON("Sunny", 0xFFFFC700, 0xFFFFE761, 0xFFFFF8C9),
  BLUEBERRY("Splash", 0xFF1CB0F6, 0xFF72D6FF, 0xFFD6F4FF),
  APPLE("Gummy", 0xFF58CC02, 0xFF8EE000, 0xFFD7FFB8),
  GRAPE("Magic", 0xFFA560E8, 0xFFCFA2FF, 0xFFF0E0FF),
  TANGERINE("Honey", 0xFFFF8600, 0xFFFFB443, 0xFFFFE5B8),
}

enum class SpecialPower {
  NONE,
  STRIPED_HORIZONTAL,
  STRIPED_VERTICAL,
  BOMB_3X3,
  RAINBOW_STAR,
}

enum class ObstacleType {
  NONE,
  WAFFLE_CRATE, // Solid blocker: cleared by adjacent matches or explosions
}

enum class BeamKind {
  ROW_LASER,
  COL_LASER,
  RAINBOW_ARC,
}

data class SpecialBeamEffect(
  val id: Long,
  val kind: BeamKind,
  val fromRow: Int,
  val fromCol: Int,
  val toRow: Int,
  val toCol: Int,
  val colorHex: Long,
)

data class CandyTile(
  val id: Long,
  val type: CandyType,
  val special: SpecialPower = SpecialPower.NONE,
  val isNewSpawn: Boolean = false,
)

data class BoardCell(
  val row: Int,
  val col: Int,
  val candy: CandyTile? = null,
  val iceLayers: Int = 0, // 0, 1, or 2 layers of ice over the candy
  val hasJelly: Boolean = false, // Golden jelly underneath the candy
  val obstacle: ObstacleType = ObstacleType.NONE, // Waffle crate blocker
  val obstacleHp: Int = 0,
)

data class GridPos(val row: Int, val col: Int)

data class ParticleBurst(
  val id: Long,
  val row: Int,
  val col: Int,
  val colorHex: Long,
  val textPopup: String? = null,
)

data class LevelConfig(
  val levelNumber: Int,
  val title: String,
  val subtitle: String,
  val rows: Int = 7,
  val cols: Int = 8,
  val maxMoves: Int,
  val targetScore: Int,
  val targetJelly: Int = 0,
  val targetIce: Int = 0,
  val targetCrates: Int = 0,
  val candyTypesCount: Int = 5,
)

val GAME_LEVELS = listOf(
  LevelConfig(
    levelNumber = 1,
    title = "Berry Meadow",
    subtitle = "Pop the golden jelly tiles!",
    rows = 6,
    cols = 7,
    maxMoves = 20,
    targetScore = 1000,
    targetJelly = 8,
    candyTypesCount = 5,
  ),
  LevelConfig(
    levelNumber = 2,
    title = "Frosty Ice Peak",
    subtitle = "Crack the crunchy ice blocks!",
    rows = 6,
    cols = 7,
    maxMoves = 22,
    targetScore = 1600,
    targetIce = 8,
    candyTypesCount = 5,
  ),
  LevelConfig(
    levelNumber = 3,
    title = "Waffle Woods",
    subtitle = "Match next to waffle crates to smash them!",
    rows = 6,
    cols = 8,
    maxMoves = 24,
    targetScore = 2200,
    targetCrates = 6,
    targetJelly = 6,
    candyTypesCount = 5,
  ),
  LevelConfig(
    levelNumber = 4,
    title = "Rainbow Carnival",
    subtitle = "Clear ice, waffles, and jelly together!",
    rows = 7,
    cols = 8,
    maxMoves = 25,
    targetScore = 3000,
    targetJelly = 8,
    targetIce = 6,
    targetCrates = 4,
    candyTypesCount = 6,
  ),
  LevelConfig(
    levelNumber = 5,
    title = "Candy Castle Party",
    subtitle = "Unleash mega combos at the castle!",
    rows = 7,
    cols = 8,
    maxMoves = 28,
    targetScore = 4500,
    targetJelly = 10,
    targetIce = 8,
    targetCrates = 6,
    candyTypesCount = 6,
  ),
  LevelConfig(
    levelNumber = 6,
    title = "Lemon Drop Lagoon",
    subtitle = "Splash through sunny jelly shores!",
    rows = 7,
    cols = 7,
    maxMoves = 24,
    targetScore = 3600,
    targetJelly = 12,
    targetIce = 6,
    candyTypesCount = 5,
  ),
  LevelConfig(
    levelNumber = 7,
    title = "Peppermint Glacier",
    subtitle = "Break through deep frosty ice!",
    rows = 7,
    cols = 8,
    maxMoves = 25,
    targetScore = 4200,
    targetIce = 14,
    targetCrates = 4,
    candyTypesCount = 6,
  ),
  LevelConfig(
    levelNumber = 8,
    title = "Caramel Crunch Factory",
    subtitle = "Smash stacks of crunchy waffle crates!",
    rows = 7,
    cols = 8,
    maxMoves = 26,
    targetScore = 5000,
    targetJelly = 8,
    targetCrates = 10,
    candyTypesCount = 6,
  ),
  LevelConfig(
    levelNumber = 9,
    title = "Blueberry Cloud Kingdom",
    subtitle = "Clear sky-high jelly and ice crystals!",
    rows = 7,
    cols = 8,
    maxMoves = 26,
    targetScore = 5600,
    targetJelly = 12,
    targetIce = 10,
    candyTypesCount = 6,
  ),
  LevelConfig(
    levelNumber = 10,
    title = "Gummy Bear Jungle",
    subtitle = "Navigate the giant 8x8 candy canopy!",
    rows = 8,
    cols = 8,
    maxMoves = 28,
    targetScore = 6400,
    targetJelly = 10,
    targetIce = 8,
    targetCrates = 8,
    candyTypesCount = 6,
  ),
  LevelConfig(
    levelNumber = 11,
    title = "Starlight Sugar Galaxy",
    subtitle = "Blast cosmic combos across the stars!",
    rows = 8,
    cols = 8,
    maxMoves = 29,
    targetScore = 7500,
    targetJelly = 14,
    targetIce = 12,
    targetCrates = 8,
    candyTypesCount = 6,
  ),
  LevelConfig(
    levelNumber = 12,
    title = "Royal Sweet Crown",
    subtitle = "Grand Finale! Conquer the Candy Kingdom!",
    rows = 8,
    cols = 8,
    maxMoves = 30,
    targetScore = 9000,
    targetJelly = 16,
    targetIce = 14,
    targetCrates = 10,
    candyTypesCount = 6,
  ),
)

val SUGAR_BLITZ_CONFIG = LevelConfig(
  levelNumber = 99,
  title = "Sugar Blitz 60s",
  subtitle = "Score as high as you can in 60 seconds!",
  rows = 7,
  cols = 8,
  maxMoves = 999,
  targetScore = 3000,
  candyTypesCount = 6,
)

enum class BoosterTool {
  NONE,
  LOLLIPOP_HAMMER,
  COLOR_BOMB_DROP,
}

data class MatchStepResult(
  val board: List<List<BoardCell>>,
  val pointsEarned: Int,
  val jellyCleared: Int,
  val iceCleared: Int,
  val cratesCleared: Int,
  val bursts: List<ParticleBurst>,
  val cheerWord: String?,
  val hadMatches: Boolean,
  val beamEffects: List<SpecialBeamEffect> = emptyList(),
)

class CandyGameEngine(private val random: Random = Random.Default) {
  private var nextTileId = 1L
  private var nextBurstId = 1L
  private var nextBeamId = 1L

  fun generateTileId(): Long = nextTileId++
  fun generateBeamId(): Long = nextBeamId++

  fun createInitialBoard(config: LevelConfig): List<List<BoardCell>> {
    val availableCandies = CandyType.entries.take(config.candyTypesCount)
    val grid = Array(config.rows) { r ->
      Array(config.cols) { c ->
        BoardCell(row = r, col = c)
      }
    }

    // Place level obstacles (Waffle Crates, Ice, Jelly) cleanly across the board
    val cratePositions = mutableSetOf<GridPos>()
    if (config.targetCrates > 0) {
      val candidates = mutableListOf<GridPos>()
      for (r in 1 until config.rows - 1) {
        for (c in 1 until config.cols - 1) {
          if ((r + c) % 2 == 0) candidates.add(GridPos(r, c))
        }
      }
      if (candidates.size < config.targetCrates) {
        for (r in 0 until config.rows) {
          for (c in 0 until config.cols) {
            val pos = GridPos(r, c)
            if (pos !in candidates) candidates.add(pos)
          }
        }
      }
      candidates.shuffle(random)
      cratePositions.addAll(candidates.take(config.targetCrates))
    }

    val icePositions = mutableSetOf<GridPos>()
    if (config.targetIce > 0) {
      val candidates = mutableListOf<GridPos>()
      for (r in 0 until config.rows) {
        for (c in 0 until config.cols) {
          val pos = GridPos(r, c)
          if (pos !in cratePositions) candidates.add(pos)
        }
      }
      candidates.shuffle(random)
      icePositions.addAll(candidates.take(config.targetIce))
    }

    val jellyPositions = mutableSetOf<GridPos>()
    if (config.targetJelly > 0) {
      val candidates = mutableListOf<GridPos>()
      for (r in 1 until config.rows - 1) {
        for (c in 1 until config.cols - 1) {
          val pos = GridPos(r, c)
          if (pos !in cratePositions) candidates.add(pos)
        }
      }
      if (candidates.size < config.targetJelly) {
        for (r in 0 until config.rows) {
          for (c in 0 until config.cols) {
            val pos = GridPos(r, c)
            if (pos !in cratePositions && pos !in candidates) candidates.add(pos)
          }
        }
      }
      candidates.shuffle(random)
      jellyPositions.addAll(candidates.take(config.targetJelly))
    }

    for (r in 0 until config.rows) {
      for (c in 0 until config.cols) {
        val pos = GridPos(r, c)
        if (pos in cratePositions) {
          grid[r][c] = BoardCell(
            row = r,
            col = c,
            candy = null,
            obstacle = ObstacleType.WAFFLE_CRATE,
            obstacleHp = 1,
          )
        } else {
          // Pick a candy type that doesn't immediately form a 3-in-a-row
          val forbidden = mutableSetOf<CandyType>()
          if (c >= 2) {
            val c1 = grid[r][c - 1].candy?.type
            val c2 = grid[r][c - 2].candy?.type
            if (c1 != null && c1 == c2) forbidden.add(c1)
          }
          if (r >= 2) {
            val r1 = grid[r - 1][c].candy?.type
            val r2 = grid[r - 2][c].candy?.type
            if (r1 != null && r1 == r2) forbidden.add(r1)
          }
          val choices = availableCandies.filter { it !in forbidden }.ifEmpty { availableCandies }
          val chosen = choices[random.nextInt(choices.size)]
          grid[r][c] = BoardCell(
            row = r,
            col = c,
            candy = CandyTile(id = generateTileId(), type = chosen),
            iceLayers = if (pos in icePositions) 1 else 0,
            hasJelly = pos in jellyPositions,
          )
        }
      }
    }

    return grid.map { it.toList() }
  }

  fun areAdjacent(a: GridPos, b: GridPos): Boolean {
    return abs(a.row - b.row) + abs(a.col - b.col) == 1
  }

  fun canSwap(board: List<List<BoardCell>>, a: GridPos, b: GridPos): Boolean {
    if (!areAdjacent(a, b)) return false
    val cellA = board.getOrNull(a.row)?.getOrNull(a.col) ?: return false
    val cellB = board.getOrNull(b.row)?.getOrNull(b.col) ?: return false
    if (cellA.obstacle != ObstacleType.NONE || cellB.obstacle != ObstacleType.NONE) return false
    if (cellA.candy == null || cellB.candy == null) return false
    return true
  }

  fun swapCandies(board: List<List<BoardCell>>, a: GridPos, b: GridPos): List<List<BoardCell>> {
    val mutable = board.map { it.toMutableList() }.toMutableList()
    val cellA = mutable[a.row][a.col]
    val cellB = mutable[b.row][b.col]
    mutable[a.row][a.col] = cellA.copy(candy = cellB.candy)
    mutable[b.row][b.col] = cellB.copy(candy = cellA.candy)
    return mutable.map { it.toList() }
  }

  fun isRainbowSwap(board: List<List<BoardCell>>, a: GridPos, b: GridPos): Boolean {
    val candyA = board[a.row][a.col].candy ?: return false
    val candyB = board[b.row][b.col].candy ?: return false
    return candyA.special == SpecialPower.RAINBOW_STAR ||
      candyB.special == SpecialPower.RAINBOW_STAR ||
      (candyA.special != SpecialPower.NONE && candyB.special != SpecialPower.NONE)
  }

  fun hasAnyMatch(board: List<List<BoardCell>>): Boolean {
    return findMatchGroups(board).isNotEmpty()
  }

  data class MatchGroup(
    val positions: Set<GridPos>,
    val candyType: CandyType,
    val isHorizontal: Boolean,
    val isVertical: Boolean,
  )

  fun findMatchGroups(board: List<List<BoardCell>>): List<MatchGroup> {
    val rows = board.size
    val cols = board.firstOrNull()?.size ?: 0
    val horizontalRuns = mutableListOf<Pair<CandyType, Set<GridPos>>>()
    val verticalRuns = mutableListOf<Pair<CandyType, Set<GridPos>>>()

    // Horizontal runs
    for (r in 0 until rows) {
      var c = 0
      while (c < cols) {
        val type = board[r][c].candy?.type
        if (type == null) {
          c++
          continue
        }
        var end = c + 1
        while (end < cols && board[r][end].candy?.type == type) {
          end++
        }
        if (end - c >= 3) {
          val set = (c until end).map { GridPos(r, it) }.toSet()
          horizontalRuns.add(type to set)
        }
        c = end
      }
    }

    // Vertical runs
    for (c in 0 until cols) {
      var r = 0
      while (r < rows) {
        val type = board[r][c].candy?.type
        if (type == null) {
          r++
          continue
        }
        var end = r + 1
        while (end < rows && board[end][c].candy?.type == type) {
          end++
        }
        if (end - r >= 3) {
          val set = (r until end).map { GridPos(it, c) }.toSet()
          verticalRuns.add(type to set)
        }
        r = end
      }
    }

    // Merge overlapping horizontal and vertical runs of the same candy type (L / T shapes)
    val groups = mutableListOf<MatchGroup>()
    val usedVert = BooleanArray(verticalRuns.size)

    for ((hType, hSet) in horizontalRuns) {
      var mergedSet = hSet
      var hasVertOverlap = false
      for (vIdx in verticalRuns.indices) {
        if (!usedVert[vIdx] && verticalRuns[vIdx].first == hType) {
          if (mergedSet.intersect(verticalRuns[vIdx].second).isNotEmpty()) {
            mergedSet = mergedSet + verticalRuns[vIdx].second
            usedVert[vIdx] = true
            hasVertOverlap = true
          }
        }
      }
      groups.add(
        MatchGroup(
          positions = mergedSet,
          candyType = hType,
          isHorizontal = true,
          isVertical = hasVertOverlap,
        )
      )
    }

    for (vIdx in verticalRuns.indices) {
      if (!usedVert[vIdx]) {
        groups.add(
          MatchGroup(
            positions = verticalRuns[vIdx].second,
            candyType = verticalRuns[vIdx].first,
            isHorizontal = false,
            isVertical = true,
          )
        )
      }
    }

    return groups
  }

  fun resolveSpecialSwapAndMatches(
    board: List<List<BoardCell>>,
    swapA: GridPos? = null,
    swapB: GridPos? = null,
    comboMultiplier: Int = 1,
  ): MatchStepResult {
    val rows = board.size
    val cols = board.firstOrNull()?.size ?: 0
    val mutable = board.map { it.toMutableList() }.toMutableList()

    val toClear = mutableSetOf<GridPos>()
    val specialsToSpawn = mutableMapOf<GridPos, CandyTile>()
    val processedSpecials = mutableSetOf<GridPos>()
    val beamEffects = mutableListOf<SpecialBeamEffect>()
    var specialComboCheerWord: String? = null
    var megaBonusPoints = 0

    // Check if swapA and swapB involve Special + Special or Rainbow Star combos
    if (swapA != null && swapB != null) {
      val candyA = mutable[swapA.row][swapA.col].candy
      val candyB = mutable[swapB.row][swapB.col].candy
      if (candyA != null && candyB != null) {
        val spA = candyA.special
        val spB = candyB.special

        when {
          // 1. Rainbow Star + Rainbow Star: GALAXY BOARD WIPE!
          spA == SpecialPower.RAINBOW_STAR && spB == SpecialPower.RAINBOW_STAR -> {
            processedSpecials.add(swapA)
            processedSpecials.add(swapB)
            specialComboCheerWord = "GALAXY RAINBOW WIPE! 🌈💥"
            megaBonusPoints += 1200
            for (r in 0 until rows) {
              for (c in 0 until cols) {
                toClear.add(GridPos(r, c))
              }
            }
            val corners = listOf(
              GridPos(0, 0),
              GridPos(0, cols - 1),
              GridPos(rows - 1, 0),
              GridPos(rows - 1, cols - 1),
            )
            corners.forEachIndexed { idx, corner ->
              val origin = if (idx % 2 == 0) swapA else swapB
              beamEffects.add(
                SpecialBeamEffect(
                  id = generateBeamId(),
                  kind = BeamKind.RAINBOW_ARC,
                  fromRow = origin.row,
                  fromCol = origin.col,
                  toRow = corner.row,
                  toCol = corner.col,
                  colorHex = 0xFFFFEA00,
                )
              )
            }
          }

          // 2. Rainbow Star + Striped or Bomb OR Normal Candy
          spA == SpecialPower.RAINBOW_STAR || spB == SpecialPower.RAINBOW_STAR -> {
            val rainbowPos = if (spA == SpecialPower.RAINBOW_STAR) swapA else swapB
            val partnerPos = if (spA == SpecialPower.RAINBOW_STAR) swapB else swapA
            val partnerCandy = if (spA == SpecialPower.RAINBOW_STAR) candyB else candyA
            val partnerSpecial = partnerCandy.special
            val targetType = partnerCandy.type

            processedSpecials.add(rainbowPos)
            toClear.add(swapA)
            toClear.add(swapB)

            if (partnerSpecial == SpecialPower.STRIPED_HORIZONTAL ||
              partnerSpecial == SpecialPower.STRIPED_VERTICAL ||
              partnerSpecial == SpecialPower.BOMB_3X3
            ) {
              specialComboCheerWord = if (partnerSpecial == SpecialPower.BOMB_3X3) {
                "RAINBOW BOMB STORM! 🌈💣"
              } else {
                "RAINBOW ROCKET STORM! 🌈🚀"
              }
              megaBonusPoints += 600
              for (r in 0 until rows) {
                for (c in 0 until cols) {
                  val cell = mutable[r][c]
                  val existingCandy = cell.candy
                  if (existingCandy != null && existingCandy.type == targetType) {
                    val convertedPower = if (partnerSpecial == SpecialPower.BOMB_3X3) {
                      SpecialPower.BOMB_3X3
                    } else if ((r + c) % 2 == 0) {
                      SpecialPower.STRIPED_HORIZONTAL
                    } else {
                      SpecialPower.STRIPED_VERTICAL
                    }
                    mutable[r][c] = cell.copy(candy = existingCandy.copy(special = convertedPower))
                    toClear.add(GridPos(r, c))
                    beamEffects.add(
                      SpecialBeamEffect(
                        id = generateBeamId(),
                        kind = BeamKind.RAINBOW_ARC,
                        fromRow = rainbowPos.row,
                        fromCol = rainbowPos.col,
                        toRow = r,
                        toCol = c,
                        colorHex = targetType.primaryHex,
                      )
                    )
                  }
                }
              }
            } else {
              specialComboCheerWord = "RAINBOW ZAP! 🌈⚡"
              megaBonusPoints += 300
              for (r in 0 until rows) {
                for (c in 0 until cols) {
                  if (mutable[r][c].candy?.type == targetType) {
                    toClear.add(GridPos(r, c))
                    beamEffects.add(
                      SpecialBeamEffect(
                        id = generateBeamId(),
                        kind = BeamKind.RAINBOW_ARC,
                        fromRow = rainbowPos.row,
                        fromCol = rainbowPos.col,
                        toRow = r,
                        toCol = c,
                        colorHex = targetType.primaryHex,
                      )
                    )
                  }
                }
              }
            }
          }

          // 3. Bomb 3x3 + Bomb 3x3: Giant 5x5 Blast!
          spA == SpecialPower.BOMB_3X3 && spB == SpecialPower.BOMB_3X3 -> {
            processedSpecials.add(swapA)
            processedSpecials.add(swapB)
            specialComboCheerWord = "MEGA 5x5 BOMB! 💥"
            megaBonusPoints += 500
            for (centerPos in listOf(swapA, swapB)) {
              for (dr in -2..2) {
                for (dc in -2..2) {
                  val nr = centerPos.row + dr
                  val nc = centerPos.col + dc
                  if (nr in 0 until rows && nc in 0 until cols) {
                    toClear.add(GridPos(nr, nc))
                  }
                }
              }
            }
          }

          // 4. Striped + Bomb 3x3: Giant 3-Row x 3-Column Cross Laser Blast!
          (spA == SpecialPower.BOMB_3X3 && isStriped(spB)) ||
            (spB == SpecialPower.BOMB_3X3 && isStriped(spA)) -> {
            processedSpecials.add(swapA)
            processedSpecials.add(swapB)
            specialComboCheerWord = "GIANT 3x3 CROSS BLAST! 🚀💥"
            megaBonusPoints += 550
            toClear.add(swapA)
            toClear.add(swapB)

            val center = swapB
            for (dr in -1..1) {
              val rr = center.row + dr
              if (rr in 0 until rows) {
                for (c in 0 until cols) {
                  toClear.add(GridPos(rr, c))
                }
                beamEffects.add(
                  SpecialBeamEffect(
                    id = generateBeamId(),
                    kind = BeamKind.ROW_LASER,
                    fromRow = rr,
                    fromCol = 0,
                    toRow = rr,
                    toCol = cols - 1,
                    colorHex = candyB.type.primaryHex,
                  )
                )
              }
            }
            for (dc in -1..1) {
              val cc = center.col + dc
              if (cc in 0 until cols) {
                for (r in 0 until rows) {
                  toClear.add(GridPos(r, cc))
                }
                beamEffects.add(
                  SpecialBeamEffect(
                    id = generateBeamId(),
                    kind = BeamKind.COL_LASER,
                    fromRow = 0,
                    fromCol = cc,
                    toRow = rows - 1,
                    toCol = cc,
                    colorHex = candyA.type.primaryHex,
                  )
                )
              }
            }
          }

          // 5. Striped + Striped: Full Row + Full Column Cross Laser!
          isStriped(spA) && isStriped(spB) -> {
            processedSpecials.add(swapA)
            processedSpecials.add(swapB)
            specialComboCheerWord = "CROSS ROCKET BLAST! 🚀"
            megaBonusPoints += 350
            toClear.add(swapA)
            toClear.add(swapB)
            for (c in 0 until cols) {
              toClear.add(GridPos(swapB.row, c))
            }
            for (r in 0 until rows) {
              toClear.add(GridPos(r, swapB.col))
            }
            beamEffects.add(
              SpecialBeamEffect(
                id = generateBeamId(),
                kind = BeamKind.ROW_LASER,
                fromRow = swapB.row,
                fromCol = 0,
                toRow = swapB.row,
                toCol = cols - 1,
                colorHex = candyB.type.primaryHex,
              )
            )
            beamEffects.add(
              SpecialBeamEffect(
                id = generateBeamId(),
                kind = BeamKind.COL_LASER,
                fromRow = 0,
                fromCol = swapB.col,
                toRow = rows - 1,
                toCol = swapB.col,
                colorHex = candyA.type.primaryHex,
              )
            )
          }
        }
      }
    }

    val matchGroups = findMatchGroups(mutable)
    for (group in matchGroups) {
      toClear.addAll(group.positions)

      // Determine if this group spawns a Special Power-Up Candy
      val size = group.positions.size
      val specialPower = when {
        size >= 5 && (!group.isHorizontal || !group.isVertical) -> SpecialPower.RAINBOW_STAR
        group.isHorizontal && group.isVertical -> SpecialPower.BOMB_3X3
        size == 4 && group.isHorizontal -> SpecialPower.STRIPED_VERTICAL
        size == 4 && group.isVertical -> SpecialPower.STRIPED_HORIZONTAL
        size >= 5 -> SpecialPower.BOMB_3X3
        else -> SpecialPower.NONE
      }

      if (specialPower != SpecialPower.NONE) {
        val anchor = when {
          swapB != null && swapB in group.positions -> swapB
          swapA != null && swapA in group.positions -> swapA
          else -> group.positions.first()
        }
        specialsToSpawn[anchor] = CandyTile(
          id = generateTileId(),
          type = group.candyType,
          special = specialPower,
        )
      }
    }

    if (toClear.isEmpty()) {
      return MatchStepResult(
        board = board,
        pointsEarned = 0,
        jellyCleared = 0,
        iceCleared = 0,
        cratesCleared = 0,
        bursts = emptyList(),
        cheerWord = null,
        hadMatches = false,
        beamEffects = emptyList(),
      )
    }

    // Expand chain reactions from existing special candies inside `toClear`
    val expandedClear = toClear.toMutableSet()
    var addedNew = true
    while (addedNew) {
      addedNew = false
      for (pos in expandedClear.toList()) {
        if (pos in processedSpecials) continue
        val candy = mutable[pos.row][pos.col].candy ?: continue
        if (candy.special != SpecialPower.NONE) {
          processedSpecials.add(pos)
          when (candy.special) {
            SpecialPower.STRIPED_HORIZONTAL -> {
              for (c in 0 until cols) {
                if (expandedClear.add(GridPos(pos.row, c))) addedNew = true
              }
              beamEffects.add(
                SpecialBeamEffect(
                  id = generateBeamId(),
                  kind = BeamKind.ROW_LASER,
                  fromRow = pos.row,
                  fromCol = 0,
                  toRow = pos.row,
                  toCol = cols - 1,
                  colorHex = candy.type.primaryHex,
                )
              )
            }
            SpecialPower.STRIPED_VERTICAL -> {
              for (r in 0 until rows) {
                if (expandedClear.add(GridPos(r, pos.col))) addedNew = true
              }
              beamEffects.add(
                SpecialBeamEffect(
                  id = generateBeamId(),
                  kind = BeamKind.COL_LASER,
                  fromRow = 0,
                  fromCol = pos.col,
                  toRow = rows - 1,
                  toCol = pos.col,
                  colorHex = candy.type.primaryHex,
                )
              )
            }
            SpecialPower.BOMB_3X3 -> {
              for (dr in -1..1) {
                for (dc in -1..1) {
                  val nr = pos.row + dr
                  val nc = pos.col + dc
                  if (nr in 0 until rows && nc in 0 until cols) {
                    if (expandedClear.add(GridPos(nr, nc))) addedNew = true
                  }
                }
              }
            }
            SpecialPower.RAINBOW_STAR -> {
              val randomType = CandyType.entries[random.nextInt(CandyType.entries.size)]
              for (r in 0 until rows) {
                for (c in 0 until cols) {
                  if (mutable[r][c].candy?.type == randomType) {
                    if (expandedClear.add(GridPos(r, c))) addedNew = true
                    beamEffects.add(
                      SpecialBeamEffect(
                        id = generateBeamId(),
                        kind = BeamKind.RAINBOW_ARC,
                        fromRow = pos.row,
                        fromCol = pos.col,
                        toRow = r,
                        toCol = c,
                        colorHex = randomType.primaryHex,
                      )
                    )
                  }
                }
              }
            }
            SpecialPower.NONE -> {}
          }
        }
      }
    }

    var jellyCleared = 0
    var iceCleared = 0
    var cratesCleared = 0
    val bursts = mutableListOf<ParticleBurst>()

    // Damage Waffle Crates adjacent to or inside any cleared cell
    val adjacentCratesToSmash = mutableSetOf<GridPos>()
    for (pos in expandedClear) {
      val neighbors = listOf(
        GridPos(pos.row - 1, pos.col),
        GridPos(pos.row + 1, pos.col),
        GridPos(pos.row, pos.col - 1),
        GridPos(pos.row, pos.col + 1),
        pos,
      )
      for (n in neighbors) {
        if (n.row in 0 until rows && n.col in 0 until cols) {
          if (mutable[n.row][n.col].obstacle == ObstacleType.WAFFLE_CRATE) {
            adjacentCratesToSmash.add(n)
          }
        }
      }
    }

    for (cratePos in adjacentCratesToSmash) {
      val cell = mutable[cratePos.row][cratePos.col]
      cratesCleared++
      mutable[cratePos.row][cratePos.col] = cell.copy(
        obstacle = ObstacleType.NONE,
        obstacleHp = 0,
      )
      bursts.add(
        ParticleBurst(
          id = nextBurstId++,
          row = cratePos.row,
          col = cratePos.col,
          colorHex = 0xFFD9822B,
          textPopup = "CRUNCH! +${150 * comboMultiplier}",
        )
      )
    }

    // Clear matched candies, crack ice, and pop jelly
    val cellPoints = 60 * comboMultiplier
    var popupIndex = 0
    for (pos in expandedClear) {
      val cell = mutable[pos.row][pos.col]
      val candyColor = cell.candy?.type?.primaryHex ?: 0xFFFF66A3

      var newIce = cell.iceLayers
      if (newIce > 0) {
        newIce -= 1
        iceCleared++
      }

      var newJelly = cell.hasJelly
      if (newJelly && newIce == 0) {
        newJelly = false
        jellyCleared++
      }

      val spawnedSpecial = specialsToSpawn[pos]
      mutable[pos.row][pos.col] = cell.copy(
        candy = spawnedSpecial,
        iceLayers = newIce,
        hasJelly = newJelly,
      )

      val popupText = when {
        spawnedSpecial != null -> "POWER-UP! ✨"
        popupIndex % 2 == 0 || expandedClear.size <= 4 -> "+$cellPoints"
        else -> null
      }
      popupIndex++

      bursts.add(
        ParticleBurst(
          id = nextBurstId++,
          row = pos.row,
          col = pos.col,
          colorHex = candyColor,
          textPopup = popupText,
        )
      )
    }

    val basePoints = expandedClear.size * 60 +
      jellyCleared * 120 +
      iceCleared * 120 +
      cratesCleared * 150 +
      specialsToSpawn.size * 200 +
      megaBonusPoints
    val totalPoints = basePoints * comboMultiplier

    val cheerWord = specialComboCheerWord ?: when {
      specialsToSpawn.values.any { it.special == SpecialPower.RAINBOW_STAR } -> "RAINBOW MAGIC! 🌈"
      expandedClear.size >= 8 || comboMultiplier >= 3 -> "MEGA SPLASH! 🌟"
      expandedClear.size >= 5 || comboMultiplier == 2 -> "SUPER SWEET! 🍭"
      jellyCleared > 0 || iceCleared > 0 || cratesCleared > 0 -> "YUMMY CRUNCH! 🎉"
      else -> "SWEET! ✨"
    }

    return MatchStepResult(
      board = mutable.map { it.toList() },
      pointsEarned = totalPoints,
      jellyCleared = jellyCleared,
      iceCleared = iceCleared,
      cratesCleared = cratesCleared,
      bursts = bursts,
      cheerWord = cheerWord,
      hadMatches = true,
      beamEffects = beamEffects,
    )
  }

  fun triggerSugarRushMove(board: List<List<BoardCell>>): MatchStepResult {
    val rows = board.size
    val cols = board.firstOrNull()?.size ?: 0
    val candyCells = mutableListOf<GridPos>()
    for (r in 0 until rows) {
      for (c in 0 until cols) {
        val cell = board[r][c]
        if (cell.obstacle == ObstacleType.NONE && cell.candy != null) {
          candyCells.add(GridPos(r, c))
        }
      }
    }
    if (candyCells.isEmpty()) {
      return MatchStepResult(board, 0, 0, 0, 0, emptyList(), null, false)
    }

    val origin = candyCells[random.nextInt(candyCells.size)]
    val originColor = board[origin.row][origin.col].candy?.type?.primaryHex ?: 0xFFFFEA00
    val chosenPower = when (random.nextInt(3)) {
      0 -> SpecialPower.STRIPED_HORIZONTAL
      1 -> SpecialPower.STRIPED_VERTICAL
      else -> SpecialPower.BOMB_3X3
    }

    val mutable = board.map { it.toMutableList() }.toMutableList()
    val toClear = mutableSetOf<GridPos>()
    val beams = mutableListOf<SpecialBeamEffect>()

    when (chosenPower) {
      SpecialPower.STRIPED_HORIZONTAL -> {
        for (c in 0 until cols) toClear.add(GridPos(origin.row, c))
        beams.add(
          SpecialBeamEffect(
            id = generateBeamId(),
            kind = BeamKind.ROW_LASER,
            fromRow = origin.row,
            fromCol = 0,
            toRow = origin.row,
            toCol = cols - 1,
            colorHex = originColor,
          )
        )
      }
      SpecialPower.STRIPED_VERTICAL -> {
        for (r in 0 until rows) toClear.add(GridPos(r, origin.col))
        beams.add(
          SpecialBeamEffect(
            id = generateBeamId(),
            kind = BeamKind.COL_LASER,
            fromRow = 0,
            fromCol = origin.col,
            toRow = rows - 1,
            toCol = origin.col,
            colorHex = originColor,
          )
        )
      }
      else -> {
        for (dr in -1..1) {
          for (dc in -1..1) {
            val nr = origin.row + dr
            val nc = origin.col + dc
            if (nr in 0 until rows && nc in 0 until cols) {
              toClear.add(GridPos(nr, nc))
            }
          }
        }
      }
    }

    var jelly = 0
    var ice = 0
    var crates = 0
    val bursts = mutableListOf<ParticleBurst>()

    for (pos in toClear) {
      val cell = mutable[pos.row][pos.col]
      if (cell.obstacle == ObstacleType.WAFFLE_CRATE) {
        crates++
        mutable[pos.row][pos.col] = cell.copy(obstacle = ObstacleType.NONE, obstacleHp = 0)
      } else {
        if (cell.iceLayers > 0) ice++
        if (cell.hasJelly) jelly++
        val colorHex = cell.candy?.type?.primaryHex ?: originColor
        mutable[pos.row][pos.col] = cell.copy(
          candy = null,
          iceLayers = (cell.iceLayers - 1).coerceAtLeast(0),
          hasJelly = false,
        )
        bursts.add(
          ParticleBurst(
            id = nextBurstId++,
            row = pos.row,
            col = pos.col,
            colorHex = colorHex,
            textPopup = if (pos == origin) "+350" else null,
          )
        )
      }
    }

    val totalPoints = 350 + toClear.size * 30
    return MatchStepResult(
      board = mutable.map { it.toList() },
      pointsEarned = totalPoints,
      jellyCleared = jelly,
      iceCleared = ice,
      cratesCleared = crates,
      bursts = bursts,
      cheerWord = "SUGAR RUSH! 🚀",
      hadMatches = true,
      beamEffects = beams,
    )
  }

  private fun isStriped(power: SpecialPower): Boolean {
    return power == SpecialPower.STRIPED_HORIZONTAL || power == SpecialPower.STRIPED_VERTICAL
  }

  fun applyGravityAndRefill(
    board: List<List<BoardCell>>,
    candyTypesCount: Int,
  ): List<List<BoardCell>> {
    val rows = board.size
    val cols = board.firstOrNull()?.size ?: 0
    val availableCandies = CandyType.entries.take(candyTypesCount)
    val mutable = board.map { it.toMutableList() }.toMutableList()

    for (c in 0 until cols) {
      // Collect existing candies in this column from bottom to top, respecting waffle crates as barriers
      var writeRow = rows - 1
      for (readRow in rows - 1 downTo 0) {
        val cell = mutable[readRow][c]
        if (cell.obstacle != ObstacleType.NONE) {
          // Fill any empty cells between readRow+1..writeRow before jumping above the obstacle
          while (writeRow > readRow) {
            val targetCell = mutable[writeRow][c]
            if (targetCell.obstacle == ObstacleType.NONE && targetCell.candy == null) {
              val newCandy = CandyTile(
                id = generateTileId(),
                type = availableCandies[random.nextInt(availableCandies.size)],
                isNewSpawn = true,
              )
              mutable[writeRow][c] = targetCell.copy(candy = newCandy)
            }
            writeRow--
          }
          writeRow = readRow - 1
        } else if (cell.candy != null) {
          if (writeRow != readRow) {
            val targetCell = mutable[writeRow][c]
            mutable[writeRow][c] = targetCell.copy(candy = cell.candy.copy(isNewSpawn = false))
            mutable[readRow][c] = cell.copy(candy = null)
          } else {
            mutable[writeRow][c] = cell.copy(candy = cell.candy.copy(isNewSpawn = false))
          }
          writeRow--
        }
      }

      // Fill remaining empty slots at top of column with fresh candies
      while (writeRow >= 0) {
        val targetCell = mutable[writeRow][c]
        if (targetCell.obstacle == ObstacleType.NONE && targetCell.candy == null) {
          val newCandy = CandyTile(
            id = generateTileId(),
            type = availableCandies[random.nextInt(availableCandies.size)],
            isNewSpawn = true,
          )
          mutable[writeRow][c] = targetCell.copy(candy = newCandy)
        }
        writeRow--
      }
    }

    return mutable.map { it.toList() }
  }

  fun smashSingleCell(board: List<List<BoardCell>>, pos: GridPos): MatchStepResult {
    val cell = board.getOrNull(pos.row)?.getOrNull(pos.col)
      ?: return MatchStepResult(board, 0, 0, 0, 0, emptyList(), null, false)
    val mutable = board.map { it.toMutableList() }.toMutableList()

    var jelly = 0
    var ice = 0
    var crates = 0

    if (cell.obstacle == ObstacleType.WAFFLE_CRATE) {
      crates = 1
      mutable[pos.row][pos.col] = cell.copy(obstacle = ObstacleType.NONE, obstacleHp = 0)
    } else {
      if (cell.iceLayers > 0) ice = 1
      if (cell.hasJelly) jelly = 1
      mutable[pos.row][pos.col] = cell.copy(
        candy = null,
        iceLayers = (cell.iceLayers - 1).coerceAtLeast(0),
        hasJelly = false,
      )
    }

    val burst = ParticleBurst(
      id = nextBurstId++,
      row = pos.row,
      col = pos.col,
      colorHex = 0xFFFF4081,
      textPopup = "+250",
    )

    return MatchStepResult(
      board = mutable.map { it.toList() },
      pointsEarned = 250,
      jellyCleared = jelly,
      iceCleared = ice,
      cratesCleared = crates,
      bursts = listOf(burst),
      cheerWord = "LOLLIPOP SMASH! 🔨",
      hadMatches = true,
    )
  }

  fun upgradeCellToRainbow(board: List<List<BoardCell>>, pos: GridPos): List<List<BoardCell>> {
    val cell = board.getOrNull(pos.row)?.getOrNull(pos.col) ?: return board
    val candy = cell.candy ?: return board
    val mutable = board.map { it.toMutableList() }.toMutableList()
    mutable[pos.row][pos.col] = cell.copy(
      candy = candy.copy(special = SpecialPower.RAINBOW_STAR)
    )
    return mutable.map { it.toList() }
  }

  fun shuffleBoard(board: List<List<BoardCell>>): List<List<BoardCell>> {
    val candies = mutableListOf<CandyTile>()
    for (row in board) {
      for (cell in row) {
        if (cell.obstacle == ObstacleType.NONE && cell.candy != null) {
          candies.add(cell.candy)
        }
      }
    }
    candies.shuffle(random)
    var index = 0
    return board.map { row ->
      row.map { cell ->
        if (cell.obstacle == ObstacleType.NONE && cell.candy != null) {
          cell.copy(candy = candies[index++])
        } else {
          cell
        }
      }
    }
  }

  fun findBestHintMove(board: List<List<BoardCell>>): Pair<GridPos, GridPos>? {
    val rows = board.size
    val cols = board.firstOrNull()?.size ?: 0
    val directions = listOf(0 to 1, 1 to 0)

    for (r in 0 until rows) {
      for (c in 0 until cols) {
        val posA = GridPos(r, c)
        for ((dr, dc) in directions) {
          val nr = r + dr
          val nc = c + dc
          if (nr in 0 until rows && nc in 0 until cols) {
            val posB = GridPos(nr, nc)
            if (canSwap(board, posA, posB)) {
              if (isRainbowSwap(board, posA, posB)) return posA to posB
              val swapped = swapCandies(board, posA, posB)
              if (hasAnyMatch(swapped)) {
                return posA to posB
              }
            }
          }
        }
      }
    }
    return null
  }
}
