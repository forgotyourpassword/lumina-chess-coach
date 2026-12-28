# Lumina Chess Coach (for Google Pixel 11 Pro Fold)

An offline, native Android chess learning and playing app designed specifically for beginners and optimized for the **Google Pixel 11 Pro Fold** (8.0" near-square Super Actua Flex OLED inner display, 105° Tabletop posture, and 6.5" cover screen).

## Key Features

* **20-Lesson Ground-Up Beginner Flight Academy** (inspired by Lichess Chess Basics & Steps Method, written to **Aviation Technical Writing Standards / ASD-STE100 & FAA Handbook format**):
  * **4 Progressive Phases:** *Phase I: Ground School (Board & All 6 Pieces)* → *Phase II: Combat Fundamentals (Values, Protection, Check Escapes, Mate-in-1, Castling/En Passant/Stalemate)* → *Phase III: Winning Strategy vs. Beginners (Golden Opening Preflight, Refuting Scholar's Mate, 4-Step LPDO/CCA Checklist, Trading & 7th-Rank Invasions)* → *Phase IV: Decisive Tactics & Endgame Conversion (Forks, Pins, Skewers, Discovered Checks, Removing the Defender, Ladder Mate & Queen+King Box Mate)*.
  * Every lesson features an **Aviation Briefing** (Objective, Completion Standard, preceding WARNING/CAUTION/NOTE callouts, numbered Operational Procedure, Common Errors & Corrective Actions), **Interactive Multi-Step Visual Proofs** on the board with shadow highlights & move animation, and **40+ Hands-On Interactive Drills**.
* **Auto-Maximizing Pixel 11 Pro Fold Coach Layout:** Dynamically solves board geometry on the 8.0" near-square inner screen (`2076 × 2152`) to maximize chessboard size (~600dp+) with a wide 2-column Live Coach Console underneath, automatically switching to side-by-side on wide displays or hinge-split in 105° Tabletop posture.
* **Live Move Explanations with Dimensional Shadow Highlights:**
  * Explains *why* good moves shine and *why* mistakes/blunders are risky in plain English.
  * **Shadow-Highlighted Squares** (`Emerald` = Great/Safe, `Amber` = Center/Stronger Option, `Crimson` = Blunder/Hanging/Danger, `Sapphire` = Attacker/Defender) paired with **Spotlight Dimming** and translucent arrows.
  * **"See Why" Animated Ghost Replay** & **"Try Again"** instant takeback loop.
  * **Crisp `a–h` / `1–8` Grid Frame** with **Active Coordinate Illumination** so beginners absorb algebraic notation passively.
* **Maia-3 23M FP16 On-Device Neural Network + Tactical Engine (100% Offline):**
  * Powered by **Maia-3 (ICLR 2026 Chessformer)** via ONNX Runtime Android for human-like play across ratings instead of erratic throttled engines.
  * **Free Play Mode with 10 Calibrated Difficulty Levels** (*Level 1: First Steps ~400 Elo* → *Level 10: Grandmaster Core ~2200+ Elo*), with toggleable Live Coach hints.
* **Immersive Full-Canvas Local PvP Mode (Pixel 11 Pro Fold Optimized):**
  * Hides navigation chrome & system bars so the board fills **~92–95% of the 8.0" (2076 × 2152) inner OLED screen**.
  * **Face-to-Face Tabletop Mode** rotates Black's pieces and top turn strip 180° so two people can lay the unfolded Pixel Fold flat between them like a physical board (or toggle Upright side-by-side play).
* **4 Curated OLED Board Themes:** *Walnut & Cream*, *Midnight Slate*, *Tournament Emerald*, and *Obsidian OLED*, with custom razor-sharp vector Staunton pieces.

## Building & Installing on Pixel 11 Pro Fold

### Build APK
```bash
./gradlew assembleDebug
```
The installable APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`

### Install on Pixel 11 Pro Fold
1. **Via USB (`adb`):**
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
2. **Direct Sideload:** Copy `app-debug.apk` to your Pixel 11 Pro Fold (via USB, Quick Share, or Google Drive) and tap it in the Files app to install.

## Attribution & Licensing
* Curriculum structure and select foundational drill patterns inspired by [lichess-org/lila](https://github.com/lichess-org/lila) (AGPL-3.0).
* Includes `maia3-23m.fp16.onnx` from [bqrio/maia3-onnx](https://huggingface.co/bqrio/maia3-onnx) / [UofTCSSLab/Maia3-23M](https://huggingface.co/UofTCSSLab/Maia3-23M) (*Chessformer: A Unified Architecture for Chess Modeling*, ICLR 2026), licensed under AGPL-3.0.
