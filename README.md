# Candy Splash Quest 🍬✨

A lively, kid-friendly Android 2D Match-3 puzzle game built in **Kotlin**, **Jetpack Compose**, and a custom **2D Canvas** engine (`compileSdk 36`, `minSdk 24`).

📦 **Prebuilt APK:** [`releases/CandySplashQuest.apk`](releases/CandySplashQuest.apk)

---

## Game Modes

1. **Playful Home Screen (`GameScreenMode.HOME`)**
   - Bouncing kawaii candy mascots rendered on Canvas above the **Candy Splash Quest** logo.
   - Live trophy showcase displaying **Total Stars (`⭐ / 36`)**, **Highest World Reached (`1–12`)**, and **Sugar Blitz Best Score**.
   - Quick toggles for **SFX (`🔊/🔇`)**, **Music (`🎵/🔕`)**, **How-to-Play Guide (`❓`)**, **12-World Map (`🗺️`)**, **Play Campaign**, and **Sugar Blitz (60s)**.
2. **12-World Progressive Campaign (`GameScreenMode.CAMPAIGN`)**
   - Travel across 12 themed worlds with escalating board sizes (`6x7` to `8x8`), obstacle combinations, and 3-star score milestones.
3. **Sugar Blitz 60s Arcade Mode (`GameScreenMode.SUGAR_BLITZ`)**
   - Fast-paced 60-second timed match frenzy on a `7x8` board with a live countdown timer and persistent high-score tracking.

---

## 12 Campaign Worlds

| World | Title | Grid | Moves | Goal Score | Jelly | Ice | Waffle Crates | Candies |
| :---: | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| 1 | 🍓 Berry Meadow | 6×7 | 20 | 1,000 | 8 | — | — | 5 |
| 2 | ❄️ Frosty Ice Peak | 6×7 | 22 | 1,600 | — | 8 | — | 5 |
| 3 | 🧇 Waffle Woods | 6×8 | 24 | 2,200 | 6 | — | 6 | 5 |
| 4 | 🎪 Rainbow Carnival | 7×8 | 25 | 3,000 | 8 | 6 | 4 | 6 |
| 5 | 🏰 Candy Castle Party | 7×8 | 28 | 4,500 | 10 | 8 | 6 | 6 |
| 6 | 🍋 Lemon Drop Lagoon | 7×7 | 24 | 3,600 | 12 | 6 | — | 5 |
| 7 | 🧊 Peppermint Glacier | 7×8 | 25 | 4,200 | — | 14 | 4 | 6 |
| 8 | 🍯 Caramel Crunch Factory | 7×8 | 26 | 5,000 | 8 | — | 10 | 6 |
| 9 | 🫐 Blueberry Cloud Kingdom | 7×8 | 26 | 5,600 | 12 | 10 | — | 6 |
| 10 | 🐻 Gummy Bear Jungle | 8×8 | 28 | 6,400 | 10 | 8 | 8 | 6 |
| 11 | 🌌 Starlight Sugar Galaxy | 8×8 | 29 | 7,500 | 14 | 12 | 8 | 6 |
| 12 | 👑 Royal Sweet Crown | 8×8 | 30 | 9,000 | 16 | 14 | 10 | 6 |

---

## Core Gameplay, Mega Combos & Obstacles

- **6 Expressive Kawaii Candies:** Strawberry (*Berry*), Lemon (*Sunny*), Blueberry (*Splash*), Apple (*Gummy*), Grape (*Magic*), and Tangerine (*Honey* Gummy Bear) — complete with glossy radial gradients, periodic blinking, and excited smiles when selected or dragged.
- **Special Power-Up Candies:**
  - **Striped Rocket (`STRIPED_HORIZONTAL` / `STRIPED_VERTICAL`):** Match 4 in a line to fire a glowing laser beam across an entire row or column.
  - **3×3 Candy Bomb (`BOMB_3X3`):** Match in an L/T shape to detonate a 3×3 explosion.
  - **Rainbow Star (`RAINBOW_STAR`):** Match 5 in a line to zap every candy of the swapped color with electric rainbow arcs.
