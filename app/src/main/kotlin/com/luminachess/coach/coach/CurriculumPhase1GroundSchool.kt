package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.SquareUtil

internal object CurriculumPhase1GroundSchool {
  private fun sq(alg: String) = SquareUtil.fromAlgebraic(alg)

  val LESSONS: List<CurriculumLesson> = listOf(
    // -------------------------------------------------------------------------
    // GS-01: THE BOARD & COORDINATE GRID
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "gs_01_board",
      code = "GS-01",
      chapterNumber = 1,
      phase = CurriculumPhase.GROUND_SCHOOL,
      title = "The Board & Coordinate Grid",
      subtitle = "Files (a–h), ranks (1–8), diagonals, center squares, and square orientation.",
      conceptTag = "Board Geometry",
      objective = "Identify any square by file letter and rank number, and recognize the four center squares.",
      completionStandard = "Locate target center squares and execute two opening center moves without coordinate errors.",
      notices = listOf(
        AviationNotice(NoticeSeverity.NOTE, "Files run vertically from a to h. Ranks run horizontally from 1 to 8."),
        AviationNotice(NoticeSeverity.NOTE, "Always orient the board with a light square on your near-right corner (h1 for White, a8 for Black)."),
        AviationNotice(NoticeSeverity.CAUTION, "Do not ignore the four center squares (d4, e4, d5, e5). Pieces placed there control maximum board space."),
      ),
      briefingParagraphs = listOf(
        "The chessboard is an 8x8 coordinate grid containing 64 alternating light and dark squares. Every square has a unique two-character address: file letter first, rank number second (example: e4).",
        "Three directional highways cross the board: vertical Files (a through h), horizontal Ranks (1 through 8), and slanted Diagonals of matching square color.",
        "The four squares in the middle—d4, e4, d5, and e5—form the Center. Controlling the Center gives your pieces shorter flight paths to both sides of the board."
      ),
      procedureSteps = listOf(
        "Read the vertical file letter along the bottom frame (a through h).",
        "Read the horizontal rank number along the left frame (1 through 8).",
        "Combine file and rank to name the square (example: file e + rank 4 = e4).",
        "Identify the four Center squares (d4, e4, d5, e5) before making your first move.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Reading rank number before file letter (saying '4e' instead of 'e4').",
          consequence = "Causes confusion when reading Coach explanations and notation.",
          correctiveAction = "Always read left-to-right (file letter) before bottom-to-top (rank number).",
        ),
        CommonErrorEntry(
          error = "Pushing edge pawns (a-file or h-file) on move 1.",
          consequence = "Surrenders the Center and leaves your Bishops trapped.",
          correctiveAction = "Advance a central pawn to e4 or d4 on your first turn.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Files, Ranks & The Center",
          fen = ChessBoard.STARTING_FEN,
          argumentText = "Observe the four Amber-highlighted Center squares (d4, e4, d5, e5). Pieces operating from the Center reach every sector of the board rapidly.",
          highlights = listOf(
            SquareHighlight(sq("d4"), ShadowColor.AMBER, "d4: Center"),
            SquareHighlight(sq("e4"), ShadowColor.AMBER, "e4: Center"),
            SquareHighlight(sq("d5"), ShadowColor.AMBER, "d5: Center"),
            SquareHighlight(sq("e5"), ShadowColor.AMBER, "e5: Center"),
          ),
          arrows = emptyList(),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Claim e4 Immediately",
          fen = ChessBoard.STARTING_FEN,
          recommendedMoveUci = "e2e4",
          argumentText = "Move the e2 pawn to e4. This single move occupies the e4 Center square, attacks d5, and opens diagonals for your f1 Bishop and d1 Queen.",
          highlights = listOf(
            SquareHighlight(sq("e2"), ShadowColor.SAPPHIRE, "e2: Origin"),
            SquareHighlight(sq("e4"), ShadowColor.EMERALD, "e4: Center Occupied"),
            SquareHighlight(sq("d5"), ShadowColor.AMBER, "d5: Controlled"),
          ),
          arrows = listOf(
            BoardArrow(sq("e2"), sq("e4"), ShadowColor.EMERALD),
            BoardArrow(sq("f1"), sq("c4"), ShadowColor.SAPPHIRE, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 3: Resulting Center Control",
          fen = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1",
          argumentText = "With the pawn established on e4, White's Bishop on f1 and Queen on d1 now have clear diagonal launch corridors.",
          highlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.EMERALD, "e4: Strong Pawn"),
            SquareHighlight(sq("f1"), ShadowColor.SAPPHIRE, "f1: Bishop Free"),
            SquareHighlight(sq("d1"), ShadowColor.SAPPHIRE, "d1: Queen Free"),
          ),
          arrows = listOf(
            BoardArrow(sq("f1"), sq("b5"), ShadowColor.SAPPHIRE, dashed = true),
            BoardArrow(sq("d1"), sq("h5"), ShadowColor.SAPPHIRE, dashed = true),
          ),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "gs01_d1",
          prompt = "Claim the Center: Advance your e-pawn two squares to e4.",
          fen = ChessBoard.STARTING_FEN,
          acceptedMovesUci = setOf("e2e4"),
          hintText = "Tap the pawn on file e, rank 2 (e2) and move it straight up to e4.",
          hintHighlights = listOf(
            SquareHighlight(sq("e2"), ShadowColor.SAPPHIRE, "e2: Pawn"),
            SquareHighlight(sq("e4"), ShadowColor.EMERALD, "e4: Target"),
          ),
          hintArrows = listOf(BoardArrow(sq("e2"), sq("e4"), ShadowColor.EMERALD)),
          successExplanation = "Confirmed! Moving e2 to e4 seizes central territory and opens diagonals for your Bishop and Queen.",
          wrongMoveGuidance = "Locate file 'e' along the bottom frame and rank '4' along the left frame. Move the e2 pawn to e4.",
        ),
        InteractiveDrill(
          id = "gs01_d2",
          prompt = "Claim the other half of the Center: Advance your d-pawn two squares to d4.",
          fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2",
          acceptedMovesUci = setOf("d2d4"),
          hintText = "Move the pawn on d2 forward two squares to d4 to challenge Black's e5 pawn.",
          hintHighlights = listOf(
            SquareHighlight(sq("d2"), ShadowColor.SAPPHIRE, "d2: Pawn"),
            SquareHighlight(sq("d4"), ShadowColor.EMERALD, "d4: Center Strike"),
          ),
          hintArrows = listOf(BoardArrow(sq("d2"), sq("d4"), ShadowColor.EMERALD)),
          successExplanation = "Excellent! d2 to d4 strikes directly at Black's e5 pawn and frees your c1 Bishop.",
          wrongMoveGuidance = "Find file 'd' on the bottom coordinate frame and move the d2 pawn to d4.",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game focusing on claiming d4 and e4 early.",
      sparringElo = 600f,
      sparringTemp = 1.45f,
    ),

    // -------------------------------------------------------------------------
    // GS-02: THE ROOK
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "gs_02_rook",
      code = "GS-02",
      chapterNumber = 2,
      phase = CurriculumPhase.GROUND_SCHOOL,
      title = "The Rook (Heavy Straight-Line Artillery)",
      subtitle = "Orthogonal travel along files and ranks; dominating open lanes (Value: 5 pts).",
      conceptTag = "Rook Mechanics",
      objective = "Maneuver the Rook along unobstructed files and ranks to capture targets and control open lines.",
      completionStandard = "Execute two straight-line Rook captures and position a Rook onto an open file.",
      notices = listOf(
        AviationNotice(NoticeSeverity.NOTE, "The Rook moves any number of unobstructed squares horizontally or vertically. Value = 5 points."),
        AviationNotice(NoticeSeverity.CAUTION, "The Rook cannot jump over friendly or enemy pieces. Blocked pawns trap Rooks."),
      ),
      briefingParagraphs = listOf(
        "The Rook is a major piece worth 5 points. It travels in straight lines along any clear File (up/down) or Rank (left/right) and stops immediately upon capturing an enemy piece.",
        "Rooks start in the corners (a1, h1 for White) where pawns block their movement. During the game, your goal is to castle and slide your Rooks onto Open Files—vertical columns with no pawns in the way.",
        "An active Rook on an open file controls up to 14 squares at once and threatens to invade the opponent's 7th or 8th rank."
      ),
      procedureSteps = listOf(
        "Verify the file or rank between your Rook and the target square is completely clear.",
        "Scan the destination square to confirm it is not defended by a lower-value enemy piece.",
        "Slide the Rook directly onto the target square or open file.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Leaving Rooks parked on a1 and h1 all game.",
          consequence = "You fight with 10 points of firepower sitting idle in the hangar.",
          correctiveAction = "Castle early, then slide Rooks to central open files (d-file or e-file).",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Rook Movement Corridor",
          fen = "4k3/8/8/3r4/8/8/8/3R2K1 w - - 0 1",
          recommendedMoveUci = "d1d5",
          argumentText = "The d-file is completely open. White's Rook on d1 travels straight up the d-file to capture Black's undefended Rook on d5.",
          highlights = listOf(
            SquareHighlight(sq("d1"), ShadowColor.SAPPHIRE, "d1: White Rook"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Target (+5)"),
          ),
          arrows = listOf(BoardArrow(sq("d1"), sq("d5"), ShadowColor.EMERALD)),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Seizing an Open File",
          fen = "r3k2r/ppp2ppp/8/8/8/8/PPP2PPP/R3K2R w KQkq - 0 1",
          recommendedMoveUci = "a1d1",
          argumentText = "Files d and e have zero pawns blocking them. Moving Ra1 to d1 puts the Rook on an Open File, aiming straight into Black's camp.",
          highlights = listOf(
            SquareHighlight(sq("a1"), ShadowColor.SAPPHIRE, "a1: Inactive Rook"),
            SquareHighlight(sq("d1"), ShadowColor.EMERALD, "d1: Open d-File"),
            SquareHighlight(sq("d8"), ShadowColor.AMBER, "d8: Back-Rank Pressure"),
          ),
          arrows = listOf(
            BoardArrow(sq("a1"), sq("d1"), ShadowColor.EMERALD),
            BoardArrow(sq("d1"), sq("d8"), ShadowColor.AMBER, dashed = true),
          ),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "gs02_d1",
          prompt = "Capture Black's undefended Bishop straight across the rank using your Rook.",
          fen = "6k1/8/8/1R4b1/8/8/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("b5g5"),
          hintText = "Your Rook on b5 shares the 5th rank with Black's Bishop on g5.",
          hintHighlights = listOf(
            SquareHighlight(sq("b5"), ShadowColor.SAPPHIRE, "b5: Rook"),
            SquareHighlight(sq("g5"), ShadowColor.EMERALD, "g5: Target Bishop"),
          ),
          hintArrows = listOf(BoardArrow(sq("b5"), sq("g5"), ShadowColor.EMERALD)),
          successExplanation = "Direct hit! Rb5 captures g5 cleanly along the 5th rank (+3 material).",
          wrongMoveGuidance = "Slide the Rook horizontally along the 5th rank from b5 directly onto g5.",
        ),
        InteractiveDrill(
          id = "gs02_d2",
          prompt = "Place your Rook on the open e-file to deliver check to Black's King on e8.",
          fen = "4k3/ppp2ppp/8/8/8/8/PPP2PPP/R5K1 w - - 0 1",
          acceptedMovesUci = setOf("a1e1"),
          hintText = "Move your Rook from a1 horizontally to e1 so it fires straight up the open e-file.",
          hintHighlights = listOf(
            SquareHighlight(sq("a1"), ShadowColor.SAPPHIRE, "a1: Rook"),
            SquareHighlight(sq("e1"), ShadowColor.EMERALD, "e1: Open File Check"),
            SquareHighlight(sq("e8"), ShadowColor.CRIMSON, "e8: Black King"),
          ),
          hintArrows = listOf(
            BoardArrow(sq("a1"), sq("e1"), ShadowColor.EMERALD),
            BoardArrow(sq("e1"), sq("e8"), ShadowColor.CRIMSON, dashed = true),
          ),
          successExplanation = "Textbook Rook activation! Re1+ seizes the open e-file and forces Black's King to react immediately.",
          wrongMoveGuidance = "Look at the open e-file. Move Ra1 to e1 to check Black's King on e8.",
        ),
      ),
      realGameFen = "r3k2r/pp3ppp/8/3p4/3P4/8/PP3PPP/R3K2R w KQkq - 0 1",
      realGameGoal = "Play a Rook & Pawn skirmish—dominate the open files!",
      sparringElo = 600f,
      sparringTemp = 1.45f,
    ),

