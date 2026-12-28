package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.SquareUtil

internal object CurriculumPhase2Combat {
  private fun sq(alg: String) = SquareUtil.fromAlgebraic(alg)

  val LESSONS: List<CurriculumLesson> = listOf(
    // LESSON 8
    CurriculumLesson(
      id = "cf_01_values",
      code = "8",
      chapterNumber = 8,
      phase = CurriculumPhase.COMBAT_FUNDAMENTALS,
      title = "Smart Captures & Piece Values",
      subtitle = "Pawn=1, Knight=3, Bishop=3, Rook=5, Queen=9 — always win the trade math.",
      conceptTag = "Piece Values",
      goalSummary = "Compare piece points before every capture so your trades always put you ahead.",
      tips = listOf(
        LessonTip(TipKind.REMEMBER, "Point cheat sheet: Pawn = 1, Knight = 3, Bishop = 3, Rook = 5, Queen = 9, King = Priceless."),
        LessonTip(TipKind.WATCH_OUT, "Don't trade a bigger piece for a smaller defended piece—losing a 9-point Queen for a 5-point Rook puts you 4 points behind!"),
      ),
      explanationParagraphs = listOf(
        "Just because you CAN capture a piece doesn't always mean you SHOULD. Check the simple point math first.",
        "Taking an UNDEFENDED piece is pure free profit. Taking a DEFENDED piece is only good if your piece is worth LESS than or EQUAL to what you capture.",
        "When you can capture two different enemy pieces, check both and grab the biggest safe prize!"
      ),
      quickSteps = listOf(
        "Spot every enemy piece you can legally capture right now.",
        "Check if an enemy piece is guarding that square.",
        "If undefended, grab the highest-point target first.",
        "If defended, only capture if Target Points >= Your Piece Points.",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Taking a protected 1-point pawn with a 3-point Bishop or Knight.",
          whyItHurts = "You immediately lose 2 points of material for nothing.",
          doThisInstead = "Check that zero defenders protect the pawn before taking it.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Grab the Biggest Prize",
          fen = "6k1/8/2qrbnp1/3P4/8/8/8/6K1 w - - 0 1",
          recommendedMoveUci = "d5c6",
          argumentText = "Your d5 pawn can take Black's Queen on c6 (9 points) or Bishop on e6 (3 points). Always grab the Queen (+9 beats +3)!",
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
          stepTitle = "Step 2: Pick the Bigger Free Piece",
          fen = "6k1/8/4b3/1p6/6r1/8/4Q3/6K1 w - - 0 1",
          recommendedMoveUci = "e2g4",
          argumentText = "Your Queen on e2 attacks both Black's Bishop on e6 (+3) and Rook on g4 (+5). Neither is protected—grab the 5-point Rook on g4!",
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
          prompt = "Grab the biggest prize! Your d5 pawn attacks two pieces—take the highest-value one.",
          fen = "6k1/8/2qrbnp1/3P4/8/8/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("d5c6"),
          hintText = "Queen = 9 points, Bishop = 3 points. Capture the Queen on c6!",
          hintHighlights = listOf(
            SquareHighlight(sq("d5"), ShadowColor.SAPPHIRE, "d5: Pawn"),
            SquareHighlight(sq("c6"), ShadowColor.EMERALD, "c6: Queen (+9)"),
          ),
          hintArrows = listOf(BoardArrow(sq("d5"), sq("c6"), ShadowColor.EMERALD)),
          successExplanation = "Huge win! Taking a 9-point Queen with a 1-point pawn puts you way ahead.",
          wrongMoveGuidance = "Compare both targets: capture the 9-point Queen on c6 instead of the 3-point Bishop.",
        ),
        InteractiveDrill(
          id = "cf01_d2",
          prompt = "Skip the trap! Black's Rook on g4 is guarded by the f5 pawn, while the Bishop on e6 is totally FREE. Capture the free piece!",
          fen = "6k1/8/4b3/5p2/6r1/8/4Q3/7K w - - 0 1",
          acceptedMovesUci = setOf("e2e6"),
          hintText = "Taking g4 loses your 9-pt Queen to fxg4! Capture the undefended Bishop on e6 instead.",
          hintHighlights = listOf(
            SquareHighlight(sq("g4"), ShadowColor.CRIMSON, "g4: Guarded by f5!"),
            SquareHighlight(sq("f5"), ShadowColor.SAPPHIRE, "f5: Guard"),
            SquareHighlight(sq("e6"), ShadowColor.EMERALD, "e6: Free Bishop (+3)"),
          ),
          hintArrows = listOf(BoardArrow(sq("e2"), sq("e6"), ShadowColor.EMERALD)),
          successExplanation = "Smart math! Qxe6 wins +3 free points, whereas Qxg4 would lose your 9-point Queen for a 5-point Rook!",
          wrongMoveGuidance = "Check who guards g4—Black's f5 pawn protects it! Capture the free Bishop on e6 instead.",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game—only make trades that win or keep equal points!",
      sparringElo = 600f,
      sparringTemp = 1.35f,
    ),

    // LESSON 9
    CurriculumLesson(
      id = "cf_02_protection",
      code = "9",
      chapterNumber = 9,
      phase = CurriculumPhase.COMBAT_FUNDAMENTALS,
      title = "Defending & Counting Guards",
      subtitle = "Four easy ways to save an attacked piece: Capture, Move, Defend, or Block.",
      conceptTag = "Defense",
      goalSummary = "Notice opponent threats right away and pick the cleanest way to keep your pieces safe.",
      tips = listOf(
        LessonTip(TipKind.WATCH_OUT, "Every single turn, ask: 'What did my opponent's last move just attack?' before making your own plan."),
        LessonTip(TipKind.PRO_TIP, "Equal guards win! If your opponent attacks your piece once and you guard it once with an equal or smaller piece, you're safe."),
      ),
      explanationParagraphs = listOf(
        "Whenever your opponent threatens one of your pieces, you have four simple rescues: (1) Capture the attacker, (2) Move your piece to a safe square, (3) Guard it with another piece, or (4) Block the attack line.",
        "Always count Attackers vs. Defenders. If Black attacks your Knight twice and you only guard it once, Black wins your Knight!",
        "The coolest defense of all is one that guards your piece AND develops a new piece at the same time—like playing Nc3 to guard e4!"
      ),
      quickSteps = listOf(
        "Look at your opponent's last move and spot what it now attacks.",
        "Count Attackers vs. Defenders on any threatened piece.",
        "Pick the cleanest rescue: Take the attacker → Move safely → Add a guard → Block.",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Getting tunnel vision on your own attack and ignoring your opponent's threat.",
          whyItHurts = "Gives your opponent a free piece on the very next turn.",
          doThisInstead = "Answer your opponent's threat FIRST, then continue your own plan.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Defend & Develop at the Same Time",
          fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq - 1 2",
          recommendedMoveUci = "b8c6",
          argumentText = "White's Knight on f3 attacks Black's undefended e5 pawn. Black plays Nb8 to c6—defending e5 AND bringing a new Knight into the game in one move!",
          highlights = listOf(
            SquareHighlight(sq("f3"), ShadowColor.CRIMSON, "f3: Attacker"),
            SquareHighlight(sq("e5"), ShadowColor.AMBER, "e5: Needs a Guard"),
            SquareHighlight(sq("c6"), ShadowColor.EMERALD, "c6: Guards e5 + Develops!"),
          ),
          arrows = listOf(
            BoardArrow(sq("f3"), sq("e5"), ShadowColor.CRIMSON, dashed = true),
            BoardArrow(sq("b8"), sq("c6"), ShadowColor.EMERALD),
            BoardArrow(sq("c6"), sq("e5"), ShadowColor.SAPPHIRE, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Hopping to Safety",
          fen = "6k1/8/8/2b5/8/4N3/8/7K w - - 0 1",
          recommendedMoveUci = "e3c4",
          argumentText = "Black's Bishop on c5 attacks your undefended Knight on e3. Hopping Ne3 to c4 steps right off the diagonal onto a safe square.",
          highlights = listOf(
            SquareHighlight(sq("c5"), ShadowColor.CRIMSON, "c5: Attacking Bishop"),
            SquareHighlight(sq("e3"), ShadowColor.AMBER, "e3: In Danger"),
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
          prompt = "Black's Knight on f6 attacks your e4 pawn! Bring out your b1 Knight to c3 to guard e4 and develop a piece at once.",
          fen = "rnbqkb1r/pppp1ppp/5n2/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 2 3",
          acceptedMovesUci = setOf("b1c3"),
          hintText = "Jump your b1 Knight to c3 so it protects the e4 pawn.",
          hintHighlights = listOf(
            SquareHighlight(sq("f6"), ShadowColor.CRIMSON, "f6: Attacker"),
            SquareHighlight(sq("e4"), ShadowColor.AMBER, "e4: Needs Protection"),
            SquareHighlight(sq("c3"), ShadowColor.EMERALD, "c3: Defends e4!"),
          ),
          hintArrows = listOf(
            BoardArrow(sq("b1"), sq("c3"), ShadowColor.EMERALD),
            BoardArrow(sq("c3"), sq("e4"), ShadowColor.SAPPHIRE, dashed = true),
          ),
          successExplanation = "Two birds, one stone! Nc3 guards e4 AND brings a new Knight toward the center.",
          wrongMoveGuidance = "Protect your e4 pawn by jumping your b1 Knight to c3.",
        ),
        InteractiveDrill(
          id = "cf02_d2",
          prompt = "Black's Bishop on g4 attacks your 5-point Rook on d1! Slide your Rook sideways to safety.",
          fen = "6k1/5ppp/8/8/6b1/8/3Q1PPP/3R2K1 w - - 0 1",
          acceptedMovesUci = setOf("d1e1", "d1f1", "d1c1", "d1b1", "d1a1"),
          hintText = "Slide your Rook horizontally from d1 to e1 or c1—totally clear of Black's g4 Bishop!",
          hintHighlights = listOf(
            SquareHighlight(sq("g4"), ShadowColor.CRIMSON, "g4: Attacking Bishop"),
            SquareHighlight(sq("d1"), ShadowColor.AMBER, "d1: Threatened Rook"),
            SquareHighlight(sq("e1"), ShadowColor.EMERALD, "e1: Safe Square"),
          ),
          hintArrows = listOf(BoardArrow(sq("d1"), sq("e1"), ShadowColor.EMERALD)),
          successExplanation = "Nice save! Sliding your 5-point Rook off the diagonal protects it cleanly.",
          wrongMoveGuidance = "Your d1 Rook is under attack by Black's Bishop on g4. Slide it sideways to e1 or c1!",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game—keep zero undefended pieces on the board!",
      sparringElo = 650f,
      sparringTemp = 1.25f,
    ),

    // LESSON 10
    CurriculumLesson(
      id = "cf_03_check",
      code = "10",
      chapterNumber = 10,
      phase = CurriculumPhase.COMBAT_FUNDAMENTALS,
      title = "Check & The 3 Escapes",
      subtitle = "When in Check, remember CPR: Capture, Protect (Block), or Run (Move King).",
      conceptTag = "Escaping Check",
      goalSummary = "Escape any Check calmly by testing Capture first, Block second, and King Move third.",
      tips = listOf(
        LessonTip(TipKind.WATCH_OUT, "You MUST answer Check immediately. If zero moves save your King, it is Checkmate and the game ends."),
        LessonTip(TipKind.PRO_TIP, "Remember C-P-R: Capture the attacker, Protect by blocking, or Run with the King!"),
        LessonTip(TipKind.REMEMBER, "Knight checks can never be blocked—you must either capture the Knight or move your King."),
      ),
      explanationParagraphs = listOf(
        "Check means your King is directly under attack. Everything else waits until your King is out of danger. You have three legal ways out:",
        "1. Capture the checking piece (often best—you remove the threat and win material!). 2. Block the attack line with another piece (works against Rooks, Bishops, and Queens). 3. Run by stepping your King to a safe square.",
        "Always check Capture first! Many beginners move their King in a panic when they could have just taken the checking piece for free."
      ),
      quickSteps = listOf(
        "Spot which enemy piece is checking your King.",
        "Check CAPTURE: Can any of your pieces safely take the attacker?",
        "Check BLOCK: Can a piece step between the attacker and your King?",
        "Check RUN: Step your King to a square no enemy piece attacks.",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Automatically moving the King without checking if you can take the checking piece.",
          whyItHurts = "Loses your right to castle and passes up free material.",
          doThisInstead = "Always test Capture and Block before moving your King.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Rescue by Blocking",
          fen = "6k1/7r/6r1/8/R7/7K/8/8 w - - 0 1",
          recommendedMoveUci = "a4h4",
          argumentText = "Your King on h3 is checked by the h7 Rook, and the g6 Rook cuts off the whole g-file! The King has nowhere to run—so slide Ra4 to h4 to block the check!",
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
          stepTitle = "Step 2: Rescue by Capturing the Checker",
          fen = "6k1/8/5b2/8/8/4N3/KBn5/1R6 w - - 0 1",
          recommendedMoveUci = "e3c2",
          argumentText = "Black's Knight on c2 checks your King on a2. Remember, you can't block a Knight! Jump your e3 Knight onto c2 to capture the checker cleanly.",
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
          prompt = "Your King on h3 has nowhere to run! Slide your Rook across to block the h7 Rook's check.",
          fen = "6k1/7r/6r1/8/R7/7K/8/8 w - - 0 1",
          acceptedMovesUci = setOf("a4h4"),
          hintText = "Slide Ra4 horizontally to h4 to shield your King on h3.",
          hintHighlights = listOf(
            SquareHighlight(sq("a4"), ShadowColor.SAPPHIRE, "a4: White Rook"),
            SquareHighlight(sq("h4"), ShadowColor.EMERALD, "h4: Block Here"),
          ),
          hintArrows = listOf(BoardArrow(sq("a4"), sq("h4"), ShadowColor.EMERALD)),
          successExplanation = "Saved! Rh4 blocks the check and keeps you right in the game.",
          wrongMoveGuidance = "Your King can't escape because of the g6 Rook. Slide Ra4 to h4 to block!",
        ),
        InteractiveDrill(
          id = "cf03_d2",
          prompt = "Capture the checking Knight! Spot the piece that takes Black's Knight on c2.",
          fen = "6k1/8/5b2/8/8/4N3/KBn5/1R6 w - - 0 1",
          acceptedMovesUci = setOf("e3c2"),
          hintText = "Your Knight on e3 can hop in an L-shape right onto c2!",
          hintHighlights = listOf(
            SquareHighlight(sq("e3"), ShadowColor.SAPPHIRE, "e3: Knight"),
            SquareHighlight(sq("c2"), ShadowColor.EMERALD, "c2: Take the Checker"),
          ),
          hintArrows = listOf(BoardArrow(sq("e3"), sq("c2"), ShadowColor.EMERALD)),
          successExplanation = "Problem solved! Nxc2 captures the checking Knight and wins material.",
          wrongMoveGuidance = "Find the piece that attacks c2: jump your e3 Knight to c2!",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game—use Capture, Block, or Run whenever checked!",
      sparringElo = 650f,
      sparringTemp = 1.25f,
    ),

    // LESSON 11
    CurriculumLesson(
      id = "cf_04_mate1",
      code = "11",
      chapterNumber = 11,
      phase = CurriculumPhase.COMBAT_FUNDAMENTALS,
      title = "Checkmate in One!",
      subtitle = "Spot three favorite finishing patterns: Queen + Helper, Back-Rank, and Smothered Mate.",
      conceptTag = "Checkmate in 1",
      goalSummary = "Spot and deliver instant 1-move checkmates using teamwork between your pieces.",
      tips = listOf(
        LessonTip(TipKind.REMEMBER, "Checkmate = the enemy King is in Check AND has zero ways to Capture, Block, or Escape."),
        LessonTip(TipKind.WATCH_OUT, "Never put your Queen right next to the enemy King unless another piece protects her—otherwise the King will just eat her!"),
      ),
      explanationParagraphs = listOf(
        "Checkmate is how you win! Most beginner checkmates follow three super recognizable shapes:",
        "1. Queen + Helper ('Kiss of Death'): Your Queen lands right next to the enemy King while a Bishop, Knight, or Pawn backs her up—taking away every escape square.",
        "2. Back-Rank Checkmate: A Rook or Queen slides onto the 8th rank while the enemy King is walled in behind its own pawns.",
        "3. Smothered Mate: A Knight checks a King that is completely boxed in by its own friendly pieces!"
      ),
      quickSteps = listOf(
        "Look at the enemy King and see which squares are blocked by its own pieces.",
        "Test every Check you can give on this turn.",
        "Ask: Can they Capture, Block, or Run? If not—play it and win!",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Checking right next to the enemy King with an unprotected Queen.",
          whyItHurts = "The enemy King simply captures your Queen for free.",
          doThisInstead = "Verify a friendly piece defends the square before landing your Queen there.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Queen + Bishop Teamwork",
          fen = "3qk3/3ppp2/8/8/2B5/5Q2/8/6K1 w - - 0 1",
          recommendedMoveUci = "f3f7",
          argumentText = "Your c4 Bishop backs up f7. Landing Qf3 on f7 puts Black's King in check right in its face—Black can't take your Queen and has nowhere to go. Checkmate!",
          highlights = listOf(
            SquareHighlight(sq("f3"), ShadowColor.SAPPHIRE, "f3: Queen"),
            SquareHighlight(sq("c4"), ShadowColor.SAPPHIRE, "c4: Helper Bishop"),
            SquareHighlight(sq("f7"), ShadowColor.EMERALD, "f7: Checkmate!"),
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
          argumentText = "Black's own pawns on f7, g7, and h7 trap their King on the back row! Slide Re1 straight to e8 for instant Checkmate!",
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
          prompt = "Checkmate in 1! Team up your Queen with your c4 Bishop to deliver the winning blow.",
          fen = "3qk3/3ppp2/8/8/2B5/5Q2/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("f3f7"),
          hintText = "Capture the f7 pawn with your Queen (Qf3 to f7) while your c4 Bishop protects her.",
          hintHighlights = listOf(
            SquareHighlight(sq("f3"), ShadowColor.SAPPHIRE, "f3: Queen"),
            SquareHighlight(sq("f7"), ShadowColor.EMERALD, "f7: Checkmate!"),
          ),
          hintArrows = listOf(BoardArrow(sq("f3"), sq("f7"), ShadowColor.EMERALD)),
          successExplanation = "Checkmate! Qxf7# is backed up by the c4 Bishop and leaves zero escape squares.",
          wrongMoveGuidance = "Find the Queen capture right next to Black's King backed up by your c4 Bishop: Qf3 to f7!",
          requireCheckmate = true,
        ),
        InteractiveDrill(
          id = "cf04_d2",
          prompt = "Smothered Checkmate in 1! Black's King on h8 is boxed in by its own pieces—leap in with your Knight!",
          fen = "6rk/6pp/7P/6N1/8/8/8/6K1 w - - 0 1",
          acceptedMovesUci = setOf("g5f7"),
          hintText = "Jump your Knight from g5 to f7—Black's King is completely trapped!",
          hintHighlights = listOf(
            SquareHighlight(sq("g5"), ShadowColor.SAPPHIRE, "g5: Knight"),
            SquareHighlight(sq("f7"), ShadowColor.EMERALD, "f7: Smothered Mate!"),
            SquareHighlight(sq("h8"), ShadowColor.CRIMSON, "h8: Trapped King"),
          ),
          hintArrows = listOf(BoardArrow(sq("g5"), sq("f7"), ShadowColor.EMERALD)),
          successExplanation = "What a finish! Nf7# is a classic Smothered Mate—Black's own Rook and pawns block every escape!",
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
          successExplanation = "Checkmate! Re8# wins on the spot because Black's own pawns wall off the 7th rank.",
          wrongMoveGuidance = "Slide your Rook from e1 all the way up to e8.",
          requireCheckmate = true,
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game—keep your eyes peeled for Back-Rank and Queen+Bishop mates!",
      sparringElo = 650f,
      sparringTemp = 1.30f,
    ),

    // LESSON 12
    CurriculumLesson(
      id = "cf_05_special",
      code = "12",
      chapterNumber = 12,
      phase = CurriculumPhase.COMBAT_FUNDAMENTALS,
      title = "Castling, En Passant & Stalemate",
      subtitle = "The three special chess rules every player needs—and how not to draw a won game!",
      conceptTag = "Special Rules",
      goalSummary = "Castle smoothly, spot En Passant captures, and finish won games without accidental Stalemate.",
      tips = listOf(
        LessonTip(TipKind.WATCH_OUT, "Stalemate is an instant DRAW! When you're ahead with a Queen, never leave the enemy King with zero moves while NOT in check."),
        LessonTip(TipKind.REMEMBER, "To Castle: King and Rook haven't moved yet, squares between are empty, and the King isn't in check or crossing check."),
        LessonTip(TipKind.PRO_TIP, "En Passant ('in passing') only works on the very next turn right after an enemy pawn jumps two squares past your pawn."),
      ),
      explanationParagraphs = listOf(
        "Castling is your favorite two-for-one move: your King steps TWO squares toward a Rook, and that Rook jumps right over to protect it. It keeps your King cozy and wakes up your Rook!",
        "En Passant happens when an enemy pawn uses its 2-square opening dash to land right beside your pawn. On your very next move only, you can capture it diagonally onto the square it skipped.",
        "Stalemate is a sneaky draw: the opponent is NOT in check, yet has ZERO legal moves. Always give check—or leave their King a safe square—until the final checkmate!"
      ),
      quickSteps = listOf(
        "To Castle: Tap your King on e1, then tap g1 (kingside) or c1 (queenside).",
        "To avoid Stalemate when way ahead: Either make every move a Check, or leave the enemy King at least one legal square.",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Boxing a lone King in the corner without giving check.",
          whyItHurts = "Turns an easy victory into a frustrating draw (Stalemate).",
          doThisInstead = "Check that the opponent still has a legal move—or deliver Check!",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Kingside Castling (O-O)",
          fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
          recommendedMoveUci = "e1g1",
          argumentText = "The road between e1 and h1 is wide open! Moving Ke1 to g1 tucks your King safely behind three pawns and jumps your Rook straight into the action on f1.",
          highlights = listOf(
            SquareHighlight(sq("e1"), ShadowColor.SAPPHIRE, "e1: King"),
            SquareHighlight(sq("g1"), ShadowColor.EMERALD, "g1: Safe Castled King"),
            SquareHighlight(sq("f1"), ShadowColor.EMERALD, "f1: Active Rook"),
          ),
          arrows = listOf(
            BoardArrow(sq("e1"), sq("g1"), ShadowColor.EMERALD),
            BoardArrow(sq("h1"), sq("f1"), ShadowColor.SAPPHIRE, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Dodging the Stalemate Trap",
          fen = "7k/5Q2/5K2/8/8/8/8/8 w - - 0 1",
          recommendedMoveUci = "f7g7",
          argumentText = "Watch closely! Moving Kf6 to g6 would cause STALEMATE (Black's King on h8 has zero moves and isn't in check). Play Qf7 to g7 instead for instant CHECKMATE!",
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
          prompt = "Castle Kingside! Move your King from e1 two squares right to g1.",
          fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
          acceptedMovesUci = setOf("e1g1"),
          hintText = "Tap your King on e1, then tap g1—your h1 Rook hops to f1 automatically!",
          hintHighlights = listOf(
            SquareHighlight(sq("e1"), ShadowColor.SAPPHIRE, "e1: King"),
            SquareHighlight(sq("g1"), ShadowColor.EMERALD, "g1: Castle Here"),
          ),
          hintArrows = listOf(BoardArrow(sq("e1"), sq("g1"), ShadowColor.EMERALD)),
          successExplanation = "Castled! Your King is safe behind three pawns and your Rook is ready to join the fight.",
          wrongMoveGuidance = "To castle kingside, move your King two squares right from e1 to g1.",
        ),
        InteractiveDrill(
          id = "cf05_d2",
          prompt = "Try En Passant! Black just dashed d7-d5 right past your e5 pawn—capture it 'in passing' on d6!",
          fen = "6k1/8/8/3pP3/8/8/8/6K1 w - d6 0 1",
          acceptedMovesUci = setOf("e5d6"),
          hintText = "Move your e5 pawn diagonally up-left onto the empty d6 square to scoop up Black's d5 pawn!",
          hintHighlights = listOf(
            SquareHighlight(sq("e5"), ShadowColor.SAPPHIRE, "e5: Your Pawn"),
            SquareHighlight(sq("d5"), ShadowColor.CRIMSON, "d5: Captured Pawn"),
            SquareHighlight(sq("d6"), ShadowColor.EMERALD, "d6: En Passant Square"),
          ),
          hintArrows = listOf(BoardArrow(sq("e5"), sq("d6"), ShadowColor.EMERALD)),
          successExplanation = "En Passant nailed! Your pawn lands on d6 and removes the d5 pawn that tried to sneak by.",
          wrongMoveGuidance = "Move your e5 pawn diagonally onto the empty d6 square to capture en passant.",
        ),
        InteractiveDrill(
          id = "cf05_d3",
          prompt = "Don't Stalemate! Deliver Checkmate in 1 instead of trapping Black's King without check.",
          fen = "7k/5Q2/5K2/8/8/8/8/8 w - - 0 1",
          acceptedMovesUci = setOf("f7g7"),
          hintText = "Move your Queen from f7 to g7 (guarded by your f6 King) for clean Checkmate!",
          hintHighlights = listOf(
            SquareHighlight(sq("f7"), ShadowColor.SAPPHIRE, "f7: Queen"),
            SquareHighlight(sq("g7"), ShadowColor.EMERALD, "g7: Checkmate!"),
            SquareHighlight(sq("g6"), ShadowColor.CRIMSON, "g6: Avoid Stalemate!"),
          ),
          hintArrows = listOf(BoardArrow(sq("f7"), sq("g7"), ShadowColor.EMERALD)),
          successExplanation = "Clean finish! Qg7# delivers checkmate while your King on f6 shields the Queen.",
          wrongMoveGuidance = "Careful not to cause Stalemate! Play Qf7 to g7 for instant checkmate.",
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