- **Special + Special Mega Combos:**
  - **Rainbow Star + Rainbow Star:** Galaxy wipe clearing the entire board.
  - **Rainbow Star + Striped / Bomb:** Converts every candy of the partner's color into Rockets or Bombs and triggers a board-wide chain reaction.
  - **Striped + Bomb 3×3:** Giant 3-row × 3-column cross laser blast.
  - **Bomb + Bomb:** Mega 5×5 explosion.
  - **Striped + Striped:** Full row + full column cross laser blast.
- **3 Action Obstacles:**
  - **Golden Jelly (`hasJelly`):** Cleared by matching candies on top of golden tiles.
  - **Frosty Ice (`iceLayers`):** Crack ice overlays by matching frozen candies.
  - **Waffle Crates (`WAFFLE_CRATE`):** Solid blockers smashed by adjacent matches, special blasts, or the Lollipop Hammer.
- **Power Boosters:** **🔨 Lollipop Hammer**, **🌈 Rainbow Drop**, **🌀 Board Shuffle**, and **💡 Hint** (plus automatic idle hint glow after 5.5 seconds).
- **Sugar Rush Finale:** Completing a campaign world with leftover moves turns spare moves into automatic rocket and bomb blasts for bonus points.

---

## Portrait UI/UX, VFX & Procedural Audio

- **Dedicated Portrait Layout (`MainActivity.kt`, `MainScreen.kt`):**
  - Locked `portrait` orientation with edge-to-edge immersive fullscreen bars.
  - World-themed animated floating bokeh backdrops, glossy 3D spring-pressed buttons, rolling score counter with `+pts` delta popups, animated 3-star progress bar, and tactile haptic feedback.
- **Custom 2D Canvas VFX (`CandyBoardCanvas.kt`):**
  - Smooth swap/gravity interpolation, elastic drag-follow with live target highlights, invalid swap wiggle, impact board shake, multi-layered laser beams, rainbow lightning arcs, shockwave rings, confetti bursts, and rising floating score popups (`+60`, `CRUNCH!`, `POWER-UP!`).
- **Procedural Audio (`CandySoundEffects.kt`):**
  - Zero-asset synthesized pentatonic match chimes, special blast SFX, Sugar Rush ticks, victory fanfares, and a cheerful looping marimba background melody via Android `AudioTrack` with independent **SFX** and **Music** toggles.
- **Persistent Save Data (`CandyProgressRepository.kt`):**
  - Saves unlocked worlds, earned stars per level, per-level high scores, Sugar Blitz high score, and audio mute preferences locally using `SharedPreferences`.

---

## Project Structure

- `app/src/main/kotlin/com/candysplash/quest/MainActivity.kt` — Portrait orientation lock and immersive edge-to-edge fullscreen setup.
- `app/src/main/kotlin/com/candysplash/quest/data/CandyProgressRepository.kt` — `SharedPreferences` & in-memory persistence for stars, unlocked worlds, high scores, and audio preferences.
- `app/src/main/kotlin/com/candysplash/quest/game/CandyGameEngine.kt` — Pure Kotlin Match-3 board generator (12 worlds + Sugar Blitz), match resolver, Special+Special mega combos, laser/arc beam emitter, obstacle logic, Sugar Rush helper, and hint finder.
- `app/src/main/kotlin/com/candysplash/quest/game/CandyGameViewModel.kt` — Coroutine cascade loop, Home/Campaign/Blitz modes, idle auto-hint timer, Sugar Rush finale, and persistence integration.
- `app/src/main/kotlin/com/candysplash/quest/game/CandySoundEffects.kt` — Procedural PCM audio synthesizer for SFX and looping background music.
- `app/src/main/kotlin/com/candysplash/quest/ui/main/CandyBoardCanvas.kt` — Interactive 2D Canvas renderer for animated candies, obstacles, laser beams, rainbow arcs, shockwaves, and floating score popups.
- `app/src/main/kotlin/com/candysplash/quest/ui/main/MainScreen.kt` — Portrait Home Screen, gameplay HUD, 12-World Map modal, How-to-Play Mega Combos modal, and Victory confetti overlay.
- `app/src/test/kotlin/com/candysplash/quest/ui/main/MainScreenViewModelTest.kt` — Unit tests covering all 12 worlds, Sugar Blitz, Special+Special mega combos, Sugar Rush, and progress persistence.

---

## Building & Testing

```bash
./gradlew testDebugUnitTest assembleDebug
```

- Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`
- Release snapshot in repo: [`releases/CandySplashQuest.apk`](releases/CandySplashQuest.apk)
