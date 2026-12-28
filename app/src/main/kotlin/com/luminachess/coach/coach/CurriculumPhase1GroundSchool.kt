package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.SquareUtil

internal object CurriculumPhase1GroundSchool {
  private fun sq(alg: String) = SquareUtil.fromAlgebraic(alg)

  val LESSONS: List<CurriculumLesson> = listOf(
    // LESSON 1
    CurriculumLesson(
      id = "gs_01_board",
      code = "1",
      chapterNumber = 1,
      phase = CurriculumPhase.GROUND_SCHOOL,
      title = "The Board & Coordinates",
      subtitle = "Files (a–h), ranks (1–8), diagonals, and why the center matters most.",
      conceptTag = "Board Basics",
      goalSummary = "Name any square using its letter and number, and spot the four golden center squares.",
      tips = listOf(
        LessonTip(TipKind.REMEMBER, "Files run up and down (a to h). Ranks run side to side (1 to 8)."),
        LessonTip(TipKind.PRO_TIP, "Always keep a light square in your near-right corner (h1 for White, a8 for Black)."),
        LessonTip(TipKind.WATCH_OUT, "Don't start by pushing edge pawns (a-file or h-file). Fight for the center squares d4, e4, d5, and e5 first."),
      ),
      explanationParagraphs = listOf(
        "A chessboard has 64 alternating light and dark squares. Every square has a simple two-character name: the letter first, then the number (like e4 or c7).",
        "Pieces travel along three types of highways: vertical files (a–h), horizontal ranks (1–8), and slanted diagonals of one color.",
        "The four squares right in the middle—d4, e4, d5, and e5—are the Center. Pieces standing in the center reach both sides of the board quickly and control the most space."
      ),
      quickSteps = listOf(
        "Find the column letter along the bottom frame (a through h).",
        "Find the row number along the left frame (1 through 8).",
        "Put letter + number together to name the square (example: e + 4 = e4).",
        "Aim your first pawn move straight into the Center (e4 or d4).",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Reading the number before the letter (saying '4e' instead of 'e4').",
          whyItHurts = "Makes it harder to follow tips and move explanations.",
          doThisInstead = "Read across first (letter), then up (number).",
        ),
        CommonMistake(
          mistake = "Pushing side pawns (a3 or h3) on move 1.",
          whyItHurts = "Hands the center to your opponent and leaves your Bishops boxed in.",
          doThisInstead = "Push your e-pawn to e4 or d-pawn to d4 on move 1.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Meet the Golden Center",
          fen = ChessBoard.STARTING_FEN,
          argumentText = "Look at the four glowing Amber squares (d4, e4, d5, e5). Think of the Center as the high ground—whoever controls it controls the game.",
          highlights = listOf(
            SquareHighlight(sq("d4"), ShadowColor.AMBER, "d4: Center"),
            SquareHighlight(sq("e4"), ShadowColor.AMBER, "e4: Center"),
            SquareHighlight(sq("d5"), ShadowColor.AMBER, "d5: Center"),
            SquareHighlight(sq("e5"), ShadowColor.AMBER, "e5: Center"),
          ),
          arrows = emptyList(),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Claim e4 on Move 1",
          fen = ChessBoard.STARTING_FEN,
          recommendedMoveUci = "e2e4",
          argumentText = "Move your e2 pawn straight to e4. This single move claims the center, guards d5, and opens clear roads for your f1 Bishop and d1 Queen.",
          highlights = listOf(
            SquareHighlight(sq("e2"), ShadowColor.SAPPHIRE, "e2: Start"),
            SquareHighlight(sq("e4"), ShadowColor.EMERALD, "e4: Center Claimed"),
            SquareHighlight(sq("d5"), ShadowColor.AMBER, "d5: Controlled"),
          ),
          arrows = listOf(
            BoardArrow(sq("e2"), sq("e4"), ShadowColor.EMERALD),
            BoardArrow(sq("f1"), sq("c4"), ShadowColor.SAPPHIRE, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 3: Roads Wide Open",
          fen = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1",
          argumentText = "See how clean that looks? Your pawn anchors e4, and both your f1 Bishop and d1 Queen now have open diagonals ready to join the action.",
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
          prompt = "Claim the Center! Move your e-pawn two squares forward to e4.",
          fen = ChessBoard.STARTING_FEN,
          acceptedMovesUci = setOf("e2e4"),
          hintText = "Tap the pawn on file e, rank 2 (e2) and move it straight up to e4.",
          hintHighlights = listOf(
            SquareHighlight(sq("e2"), ShadowColor.SAPPHIRE, "e2: Pawn"),
            SquareHighlight(sq("e4"), ShadowColor.EMERALD, "e4: Target"),
          ),
          hintArrows = listOf(BoardArrow(sq("e2"), sq("e4"), ShadowColor.EMERALD)),
          successExplanation = "Nice! Moving e2 to e4 grabs central space and opens up your Bishop and Queen right away.",
          wrongMoveGuidance = "Look for letter 'e' along the bottom and number '4' along the left. Move the e2 pawn to e4.",
        ),
        InteractiveDrill(
          id = "gs01_d2",
          prompt = "Challenge the Center! Move your d-pawn two squares forward to d4.",
          fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2",
          acceptedMovesUci = setOf("d2d4"),
          hintText = "Push your d2 pawn straight up to d4 to challenge Black's e5 pawn.",
          hintHighlights = listOf(
            SquareHighlight(sq("d2"), ShadowColor.SAPPHIRE, "d2: Pawn"),
            SquareHighlight(sq("d4"), ShadowColor.EMERALD, "d4: Center Strike"),
          ),
          hintArrows = listOf(BoardArrow(sq("d2"), sq("d4"), ShadowColor.EMERALD)),
          successExplanation = "Great move! d2 to d4 strikes directly at Black's e5 pawn and opens the path for your c1 Bishop.",
          wrongMoveGuidance = "Find letter 'd' along the bottom and push the d2 pawn two squares up to d4.",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a relaxed coached game—try claiming d4 and e4 early!",
      sparringElo = 600f,
      sparringTemp = 1.45f,
    ),

    // LESSON 2
    CurriculumLesson(
      id = "gs_02_rook",
      code = "2",
      chapterNumber = 2,
      phase = CurriculumPhase.GROUND_SCHOOL,
      title = "The Rook",
      subtitle = "Straight-line powerhouse worth 5 points—loves open files and ranks.",
      conceptTag = "The Rook",
      goalSummary = "Slide the Rook along open straight lines to capture targets and control open columns.",
      tips = listOf(
        LessonTip(TipKind.REMEMBER, "The Rook moves any distance up, down, left, or right. Value = 5 points."),
        LessonTip(TipKind.WATCH_OUT, "Rooks cannot jump over pieces. Blocked pawns trap your Rooks in the corners."),
        LessonTip(TipKind.PRO_TIP, "An 'open file' is a vertical column with no pawns in it—put your Rooks there!"),
      ),
      explanationParagraphs = listOf(
        "The Rook is a heavy hitter worth 5 points. It moves in straight lines—up, down, left, or right—as far as the path stays clear, and captures by landing on an enemy piece.",
        "At the start of a game, your Rooks sit tucked away in the corners (a1 and h1). Don't forget about them!",
        "Once you castle and some center pawns get traded off, slide your Rooks onto open files so they can fire straight down into your opponent's side of the board."
      ),
      quickSteps = listOf(
        "Check that the straight line to your target is completely clear.",
        "Make sure the landing square isn't guarded by a cheaper enemy piece.",
        "Slide the Rook directly onto the target or onto an open vertical file.",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Leaving both Rooks sitting idle on a1 and h1 all game.",
          whyItHurts = "You leave 10 points of firepower out of the fight.",
          doThisInstead = "Castle early, then slide your Rooks toward the center open files (d-file or e-file).",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Straight-Line Capture",
          fen = "4k3/8/8/3r4/8/8/8/3R2K1 w - - 0 1",
          recommendedMoveUci = "d1d5",
          argumentText = "The d-file is wide open! Your Rook on d1 glides straight up to capture Black's undefended Rook on d5.",
          highlights = listOf(
            SquareHighlight(sq("d1"), ShadowColor.SAPPHIRE, "d1: White Rook"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Free Rook (+5)"),
          ),
          arrows = listOf(BoardArrow(sq("d1"), sq("d5"), ShadowColor.EMERALD)),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Taking Over an Open File",
          fen = "r3k2r/ppp2ppp/8/8/8/8/PPP2PPP/R3K2R w KQkq - 0 1",
          recommendedMoveUci = "a1d1",
          argumentText = "Notice there are zero pawns on the d-file. Sliding Ra1 to d1 brings your Rook out of the corner and aims it straight into Black's camp.",
          highlights = listOf(
            SquareHighlight(sq("a1"), ShadowColor.SAPPHIRE, "a1: Corner Rook"),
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
          prompt = "Capture Black's undefended Bishop straight across the row with your Rook!",
          fen = "6k1/8/8/1R4b1/8/8/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("b5g5"),
          hintText = "Your Rook on b5 is on the exact same row (rank 5) as Black's Bishop on g5.",
          hintHighlights = listOf(
            SquareHighlight(sq("b5"), ShadowColor.SAPPHIRE, "b5: Rook"),
            SquareHighlight(sq("g5"), ShadowColor.EMERALD, "g5: Target Bishop"),
          ),
          hintArrows = listOf(BoardArrow(sq("b5"), sq("g5"), ShadowColor.EMERALD)),
          successExplanation = "Boom! Rb5 captures g5 cleanly right across the 5th rank (+3 points).",
          wrongMoveGuidance = "Slide your Rook straight across rank 5 from b5 onto g5.",
        ),
        InteractiveDrill(
          id = "gs02_d2",
          prompt = "Slide your Rook onto the open e-file to put Black's King on e8 in Check!",
          fen = "4k3/ppp2ppp/8/8/8/8/PPP2PPP/R5K1 w - - 0 1",
          acceptedMovesUci = setOf("a1e1"),
          hintText = "Move your Rook from a1 sideways to e1 so it points straight up at Black's King.",
          hintHighlights = listOf(
            SquareHighlight(sq("a1"), ShadowColor.SAPPHIRE, "a1: Rook"),
            SquareHighlight(sq("e1"), ShadowColor.EMERALD, "e1: Open File Check"),
            SquareHighlight(sq("e8"), ShadowColor.CRIMSON, "e8: Black King"),
          ),
          hintArrows = listOf(
            BoardArrow(sq("a1"), sq("e1"), ShadowColor.EMERALD),
            BoardArrow(sq("e1"), sq("e8"), ShadowColor.CRIMSON, dashed = true),
          ),
          successExplanation = "Awesome! Re1+ grabs the open e-file and forces Black's King to react right away.",
          wrongMoveGuidance = "Look at the open e-file. Slide Ra1 to e1 to check the King on e8.",
        ),
      ),
      realGameFen = "r3k2r/pp3ppp/8/3p4/3P4/8/PP3PPP/R3K2R w KQkq - 0 1",
      realGameGoal = "Rook & Pawn mini-game: grab the open files and capture cleanly!",
      sparringElo = 600f,
      sparringTemp = 1.45f,
    ),

    // LESSON 3
    CurriculumLesson(
      id = "gs_03_bishop",
      code = "3",
      chapterNumber = 3,
      phase = CurriculumPhase.GROUND_SCHOOL,
      title = "The Bishop",
      subtitle = "Long-range diagonal sniper worth 3 points—stays on one square color all game.",
      conceptTag = "The Bishop",
      goalSummary = "Aim Bishops down open diagonals to control distant squares and pressure weak targets.",
      tips = listOf(
        LessonTip(TipKind.REMEMBER, "Each Bishop stays on its starting color forever—one light-squared, one dark-squared. Value = 3 points."),
        LessonTip(TipKind.WATCH_OUT, "Pawns on the same square color as your Bishop block its diagonal vision."),
        LessonTip(TipKind.PRO_TIP, "Developing your f1 Bishop to c4 is a classic beginner superpower—it aims straight at Black's weak f7 square!"),
      ),
      explanationParagraphs = listOf(
        "The Bishop glides diagonally any number of open squares. Because diagonals never change color, a light-squared Bishop can only ever land on light squares.",
        "Together, your two Bishops cover every square on the board. They grow extra strong once center pawns are traded and long diagonals open up.",
        "In the opening, putting your f1 Bishop on c4 controls the center and points a beam straight at Black's most vulnerable starting pawn on f7."
      ),
      quickSteps = listOf(
        "Push a center pawn (e4 or d4) to open a diagonal road for your Bishop.",
        "Move your Bishop to an active square like c4, b5, f4, or g5.",
        "Double-check that an enemy pawn cannot immediately kick or capture it.",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Trapping your own Bishop behind your pawns (like pushing e3 while your c1 Bishop is still stuck inside).",
          whyItHurts = "Turns a 3-point long-range piece into a slow, trapped piece.",
          doThisInstead = "Bring your Bishops outside your pawn chain before closing the center.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: The Classic c4 Diagonal",
          fen = "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3",
          recommendedMoveUci = "f1c4",
          argumentText = "Slide your f1 Bishop to c4. From c4, it fights for d5, clears the way to castle, and aims straight at Black's weak f7 pawn.",
          highlights = listOf(
            SquareHighlight(sq("f1"), ShadowColor.SAPPHIRE, "f1: Start"),
            SquareHighlight(sq("c4"), ShadowColor.EMERALD, "c4: Active Post"),
            SquareHighlight(sq("f7"), ShadowColor.CRIMSON, "f7: Weak Target"),
          ),
          arrows = listOf(
            BoardArrow(sq("f1"), sq("c4"), ShadowColor.EMERALD),
            BoardArrow(sq("c4"), sq("f7"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Long-Diagonal Sniping",
          fen = "r5k1/5ppp/8/8/8/8/1B3PPP/6K1 w - - 0 1",
          recommendedMoveUci = "b2g7",
          argumentText = "Even from the far corner, a Bishop on a long diagonal is dangerous! Moving Bb2 to g7 slices right through Black's kingside pawns.",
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
          prompt = "Snipe Black's undefended Rook diagonally across the board with your Bishop!",
          fen = "6k1/5p1r/8/8/4B3/8/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("e4h7"),
          hintText = "Follow the light diagonal up and right from e4: f5 → g6 → h7.",
          hintHighlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.SAPPHIRE, "e4: Bishop"),
            SquareHighlight(sq("h7"), ShadowColor.EMERALD, "h7: Free Rook (+5)"),
          ),
          hintArrows = listOf(BoardArrow(sq("e4"), sq("h7"), ShadowColor.EMERALD)),
          successExplanation = "Bullseye! Bxh7 captures Black's 5-point Rook from across the board.",
          wrongMoveGuidance = "Follow the light diagonal up and right from e4 straight to the Rook on h7.",
        ),
        InteractiveDrill(
          id = "gs03_d2",
          prompt = "Develop your f1 Bishop to c4 so it points right at Black's weak f7 pawn.",
          fen = "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3",
          acceptedMovesUci = setOf("f1c4"),
          hintText = "Slide your f1 Bishop diagonally up and left to c4.",
          hintHighlights = listOf(
            SquareHighlight(sq("f1"), ShadowColor.SAPPHIRE, "f1: Bishop"),
            SquareHighlight(sq("c4"), ShadowColor.EMERALD, "c4: Strong Square"),
          ),
          hintArrows = listOf(BoardArrow(sq("f1"), sq("c4"), ShadowColor.EMERALD)),
          successExplanation = "Great development! Bc4 fights for the center, pressures f7, and gets you ready to castle.",
          wrongMoveGuidance = "Move the f1 Bishop diagonally to c4.",
        ),
      ),
      realGameFen = "2b1k1b1/pp3ppp/8/8/8/8/PP3PPP/2B1K1B1 w - - 0 1",
      realGameGoal = "Bishop mini-game: control long diagonals and win safe captures!",
      sparringElo = 600f,
      sparringTemp = 1.45f,
    ),

    // LESSON 4
    CurriculumLesson(
      id = "gs_04_queen",
      code = "4",
      chapterNumber = 4,
      phase = CurriculumPhase.GROUND_SCHOOL,
      title = "The Queen",
      subtitle = "The strongest piece on the board (9 points)—combines Rook + Bishop power.",
      conceptTag = "The Queen",
      goalSummary = "Use the Queen's 8-direction reach to win material while keeping her safe from smaller attackers.",
      tips = listOf(
        LessonTip(TipKind.REMEMBER, "The Queen moves like a Rook AND a Bishop combined—straight or diagonally in all 8 directions. Value = 9 points."),
        LessonTip(TipKind.WATCH_OUT, "Losing your 9-point Queen usually loses the game. Always check that her landing square is safe!"),
        LessonTip(TipKind.PRO_TIP, "Don't rush your Queen out on moves 2–4. Develop your Knights and Bishops first so enemy pieces can't chase her around."),
      ),
      explanationParagraphs = listOf(
        "The Queen is your superstar worth 9 points. She slides any open distance vertically, horizontally, or diagonally—able to attack two separate targets at the exact same time.",
        "Because she is worth so much, she is also a giant target. Even a 1-point Pawn or 3-point Knight can force your 9-point Queen to run away.",
        "Keep her safe behind your front line during the opening, then unleash her once the board opens up to win pieces and deliver checkmate."
      ),
      quickSteps = listOf(
        "Bring out your Knights and Bishops first before sending the Queen forward.",
        "Before moving your Queen, check that no enemy pawn, Knight, Bishop, or Rook attacks her target square.",
        "Look for squares where the Queen attacks two enemy pieces at once (a Queen Fork!).",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Bringing the Queen out on move 2 (like 2. Qh5) hoping for a quick trick.",
          whyItHurts = "A calm opponent blocks the trick and chases your Queen while developing 3 pieces for free.",
          doThisInstead = "Develop Knights and Bishops first, then bring your Queen in with backup.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Attacking Two Targets at Once",
          fen = "r3k3/1pp2ppp/8/8/8/8/PP3PPP/3Q2K1 w - - 0 1",
          recommendedMoveUci = "d1a4",
          argumentText = "Watch the Queen's superpower! Moving Qd1 to a4 checks Black's King diagonally AND attacks Black's undefended Rook on a8 straight up the a-file!",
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
          stepTitle = "Step 2: Collecting the Free Rook",
          fen = "r7/1pp1kppp/8/8/Q7/8/PP3PPP/6K1 w - - 1 2",
          recommendedMoveUci = "a4a8",
          argumentText = "Black had to move the King out of check. Now your Queen zooms straight up the a-file to scoop up the free 5-point Rook on a8!",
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
          prompt = "Find the Queen Fork! Check Black's King on e8 AND attack the undefended Rook on h4 at the same time.",
          fen = "4k3/ppp2ppp/8/8/7r/8/PPP2PPP/3Q2K1 w - - 0 1",
          acceptedMovesUci = setOf("d1e1"),
          hintText = "Slide Qd1 one square right to e1. From e1, she checks e8 straight up AND hits h4 along the diagonal!",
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
          successExplanation = "Sharp eye! Qe1+ checks Black's King up the e-file and wins the h4 Rook along the diagonal next turn!",
          wrongMoveGuidance = "Look for a square on the e-file that also shares a diagonal with h4: move Qd1 to e1!",
        ),
      ),
      realGameFen = "4k3/8/8/8/8/3Q4/8/4K3 w - - 0 1",
      realGameGoal = "Team up your Queen and King to checkmate Black's lone King!",
      sparringElo = 600f,
      sparringTemp = 1.40f,
    ),

    // LESSON 5
    CurriculumLesson(
      id = "gs_05_king",
      code = "5",
      chapterNumber = 5,
      phase = CurriculumPhase.GROUND_SCHOOL,
      title = "The King",
      subtitle = "Hide your King early, then bring it out as a strong fighter in the endgame.",
      conceptTag = "The King",
      goalSummary = "Move the King safely away from enemy attacks early, and walk it into the center in the endgame.",
      tips = listOf(
        LessonTip(TipKind.WATCH_OUT, "The King can NEVER step onto an attacked square, and the two Kings can never stand right next to each other."),
        LessonTip(TipKind.PRO_TIP, "Early in the game, tuck your King safely behind pawns by castling. Late in the game (once Queens are gone), walk your King to the center to help your pawns!"),
      ),
      explanationParagraphs = listOf(
        "The King steps one square in any direction. Even though it moves slowly, it is the most important piece—if your King gets checkmated, the game ends on the spot.",
        "Because the King cannot step into check, enemy Rooks, Bishops, and Queens act like invisible fences that block off squares around your King.",
        "Something cool happens late in the game: once Queens leave the board, the danger fades and your King becomes a brave leader that escorts your pawns to promotion."
      ),
      quickSteps = listOf(
        "In the opening, castle early to keep three pawns shielding your King.",
        "Whenever you move your King, scan nearby squares for enemy attack rays first.",
        "Once Queens are traded off, march your King toward the center to gobble up enemy pawns.",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Hiding the King on g1 during a King-and-Pawn endgame.",
          whyItHurts = "Your opponent's active King walks into the middle and captures your pawns.",
          doThisInstead = "Activate your King immediately as soon as Queens leave the board.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Stepping Clear of a Check",
          fen = "4k3/8/8/4r3/8/8/8/4K3 w - - 0 1",
          recommendedMoveUci = "e1f2",
          argumentText = "Black's Rook on e5 controls the whole e-file (including e2). Your King steps off the e-file to safety on f2.",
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
          stepTitle = "Step 2: Endgame King in Action",
          fen = "8/5pk1/8/4P3/4K3/8/8/8 w - - 0 1",
          recommendedMoveUci = "e4d5",
          argumentText = "With no Queens left, your King marches forward to d5—protecting your passed e5 pawn and clearing the road to promotion!",
          highlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.SAPPHIRE, "e4: King"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Active Step"),
            SquareHighlight(sq("e5"), ShadowColor.AMBER, "e5: Passed Pawn"),
          ),
          arrows = listOf(BoardArrow(sq("e4"), sq("d5"), ShadowColor.EMERALD)),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "gs05_d1",
          prompt = "Capture Black's undefended pawn on d5 safely with your King!",
          fen = "7k/8/8/3p4/4K3/8/8/8 w - - 0 1",
          acceptedMovesUci = setOf("e4d5"),
          hintText = "Step your King one square diagonally up-left from e4 to d5.",
          hintHighlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.SAPPHIRE, "e4: King"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Free Pawn"),
          ),
          hintArrows = listOf(BoardArrow(sq("e4"), sq("d5"), ShadowColor.EMERALD)),
          successExplanation = "Clean capture! In the endgame, an active King cleans up loose pawns effortlessly.",
          wrongMoveGuidance = "Move your King one square diagonally from e4 onto d5.",
        ),
        InteractiveDrill(
          id = "gs05_d2",
          prompt = "Escape Check! Black's Rook on e5 attacks your King on e1—step off the e-file to safety.",
          fen = "7k/8/8/4r3/8/8/8/4K3 w - - 0 1",
          acceptedMovesUci = setOf("e1d2", "e1f2", "e1d1", "e1f1"),
          hintText = "Step sideways or diagonally off the e-file to d2 or f2.",
          hintHighlights = listOf(
            SquareHighlight(sq("e1"), ShadowColor.CRIMSON, "e1: In Check"),
            SquareHighlight(sq("f2"), ShadowColor.EMERALD, "f2: Safe Square"),
            SquareHighlight(sq("d2"), ShadowColor.EMERALD, "d2: Safe Square"),
          ),
          hintArrows = listOf(BoardArrow(sq("e1"), sq("f2"), ShadowColor.EMERALD)),
          successExplanation = "Safe! Stepping off the attacked e-file immediately ends the Rook's check.",
          wrongMoveGuidance = "You cannot stay on the e-file. Move your King to d1, d2, f1, or f2.",
        ),
      ),
      realGameFen = "8/5pk1/8/4P3/4K3/8/8/8 w - - 0 1",
      realGameGoal = "Lead with your King to escort your pawn to promotion!",
      sparringElo = 650f,
      sparringTemp = 1.25f,
    ),

    // LESSON 6
    CurriculumLesson(
      id = "gs_06_knight",
      code = "6",
      chapterNumber = 6,
      phase = CurriculumPhase.GROUND_SCHOOL,
      title = "The Knight",
      subtitle = "The L-shape jumper (3 points)—leaps over pieces and loves the center.",
      conceptTag = "The Knight",
      goalSummary = "Spot L-shape Knight jumps easily and develop Knights to central squares like f3 and c3.",
      tips = listOf(
        LessonTip(TipKind.REMEMBER, "The Knight is the ONLY piece that can jump over other pieces. Value = 3 points."),
        LessonTip(TipKind.PRO_TIP, "Every Knight jump switches square color: light to dark, or dark to light!"),
        LessonTip(TipKind.WATCH_OUT, "Remember the rhyme: 'A Knight on the rim is dim!' A corner Knight only reaches 2 squares, while a center Knight reaches 8."),
      ),
      explanationParagraphs = listOf(
        "The Knight moves in an L-shape: two squares in one straight direction, then one square sideways. It hops right over any pieces sitting in between.",
        "Because Knights jump over pawns, they are the only pieces besides pawns that can move on turn 1.",
        "Knights are sneaky and fun to play! Put them near the center (f3, c3, d5, e5) where they control up to 8 squares and set up unstoppable Knight Forks."
      ),
      quickSteps = listOf(
        "Count two squares straight (up, down, left, or right), then turn one square sideways.",
        "Double-check that your landing square is the OPPOSITE color from where you started.",
        "Develop Knights toward the center (Nf3, Nc3) instead of the edges (Nh3, Na3).",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Moving Knights to the edge squares (Nh3 or Na3).",
          whyItHurts = "Cuts your Knight's power in half (from 8 squares down to 4).",
          doThisInstead = "Jump your Knights toward the center: f3 and c3!",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Center Knight = 8-Square Reach",
          fen = "4k3/8/8/8/4N3/8/8/4K3 w - - 0 1",
          argumentText = "Look at the Knight on e4 (a light square). All 8 of its legal landing squares are dark squares forming a full circle around the center!",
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
          argumentText = "Jump Ng1 to f3! Your Knight hops right over your pawns, attacks Black's undefended e5 pawn, guards d4, and opens the way to castle.",
          highlights = listOf(
            SquareHighlight(sq("g1"), ShadowColor.SAPPHIRE, "g1: Start"),
            SquareHighlight(sq("f3"), ShadowColor.EMERALD, "f3: Ideal Square"),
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
          prompt = "Leap right over the pawns and capture Black's undefended Queen on d5!",
          fen = "6k1/8/8/3q4/3PP3/2N5/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("c3d5"),
          hintText = "From c3, jump 2 squares up and 1 square right to land on d5!",
          hintHighlights = listOf(
            SquareHighlight(sq("c3"), ShadowColor.SAPPHIRE, "c3: Knight"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Free Queen (+9)"),
          ),
          hintArrows = listOf(BoardArrow(sq("c3"), sq("d5"), ShadowColor.EMERALD)),
          successExplanation = "Awesome leap! Nxd5 hops straight over the pawns to win Black's 9-point Queen!",
          wrongMoveGuidance = "Jump your c3 Knight in an L-shape (2 up, 1 right) onto d5.",
        ),
        InteractiveDrill(
          id = "gs06_d2",
          prompt = "Develop your g1 Knight to its best central square (f3), attacking Black's e5 pawn.",
          fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2",
          acceptedMovesUci = setOf("g1f3"),
          hintText = "Jump your Knight from g1 to f3.",
          hintHighlights = listOf(
            SquareHighlight(sq("g1"), ShadowColor.SAPPHIRE, "g1: Knight"),
            SquareHighlight(sq("f3"), ShadowColor.EMERALD, "f3: Center Power"),
          ),
          hintArrows = listOf(BoardArrow(sq("g1"), sq("f3"), ShadowColor.EMERALD)),
          successExplanation = "Textbook! Nf3 develops toward the center, attacks e5, controls d4, and clears g1 for castling.",
          wrongMoveGuidance = "Stay off the edge (h3). Jump your g1 Knight toward the center to f3.",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game—bring BOTH Knights out to f3 and c3 early!",
      sparringElo = 600f,
      sparringTemp = 1.40f,
    ),

    // LESSON 7
    CurriculumLesson(
      id = "gs_07_pawn",
      code = "7",
      chapterNumber = 7,
      phase = CurriculumPhase.GROUND_SCHOOL,
      title = "The Pawn",
      subtitle = "Moves straight, captures diagonally, and turns into a Queen on the last rank!",
      conceptTag = "The Pawn",
      goalSummary = "Move pawns forward, capture diagonally, and promote a pawn into a brand-new Queen.",
      tips = listOf(
        LessonTip(TipKind.WATCH_OUT, "Pawns can NEVER move backward! Think for a second before pushing a pawn near your King."),
        LessonTip(TipKind.REMEMBER, "Pawns step straight ahead (1 square, or 2 on their very first move) and capture 1 square diagonally forward."),
        LessonTip(TipKind.PRO_TIP, "When a pawn reaches the far side (rank 8 for White), it promotes—almost always pick a Queen (+9 points)!"),
      ),
      explanationParagraphs = listOf(
        "Pawns are only worth 1 point each, yet they shape the whole game. A pawn gets stuck if any piece stands directly in front of it.",
        "Because pawns attack diagonally forward, pawns lined up diagonally behind each other form a sturdy 'Pawn Chain' that protects your pieces cheaply.",
        "Best of all: any pawn that makes it all the way across the board transforms into a brand-new Queen! Promoting even one pawn usually wins the game."
      ),
      quickSteps = listOf(
        "Push 1 or 2 center pawns (e-pawn and d-pawn) early to grab space.",
        "Check both forward diagonals—can your 1-point pawn capture a bigger enemy piece?",
        "Late in the game, push unblocked pawns all the way to rank 8 to crown a new Queen.",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Pushing lots of pawns in the opening instead of bringing out Knights and Bishops.",
          whyItHurts = "Creates holes around your King and leaves your big pieces stuck behind.",
          doThisInstead = "Push just 1 or 2 center pawns early, then bring out your Knights and Bishops.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: David vs. Goliath Diagonal Capture",
          fen = "6k1/8/8/3n4/4P3/8/8/6K1 w - - 0 1",
          recommendedMoveUci = "e4d5",
          argumentText = "Your 1-point pawn on e4 attacks d5 diagonally. Capturing Black's 3-point Knight on d5 is a huge bargain!",
          highlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.SAPPHIRE, "e4: Pawn (1 pt)"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Knight (+3 pts)"),
          ),
          arrows = listOf(BoardArrow(sq("e4"), sq("d5"), ShadowColor.EMERALD)),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Crowning a New Queen!",
          fen = "6k1/3P4/8/8/8/8/8/6K1 w - - 0 1",
          recommendedMoveUci = "d7d8q",
          argumentText = "Your pawn on d7 is one step away from the 8th rank. Push d7 to d8 and promote it into a mighty 9-point Queen!",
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
          prompt = "Capture Black's 5-point Rook diagonally with your 1-point pawn!",
          fen = "6k1/8/8/4p3/3r4/4P3/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("e3d4"),
          hintText = "Your pawn on e3 captures one square diagonally up-left onto d4.",
          hintHighlights = listOf(
            SquareHighlight(sq("e3"), ShadowColor.SAPPHIRE, "e3: Pawn"),
            SquareHighlight(sq("d4"), ShadowColor.EMERALD, "d4: Free Rook (+5)"),
          ),
          hintArrows = listOf(BoardArrow(sq("e3"), sq("d4"), ShadowColor.EMERALD)),
          successExplanation = "Huge trade! A 1-point pawn just knocked out a 5-point Rook diagonally.",
          wrongMoveGuidance = "Pawns capture one square diagonally forward. Move e3 to d4.",
        ),
        InteractiveDrill(
          id = "gs07_d2",
          prompt = "Promote your e7 pawn into a brand-new Queen on e8!",
          fen = "7k/4P3/8/8/8/8/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("e7e8q"),
          hintText = "Push e7 straight to e8 and tap Queen in the popup menu.",
          hintHighlights = listOf(
            SquareHighlight(sq("e7"), ShadowColor.SAPPHIRE, "e7: Pawn"),
            SquareHighlight(sq("e8"), ShadowColor.EMERALD, "e8: New Queen!"),
          ),
          hintArrows = listOf(BoardArrow(sq("e7"), sq("e8"), ShadowColor.EMERALD)),
          successExplanation = "Queen crowned! Now you have overwhelming power to finish the game.",
          wrongMoveGuidance = "Push the pawn on e7 straight up to e8 and choose Queen.",
        ),
      ),
      realGameFen = "4k3/pppppppp/8/8/8/8/PPPPPPPP/4K3 w - - 0 1",
      realGameGoal = "Pawn Race mini-game: break through and promote a pawn first!",
      sparringElo = 600f,
      sparringTemp = 1.40f,
    ),
  )
}
