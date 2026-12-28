package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.SquareUtil

internal object CurriculumPhase3Strategy {
  private fun sq(alg: String) = SquareUtil.fromAlgebraic(alg)

  val LESSONS: List<CurriculumLesson> = listOf(
    // LESSON 13
    CurriculumLesson(
      id = "bs_01_opening_preflight",
      code = "13",
      chapterNumber = 13,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "The Golden Opening Blueprint",
      subtitle = "Outplay beginners in the first 10 moves using 4 simple habits—zero memorization needed.",
      conceptTag = "Opening Strategy",
      goalSummary = "Get your whole army into play by Move 10: Center Pawn, Knights, Bishops, Castle, Connected Rooks.",
      tips = listOf(
        LessonTip(TipKind.PRO_TIP, "You win most beginner games simply by bringing ALL your pieces into the game while your opponent leaves theirs asleep on the back row."),
        LessonTip(TipKind.WATCH_OUT, "Avoid moving the same piece twice in the first 8 moves unless it's under attack."),
        LessonTip(TipKind.WATCH_OUT, "Keep your Queen tucked back early. Bring out Knights and Bishops first!"),
      ),
      explanationParagraphs = listOf(
        "You don't need to memorize complicated opening books to crush beginner players. Most beginners waste early turns pushing edge pawns (a3, h3, a6, h6) or dancing one piece around the board.",
        "Instead, follow 4 simple Golden Habits every single game: (1) Claim the center with e4 or d4, (2) Bring out BOTH Knights and BOTH Bishops toward the center, (3) Castle your King safely by Move 8, and (4) Lift your Queen 1–2 squares so your two Rooks can see and protect each other.",
        "Once your King is castled and your Rooks are connected, you're ready to attack—and you'll enter almost every beginner middlegame with a massive edge!"
      ),
      quickSteps = listOf(
        "Move 1: Push a central pawn two squares (1. e4 or 1. d4).",
        "Moves 2–4: Bring out your Knights (Nf3, Nc3) and Bishops (Bc4, Bf4) toward the center.",
        "Moves 4–7: Castle Kingside (O-O) as soon as f1 and g1 are empty.",
        "Moves 7–10: Bring out your last Bishop and lift your Queen (Qe2 or Qd2) to connect your Rooks.",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Pushing edge pawns (h3, a3) before bringing out your Knights and Bishops.",
          whyItHurts = "Wastes precious turns while your opponent grabs the center.",
          doThisInstead = "Bring out a brand-new piece every turn until all four minor pieces are active.",
        ),
        CommonMistake(
          mistake = "Leaving your King stuck in the center on e1 or e8.",
          whyItHurts = "Once center pawns disappear, enemy Rooks and Queens fire straight at your King.",
          doThisInstead = "Castle early as soon as the squares between King and Rook are clear.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Center Pawn + Active Knight (1.e4 e5 2.Nf3)",
          fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq - 1 2",
          argumentText = "White grabbed e4 and jumped Nf3—immediately attacking Black's e5 pawn while clearing g1. Every move does two helpful jobs at once!",
          highlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.EMERALD, "e4: Center Anchor"),
            SquareHighlight(sq("f3"), ShadowColor.EMERALD, "f3: Active Knight"),
            SquareHighlight(sq("e5"), ShadowColor.AMBER, "e5: Under Pressure"),
          ),
          arrows = listOf(BoardArrow(sq("f3"), sq("e5"), ShadowColor.AMBER, dashed = true)),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Aim Your Bishop at f7 (3.Bc4)",
          fen = "r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R b KQkq - 3 3",
          argumentText = "Bc4 brings out a second piece, controls d5, targets Black's weak f7 square, and clears the path between e1 and h1 so you can castle next turn!",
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
          stepTitle = "Step 3: Castle Early & Get Ready to Roll (4.O-O)",
          fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQ1RK1 b kq - 5 4",
          argumentText = "By Move 4, White owns central space, has two active pieces, a safe King on g1, and an active Rook on f1. Next up: d3, Nc3, Bg5/Be3, and connect the Rooks!",
          highlights = listOf(
            SquareHighlight(sq("g1"), ShadowColor.EMERALD, "g1: Cozy King"),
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
          prompt = "Black just wasted a turn on the edge (a6?). Keep building your lead—develop your f1 Bishop to c4!",
          fen = "r1bqkbnr/1ppp1ppp/p1n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 0 4",
          acceptedMovesUci = setOf("f1c4", "d2d4", "b1c3"),
          hintText = "Bring your f1 Bishop to c4 (aiming at f7 and clearing space to castle)!",
          hintHighlights = listOf(
            SquareHighlight(sq("f1"), ShadowColor.SAPPHIRE, "f1: Bishop"),
            SquareHighlight(sq("c4"), ShadowColor.EMERALD, "c4: Ideal Square"),
          ),
          hintArrows = listOf(BoardArrow(sq("f1"), sq("c4"), ShadowColor.EMERALD)),
          successExplanation = "Great discipline! You bring out another strong piece while your opponent wastes moves on the side.",
          wrongMoveGuidance = "Bring out a fresh piece toward the center: move your f1 Bishop to c4 (or b1 Knight to c3 / d2-d4).",
        ),
        InteractiveDrill(
          id = "bs01_d2",
          prompt = "Both your f1 Bishop and g1 Knight are out—tuck your King into safety right now!",
          fen = "r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
          acceptedMovesUci = setOf("e1g1"),
          hintText = "Castle Kingside by moving your King from e1 to g1!",
          hintHighlights = listOf(
            SquareHighlight(sq("e1"), ShadowColor.SAPPHIRE, "e1: King"),
            SquareHighlight(sq("g1"), ShadowColor.EMERALD, "g1: Castle Kingside"),
          ),
          hintArrows = listOf(BoardArrow(sq("e1"), sq("g1"), ShadowColor.EMERALD)),
          successExplanation = "Safe and sound! Castling protects your King AND sets up Re1 to pressure Black's uncastled King.",
          wrongMoveGuidance = "Complete step 3 of the Golden Opening: Castle Kingside (Ke1 to g1)!",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Complete all 4 Golden Opening steps within your first 10 moves against Maia (~800)!",
      sparringElo = 800f,
      sparringTemp = 1.00f,
    ),

    // LESSON 14
    CurriculumLesson(
      id = "bs_02_refute_traps",
      code = "14",
      chapterNumber = 14,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "Crushing Beginner Traps (Scholar's Mate)",
      subtitle = "Stop early Queen attacks (2.Qh5 / 3.Bc4) cold—and turn their trap into YOUR win!",
      conceptTag = "Beat Early Traps",
      goalSummary = "Shut down Scholar's Mate in 3 calm moves while developing Knights and chasing White's Queen.",
      tips = listOf(
        LessonTip(TipKind.WATCH_OUT, "After 1.e4 e5 2.Qh5, NEVER push 2...g6 right away! White plays 3.Qxe5+ and forks your King and h8 Rook!"),
        LessonTip(TipKind.PRO_TIP, "Defend e5 FIRST with 2...Nc6. Only AFTER e5 is guarded should you kick the Queen with 3...g6."),
      ),
      explanationParagraphs = listOf(
        "Almost every beginner faces 'Scholar's Mate' (1.e4 e5 2.Qh5 3.Bc4 4.Qxf7#). It feels scary the first time, and it's easy to panic and drop your e5 pawn, your h8 Rook, or get checkmated on f7.",
        "Once you know this 3-move counter, you'll actually SMILE when someone plays 2.Qh5! You stop checkmate completely AND chase their Queen around while bringing out your own pieces for free.",
        "Remember the exact order: (1) Play 2...Nc6 to guard e5. (2) After 3.Bc4, push 3...g6 to block mate AND kick the Queen. (3) After 4.Qf3, jump 4...Nf6 to slam the door on f7 forever!"
      ),
      quickSteps = listOf(
        "Against 2.Qh5: Play 2...Nc6 first to guard your e5 pawn.",
        "Against 3.Bc4 (threatening Qxf7#): Push 3...g6 to block the Queen and chase her away.",
        "Against 4.Qf3 (trying Qxf7# again): Jump 4...Nf6 to block f7 and develop a second Knight.",
        "Follow up with Bg7 and O-O—you're now way ahead in development!",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Pushing 2...g6 on move 2 before guarding e5.",
          whyItHurts = "White plays 3.Qxe5+, checking your King AND winning your h8 Rook next turn!",
          doThisInstead = "ALWAYS play 2...Nc6 first so e5 is rock-solid.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: White Tries 2.Qh5 — Guard e5 First!",
          fen = "rnbqkbnr/pppp1ppp/8/4p2Q/4P3/8/PPPP1PPP/RNB1KBNR b KQkq - 1 2",
          recommendedMoveUci = "b8c6",
          argumentText = "White's Queen attacks e5 (and eyes f7). Don't push g6 yet—that drops e5 with a fork on your h8 Rook! Play 2...Nc6 to guard e5 and develop a Knight.",
          highlights = listOf(
            SquareHighlight(sq("h5"), ShadowColor.CRIMSON, "h5: Early Queen"),
            SquareHighlight(sq("e5"), ShadowColor.AMBER, "e5: Guard First!"),
            SquareHighlight(sq("c6"), ShadowColor.EMERALD, "c6: Play Nc6!"),
          ),
          arrows = listOf(
            BoardArrow(sq("h5"), sq("e5"), ShadowColor.CRIMSON, dashed = true),
            BoardArrow(sq("b8"), sq("c6"), ShadowColor.EMERALD),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: White Plays 3.Bc4 — Kick the Queen with g6!",
          fen = "r1bqkbnr/pppp1ppp/2n5/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 3 3",
          recommendedMoveUci = "g7g6",
          argumentText = "Watch out: White threatens Qxf7# Checkmate! Now that Nc6 guards e5, push 3...g6! This blocks White's Queen from f7 AND forces her to retreat.",
          highlights = listOf(
            SquareHighlight(sq("f7"), ShadowColor.CRIMSON, "f7: Mate Threat!"),
            SquareHighlight(sq("g6"), ShadowColor.EMERALD, "g6: Blocks Mate + Kicks Q"),
            SquareHighlight(sq("h5"), ShadowColor.AMBER, "h5: Queen Must Run"),
          ),
          arrows = listOf(
            BoardArrow(sq("g7"), sq("g6"), ShadowColor.EMERALD),
            BoardArrow(sq("g6"), sq("h5"), ShadowColor.AMBER, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 3: White Tries 4.Qf3 — Slam the Door with Nf6!",
          fen = "r1bqkbnr/pppp1p1p/2n3p1/4p3/2B1P3/5Q2/PPPP1PPP/RNB1K1NR b KQkq - 1 4",
          recommendedMoveUci = "g8f6",
          argumentText = "White drops back to f3, aiming at f7 again. Just jump 4...Nf6! Your Knight slams the door on f7, develops toward the center, and leaves White's Queen blocking their own g1 Knight!",
          highlights = listOf(
            SquareHighlight(sq("f3"), ShadowColor.CRIMSON, "f3: Renewed Threat"),
            SquareHighlight(sq("f6"), ShadowColor.EMERALD, "f6: Play Nf6! Blocks f7"),
            SquareHighlight(sq("f7"), ShadowColor.SAPPHIRE, "f7: Completely Safe"),
          ),
          arrows = listOf(BoardArrow(sq("g8"), sq("f6"), ShadowColor.EMERALD)),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "bs02_d1",
          prompt = "You are Black! White just played 2.Qh5 attacking e5. Guard e5 first without falling for the g6 fork trap!",
          fen = "rnbqkbnr/pppp1ppp/8/4p2Q/4P3/8/PPPP1PPP/RNB1KBNR b KQkq - 1 2",
          acceptedMovesUci = setOf("b8c6"),
          hintText = "Develop your b8 Knight to c6 to protect e5 BEFORE kicking the Queen!",
          hintHighlights = listOf(
            SquareHighlight(sq("b8"), ShadowColor.SAPPHIRE, "b8: Knight"),
            SquareHighlight(sq("c6"), ShadowColor.EMERALD, "c6: Guards e5"),
          ),
          hintArrows = listOf(BoardArrow(sq("b8"), sq("c6"), ShadowColor.EMERALD)),
          successExplanation = "Cool as ice! Nc6 protects e5 cleanly so White has no fork on e5 and h8.",
          wrongMoveGuidance = "Don't play g6 before protecting e5! Jump Nb8 to c6 first.",
        ),
        InteractiveDrill(
          id = "bs02_d2",
          prompt = "White played 3.Bc4 threatening Qxf7# Checkmate! Now that c6 guards e5, push the pawn that blocks mate AND kicks White's Queen.",
          fen = "r1bqkbnr/pppp1ppp/2n5/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 3 3",
          acceptedMovesUci = setOf("g7g6"),
          hintText = "Push your g7 pawn one square forward to g6!",
          hintHighlights = listOf(
            SquareHighlight(sq("g7"), ShadowColor.SAPPHIRE, "g7: Pawn"),
            SquareHighlight(sq("g6"), ShadowColor.EMERALD, "g6: Blocks Mate & Kicks Q"),
          ),
          hintArrows = listOf(BoardArrow(sq("g7"), sq("g6"), ShadowColor.EMERALD)),
          successExplanation = "Trap crushed! g6 stops Qxf7# and forces White's Queen to run away.",
          wrongMoveGuidance = "Push g7 to g6! That blocks f7 and attacks White's Queen on h5.",
        ),
        InteractiveDrill(
          id = "bs02_d3",
          prompt = "White dropped back to 4.Qf3, aiming at f7 again! Jump your g8 Knight out to block f7 for good.",
          fen = "r1bqkbnr/pppp1p1p/2n3p1/4p3/2B1P3/5Q2/PPPP1PPP/RNB1K1NR b KQkq - 1 4",
          acceptedMovesUci = setOf("g8f6"),
          hintText = "Jump your g8 Knight to f6 to block White's Queen!",
          hintHighlights = listOf(
            SquareHighlight(sq("g8"), ShadowColor.SAPPHIRE, "g8: Knight"),
            SquareHighlight(sq("f6"), ShadowColor.EMERALD, "f6: Seals f7!"),
          ),
          hintArrows = listOf(BoardArrow(sq("g8"), sq("f6"), ShadowColor.EMERALD)),
          successExplanation = "Scholar's Mate completely shut down! You have two awesome Knights out, Bg7 next, and a huge lead!",
          wrongMoveGuidance = "Jump Ng8 to f6 to block White's Queen from reaching f7.",
        ),
      ),
      realGameFen = "r1bqk2r/pppp1pbp/2n2np1/4p3/2B1P3/5Q2/PPPP1PPP/RNB1K1NR w KQkq - 4 5",
      realGameGoal = "Play out a realistic middlegame against Maia (~850)!",
      sparringElo = 850f,
      sparringTemp = 0.95f,
    ),

    // LESSON 15
    CurriculumLesson(
      id = "bs_03_cca_checklist",
      code = "15",
      chapterNumber = 15,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "The 4-Step Blunder-Proof Habit (CCA)",
      subtitle = "The 5-second mental scan that stops free giveaways and spots opponent mistakes.",
      conceptTag = "CCA Habit",
      goalSummary = "Run a quick 4-step scan (Opponent Threat → Checks → Captures → Safety Check) before every move.",
      tips = listOf(
        LessonTip(TipKind.PRO_TIP, "Remember LPDO: 'Loose Pieces Drop Off!' Undefended pieces are free gifts waiting to be captured."),
        LessonTip(TipKind.WATCH_OUT, "Take 3 seconds before letting go of a piece: 'Is this square safe, and did I leave another piece unguarded?'"),
      ),
      explanationParagraphs = listOf(
        "Under 1200 Elo, almost every game comes down to one simple thing: who hangs fewer free pieces and spots more of their opponent's undefended pieces!",
        "Instead of guessing, use the same quick 4-step CCA scan before every move. It only takes 5 seconds and can easily boost your game by 200–300 points.",
        "Step 1 checks what your opponent just threatened. Steps 2 & 3 scan your forcing moves (Checks, Captures, Attacks). Step 4 makes sure your own move doesn't leave anything hanging!"
      ),
      quickSteps = listOf(
        "Opponent Check: What does my opponent's last move attack?",
        "Checks: Do I have any Checks on the board right now?",
        "Captures & Attacks: Are any enemy pieces undefended (free captures!)?",
        "3-Second Safety Check: Is my destination square safe, and did I leave anything unguarded?",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Moving a piece that was the only guard protecting another valuable piece.",
          whyItHurts = "Your opponent scoops up the newly undefended piece immediately.",
          doThisInstead = "Glance at what your piece is currently guarding before moving it.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Check Guards Before Grabbing",
          fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQ1RK1 w kq - 5 5",
          argumentText = "Count the guards on e5 before jumping! Black's c6 Knight guards e5—so taking with Nxe5 loses your 3-point Knight for a 1-point pawn.",
          highlights = listOf(
            SquareHighlight(sq("e5"), ShadowColor.AMBER, "e5: Guarded by c6"),
            SquareHighlight(sq("c6"), ShadowColor.SAPPHIRE, "c6: Guard (1 vs 1)"),
          ),
          arrows = listOf(BoardArrow(sq("c6"), sq("e5"), ShadowColor.SAPPHIRE, dashed = true)),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Spotting a Truly Free Piece!",
          fen = "r1bqk2r/pppp1ppp/5n2/2b1p3/2B1P3/2N2N2/PPPP1PPP/R1BQ1RK1 w kq - 0 6",
          recommendedMoveUci = "f3e5",
          argumentText = "Now Black's c6 Knight is gone—ZERO pieces guard e5! Your Captures scan spots it instantly: Nxe5 wins a free central pawn AND threatens Nxf7!",
          highlights = listOf(
            SquareHighlight(sq("f3"), ShadowColor.SAPPHIRE, "f3: White Knight"),
            SquareHighlight(sq("e5"), ShadowColor.EMERALD, "e5: Free Pawn (+1)!"),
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
          prompt = "Spot the sharp capture! Push your e4 pawn diagonally to capture Black's d5 pawn and open the center.",
          fen = "r2qk2r/ppp2ppp/2n2n2/3pp3/1bB1P3/2NP1N2/PPP2PPP/R1BQ1RK1 w kq - 0 7",
          acceptedMovesUci = setOf("e4d5", "c3d5"),
          hintText = "Capture Black's d5 pawn with your 1-point e4 pawn (e4xd5) to seize central initiative safely.",
          hintHighlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.SAPPHIRE, "e4: Pawn Attacker"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Win Central Pawn!"),
          ),
          hintArrows = listOf(BoardArrow(sq("e4"), sq("d5"), ShadowColor.EMERALD)),
          successExplanation = "Sharp capture! Taking on d5 with your 1-point pawn opens the center cleanly in your favor.",
          wrongMoveGuidance = "Capture Black's central d5 pawn with your e4 pawn (e4 to d5)!",
        ),
        InteractiveDrill(
          id = "bs03_d2",
          prompt = "Free Piece Alert! Black left their Knight on e4 completely undefended—spot it and take it!",
          fen = "r1bqk2r/pppp1ppp/2n5/2b1p3/2B1n3/2NP4/PPP2PPP/R1BQ1RK1 w kq - 0 6",
          acceptedMovesUci = setOf("c3e4", "d3e4"),
          hintText = "Both your c3 Knight and d3 pawn attack Black's undefended e4 Knight—grab it for +3 free points!",
          hintHighlights = listOf(
            SquareHighlight(sq("c3"), ShadowColor.SAPPHIRE, "c3: White Knight"),
            SquareHighlight(sq("e4"), ShadowColor.EMERALD, "e4: Free Knight (+3)!"),
          ),
          hintArrows = listOf(BoardArrow(sq("c3"), sq("e4"), ShadowColor.EMERALD)),
          successExplanation = "Free Knight collected (+3 points)! Beginners drop pieces like this all the time—your CCA scan catches them every game.",
          wrongMoveGuidance = "Scan Black's pieces for an undefended piece: capture the e4 Knight with Nc3xe4 or d3xe4!",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game—use your CCA scan to keep every piece safe!",
      sparringElo = 850f,
      sparringTemp = 0.95f,
    ),

    // LESSON 16
    CurriculumLesson(
      id = "bs_04_winning_strategy",
      code = "16",
      chapterNumber = 16,
      phase = CurriculumPhase.BEGINNER_STRATEGY,
      title = "Winning Strategy: Smart Trades & 7th Rank",
      subtitle = "Trade pieces when you're ahead, keep your pawns, and invade with your Rooks!",
      conceptTag = "Winning Strategy",
      goalSummary = "Turn material leads into easy wins by trading off Queens and putting Rooks on open files.",
      tips = listOf(
        LessonTip(TipKind.PRO_TIP, "When AHEAD in points, happily trade PIECES (especially Queens!) and KEEP PAWNS."),
        LessonTip(TipKind.REMEMBER, "When BEHIND in points, do the opposite: keep pieces on the board to create chances and trade pawns."),
        LessonTip(TipKind.PRO_TIP, "Getting a Rook onto your opponent's 7th rank ('Pig on the 7th') gobbles up pawns and pins their King to the back row!"),
      ),
      explanationParagraphs = listOf(
        "Ever been up a whole Rook against a beginner and still somehow got checkmated? The secret to never letting that happen is Simplification: when you're ahead, trade equal pieces off the board!",
        "Think of it this way: if you're up a Rook and Queens are still on the board, your opponent still has a scary weapon. Trade Queens off, and suddenly your extra Rook dominates effortlessly!",
        "Also, always look for Open Files (columns with zero pawns) and slide your Rooks down to the 7th rank. A Rook behind enemy pawns cleans them up fast."
      ),
      quickSteps = listOf(
        "Check who is ahead in points—are you up by 2 or more?",
        "If ahead: Offer equal trades—especially trading Queens off the board!",
        "Slide your Rooks onto open files and try to land on the 7th rank.",
        "Push your extra pawns to promote once your opponent's threats are gone.",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Avoiding a Queen trade when you are already up a full Rook.",
          whyItHurts = "Leaves your opponent's strongest attacking piece alive to cause trouble.",
          doThisInstead = "Happily trade Queens whenever you hold a clear material lead.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Trade Queens When You're Ahead!",
          fen = "5rk1/ppp2ppp/8/3q4/3Q4/8/PPP2PPP/R3R1K1 w - - 0 1",
          recommendedMoveUci = "d4d5",
          argumentText = "White is up a FULL ROOK (+5)! Trading Queens with Qxd5 removes Black's only scary weapon and leaves White easily winning two Rooks against one!",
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
          argumentText = "The c-file is wide open. Sliding Rc1 straight to c7 invades the 7th rank—attacking Black's b7 pawn and pinning Black's King to the back row!",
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
          prompt = "You're up a full Rook! Take away Black's most dangerous piece by trading Queens on d5.",
          fen = "5rk1/ppp2ppp/8/3q4/3Q4/8/PPP2PPP/R3R1K1 w - - 0 1",
          acceptedMovesUci = setOf("d4d5"),
          hintText = "Capture Black's Queen on d5 (Qd4xd5) to cruise into an easy Rook endgame!",
          hintHighlights = listOf(
            SquareHighlight(sq("d4"), ShadowColor.SAPPHIRE, "d4: Your Queen"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Trade Queens!"),
          ),
          hintArrows = listOf(BoardArrow(sq("d4"), sq("d5"), ShadowColor.EMERALD)),
          successExplanation = "Smart simplification! With Queens gone, your extra Rook wins smoothly with zero stress.",
          wrongMoveGuidance = "When ahead a full Rook, trade Queens right away: move Qd4 to d5!",
        ),
        InteractiveDrill(
          id = "bs04_d2",
          prompt = "Invade the 7th Rank! Slide your Rook up the open c-file to c7 to attack b7 and trap Black's King.",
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
          successExplanation = "Dominant move! Rc7 puts huge pressure on b7 and locks Black's King on the back rank.",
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
