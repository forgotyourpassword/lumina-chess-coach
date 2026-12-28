package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.SquareUtil

internal object CurriculumPhase3Strategy {
  private fun sq(alg: String) = SquareUtil.fromAlgebraic(alg)

  val LESSONS: List<CurriculumLesson> = listOf(
    // -------------------------------------------------------------------------
    // BS-01: THE GOLDEN OPENING PREFLIGHT
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "bs_01_opening_preflight",
      code = "BS-01",
      chapterNumber = 13,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "The Golden Opening Preflight",
      subtitle = "Beat beginners in the first 10 moves using 4 repeatable opening rules—zero memorization.",
      conceptTag = "Opening Strategy",
      objective = "Complete full opening development by Move 10: Center Pawn, Knights, Bishops, Castle, Connected Rooks.",
      completionStandard = "Execute the Golden Opening sequence across visual proofs and two opening-decision drills.",
      notices = listOf(
        AviationNotice(NoticeSeverity.CAUTION, "Do not move the same piece twice in the first 8 moves unless it is under direct attack."),
        AviationNotice(NoticeSeverity.CAUTION, "Do not bring your Queen out early. Develop Knights before Bishops so your Bishops stay flexible."),
        AviationNotice(NoticeSeverity.NOTE, "You win most beginner games simply by getting ALL your pieces into play while your opponent still has pieces asleep on the back rank."),
      ),
      briefingParagraphs = listOf(
        "Beginners lose opening games because they push random side pawns (a3, h3, a6, h6) or chase one piece around the board. Meanwhile, a disciplined player activates their entire army and overwhelms the opponent.",
        "Follow the exact 4-Item Opening Preflight Checklist every game as White or Black: (1) Claim the Center with e4 or d4, (2) Develop BOTH Knights and BOTH Bishops toward the center, (3) Castle your King to safety before Move 8, and (4) Move your Queen 1–2 squares forward to 'Connect your Rooks' so they protect each other.",
        "Once your Rooks are connected and your King is castled, your Opening is complete—and you will enter almost every beginner middlegame with a massive lead."
      ),
      procedureSteps = listOf(
        "Move 1: Push a central pawn two squares (1. e4 or 1. d4).",
        "Moves 2–4: Develop Knights (Nf3, Nc3) and Bishops (Bc4, Bf4) toward central squares.",
        "Moves 4–7: Castle Kingside (O-O) immediately once the f1/g1 corridor is clear.",
        "Moves 7–10: Develop your remaining Bishop and lift the Queen (Qe2 or Qd2) to connect both Rooks.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Pushing edge pawns (h3, a3) instead of developing Knights and Bishops.",
          consequence = "Wastes critical turns ('tempi') while your opponent controls the center.",
          correctiveAction = "Deploy a new piece every turn until all four minor pieces are active.",
        ),
        CommonErrorEntry(
          error = "Leaving the King stranded on e1/e8 in the center.",
          consequence = "Opening central files allows enemy Rooks and Queens to attack your King directly.",
          correctiveAction = "Castle as soon as f1 and g1 are clear.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Center + Knight Attack (1.e4 e5 2.Nf3)",
          fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq - 1 2",
          argumentText = "White claimed e4 and developed Nf3—immediately attacking Black's e5 pawn while clearing g1. Every move serves multiple purposes.",
          highlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.EMERALD, "e4: Center Anchor"),
            SquareHighlight(sq("f3"), ShadowColor.EMERALD, "f3: Active Knight"),
            SquareHighlight(sq("e5"), ShadowColor.AMBER, "e5: Under Pressure"),
          ),
          arrows = listOf(BoardArrow(sq("f3"), sq("e5"), ShadowColor.AMBER, dashed = true)),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Italian Bishop Aimed at f7 (3.Bc4)",
          fen = "r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R b KQkq - 3 3",
          argumentText = "Bc4 develops a second minor piece, controls d5, targets Black's weakest starting square (f7), and clears the entire path between e1 and h1 for Castling!",
          highlights = listOf(
            SquareHighlight(sq("c4"), ShadowColor.EMERALD, "c4: Active Bishop"),
            SquareHighlight(sq("f7"), ShadowColor.CRIMSON, "f7: Weak Square"),
            SquareHighlight(sq("g1"), ShadowColor.SAPPHIRE, "g1: Ready to Castle"),
          ),
          arrows = listOf(
            BoardArrow(sq("c4"), sq("f7"), ShadowColor.CRIMSON, dashed = true),
            BoardArrow(sq("e1"), sq("g1"), ShadowColor.SAPPHIRE, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 3: Castle Early & Complete Preflight (4.O-O)",
          fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQ1RK1 b kq - 5 4",
          argumentText = "By Move 4, White has claimed the Center, developed two pieces, sheltered the King on g1, and activated the Rook on f1. Next: push d3, develop Nc3 and Bg5/Be3, and connect the Rooks!",
          highlights = listOf(
            SquareHighlight(sq("g1"), ShadowColor.EMERALD, "g1: Sheltered King"),
            SquareHighlight(sq("f1"), ShadowColor.EMERALD, "f1: Active Rook"),
            SquareHighlight(sq("c4"), ShadowColor.SAPPHIRE, "c4: Active Bishop"),
            SquareHighlight(sq("f3"), ShadowColor.SAPPHIRE, "f3: Active Knight"),
          ),
          arrows = listOf(
            BoardArrow(sq("b1"), sq("c3"), ShadowColor.AMBER, dashed = true),
            BoardArrow(sq("d2"), sq("d3"), ShadowColor.AMBER, dashed = true),
          ),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "bs01_d1",
          prompt = "Apply Opening Preflight! Black just played a passive edge move (a6?). Don't waste time—develop your light-squared Bishop to its strongest active square (c4)!",
          fen = "r1bqkbnr/1ppp1ppp/p1n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 0 4",
          acceptedMovesUci = setOf("f1c4", "d2d4", "b1c3"),
          hintText = "Develop your f1 Bishop to c4 (targeting f7 and preparing to castle) or strike the center with d4!",
          hintHighlights = listOf(
            SquareHighlight(sq("f1"), ShadowColor.SAPPHIRE, "f1: Bishop"),
            SquareHighlight(sq("c4"), ShadowColor.EMERALD, "c4: Ideal Development"),
          ),
          hintArrows = listOf(BoardArrow(sq("f1"), sq("c4"), ShadowColor.EMERALD)),
          successExplanation = "Textbook opening discipline! You keep deploying active pieces while your opponent wastes moves on the edge.",
          wrongMoveGuidance = "Follow the Opening Preflight: develop your f1 Bishop to c4 (or b1 Knight to c3 / d2-d4).",
        ),
        InteractiveDrill(
          id = "bs01_d2",
          prompt = "Finish your King safety checklist! Both your f1 Bishop and g1 Knight are developed—shelter your King right now.",
          fen = "r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
          acceptedMovesUci = setOf("e1g1"),
          hintText = "Castle Kingside by moving your King from e1 to g1!",
          hintHighlights = listOf(
            SquareHighlight(sq("e1"), ShadowColor.SAPPHIRE, "e1: King"),
            SquareHighlight(sq("g1"), ShadowColor.EMERALD, "g1: Castle Kingside"),
          ),
          hintArrows = listOf(BoardArrow(sq("e1"), sq("g1"), ShadowColor.EMERALD)),
          successExplanation = "King secured! Castling early protects your King AND prepares Re1 to pressure Black's uncastled King in the center.",
          wrongMoveGuidance = "Complete step 3 of the Opening Preflight: Castle Kingside (Ke1 to g1)!",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Complete all 4 Opening Preflight steps within your first 10 moves against Maia (~800)!",
      sparringElo = 800f,
      sparringTemp = 1.00f,
    ),

    // -------------------------------------------------------------------------
    // BS-02: DEFEATING BEGINNER TRAPS (REFUTING SCHOLAR'S MATE)
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "bs_02_refute_traps",
      code = "BS-02",
      chapterNumber = 14,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "Crushing Beginner Traps (Scholar's Mate)",
      subtitle = "Exact move-by-move defense against early Queen attacks (2.Qh5 / 3.Bc4) that gives YOU the win.",
      conceptTag = "Anti-Trap Defense",
      objective = "Neutralize Scholar's Mate (Qh5 + Bc4) calmly while developing Knights and harassing the exposed Queen.",
      completionStandard = "Execute all three defensive counter-moves against White's early Queen attack without losing a pawn.",
      notices = listOf(
        AviationNotice(NoticeSeverity.WARNING, "After 1.e4 e5 2.Qh5, NEVER push 2...g6 immediately! White plays 3.Qxe5+ forking your King and h8 Rook!"),
        AviationNotice(NoticeSeverity.NOTE, "Defend e5 FIRST with 2...Nc6. Only AFTER e5 is guarded should you kick the Queen with 3...g6."),
      ),
      briefingParagraphs = listOf(
        "Nearly every beginner encounters 'Scholar's Mate' (1.e4 e5 2.Qh5 3.Bc4 4.Qxf7#). Beginners panic and blunder either their e5 pawn, their h8 Rook, or immediate checkmate on f7.",
        "When you know the exact 3-move aviation emergency procedure, early Queen attacks become a GIFT: you stop checkmate cleanly AND chase White's Queen around the board while developing your own pieces for free!",
        "Memorize the exact order: Step 1: 2...Nc6 (protects e5!). Step 2: After 3.Bc4, play 3...g6! (blocks mate on f7 AND attacks the Queen!). Step 3: After 4.Qf3, play 4...Nf6! (blocks f7 permanently AND develops your Knight!)."
      ),
      procedureSteps = listOf(
        "Against 2.Qh5: Play 2...Nc6 immediately to defend the e5 pawn.",
        "Against 3.Bc4 (threatening Qxf7#): Play 3...g6 to block the 5th rank and kick the Queen.",
        "Against 4.Qf3 (renewing Qxf7#): Play 4...Nf6 to seal the f-file and develop a second Knight.",
        "Follow up with Bg7 and O-O—you now hold a crushing lead in development!",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Playing 2...g6 on move 2 before defending the e5 pawn.",
          consequence = "White plays 3.Qxe5+, checking your King AND capturing your Rook on h8 next turn!",
          correctiveAction = "ALWAYS play 2...Nc6 FIRST so e5 is rock-solid.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: White Launches 2.Qh5 — Defend e5 First!",
          fen = "rnbqkbnr/pppp1ppp/8/4p2Q/4P3/8/PPPP1PPP/RNB1KBNR b KQkq - 1 2",
          recommendedMoveUci = "b8c6",
          argumentText = "White's Queen attacks e5 (and eyes f7). Do NOT play g6 yet—that hangs e5 with a fork on your h8 Rook! Play 2...Nc6 to defend e5 and develop a Knight.",
          highlights = listOf(
            SquareHighlight(sq("h5"), ShadowColor.CRIMSON, "h5: Early Queen"),
            SquareHighlight(sq("e5"), ShadowColor.AMBER, "e5: Must Defend First!"),
            SquareHighlight(sq("c6"), ShadowColor.EMERALD, "c6: Play Nc6!"),
          ),
          arrows = listOf(
            BoardArrow(sq("h5"), sq("e5"), ShadowColor.CRIMSON, dashed = true),
            BoardArrow(sq("b8"), sq("c6"), ShadowColor.EMERALD),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: White Aims 3.Bc4 at f7 — Kick the Queen with g6!",
          fen = "r1bqkbnr/pppp1ppp/2n5/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 3 3",
          recommendedMoveUci = "g7g6",
          argumentText = "ALERT: White threatens Qxf7# Checkmate! Now that e5 is protected by Nc6, push 3...g6! This cuts off White's Queen from f7 AND forces her to flee.",
          highlights = listOf(
            SquareHighlight(sq("f7"), ShadowColor.CRIMSON, "f7: Mate Threat!"),
            SquareHighlight(sq("g6"), ShadowColor.EMERALD, "g6: Blocks Mate + Kicks Q"),
            SquareHighlight(sq("h5"), ShadowColor.AMBER, "h5: Queen Forced Back"),
          ),
          arrows = listOf(
            BoardArrow(sq("g7"), sq("g6"), ShadowColor.EMERALD),
            BoardArrow(sq("g6"), sq("h5"), ShadowColor.AMBER, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 3: White Tries 4.Qf3 — Seal f7 Forever with Nf6!",
          fen = "r1bqkbnr/pppp1p1p/2n3p1/4p3/2B1P3/5Q2/PPPP1PPP/RNB1K1NR b KQkq - 1 4",
          recommendedMoveUci = "g8f6",
          argumentText = "White retreats to f3, renewing Qxf7#. Simply develop 4...Nf6! Your Knight slams the door on f7, develops toward the center, and leaves White's Queen awkwardly blocking White's own g1 Knight!",
          highlights = listOf(
            SquareHighlight(sq("f3"), ShadowColor.CRIMSON, "f3: Renewed Threat"),
            SquareHighlight(sq("f6"), ShadowColor.EMERALD, "f6: Play Nf6! Blocks f7"),
            SquareHighlight(sq("f7"), ShadowColor.SAPPHIRE, "f7: Now Completely Safe"),
          ),
          arrows = listOf(BoardArrow(sq("g8"), sq("f6"), ShadowColor.EMERALD)),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "bs02_d1",
          prompt = "You are Black! White just played 2.Qh5 attacking e5. Make the ONLY move that protects e5 and develops a piece (avoid the g6 trap!).",
          fen = "rnbqkbnr/pppp1ppp/8/4p2Q/4P3/8/PPPP1PPP/RNB1KBNR b KQkq - 1 2",
          acceptedMovesUci = setOf("b8c6"),
          hintText = "Develop your b8 Knight to c6 to defend e5 BEFORE kicking the Queen!",
          hintHighlights = listOf(
            SquareHighlight(sq("b8"), ShadowColor.SAPPHIRE, "b8: Knight"),
            SquareHighlight(sq("c6"), ShadowColor.EMERALD, "c6: Defends e5"),
          ),
          hintArrows = listOf(BoardArrow(sq("b8"), sq("c6"), ShadowColor.EMERALD)),
          successExplanation = "Ice-cold defense! Nc6 guards e5 cleanly so White has zero fork on e5/h8.",
          wrongMoveGuidance = "Remember the WARNING: never play g6 before defending e5! Move Nb8 to c6.",
        ),
        InteractiveDrill(
          id = "bs02_d2",
          prompt = "White played 3.Bc4 threatening Qxf7# Checkmate! Now that e5 is protected by c6, push the pawn that blocks mate AND attacks White's Queen.",
          fen = "r1bqkbnr/pppp1ppp/2n5/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 3 3",
          acceptedMovesUci = setOf("g7g6"),
          hintText = "Push your g7 pawn one square to g6!",
          hintHighlights = listOf(
            SquareHighlight(sq("g7"), ShadowColor.SAPPHIRE, "g7: Pawn"),
            SquareHighlight(sq("g6"), ShadowColor.EMERALD, "g6: Blocks Mate & Attacks Q"),
          ),
          hintArrows = listOf(BoardArrow(sq("g7"), sq("g6"), ShadowColor.EMERALD)),
          successExplanation = "Trap neutralized! g6 blocks the Queen's path to f7 and forces White's Queen to retreat.",
          wrongMoveGuidance = "Push g7 to g6! That stops Qxf7# and chases White's Queen off h5.",
        ),
        InteractiveDrill(
          id = "bs02_d3",
          prompt = "White retreated 4.Qf3, threatening Qxf7# again! Develop your g8 Knight to slam the door on f7 permanently.",
          fen = "r1bqkbnr/pppp1p1p/2n3p1/4p3/2B1P3/5Q2/PPPP1PPP/RNB1K1NR b KQkq - 1 4",
          acceptedMovesUci = setOf("g8f6"),
          hintText = "Jump your g8 Knight to f6 to block the f-file!",
          hintHighlights = listOf(
            SquareHighlight(sq("g8"), ShadowColor.SAPPHIRE, "g8: Knight"),
            SquareHighlight(sq("f6"), ShadowColor.EMERALD, "f6: Seals f-File!"),
          ),
          hintArrows = listOf(BoardArrow(sq("g8"), sq("f6"), ShadowColor.EMERALD)),
          successExplanation = "Scholar's Mate completely refuted! You have two developed Knights, Bg7 coming next, and White's Queen is in the way of their own pieces!",
          wrongMoveGuidance = "Jump Ng8 to f6 to block White's Queen from reaching f7.",
        ),
      ),
      realGameFen = "r1bqk2r/pppp1pbp/2n2np1/4p3/2B1P3/5Q2/PPPP1PPP/RNB1K1NR w KQkq - 4 5",
      realGameGoal = "Play from a realistic anti-trap middlegame against Maia (~850)!",
      sparringElo = 850f,
      sparringTemp = 0.95f,
    ),

    // -------------------------------------------------------------------------
    // BS-03: THE 4-STEP PRE-MOVE SAFETY CHECKLIST (LPDO & CCA)
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "bs_03_cca_checklist",
      code = "BS-03",
      chapterNumber = 15,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "The 4-Step Pre-Move Checklist (LPDO & CCA)",
      subtitle = "The exact routine that eliminates 80% of beginner blunders and spots free enemy pieces.",
      conceptTag = "CCA Checklist",
      objective = "Run the 4-Step Pre-Move Checklist (Opponent Threat → Checks → Captures → Blunder Check) on every turn.",
      completionStandard = "Spot an opponent's undefended piece and avoid a subtle self-blunder in two practice checks.",
      notices = listOf(
        AviationNotice(NoticeSeverity.NOTE, "LPDO = 'Loose Pieces Drop Off.' Every undefended piece on the board is a ticking tactical bomb."),
        AviationNotice(NoticeSeverity.WARNING, "Perform a 3-second Blunder Check BEFORE releasing any piece: 'Does my move leave this piece—or another piece it used to guard—undefended?'"),
      ),
      briefingParagraphs = listOf(
        "Grandmaster John Nunn coined the golden rule of beginner chess: 'LPDO — Loose Pieces Drop Off.' Below 1200 Elo, almost every game is decided by one player missing a free capture or leaving a piece undefended.",
        "Pilots don't rely on memory before takeoff—they run a short, identical checklist every time. Chess works identically. Running the 4-Step CCA Checklist takes 5 seconds and instantly raises your playing strength by 200–300 Elo.",
        "Step 1 scans what your OPPONENT just threatened. Steps 2 & 3 scan your own forcing moves (Checks, Captures, Attacks). Step 4 verifies your chosen move hangs NOTHING."
      ),
      procedureSteps = listOf(
        "1. OPPONENT SCAN: Ask 'What does my opponent's last move attack or threaten?'",
        "2. CHECKS: Scan every legal Check available to you (even surprising ones).",
        "3. CAPTURES & ATTACKS: Scan every capture and undefended enemy piece (LPDO!).",
        "4. 3-SECOND BLUNDER CHECK: Confirm your destination square is safe AND you did not leave another piece unguarded.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Moving a piece that was the sole defender of another valuable piece.",
          consequence = "Opponent immediately captures the newly unguarded piece.",
          correctiveAction = "Before moving piece A, glance at what piece A currently protects.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Verify Defenders Before Capturing",
          fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQ1RK1 w kq - 5 5",
          argumentText = "Run the defender count on e5 before touching your Knight. Black's Knight on c6 defends e5—taking with Nxe5 loses your 3-point Knight for a 1-point pawn.",
          highlights = listOf(
            SquareHighlight(sq("e5"), ShadowColor.AMBER, "e5: Defended by c6"),
            SquareHighlight(sq("c6"), ShadowColor.SAPPHIRE, "c6: Defender (1 vs 1)"),
          ),
          arrows = listOf(BoardArrow(sq("c6"), sq("e5"), ShadowColor.SAPPHIRE, dashed = true)),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Punishing a True Unprotected Piece",
          fen = "r1bqk2r/pppp1ppp/5n2/2b1p3/2B1P3/2N2N2/PPPP1PPP/R1BQ1RK1 w kq - 0 6",
          recommendedMoveUci = "f3e5",
          argumentText = "Now Black's c6 Knight is gone—ZERO pieces defend e5! Running Step 3 (Captures) spots the loose e5 pawn immediately: Nxe5 wins a free central pawn AND threatens Nxf7!",
          highlights = listOf(
            SquareHighlight(sq("f3"), ShadowColor.SAPPHIRE, "f3: White Knight"),
            SquareHighlight(sq("e5"), ShadowColor.EMERALD, "e5: Loose Pawn (+1 Free!)"),
            SquareHighlight(sq("f7"), ShadowColor.CRIMSON, "f7: Next Threat!"),
          ),
          arrows = listOf(
            BoardArrow(sq("f3"), sq("e5"), ShadowColor.EMERALD),
            BoardArrow(sq("e5"), sq("f7"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "bs03_d1",
          prompt = "Central Capture Scan! Push your e4 pawn diagonally to capture Black's d5 pawn and open central lines.",
          fen = "r2qk2r/ppp2ppp/2n2n2/3pp3/1bB1P3/2NP1N2/PPP2PPP/R1BQ1RK1 w kq - 0 7",
          acceptedMovesUci = setOf("e4d5", "c3d5"),
          hintText = "Capture Black's d5 pawn with your 1-point e4 pawn (e4xd5) to seize central initiative safely.",
          hintHighlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.SAPPHIRE, "e4: Pawn Attacker"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Win Central Pawn!"),
          ),
          hintArrows = listOf(BoardArrow(sq("e4"), sq("d5"), ShadowColor.EMERALD)),
          successExplanation = "Sharp capture! Taking on d5 with the pawn wins material safely because a 1-point pawn forces Black's Knight or Queen into a bad exchange.",
          wrongMoveGuidance = "Count attackers vs defenders on d5: capture with your e4 pawn (e4 to d5)!",
        ),
        InteractiveDrill(
          id = "bs03_d2",
          prompt = "Free Piece Alert! Black's Knight on e4 is completely undefended. Run your CCA Capture scan and take it cleanly!",
          fen = "r1bqk2r/pppp1ppp/2n5/2b1p3/2B1n3/2NP4/PPP2PPP/R1BQ1RK1 w kq - 0 6",
          acceptedMovesUci = setOf("c3e4", "d3e4"),
          hintText = "Both your c3 Knight and d3 pawn attack Black's undefended e4 Knight—capture it for +3 free points!",
          hintHighlights = listOf(
            SquareHighlight(sq("c3"), ShadowColor.SAPPHIRE, "c3: White Knight"),
            SquareHighlight(sq("e4"), ShadowColor.EMERALD, "e4: Free Knight (+3)!"),
          ),
          hintArrows = listOf(BoardArrow(sq("c3"), sq("e4"), ShadowColor.EMERALD)),
          successExplanation = "Free Knight collected (+3 points)! Beginners drop pieces like this constantly—your CCA scan catches them every single time.",
          wrongMoveGuidance = "Scan Black's pieces for an undefended piece: capture the e4 Knight with Nc3xe4 or d3xe4!",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game with CCA Scan ready—zero hanging pieces!",
      sparringElo = 850f,
      sparringTemp = 0.95f,
    ),

    // -------------------------------------------------------------------------
    // BS-04: WINNING TRADING STRATEGY, OPEN FILES & 7TH RANK
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "bs_04_winning_strategy",
      code = "BS-04",
      chapterNumber = 16,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "Winning Strategy: Trading, Open Files & 7th Rank",
      subtitle = "Trade pieces when ahead, keep pawns, and invade with Rooks to crush beginner opponents.",
      conceptTag = "Winning Strategy",
      objective = "Convert material advantages cleanly by trading pieces (especially Queens) and placing Rooks on open files.",
      completionStandard = "Execute a winning Queen trade when ahead and invade the 7th rank with a Rook.",
      notices = listOf(
        AviationNotice(NoticeSeverity.NOTE, "Golden Rule of Simplification: When AHEAD in material, trade PIECES (especially Queens) and KEEP PAWNS."),
        AviationNotice(NoticeSeverity.NOTE, "When BEHIND in material, AVOID piece trades and trade PAWNS instead to complicate the position."),
        AviationNotice(NoticeSeverity.NOTE, "A Rook on the opponent's 7th rank ('Pig on the 7th') attacks unmoved pawns from behind and traps the enemy King on the back rank."),
      ),
      briefingParagraphs = listOf(
        "Many beginners win a Rook or Knight early—and then still lose because they leave Queens on the board and get hit by a lucky counterattack! The pro solution is Simplification: offer equal trades whenever you are ahead.",
        "Why? Suppose you are up 5 points (Rook) with 30 points each on the board—your opponent still has tons of attacking weapons. Trade off Queens and Knights until only your extra Rook remains, and your opponent becomes completely helpless!",
        "Finally, always hunt for Open Files (columns with zero pawns) and slide your Rooks down to the 7th rank (rank 7 for White, rank 2 for Black). A Rook on the 7th rank devours pawns effortlessly."
      ),
      procedureSteps = listOf(
        "Check the material balance: Are you ahead by 2+ points?",
        "If ahead: Actively offer equal piece trades—especially trading Queens off the board!",
        "Place your Rooks on open central files (d-file, e-file) or invade the 7th rank.",
        "Push your extra pawns to promotion once enemy counterplay is eliminated.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Refusing a Queen trade when up a full Rook.",
          consequence = "Leaves the opponent's most dangerous attacking weapon alive on the board.",
          correctiveAction = "Happily trade Queens whenever you hold a decisive material lead.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Trade Queens When Ahead (+5 Rook Up!)",
          fen = "5rk1/ppp2ppp/8/3q4/3Q4/8/PPP2PPP/R3R1K1 w - - 0 1",
          recommendedMoveUci = "d4d5",
          argumentText = "White is up a FULL ROOK (+5)! Trading Queens with Qxd5 eliminates 90% of Black's counterplay and leaves White effortlessly winning two Rooks vs. one Rook!",
          highlights = listOf(
            SquareHighlight(sq("d4"), ShadowColor.SAPPHIRE, "d4: White Queen"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Simplify! Trade Queens"),
            SquareHighlight(sq("a1"), ShadowColor.AMBER, "a1: Extra Rook Wins Easily"),
          ),
          arrows = listOf(BoardArrow(sq("d4"), sq("d5"), ShadowColor.EMERALD)),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Invading the 7th Rank ('Pig on the 7th')",
          fen = "5rk1/pp3ppp/8/8/8/8/PP3PPP/2R3K1 w - - 0 1",
          recommendedMoveUci = "c1c7",
          argumentText = "The c-file is completely open. Sliding Rc1 to c7 invades the 7th rank—attacking Black's b7 pawn immediately and trapping Black's King on the back rank!",
          highlights = listOf(
            SquareHighlight(sq("c1"), ShadowColor.SAPPHIRE, "c1: Open c-File Rook"),
            SquareHighlight(sq("c7"), ShadowColor.EMERALD, "c7: 7th-Rank Invasion!"),
            SquareHighlight(sq("b7"), ShadowColor.CRIMSON, "b7: Target Pawn"),
          ),
          arrows = listOf(
            BoardArrow(sq("c1"), sq("c7"), ShadowColor.EMERALD),
            BoardArrow(sq("c7"), sq("b7"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "bs04_d1",
          prompt = "You are up a full Rook! Eliminate Black's only dangerous piece by trading Queens cleanly on d5.",
          fen = "5rk1/ppp2ppp/8/3q4/3Q4/8/PPP2PPP/R3R1K1 w - - 0 1",
          acceptedMovesUci = setOf("d4d5"),
          hintText = "Capture Black's Queen on d5 (Qd4xd5) to simplify into an easily won Rook endgame!",
          hintHighlights = listOf(
            SquareHighlight(sq("d4"), ShadowColor.SAPPHIRE, "d4: Your Queen"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Trade Queens!"),
          ),
          hintArrows = listOf(BoardArrow(sq("d4"), sq("d5"), ShadowColor.EMERALD)),
          successExplanation = "Textbook simplification! With Queens off the board, your extra Rook wins smoothly with zero danger.",
          wrongMoveGuidance = "When ahead a full Rook, trade Queens immediately: move Qd4 to d5!",
        ),
        InteractiveDrill(
          id = "bs04_d2",
          prompt = "Invade the 7th Rank! Slide your Rook up the open c-file to c7 to attack Black's b7 pawn and seal Black's King on the back rank.",
          fen = "5rk1/pp3ppp/8/8/8/8/PP3PPP/2R3K1 w - - 0 1",
          acceptedMovesUci = setOf("c1c7"),
          hintText = "Slide Rc1 straight up the open c-file to c7!",
          hintHighlights = listOf(
            SquareHighlight(sq("c1"), ShadowColor.SAPPHIRE, "c1: Open-File Rook"),
            SquareHighlight(sq("c7"), ShadowColor.EMERALD, "c7: 7th-Rank Invasion!"),
            SquareHighlight(sq("b7"), ShadowColor.CRIMSON, "b7: Target Pawn"),
          ),
          hintArrows = listOf(
            BoardArrow(sq("c1"), sq("c7"), ShadowColor.EMERALD),
            BoardArrow(sq("c7"), sq("b7"), ShadowColor.CRIMSON, dashed = true),
          ),
          successExplanation = "Dominant strategy! Rc7 attacks b7 immediately, ties down Black's Rook, and locks Black's King to the 8th rank.",
          wrongMoveGuidance = "Use the open c-file to invade the 7th rank: move Rc1 to c7!",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game against Maia (~950)—win material, trade down, and dominate open files!",
      sparringElo = 950f,
      sparringTemp = 0.90f,
    ),
  )
}
