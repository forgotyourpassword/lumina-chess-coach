# Lumina Chess Coach (for Google Pixel 11 Pro Fold)

An offline, native Android chess learning and playing app designed specifically for beginners and optimized for the **Google Pixel 11 Pro Fold** (8.0" near-square Super Actua Flex OLED inner display, 105° Tabletop posture, and 6.5" cover screen).

## Key Features

* **Progressive 6-Chapter Beginner Curriculum** (grounded in the *Steps Method* & adult beginner pedagogy):
  * *Visual Sparks* (60-second spotlight boards), scaffolded *Mini-Games*, and *Coached Real Games*.
  * Covers Board Vision & Piece Values, Check/Checkmate/Stalemate, Blunder-Proof **CCA** (Checks, Captures, Attacks) habits, Opening Principles, Core Tactics (Forks & Pins), and Winning Endgames.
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
* Includes `maia3-23m.fp16.onnx` from [bqrio/maia3-onnx](https://huggingface.co/bqrio/maia3-onnx) / [UofTCSSLab/Maia3-23M](https://huggingface.co/UofTCSSLab/Maia3-23M) (*Chessformer: A Unified Architecture for Chess Modeling*, ICLR 2026), licensed under AGPL-3.0.