    // -------------------------------------------------------------------------
    // GS-03: THE BISHOP
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "gs_03_bishop",
      code = "GS-03",
      chapterNumber = 3,
      phase = CurriculumPhase.GROUND_SCHOOL,
      title = "The Bishop (Long-Range Diagonal Sniper)",
      subtitle = "Diagonal flight paths, color-bound specialization, and opening diagonals (Value: 3 pts).",
      conceptTag = "Bishop Mechanics",
      objective = "Operate light-squared and dark-squared Bishops along clear diagonals to control distant targets.",
      completionStandard = "Complete two diagonal Bishop captures and develop a Bishop targeting f7.",
      notices = listOf(
        AviationNotice(NoticeSeverity.NOTE, "Each Bishop is permanently bound to its starting square color (one light-squared, one dark-squared). Value = 3 points."),
        AviationNotice(NoticeSeverity.CAUTION, "Pawns placed on the same square color as your Bishop block its diagonal sightlines."),
      ),
      briefingParagraphs = listOf(
        "The Bishop moves diagonally any number of unobstructed squares. Because every diagonal consists exclusively of one color, a light-squared Bishop can never reach a dark square.",
        "Together, your two Bishops (the 'Bishop Pair') cover all 64 squares. Bishops grow strongest in open positions where central pawns have cleared out.",
        "In the opening, aiming White's light-squared Bishop at c4 points a laser directly at Black's weakest starting square: f7."
      ),
      procedureSteps = listOf(
        "Advance a central pawn (e4 or d4) to open your Bishop's diagonal corridor.",
        "Scan the diagonal for unobstructed targets or active central squares (c4, b5, f4, g5).",
        "Verify the landing square is not attacked by an enemy pawn before deploying.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Blocking your own Bishop behind passive pawns (e.g., playing e3 while your c1 Bishop is still trapped).",
          consequence = "Turns a 3-point sniper into a 'tall pawn' with no mobility.",
          correctiveAction = "Develop Bishops onto open diagonals before locking pawns on their square color.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: The Golden c4 Diagonal",
          fen = "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3",
          recommendedMoveUci = "f1c4",
          argumentText = "Deploy the f1 Bishop to c4. From c4, it controls the center (d5) and aims straight down the a2-g8 diagonal at Black's vulnerable f7 pawn.",
          highlights = listOf(
            SquareHighlight(sq("f1"), ShadowColor.SAPPHIRE, "f1: Starting Square"),
            SquareHighlight(sq("c4"), ShadowColor.EMERALD, "c4: Active Post"),
            SquareHighlight(sq("f7"), ShadowColor.CRIMSON, "f7: Weak Target"),
          ),
          arrows = listOf(
            BoardArrow(sq("f1"), sq("c4"), ShadowColor.EMERALD),
            BoardArrow(sq("c4"), sq("f7"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Long-Range Diagonal Sniping",
          fen = "r5k1/5ppp/8/8/8/8/1B3PPP/6K1 w - - 0 1",
          recommendedMoveUci = "b2g7",
          argumentText = "A Bishop placed on the long a1-h8 diagonal reaches across the entire board. Moving Bb2 to g7 destroys Black's kingside pawn shield and threatens immediate checkmate!",
          highlights = listOf(
            SquareHighlight(sq("b2"), ShadowColor.SAPPHIRE, "b2: Long-Diagonal Sniper"),
            SquareHighlight(sq("g7"), ShadowColor.EMERALD, "g7: Target on Diagonal"),
          ),
          arrows = listOf(BoardArrow(sq("b2"), sq("g7"), ShadowColor.EMERALD)),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "gs03_d1",
          prompt = "Capture Black's undefended Rook along the diagonal with your Bishop.",
          fen = "6k1/5p1r/8/8/4B3/8/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("e4h7"),
          hintText = "Follow the light diagonal up-right from e4: f5 → g6 → h7.",
          hintHighlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.SAPPHIRE, "e4: Bishop"),
            SquareHighlight(sq("h7"), ShadowColor.EMERALD, "h7: Free Rook (+5)"),
          ),
          hintArrows = listOf(BoardArrow(sq("e4"), sq("h7"), ShadowColor.EMERALD)),
          successExplanation = "Bullseye! Bxh7 captures Black's 5-point Rook from across the board along the b1-h7 diagonal.",
          wrongMoveGuidance = "Follow the diagonal from e4 up and right to capture the Rook on h7.",
        ),
        InteractiveDrill(
          id = "gs03_d2",
          prompt = "Develop your f1 Bishop to c4 so it targets Black's weak f7 square.",
          fen = "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3",
          acceptedMovesUci = setOf("f1c4"),
          hintText = "Slide the f1 Bishop diagonally up-left to c4.",
          hintHighlights = listOf(
            SquareHighlight(sq("f1"), ShadowColor.SAPPHIRE, "f1: Bishop"),
            SquareHighlight(sq("c4"), ShadowColor.EMERALD, "c4: Italian Bishop"),
          ),
          hintArrows = listOf(BoardArrow(sq("f1"), sq("c4"), ShadowColor.EMERALD)),
          successExplanation = "Strong development! Bc4 is one of chess's strongest beginner moves—it fights for d5, aims at f7, and clears the way to castle.",
          wrongMoveGuidance = "Move the light-squared Bishop from f1 diagonally to c4.",
        ),
      ),
      realGameFen = "2b1k1b1/pp3ppp/8/8/8/8/PP3PPP/2B1K1B1 w - - 0 1",
      realGameGoal = "Practice diagonal control in a Bishop-focused mini-game!",
      sparringElo = 600f,
      sparringTemp = 1.45f,
    ),

    // -------------------------------------------------------------------------
    // GS-04: THE QUEEN
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "gs_04_queen",
      code = "GS-04",
      chapterNumber = 4,
      phase = CurriculumPhase.GROUND_SCHOOL,
      title = "The Queen (Combined Command Power)",
      subtitle = "Rook + Bishop mobility (Value: 9 pts) and why early Queen sorties backfire.",
      conceptTag = "Queen Mastery",
      objective = "Command the Queen's 8-direction mobility while keeping her safe from lower-value attackers.",
      completionStandard = "Execute a safe Queen double-attack and avoid exposing the Queen to minor-piece harassment.",
      notices = listOf(
        AviationNotice(NoticeSeverity.WARNING, "Losing your Queen (9 pts) for a lesser piece usually decides the game immediately. Verify destination safety on every move."),
        AviationNotice(NoticeSeverity.CAUTION, "Do not launch your Queen into the center during moves 1–5. Enemy Knights and Bishops will chase her while developing for free."),
      ),
      briefingParagraphs = listOf(
        "The Queen combines the full movement of a Rook and a Bishop. She slides any unobstructed distance vertically, horizontally, or diagonally—controlling up to 27 squares from the center.",
        "Because the Queen is worth 9 points, she is your premier tactical finisher—capable of attacking two undefended targets simultaneously (a Queen Fork) or delivering rapid checkmates.",
        "Paradoxically, her high value is also her vulnerability: even a 1-point Pawn or 3-point Knight forces the 9-point Queen to retreat."
      ),
      procedureSteps = listOf(
        "Develop your Knights and Bishops first before committing the Queen.",
        "Before moving the Queen, scan all enemy pawns, Knights, Bishops, and Rooks that could attack her landing square.",
        "Deploy the Queen on open lines where she attacks two targets or supports a checkmate net.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Bringing the Queen out on move 2 (e.g., 2. Qh5) hoping for a cheap trap.",
          consequence = "A disciplined opponent defends cleanly and attacks your Queen repeatedly, developing 3 pieces while you waste moves retreating.",
          correctiveAction = "Keep the Queen safely behind your front line until minor pieces are developed.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Eight-Direction Dominance",
          fen = "r3k3/1pp2ppp/8/8/8/8/PP3PPP/3Q2K1 w - - 0 1",
          recommendedMoveUci = "d1a4",
          argumentText = "Moving Qd1 to a4 delivers Check along the a4-e8 diagonal AND attacks Black's undefended Rook on a8 straight up the a-file!",
          highlights = listOf(
            SquareHighlight(sq("d1"), ShadowColor.SAPPHIRE, "d1: Queen"),
            SquareHighlight(sq("a4"), ShadowColor.EMERALD, "a4: Queen Fork!"),
            SquareHighlight(sq("e8"), ShadowColor.CRIMSON, "e8: King (Check)"),
            SquareHighlight(sq("a8"), ShadowColor.CRIMSON, "a8: Trapped Rook"),
          ),
          arrows = listOf(
            BoardArrow(sq("d1"), sq("a4"), ShadowColor.EMERALD),
            BoardArrow(sq("a4"), sq("e8"), ShadowColor.CRIMSON, dashed = true),
            BoardArrow(sq("a4"), sq("a8"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Converting the Material Win",
          fen = "r7/1pp1kppp/8/8/Q7/8/PP3PPP/6K1 w - - 1 2",
          recommendedMoveUci = "a4a8",
          argumentText = "Black had to rescue the King on e7. White's Queen now flies straight up the a-file to capture the free Rook on a8 (+5 points).",
          highlights = listOf(
            SquareHighlight(sq("a4"), ShadowColor.SAPPHIRE, "a4: Queen"),
            SquareHighlight(sq("a8"), ShadowColor.EMERALD, "a8: Free Rook (+5)"),
          ),
          arrows = listOf(BoardArrow(sq("a4"), sq("a8"), ShadowColor.EMERALD)),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "gs04_d1",
          prompt = "Find the Queen Fork: Check Black's King on e8 and attack the undefended Rook on h4 simultaneously!",
          fen = "4k3/ppp2ppp/8/8/7r/8/PPP2PPP/3Q2K1 w - - 0 1",
          acceptedMovesUci = setOf("d1e1"),
          hintText = "Slide Qd1 one square right to e1. From e1, your Queen checks Black's King straight up the e-file AND strikes the h4 Rook along the e1-h4 diagonal!",
          hintHighlights = listOf(
            SquareHighlight(sq("d1"), ShadowColor.SAPPHIRE, "d1: Queen"),
            SquareHighlight(sq("e1"), ShadowColor.EMERALD, "e1: Diagonal + File Fork"),
            SquareHighlight(sq("e8"), ShadowColor.CRIMSON, "e8: Check!"),
            SquareHighlight(sq("h4"), ShadowColor.CRIMSON, "h4: Undefended Rook"),
          ),
          hintArrows = listOf(
            BoardArrow(sq("d1"), sq("e1"), ShadowColor.EMERALD),
            BoardArrow(sq("e1"), sq("e8"), ShadowColor.CRIMSON, dashed = true),
            BoardArrow(sq("e1"), sq("h4"), ShadowColor.CRIMSON, dashed = true),
          ),
          successExplanation = "Sharp Queen geometry! Qe1+ checks Black's King straight up the e-file AND strikes the h4 Rook along the e1-h4 diagonal!",
          wrongMoveGuidance = "Look for a square on the e-file that also shares a diagonal with h4: move Qd1 to e1!",
        ),
      ),
      realGameFen = "4k3/8/8/8/8/3Q4/8/4K3 w - - 0 1",
      realGameGoal = "Practice coordinating your Queen and King to checkmate Black's lone King.",
      sparringElo = 600f,
      sparringTemp = 1.40f,
    ),

    // -------------------------------------------------------------------------
    // GS-05: THE KING
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "gs_05_king",
      code = "GS-05",
      chapterNumber = 5,
      phase = CurriculumPhase.GROUND_SCHOOL,
      title = "The King (Protect Early, Activate Late)",
      subtitle = "One-square movement, illegal check squares, and endgame King strength.",
      conceptTag = "King Operations",
      objective = "Keep the King safe from checks in the opening/middlegame, then deploy it aggressively in the endgame.",
      completionStandard = "Identify safe King squares under enemy fire and activate the King to escort a passed pawn.",
      notices = listOf(
        AviationNotice(NoticeSeverity.WARNING, "The King may NEVER move onto a square attacked by any enemy piece. Two Kings may never stand on adjacent squares."),
        AviationNotice(NoticeSeverity.NOTE, "In the opening and middlegame, hide the King behind castled pawns. Once Queens are traded, march the King toward the center."),
      ),
      briefingParagraphs = listOf(
        "The King steps exactly one square in any direction (horizontally, vertically, or diagonally). Although slow, the King is priceless—if your King is checkmated, the game ends instantly regardless of your material lead.",
        "Because the King cannot move into check, enemy sliders (Rooks, Bishops, Queens) create invisible 'laser fences' that cut off King squares.",
        "In the endgame—when Queens and most heavy pieces are gone—the King transforms into a powerful fighting piece worth roughly 4 points, leading your pawns to promotion."
      ),
      procedureSteps = listOf(
        "In the opening, castle early to shield the King behind three pawns.",
        "When moving the King, scan every adjacent square for enemy attack rays first.",
        "Once Queens leave the board, march your King toward the center to support pawns and attack enemy pawns.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Keeping the King passive on g1 during a King-and-Pawn endgame.",
          consequence = "The opponent's active King marches into the center and wins your pawns.",
          correctiveAction = "Activate your King immediately as soon as Queens are traded off.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Reading Enemy Laser Fences",
          fen = "4k3/8/8/4r3/8/8/8/4K3 w - - 0 1",
          recommendedMoveUci = "e1f2",
          argumentText = "Black's Rook on e5 cuts off the entire e-file (including e2). White's King must step off the e-file to safety (d1, d2, f1, or f2).",
          highlights = listOf(
            SquareHighlight(sq("e5"), ShadowColor.SAPPHIRE, "e5: Checking Rook"),
            SquareHighlight(sq("e1"), ShadowColor.CRIMSON, "e1: In Check"),
            SquareHighlight(sq("e2"), ShadowColor.CRIMSON, "e2: Illegal (On e-file)"),
            SquareHighlight(sq("f2"), ShadowColor.EMERALD, "f2: Safe Escape"),
          ),
          arrows = listOf(
            BoardArrow(sq("e5"), sq("e1"), ShadowColor.CRIMSON),
            BoardArrow(sq("e1"), sq("f2"), ShadowColor.EMERALD),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Endgame King Leadership",
          fen = "8/5pk1/8/4P3/4K3/8/8/8 w - - 0 1",
          recommendedMoveUci = "e4d5",
          argumentText = "With no Queens on the board, White's King advances to d5—protecting the passed e5 pawn and clearing the path toward e8 promotion.",
          highlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.SAPPHIRE, "e4: King"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Active Advance"),
            SquareHighlight(sq("e5"), ShadowColor.AMBER, "e5: Passed Pawn"),
          ),
          arrows = listOf(BoardArrow(sq("e4"), sq("d5"), ShadowColor.EMERALD)),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "gs05_d1",
          prompt = "Capture Black's undefended pawn on d5 safely with your King.",
          fen = "7k/8/8/3p4/4K3/8/8/8 w - - 0 1",
          acceptedMovesUci = setOf("e4d5"),
          hintText = "Step your King one square diagonally up-left from e4 to d5.",
          hintHighlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.SAPPHIRE, "e4: King"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Undefended Pawn"),
          ),
          hintArrows = listOf(BoardArrow(sq("e4"), sq("d5"), ShadowColor.EMERALD)),
          successExplanation = "Clean capture! In the endgame, an active King hunts down loose pawns effortlessly.",
          wrongMoveGuidance = "Move your King one square diagonally from e4 onto d5.",
        ),
        InteractiveDrill(
          id = "gs05_d2",
          prompt = "Escape check! Your King on e1 is attacked by Black's Rook on e5—step off the e-file toward the center (d2 or f2).",
          fen = "7k/8/8/4r3/8/8/8/4K3 w - - 0 1",
          acceptedMovesUci = setOf("e1d2", "e1f2", "e1d1", "e1f1"),
          hintText = "Step sideways or diagonally off the e-file to d2 or f2.",
          hintHighlights = listOf(
            SquareHighlight(sq("e1"), ShadowColor.CRIMSON, "e1: In Check"),
            SquareHighlight(sq("f2"), ShadowColor.EMERALD, "f2: Safe Square"),
            SquareHighlight(sq("d2"), ShadowColor.EMERALD, "d2: Safe Square"),
          ),
          hintArrows = listOf(BoardArrow(sq("e1"), sq("f2"), ShadowColor.EMERALD)),
          successExplanation = "Safe exit! Stepping off the attacked e-file immediately cancels the Rook's check.",
          wrongMoveGuidance = "You cannot stay on the e-file. Move your King to d1, d2, f1, or f2.",
        ),
      ),
      realGameFen = "8/5pk1/8/4P3/4K3/8/8/8 w - - 0 1",
      realGameGoal = "Lead with your King to escort your pawn to promotion!",
      sparringElo = 650f,
      sparringTemp = 1.25f,
    ),

    // -------------------------------------------------------------------------
    // GS-06: THE KNIGHT
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "gs_06_knight",
      code = "GS-06",
      chapterNumber = 6,
      phase = CurriculumPhase.GROUND_SCHOOL,
      title = "The Knight (L-Shape Leaper & Fork Machine)",
      subtitle = "Jumping obstacles, square-color alternation, and center power (Value: 3 pts).",
      conceptTag = "Knight Mechanics",
      objective = "Plot 2+1 L-shape Knight leaps and deploy Knights to central outposts (f3, c3, d5).",
      completionStandard = "Execute an obstacle-jumping capture and a central Knight development move.",
      notices = listOf(
        AviationNotice(NoticeSeverity.NOTE, "The Knight is the ONLY piece that jumps over other pieces. Value = 3 points."),
        AviationNotice(NoticeSeverity.NOTE, "Every Knight jump switches square color: light square to dark square, or dark square to light square."),
        AviationNotice(NoticeSeverity.CAUTION, "A Knight on the rim is dim: a corner Knight controls only 2 squares, while a central Knight controls 8 squares."),
      ),
      briefingParagraphs = listOf(
        "The Knight moves in a strict L-shape: two squares in one straight direction, then one square perpendicular (or one square then two). It leaps directly over friendly and enemy pieces in between.",
        "Because Knights jump over pawn walls, they are the only pieces besides pawns that can legally move on move 1 of a chess game.",
        "Knights thrive in the center of the board (like f3, c3, d5, e5) where they control 8 squares simultaneously and cannot be blocked when giving check—making them deadly fork weapons."
      ),
      procedureSteps = listOf(
        "Count two squares straight (up, down, left, or right), then turn one square left or right.",
        "Confirm the landing square is the OPPOSITE color of your starting square.",
        "Develop Knights toward the center (Nf3, Nc3)—never to the edge (Nh3, Na3) without a concrete tactic.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Developing Knights to the rim (Nh3 or Na3).",
          consequence = "Cuts the Knight's reach in half (from 8 squares to 4 squares).",
          correctiveAction = "Deploy Knights to f3 and c3 where they fight directly for the Center.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Center Knight = 8-Square Web",
          fen = "4k3/8/8/8/4N3/8/8/4K3 w - - 0 1",
          argumentText = "Observe the Knight on e4 (light square). All 8 legal destinations (d6, f6, g5, g3, f2, d2, c3, c5) are dark squares forming a full ring.",
          highlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.SAPPHIRE, "e4: Central Knight"),
            SquareHighlight(sq("d6"), ShadowColor.EMERALD, "d6"),
            SquareHighlight(sq("f6"), ShadowColor.EMERALD, "f6"),
            SquareHighlight(sq("g5"), ShadowColor.EMERALD, "g5"),
            SquareHighlight(sq("c5"), ShadowColor.EMERALD, "c5"),
          ),
          arrows = listOf(
            BoardArrow(sq("e4"), sq("d6"), ShadowColor.EMERALD, dashed = true),
            BoardArrow(sq("e4"), sq("f6"), ShadowColor.EMERALD, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Jumping Over Pawns on Move 2",
          fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2",
          recommendedMoveUci = "g1f3",
          argumentText = "Play Ng1 to f3. The Knight leaps straight over White's pawns, attacks Black's undefended e5 pawn, controls d4, and clears g1 for castling.",
          highlights = listOf(
            SquareHighlight(sq("g1"), ShadowColor.SAPPHIRE, "g1: Start"),
            SquareHighlight(sq("f3"), ShadowColor.EMERALD, "f3: Ideal Post"),
            SquareHighlight(sq("e5"), ShadowColor.AMBER, "e5: Attacked!"),
            SquareHighlight(sq("d4"), ShadowColor.AMBER, "d4: Controlled"),
          ),
          arrows = listOf(
            BoardArrow(sq("g1"), sq("f3"), ShadowColor.EMERALD),
            BoardArrow(sq("f3"), sq("e5"), ShadowColor.AMBER, dashed = true),
          ),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "gs06_d1",
          prompt = "Leap over the pawns! Capture Black's undefended Queen on d5 with your Knight.",
          fen = "6k1/8/8/3q4/3PP3/2N5/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("c3d5"),
          hintText = "From c3, move two squares up (c5) and one right (d5)—jumping right over the pawns!",
          hintHighlights = listOf(
            SquareHighlight(sq("c3"), ShadowColor.SAPPHIRE, "c3: Knight"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Free Queen (+9)"),
          ),
          hintArrows = listOf(BoardArrow(sq("c3"), sq("d5"), ShadowColor.EMERALD)),
          successExplanation = "Clean leap! Nxd5 jumps straight over the central pawns to capture Black's 9-point Queen!",
          wrongMoveGuidance = "Move the Knight on c3 in an L-shape (2 up, 1 right) to capture on d5.",
        ),
        InteractiveDrill(
          id = "gs06_d2",
          prompt = "Develop your kingside Knight to its best central square (f3), attacking Black's e5 pawn.",
          fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2",
          acceptedMovesUci = setOf("g1f3"),
          hintText = "Jump the Knight from g1 to f3.",
          hintHighlights = listOf(
            SquareHighlight(sq("g1"), ShadowColor.SAPPHIRE, "g1: Knight"),
            SquareHighlight(sq("f3"), ShadowColor.EMERALD, "f3: Active Center Square"),
          ),
          hintArrows = listOf(BoardArrow(sq("g1"), sq("f3"), ShadowColor.EMERALD)),
          successExplanation = "Textbook! Nf3 develops a piece, attacks e5, controls d4, and prepares kingside castling.",
          wrongMoveGuidance = "Avoid the rim (h3). Jump your g1 Knight toward the center to f3.",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game—deploy BOTH Knights to f3 and c3 early!",
      sparringElo = 600f,
      sparringTemp = 1.40f,
    ),

    // -------------------------------------------------------------------------
    // GS-07: THE PAWN
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "gs_07_pawn",
      code = "GS-07",
      chapterNumber = 7,
      phase = CurriculumPhase.GROUND_SCHOOL,
      title = "The Pawn (Advance, Diagonal Capture & Promotion)",
      subtitle = "Forward movement, diagonal attacks, pawn chains, and promoting to a Queen (Value: 1 pt).",
      conceptTag = "Pawn Operations",
      objective = "Move pawns forward, capture diagonally, and promote a pawn on the 8th rank into a Queen.",
      completionStandard = "Execute a diagonal pawn capture and promote a pawn to a Queen cleanly.",
      notices = listOf(
        AviationNotice(NoticeSeverity.WARNING, "Pawns can NEVER move backward. Every pawn push permanently changes the structure of the board."),
        AviationNotice(NoticeSeverity.NOTE, "Pawns move straight ahead (1 square, or 2 squares on their very first move) but capture 1 square diagonally forward."),
        AviationNotice(NoticeSeverity.NOTE, "When a pawn reaches the far rank (rank 8 for White, rank 1 for Black), it immediately promotes—almost always choose a Queen!"),
      ),
      briefingParagraphs = listOf(
        "Pawns are worth 1 point each, yet they are the backbone of chess strategy. A pawn blocked directly in front by another piece cannot advance.",
        "Because pawns capture diagonally forward, pawns placed diagonally behind each other form a 'Pawn Chain' that defends the lead pawn cheaply.",
        "Any pawn that reaches the opposite end of the board transforms into a Queen (9 points), Rook, Bishop, or Knight. Promoting a single passed pawn usually wins the entire game."
      ),
      procedureSteps = listOf(
        "Push central pawns (e-pawn and d-pawn) first to claim space.",
        "Check both forward diagonals before advancing—can you capture a higher-value enemy piece?",
        "In the endgame, push unobstructed ('passed') pawns straight to the 8th rank to promote to a Queen.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Pushing too many pawns in the opening instead of developing Knights and Bishops.",
          consequence = "Leaves permanent holes around your King and falls behind in development.",
          correctiveAction = "Push only 1–2 central pawns early, then develop your pieces.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Diagonal Capture Over Straight Block",
          fen = "6k1/8/8/3n4/4P3/8/8/6K1 w - - 0 1",
          recommendedMoveUci = "e4d5",
          argumentText = "White's 1-point pawn on e4 attacks d5 diagonally. Capturing Black's 3-point Knight on d5 gains a huge material advantage!",
          highlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.SAPPHIRE, "e4: Pawn (1 pt)"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Knight (+3 pts)"),
          ),
          arrows = listOf(BoardArrow(sq("e4"), sq("d5"), ShadowColor.EMERALD)),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Pawn Promotion to Queen",
          fen = "6k1/3P4/8/8/8/8/8/6K1 w - - 0 1",
          recommendedMoveUci = "d7d8q",
          argumentText = "White's pawn on d7 is one step from the 8th rank. Pushing d7 to d8 promotes it into a brand-new 9-point Queen!",
          highlights = listOf(
            SquareHighlight(sq("d7"), ShadowColor.SAPPHIRE, "d7: Ready to Promote"),
            SquareHighlight(sq("d8"), ShadowColor.EMERALD, "d8: New Queen (+9)!"),
          ),
          arrows = listOf(BoardArrow(sq("d7"), sq("d8"), ShadowColor.EMERALD)),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "gs07_d1",
          prompt = "Capture Black's Rook diagonally with your 1-point pawn!",
          fen = "6k1/8/8/4p3/3r4/4P3/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("e3d4"),
          hintText = "Your pawn on e3 captures diagonally up-left onto d4.",
          hintHighlights = listOf(
            SquareHighlight(sq("e3"), ShadowColor.SAPPHIRE, "e3: Pawn"),
            SquareHighlight(sq("d4"), ShadowColor.EMERALD, "d4: Free Rook (+5)"),
          ),
          hintArrows = listOf(BoardArrow(sq("e3"), sq("d4"), ShadowColor.EMERALD)),
          successExplanation = "Massive trade! A 1-point pawn just captured a 5-point Rook diagonally.",
          wrongMoveGuidance = "Pawns capture one square diagonally forward. Move e3 to d4.",
        ),
        InteractiveDrill(
          id = "gs07_d2",
          prompt = "Promote your pawn on e7 to a Queen on e8!",
          fen = "7k/4P3/8/8/8/8/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("e7e8q"),
          hintText = "Advance the e7 pawn to e8 and select Queen in the promotion menu.",
          hintHighlights = listOf(
            SquareHighlight(sq("e7"), ShadowColor.SAPPHIRE, "e7: Pawn"),
            SquareHighlight(sq("e8"), ShadowColor.EMERALD, "e8: Promote to Queen"),
          ),
          hintArrows = listOf(BoardArrow(sq("e7"), sq("e8"), ShadowColor.EMERALD)),
          successExplanation = "Promoted! Your new Queen on e8 dominates the board and sets up an easy checkmate.",
          wrongMoveGuidance = "Push the pawn on e7 straight to e8 and pick the Queen.",
        ),
      ),
      realGameFen = "4k3/pppppppp/8/8/8/8/PPPPPPPP/4K3 w - - 0 1",
      realGameGoal = "Pawn Race Mini-Game: Break through and promote a pawn first!",
      sparringElo = 600f,
      sparringTemp = 1.40f,
    ),
  )
}
