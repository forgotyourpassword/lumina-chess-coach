package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.SquareUtil

internal object CurriculumPhase2Combat {
  private fun sq(alg: String) = SquareUtil.fromAlgebraic(alg)

  val LESSONS: List<CurriculumLesson> = listOf(
    // -------------------------------------------------------------------------
    // CF-01: CAPTURING & PIECE VALUES (Lichess-inspired verified combat drills)
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "cf_01_values",
      code = "CF-01",
      chapterNumber = 8,
      phase = CurriculumPhase.COMBAT_FUNDAMENTALS,
      title = "Capturing & Piece Value Math",
      subtitle = "Pawn=1, Knight=3, Bishop=3, Rook=5, Queen=9 — always win the material trade.",
      conceptTag = "Piece Values",
      objective = "Calculate piece-value differences before capturing so every trade increases your material advantage.",
      completionStandard = "Select the highest-value safe capture across three combat positions.",
      notices = listOf(
        AviationNotice(NoticeSeverity.NOTE, "Standard Value Scale: Pawn = 1, Knight = 3, Bishop = 3, Rook = 5, Queen = 9, King = Priceless."),
        AviationNotice(NoticeSeverity.CAUTION, "Never capture a defended piece with a strictly higher-value piece (example: trading your 9-point Queen for a 5-point Rook loses 4 points)."),
      ),
      briefingParagraphs = listOf(
        "Capturing an enemy piece is only good if the math works in your favor. Before taking, compare the value of the piece you capture against the piece you might lose in return.",
        "Capturing an UNDEFENDED piece is pure profit (free material). Capturing a DEFENDED piece is profitable only if your capturing piece is worth LESS than or EQUAL to the target.",
        "When you have two legal captures available, always inspect both targets and capture the higher-value safe piece."
      ),
      procedureSteps = listOf(
        "Identify all enemy pieces your pieces can legally capture right now.",
        "Check whether each target square is defended by an opponent piece.",
        "If undefended, capture the highest-point target immediately.",
        "If defended, capture only when Target Points >= Your Attacker Points.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Capturing a protected pawn (1 pt) with a Bishop or Knight (3 pts).",
          consequence = "You immediately lose 2 points of material for nothing.",
          correctiveAction = "Verify zero enemy defenders protect the pawn before taking it.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Choose the Highest-Value Target",
          fen = "6k1/8/2qrbnp1/3P4/8/8/8/6K1 w - - 0 1",
          recommendedMoveUci = "d5c6",
          argumentText = "White's pawn on d5 can capture either Black's Queen on c6 (9 pts) or Bishop on e6 (3 pts). Always take the Queen (+9 vs +3)!",
          highlights = listOf(
            SquareHighlight(sq("d5"), ShadowColor.SAPPHIRE, "d5: Pawn (1 pt)"),
            SquareHighlight(sq("c6"), ShadowColor.EMERALD, "c6: Queen (+9 BEST!)"),
            SquareHighlight(sq("e6"), ShadowColor.AMBER, "e6: Bishop (+3 only)"),
          ),
          arrows = listOf(
            BoardArrow(sq("d5"), sq("c6"), ShadowColor.EMERALD),
            BoardArrow(sq("d5"), sq("e6"), ShadowColor.AMBER, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Selecting the Highest Undefended Target",
          fen = "6k1/8/4b3/1p6/6r1/8/4Q3/6K1 w - - 0 1",
          recommendedMoveUci = "e2g4",
          argumentText = "White's Queen on e2 attacks both Black's Bishop on e6 (+3 pts) and Black's Rook on g4 (+5 pts). Neither target is defended—capture the 5-point Rook on g4!",
          highlights = listOf(
            SquareHighlight(sq("e2"), ShadowColor.SAPPHIRE, "e2: Queen"),
            SquareHighlight(sq("g4"), ShadowColor.EMERALD, "g4: Free Rook (+5)"),
            SquareHighlight(sq("e6"), ShadowColor.AMBER, "e6: Bishop (+3)"),
          ),
          arrows = listOf(BoardArrow(sq("e2"), sq("g4"), ShadowColor.EMERALD)),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "cf01_d1",
          prompt = "Take the highest-value piece! Your pawn on d5 attacks two targets—choose wisely.",
          fen = "6k1/8/2qrbnp1/3P4/8/8/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("d5c6"),
          hintText = "Queen = 9 points, Bishop = 3 points. Capture the Queen on c6!",
          hintHighlights = listOf(
            SquareHighlight(sq("d5"), ShadowColor.SAPPHIRE, "d5: Pawn"),
            SquareHighlight(sq("c6"), ShadowColor.EMERALD, "c6: Queen (+9)"),
          ),
          hintArrows = listOf(BoardArrow(sq("d5"), sq("c6"), ShadowColor.EMERALD)),
          successExplanation = "Maximum profit! Taking the 9-point Queen with a 1-point pawn wins +8 net points.",
          wrongMoveGuidance = "Compare the two pieces your d5 pawn attacks: capture the 9-point Queen on c6 instead of the 3-point Bishop.",
        ),
        InteractiveDrill(
          id = "cf01_d2",
          prompt = "Avoid the trap! Black's Rook on g4 is defended by a pawn on f5, while the Bishop on e6 is completely FREE. Capture the free piece!",
          fen = "6k1/8/4b3/5p2/6r1/8/4Q3/7K w - - 0 1",
          acceptedMovesUci = setOf("e2e6"),
          hintText = "Taking g4 loses your 9-pt Queen to fxg4! Capture the undefended Bishop on e6 instead.",
          hintHighlights = listOf(
            SquareHighlight(sq("g4"), ShadowColor.CRIMSON, "g4: Defended by f5!"),
            SquareHighlight(sq("f5"), ShadowColor.SAPPHIRE, "f5: Defender"),
            SquareHighlight(sq("e6"), ShadowColor.EMERALD, "e6: Free Bishop (+3)"),
          ),
          hintArrows = listOf(BoardArrow(sq("e2"), sq("e6"), ShadowColor.EMERALD)),
          successExplanation = "Disciplined math! Qxe6 wins +3 free points, whereas Qxg4 would lose your 9-point Queen for a 5-point Rook (-4)!",
          wrongMoveGuidance = "Check defenders first! The f5 pawn guards g4. Capture the undefended Bishop on e6 instead.",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game—only make captures that win or keep equal points!",
      sparringElo = 600f,
      sparringTemp = 1.35f,
    ),

    // -------------------------------------------------------------------------
    // CF-02: PROTECTION & COUNTING DEFENDERS
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "cf_02_protection",
      code = "CF-02",
      chapterNumber = 9,
      phase = CurriculumPhase.COMBAT_FUNDAMENTALS,
      title = "Protection & Counting Defenders",
      subtitle = "Four ways to save an attacked piece: Capture, Retreat, Defend, or Interpose.",
      conceptTag = "Defense",
      objective = "Detect enemy threats immediately and select the best of the four defensive responses.",
      completionStandard = "Save threatened pieces in two drills without losing material.",
      notices = listOf(
        AviationNotice(NoticeSeverity.WARNING, "Always ask 'What did my opponent's last move attack?' before thinking about your own attack."),
        AviationNotice(NoticeSeverity.NOTE, "If a square has equal attackers and equal-value defenders (1 vs 1, or 2 vs 2), the defender keeps the square safe."),
      ),
      briefingParagraphs = listOf(
        "Defense is the foundation of winning beginner chess. Whenever an enemy piece attacks one of yours, you have exactly four options: (1) Capture the attacker, (2) Move the attacked piece to safety, (3) Defend it with another piece, or (4) Block the attack ray.",
        "When deciding whether a piece is truly safe, count Attackers vs. Defenders. If Black attacks your Knight on f3 twice (with Bishop + Knight) and you only defend it once (with a pawn), Black wins the piece!",
        "Beware of 'Overloaded' or 'Vacated' Defenders: before moving ANY piece, check what it was previously protecting."
      ),
      procedureSteps = listOf(
        "Inspect your opponent's last move and trace all new attack lines it created.",
        "Identify any of your pieces that are now attacked.",
        "Count Attackers vs. Defenders on the threatened square.",
        "Execute the strongest rescue: Capture attacker → Retreat safely → Add a defender → Block the ray.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Tunnel vision—ignoring an opponent's attack to push your own pawn.",
          consequence = "Hands your opponent a free piece on the very next turn.",
          correctiveAction = "Answer opponent threats FIRST before launching new plans.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Recognizing an Immediate Threat",
          fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq - 1 2",
          recommendedMoveUci = "b8c6",
          argumentText = "White's Knight on f3 attacks Black's undefended pawn on e5. Instead of ignoring it, Black plays Nb8 to c6—developing a new piece AND defending e5 in the same move!",
          highlights = listOf(
            SquareHighlight(sq("f3"), ShadowColor.CRIMSON, "f3: Attacker"),
            SquareHighlight(sq("e5"), ShadowColor.AMBER, "e5: Needs Defense"),
            SquareHighlight(sq("c6"), ShadowColor.EMERALD, "c6: Defends e5 + Develops!"),
          ),
          arrows = listOf(
            BoardArrow(sq("f3"), sq("e5"), ShadowColor.CRIMSON, dashed = true),
            BoardArrow(sq("b8"), sq("c6"), ShadowColor.EMERALD),
            BoardArrow(sq("c6"), sq("e5"), ShadowColor.SAPPHIRE, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Rescuing by Retreat",
          fen = "6k1/8/8/2b5/8/4N3/8/7K w - - 0 1",
          recommendedMoveUci = "e3c4",
          argumentText = "Black's Bishop on c5 threatens White's undefended Knight on e3. Moving Ne3 to c4 retreats to a safe square outside the Bishop's diagonal.",
          highlights = listOf(
            SquareHighlight(sq("c5"), ShadowColor.CRIMSON, "c5: Threatening Bishop"),
            SquareHighlight(sq("e3"), ShadowColor.AMBER, "e3: Threatened Knight"),
            SquareHighlight(sq("c4"), ShadowColor.EMERALD, "c4: Safe Square"),
          ),
          arrows = listOf(
            BoardArrow(sq("c5"), sq("e3"), ShadowColor.CRIMSON, dashed = true),
            BoardArrow(sq("e3"), sq("c4"), ShadowColor.EMERALD),
          ),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "cf02_d1",
          prompt = "Black's Knight on f6 attacks your undefended e4 pawn! Develop your b1 Knight to c3 to defend e4 and develop a piece simultaneously.",
          fen = "rnbqkb1r/pppp1ppp/5n2/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 2 3",
          acceptedMovesUci = setOf("b1c3"),
          hintText = "Jump your b1 Knight to c3 so it guards the e4 pawn.",
          hintHighlights = listOf(
            SquareHighlight(sq("f6"), ShadowColor.CRIMSON, "f6: Attacker"),
            SquareHighlight(sq("e4"), ShadowColor.AMBER, "e4: Threatened Pawn"),
            SquareHighlight(sq("c3"), ShadowColor.EMERALD, "c3: Defends e4!"),
          ),
          hintArrows = listOf(
            BoardArrow(sq("b1"), sq("c3"), ShadowColor.EMERALD),
            BoardArrow(sq("c3"), sq("e4"), ShadowColor.SAPPHIRE, dashed = true),
          ),
          successExplanation = "Two goals in one move! Nc3 defends your e4 pawn AND develops a minor piece toward the center.",
          wrongMoveGuidance = "Defend the e4 pawn by developing your b1 Knight to c3.",
        ),
        InteractiveDrill(
          id = "cf02_d2",
          prompt = "Black's Bishop on g4 attacks your 5-point Rook on d1! Rescue your Rook by sliding it to a safe square off the diagonal.",
          fen = "6k1/5ppp/8/8/6b1/8/3Q1PPP/3R2K1 w - - 0 1",
          acceptedMovesUci = setOf("d1e1", "d1f1", "d1c1", "d1b1", "d1a1"),
          hintText = "Slide your Rook horizontally from d1 to e1 or c1—completely clear of Black's g4 Bishop diagonal!",
          hintHighlights = listOf(
            SquareHighlight(sq("g4"), ShadowColor.CRIMSON, "g4: Attacking Bishop"),
            SquareHighlight(sq("d1"), ShadowColor.AMBER, "d1: Threatened Rook"),
            SquareHighlight(sq("e1"), ShadowColor.EMERALD, "e1: Safe Square"),
          ),
          hintArrows = listOf(BoardArrow(sq("d1"), sq("e1"), ShadowColor.EMERALD)),
          successExplanation = "Smart rescue! Sliding your 5-point Rook off the attacked diagonal immediately saves 5 points of material.",
          wrongMoveGuidance = "Your d1 Rook is under attack by Black's Bishop on g4. Slide the Rook to a safe square like e1 or d4!",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game—keep zero undefended pieces on the board!",
      sparringElo = 650f,
      sparringTemp = 1.25f,
    ),

    // -------------------------------------------------------------------------
    // CF-03: CHECK & THE 3 ESCAPES (ABC: Avoid / Block / Capture)
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "cf_03_check",
      code = "CF-03",
      chapterNumber = 10,
      phase = CurriculumPhase.COMBAT_FUNDAMENTALS,
      title = "Check & The 3 Legal Escapes",
      subtitle = "When in Check, you MUST Capture the checker, Block the ray, or Move the King.",
      conceptTag = "Check Escape",
      objective = "Resolve any Check immediately using the Capture-Block-Move (CBM) priority checklist.",
      completionStandard = "Successfully execute all three escape types (Capture, Block, and King Escape).",
      notices = listOf(
        AviationNotice(NoticeSeverity.WARNING, "Ignoring Check is illegal. If ZERO legal moves resolve Check, the game ends in Checkmate."),
        AviationNotice(NoticeSeverity.NOTE, "Knight checks and Double Checks can NEVER be blocked. Against Double Check, ONLY moving the King is legal."),
      ),
      briefingParagraphs = listOf(
        "Check means your King is directly under attack. All other plans stop until the King is safe. There are strictly three legal methods to escape Check:",
        "1. CAPTURE the checking piece (often best—eliminates the threat permanently). 2. BLOCK the attack line with another piece (works only against sliding pieces: Rook, Bishop, Queen). 3. MOVE the King to a safe adjacent square.",
        "Always check Capture first, then Block, then King Move so you don't miss a free capture of the checking piece!"
      ),
      procedureSteps = listOf(
        "Identify the exact piece (or pieces) giving Check.",
        "Check Option 1 (CAPTURE): Can any friendly piece safely take the checker?",
        "Check Option 2 (BLOCK): If checked by a Rook, Bishop, or Queen, can a piece safely interpose?",
        "Check Option 3 (MOVE): Step the King to a square outside all enemy attack lines.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Reflexively moving the King when you could simply capture the checking piece for free.",
          consequence = "Gives up castling rights and misses free material.",
          correctiveAction = "Always test Capture and Block before moving the King.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Escape by Blocking the Ray",
          fen = "6k1/7r/6r1/8/R7/7K/8/8 w - - 0 1",
          recommendedMoveUci = "a4h4",
          argumentText = "White's King on h3 is checked by the h7 Rook, and the g6 Rook seals off the entire g-file! The King has zero safe squares—so White MUST slide Ra4 to h4 to block the check!",
          highlights = listOf(
            SquareHighlight(sq("h7"), ShadowColor.CRIMSON, "h7: Checking Rook"),
            SquareHighlight(sq("g6"), ShadowColor.CRIMSON, "g6: Cuts Off g-File"),
            SquareHighlight(sq("a4"), ShadowColor.SAPPHIRE, "a4: Rescuing Rook"),
            SquareHighlight(sq("h4"), ShadowColor.EMERALD, "h4: Only Legal Block!"),
          ),
          arrows = listOf(
            BoardArrow(sq("h7"), sq("h3"), ShadowColor.CRIMSON),
            BoardArrow(sq("a4"), sq("h4"), ShadowColor.EMERALD),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Escape by Capturing the Checker",
          fen = "6k1/8/5b2/8/8/4N3/KBn5/1R6 w - - 0 1",
          recommendedMoveUci = "e3c2",
          argumentText = "Black's Knight on c2 checks White's King on a2. Remember: Knight checks CANNOT be blocked! White's Knight on e3 captures the c2 Knight cleanly.",
          highlights = listOf(
            SquareHighlight(sq("c2"), ShadowColor.CRIMSON, "c2: Checking Knight"),
            SquareHighlight(sq("e3"), ShadowColor.SAPPHIRE, "e3: White Knight"),
            SquareHighlight(sq("a2"), ShadowColor.AMBER, "a2: White King"),
          ),
          arrows = listOf(BoardArrow(sq("e3"), sq("c2"), ShadowColor.EMERALD)),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "cf03_d1",
          prompt = "Your King on h3 cannot escape! Block the h7 Rook's check by sliding your Rook onto the h-file.",
          fen = "6k1/7r/6r1/8/R7/7K/8/8 w - - 0 1",
          acceptedMovesUci = setOf("a4h4"),
          hintText = "Move Ra4 horizontally to h4 to shield your King on h3.",
          hintHighlights = listOf(
            SquareHighlight(sq("a4"), ShadowColor.SAPPHIRE, "a4: White Rook"),
            SquareHighlight(sq("h4"), ShadowColor.EMERALD, "h4: Block Here"),
          ),
          hintArrows = listOf(BoardArrow(sq("a4"), sq("h4"), ShadowColor.EMERALD)),
          successExplanation = "Saved! Rh4 blocks the check and keeps your King alive.",
          wrongMoveGuidance = "Your King has no safe squares because of the g6 Rook. Slide Ra4 to h4 to block!",
        ),
        InteractiveDrill(
          id = "cf03_d2",
          prompt = "Capture the checking Knight! Find the piece that captures Black's Knight on c2.",
          fen = "6k1/8/5b2/8/8/4N3/KBn5/1R6 w - - 0 1",
          acceptedMovesUci = setOf("e3c2"),
          hintText = "Your Knight on e3 can jump in an L-shape straight onto c2!",
          hintHighlights = listOf(
            SquareHighlight(sq("e3"), ShadowColor.SAPPHIRE, "e3: Knight"),
            SquareHighlight(sq("c2"), ShadowColor.EMERALD, "c2: Capture Checker"),
          ),
          hintArrows = listOf(BoardArrow(sq("e3"), sq("c2"), ShadowColor.EMERALD)),
          successExplanation = "Direct elimination! Nxc2 removes the checking Knight and wins material.",
          wrongMoveGuidance = "Look for a friendly piece that attacks c2: jump your Knight from e3 to c2!",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game—practice clean check defense using Capture-Block-Move!",
      sparringElo = 650f,
      sparringTemp = 1.25f,
    ),

    // -------------------------------------------------------------------------
    // CF-04: CHECKMATE IN ONE (Classic Lichess Mating Nets)
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "cf_04_mate1",
      code = "CF-04",
      chapterNumber = 11,
      phase = CurriculumPhase.COMBAT_FUNDAMENTALS,
      title = "Checkmate in One (Finishing Patterns)",
      subtitle = "Back-Rank Mate, Queen + Bishop Kiss of Death, and Smothered Knight Mate.",
      conceptTag = "Checkmate Patterns",
      objective = "Recognize and deliver instant Mate-in-1 using coordinated attacking pieces.",
      completionStandard = "Deliver three distinct Checkmate-in-1 patterns accurately on the first attempt.",
      notices = listOf(
        AviationNotice(NoticeSeverity.NOTE, "Checkmate requires two simultaneous conditions: (1) The enemy King is in Check, AND (2) Zero legal moves can Capture, Block, or Escape."),
        AviationNotice(NoticeSeverity.WARNING, "Never let your Queen deliver check right next to the enemy King unless another friendly piece defends her!"),
      ),
      briefingParagraphs = listOf(
        "Checkmate is the ultimate objective of chess. Most beginner checkmates come from three recurring visual patterns that you can spot in one second once you memorize their shapes:",
        "1. The Queen + Defender 'Kiss of Death': Your Queen lands directly adjacent to the enemy King while protected by a Bishop, Knight, or Pawn—stealing every escape square.",
        "2. Back-Rank Checkmate: A Rook or Queen slides onto the 8th rank while the enemy King is trapped behind its own wall of unmoved pawns.",
        "3. Smothered Mate: A Knight checks a King completely walled in by its own friendly pieces."
      ),
      procedureSteps = listOf(
        "Locate the enemy King and note which adjacent squares are already blocked by its own pieces.",
        "Scan every legal Check you can give on this turn.",
        "For each Check, verify whether the enemy can Capture, Block, or Escape.",
        "If all three fail, execute the Checkmate move immediately!",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Giving random checks without verifying whether the checking piece is defended.",
          consequence = "The enemy King simply captures your checking Queen for free.",
          correctiveAction = "Confirm a defender guards your Queen's mating square before moving.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Queen + Bishop 'Kiss of Death'",
          fen = "3qk3/3ppp2/8/8/2B5/5Q2/8/6K1 w - - 0 1",
          recommendedMoveUci = "f3f7",
          argumentText = "White's Bishop on c4 defends f7. Moving Qf3 to f7 checks Black's King right in its face! Black cannot capture the Queen (guarded by c4) and has zero escape squares—Checkmate!",
          highlights = listOf(
            SquareHighlight(sq("f3"), ShadowColor.SAPPHIRE, "f3: Queen"),
            SquareHighlight(sq("c4"), ShadowColor.SAPPHIRE, "c4: Supporting Bishop"),
            SquareHighlight(sq("f7"), ShadowColor.EMERALD, "f7: Checkmate Square!"),
            SquareHighlight(sq("e8"), ShadowColor.CRIMSON, "e8: Trapped King"),
          ),
          arrows = listOf(
            BoardArrow(sq("f3"), sq("f7"), ShadowColor.EMERALD),
            BoardArrow(sq("c4"), sq("f7"), ShadowColor.SAPPHIRE, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Back-Rank Checkmate",
          fen = "6k1/5ppp/8/8/8/8/5PPP/4R1K1 w - - 0 1",
          recommendedMoveUci = "e1e8",
          argumentText = "Black's own pawns on f7, g7, h7 form a prison wall. Sliding Re1 straight to e8 delivers instant Back-Rank Checkmate!",
          highlights = listOf(
            SquareHighlight(sq("e1"), ShadowColor.SAPPHIRE, "e1: Rook"),
            SquareHighlight(sq("e8"), ShadowColor.EMERALD, "e8: Back-Rank Mate!"),
            SquareHighlight(sq("g8"), ShadowColor.CRIMSON, "g8: Trapped King"),
          ),
          arrows = listOf(
            BoardArrow(sq("e1"), sq("e8"), ShadowColor.EMERALD),
            BoardArrow(sq("e8"), sq("g8"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "cf04_d1",
          prompt = "Deliver Checkmate in 1! Use your Bishop on c4 to back up your Queen on f7.",
          fen = "3qk3/3ppp2/8/8/2B5/5Q2/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("f3f7"),
          hintText = "Capture the f7 pawn with your Queen (Qf3 to f7) while your c4 Bishop protects her.",
          hintHighlights = listOf(
            SquareHighlight(sq("f3"), ShadowColor.SAPPHIRE, "f3: Queen"),
            SquareHighlight(sq("f7"), ShadowColor.EMERALD, "f7: Checkmate!"),
          ),
          hintArrows = listOf(BoardArrow(sq("f3"), sq("f7"), ShadowColor.EMERALD)),
          successExplanation = "Checkmate! Qxf7# is defended by the c4 Bishop and leaves Black's King zero escape squares.",
          wrongMoveGuidance = "Look for a Queen move right next to Black's King that is protected by your c4 Bishop: Qf3 to f7!",
          requireCheckmate = true,
        ),
        InteractiveDrill(
          id = "cf04_d2",
          prompt = "Smothered Checkmate in 1! Black's King on h8 is trapped by its own Rook and pawns—leap in with your Knight!",
          fen = "6rk/6pp/7P/6N1/8/8/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("g5f7"),
          hintText = "Jump your Knight from g5 to f7—Black's King is completely smothered!",
          hintHighlights = listOf(
            SquareHighlight(sq("g5"), ShadowColor.SAPPHIRE, "g5: Knight"),
            SquareHighlight(sq("f7"), ShadowColor.EMERALD, "f7: Smothered Mate!"),
            SquareHighlight(sq("h8"), ShadowColor.CRIMSON, "h8: Trapped King"),
          ),
          hintArrows = listOf(BoardArrow(sq("g5"), sq("f7"), ShadowColor.EMERALD)),
          successExplanation = "Spectacular Smothered Mate! Nf7# proves why Knights are lethal—Black's own Rook and pawns suffocate the King!",
          wrongMoveGuidance = "Find the Knight jump from g5 that checks the h8 King: Ng5 to f7!",
          requireCheckmate = true,
        ),
        InteractiveDrill(
          id = "cf04_d3",
          prompt = "Back-Rank Checkmate in 1! Slide your Rook to the 8th rank to trap Black's King behind its own pawns.",
          fen = "6k1/5ppp/8/8/8/8/5PPP/4R1K1 w - - 0 1",
          acceptedMovesUci = setOf("e1e8"),
          hintText = "Slide your Rook straight up the open e-file to e8.",
          hintHighlights = listOf(
            SquareHighlight(sq("e1"), ShadowColor.SAPPHIRE, "e1: Rook"),
            SquareHighlight(sq("e8"), ShadowColor.EMERALD, "e8: Back-Rank Mate!"),
          ),
          hintArrows = listOf(BoardArrow(sq("e1"), sq("e8"), ShadowColor.EMERALD)),
          successExplanation = "Checkmate! Re8# wins instantly because Black's pawns block every escape square on the 7th rank.",
          wrongMoveGuidance = "Send your Rook from e1 all the way to the 8th rank (e8).",
          requireCheckmate = true,
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game—watch for Back-Rank and Queen+Bishop checkmate nets!",
      sparringElo = 650f,
      sparringTemp = 1.30f,
    ),

    // -------------------------------------------------------------------------
    // CF-05: SPECIAL RULES — CASTLING, EN PASSANT & STALEMATE
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "cf_05_special",
      code = "CF-05",
      chapterNumber = 12,
      phase = CurriculumPhase.COMBAT_FUNDAMENTALS,
      title = "Special Rules: Castling, En Passant & Stalemate",
      subtitle = "The 4 legal Castling requirements, En Passant capture, and avoiding Stalemate draws.",
      conceptTag = "Special Rules",
      objective = "Execute legal Castling and En Passant accurately, and prevent accidental Stalemate when winning.",
      completionStandard = "Perform Kingside Castling, execute an En Passant capture, and choose Checkmate over Stalemate.",
      notices = listOf(
        AviationNotice(NoticeSeverity.WARNING, "Stalemate is an immediate DRAW! When winning with a Queen, never leave the enemy King with zero legal moves while NOT in check."),
        AviationNotice(NoticeSeverity.CAUTION, "You CANNOT castle if: (1) King or Rook already moved, (2) pieces stand between them, (3) King is in check, or (4) King crosses or lands on an attacked square."),
        AviationNotice(NoticeSeverity.NOTE, "En Passant ('in passing') is legal ONLY on the very next turn immediately after an enemy pawn advances two squares beside your pawn."),
      ),
      briefingParagraphs = listOf(
        "Castling is the only move in chess that relocates two pieces at once: your King moves TWO squares toward a Rook, and that Rook hops directly over the King. Castling shelters your King behind a pawn fortress and activates your Rook.",
        "En Passant happens when an enemy pawn uses its 2-square opening dash to land right beside your pawn on the 5th rank (for White). On your immediate reply ONLY, you may capture it diagonally onto the square it skipped over.",
        "Stalemate occurs when the side to move is NOT in check yet has ZERO legal moves. Beginners frequently throw away completely won Queen endgames by accidentally stalemating the lone King."
      ),
      procedureSteps = listOf(
        "To Castle: Tap your King on e1 and tap g1 (kingside) or c1 (queenside) once the path is clear.",
        "To prevent Stalemate when ahead: Verify every non-checking move leaves the enemy King at least one legal square—or make EVERY move a Check!",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Moving the Queen to f7/g6 against a cornered King on h8 without checking it.",
          consequence = "Instant Stalemate—turns a guaranteed win into a 0.5-point draw!",
          correctiveAction = "Give Check or leave the opponent King a safe wiggle square until the final Checkmate.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Kingside Castling (O-O)",
          fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
          recommendedMoveUci = "e1g1",
          argumentText = "White's f1 Bishop and g1 Knight have cleared the corridor. Moving Ke1 to g1 castles Kingside—tucking the King behind f2-g2-h2 and launching the Rook onto f1!",
          highlights = listOf(
            SquareHighlight(sq("e1"), ShadowColor.SAPPHIRE, "e1: King"),
            SquareHighlight(sq("g1"), ShadowColor.EMERALD, "g1: Castled King"),
            SquareHighlight(sq("f1"), ShadowColor.EMERALD, "f1: Activated Rook"),
          ),
          arrows = listOf(
            BoardArrow(sq("e1"), sq("g1"), ShadowColor.EMERALD),
            BoardArrow(sq("h1"), sq("f1"), ShadowColor.SAPPHIRE, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Avoiding the Stalemate Trap",
          fen = "7k/5Q2/5K2/8/8/8/8/8 w - - 0 1",
          recommendedMoveUci = "f7g7",
          argumentText = "CRITICAL: Moving Kf6 to g6 here would be STALEMATE (Black's King on h8 has zero legal moves and is not in check!). Instead, play Qf7 to g7 for instant CHECKMATE!",
          highlights = listOf(
            SquareHighlight(sq("g6"), ShadowColor.CRIMSON, "g6: STALEMATE TRAP!"),
            SquareHighlight(sq("g7"), ShadowColor.EMERALD, "g7: CHECKMATE!"),
            SquareHighlight(sq("h8"), ShadowColor.AMBER, "h8: Cornered King"),
          ),
          arrows = listOf(
            BoardArrow(sq("f7"), sq("g7"), ShadowColor.EMERALD),
            BoardArrow(sq("f6"), sq("g6"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "cf05_d1",
          prompt = "Castle Kingside (O-O)! Move your King from e1 two squares right to g1.",
          fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
          acceptedMovesUci = setOf("e1g1"),
          hintText = "Tap the White King on e1, then tap g1—the h1 Rook automatically leaps to f1!",
          hintHighlights = listOf(
            SquareHighlight(sq("e1"), ShadowColor.SAPPHIRE, "e1: King"),
            SquareHighlight(sq("g1"), ShadowColor.EMERALD, "g1: Castle Here"),
          ),
          hintArrows = listOf(BoardArrow(sq("e1"), sq("g1"), ShadowColor.EMERALD)),
          successExplanation = "Castled! Your King is shielded behind three pawns and your Rook is ready for the center.",
          wrongMoveGuidance = "To castle kingside, move your King two squares right from e1 to g1.",
        ),
        InteractiveDrill(
          id = "cf05_d2",
          prompt = "Execute En Passant! Black just pushed d7-d5 beside your e5 pawn—capture it 'in passing' on d6!",
          fen = "6k1/8/8/3pP3/8/8/8/6K1 w - d6 0 1",
          acceptedMovesUci = setOf("e5d6"),
          hintText = "Move your e5 pawn diagonally up-left onto the empty d6 square to capture Black's d5 pawn!",
          hintHighlights = listOf(
            SquareHighlight(sq("e5"), ShadowColor.SAPPHIRE, "e5: Your Pawn"),
            SquareHighlight(sq("d5"), ShadowColor.CRIMSON, "d5: Captured Pawn"),
            SquareHighlight(sq("d6"), ShadowColor.EMERALD, "d6: En Passant Square"),
          ),
          hintArrows = listOf(BoardArrow(sq("e5"), sq("d6"), ShadowColor.EMERALD)),
          successExplanation = "En Passant executed! Your pawn lands on d6 and removes the d5 pawn that tried to slip past.",
          wrongMoveGuidance = "Move the e5 pawn diagonally onto the empty d6 square to capture the d5 pawn en passant.",
        ),
        InteractiveDrill(
          id = "cf05_d3",
          prompt = "Do NOT Stalemate! Deliver Checkmate in 1 instead of trapping Black's King without check.",
          fen = "7k/5Q2/5K2/8/8/8/8/8 w - - 0 1",
          acceptedMovesUci = setOf("f7g7"),
          hintText = "Move your Queen from f7 to g7 (protected by your f6 King) for clean Checkmate!",
          hintHighlights = listOf(
            SquareHighlight(sq("f7"), ShadowColor.SAPPHIRE, "f7: Queen"),
            SquareHighlight(sq("g7"), ShadowColor.EMERALD, "g7: Checkmate!"),
            SquareHighlight(sq("g6"), ShadowColor.CRIMSON, "g6: Avoid Stalemate!"),
          ),
          hintArrows = listOf(BoardArrow(sq("f7"), sq("g7"), ShadowColor.EMERALD)),
          successExplanation = "Clean finish! Qg7# delivers checkmate while your King on f6 shields the Queen.",
          wrongMoveGuidance = "Be careful not to cause Stalemate! Play Qf7 to g7 for instant checkmate.",
          requireCheckmate = true,
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game—castle within your first 8 moves!",
      sparringElo = 700f,
      sparringTemp = 1.20f,
    ),
  )
}
