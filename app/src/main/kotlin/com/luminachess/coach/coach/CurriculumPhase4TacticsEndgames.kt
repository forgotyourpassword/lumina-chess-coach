package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.SquareUtil

internal object CurriculumPhase4TacticsEndgames {
  private fun sq(alg: String) = SquareUtil.fromAlgebraic(alg)

  val LESSONS: List<CurriculumLesson> = listOf(
    // -------------------------------------------------------------------------
    // TE-01: THE FORK (DOUBLE ATTACK)
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "te_01_fork",
      code = "TE-01",
      chapterNumber = 17,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "The Fork (Double Attack)",
      subtitle = "Attack two high-value enemy targets simultaneously—especially lethal with Knights & Pawns.",
      conceptTag = "Fork Tactic",
      objective = "Spot and execute Knight Forks (c7/f7) and Pawn Forks to win guaranteed material.",
      completionStandard = "Execute a Royal Knight Fork and a Center Pawn Fork accurately.",
      notices = listOf(
        AviationNotice(NoticeSeverity.NOTE, "A Fork attacks two targets at once. The opponent can only rescue one piece per turn—guaranteeing you win the other!"),
        AviationNotice(NoticeSeverity.NOTE, "A 'Royal Fork' includes the enemy King as one of the targets, forcing an immediate King move and guaranteeing the second piece."),
      ),
      briefingParagraphs = listOf(
        "The Fork is the single most lucrative tactic at the beginner and club levels. Any piece—even a humble 1-point Pawn—can fork two enemy pieces.",
        "Knights are the deadliest fork machines in chess because their L-shape attack cannot be blocked, and enemy Queens/Rooks cannot attack back along a Knight's jump.",
        "Always check whether an enemy King and Queen (or King and Rook) stand on the SAME SQUARE COLOR—if they do, look immediately for a Knight square that hits both!"
      ),
      procedureSteps = listOf(
        "Scan for any two valuable enemy pieces (King, Queen, Rook) sitting on the same square color.",
        "Look for a safe Knight square two-and-one away from BOTH targets.",
        "Verify the forking square is not guarded by an enemy pawn or defender.",
        "Execute the Fork and capture the stranded piece on the next turn.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Jumping into a fork square that is guarded by an enemy pawn or Queen.",
          consequence = "The opponent simply captures your forking Knight for free.",
          correctiveAction = "Check ALL enemy defenders on the forking square before jumping.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: The Classic c7 Royal Knight Fork",
          fen = "r1b1kb1r/ppp2ppp/3p1n2/1N2p3/2B1P2q/3P4/PPP2PPP/R1BQK2R w KQkq - 0 7",
          recommendedMoveUci = "b5c7",
          argumentText = "Black's King on e8 and Rook on a8 share the 8th rank—and c7 is undefended! Jumping Nb5xc7+ checks the King AND traps the a8 Rook simultaneously!",
          highlights = listOf(
            SquareHighlight(sq("b5"), ShadowColor.SAPPHIRE, "b5: Knight"),
            SquareHighlight(sq("c7"), ShadowColor.EMERALD, "c7: Royal Fork!"),
            SquareHighlight(sq("e8"), ShadowColor.CRIMSON, "e8: King (Check)"),
            SquareHighlight(sq("a8"), ShadowColor.CRIMSON, "a8: Trapped Rook"),
          ),
          arrows = listOf(
            BoardArrow(sq("b5"), sq("c7"), ShadowColor.EMERALD),
            BoardArrow(sq("c7"), sq("e8"), ShadowColor.CRIMSON, dashed = true),
            BoardArrow(sq("c7"), sq("a8"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: The Center Pawn Fork",
          fen = "6k1/5ppp/8/2n1b3/8/8/3P1PPP/6K1 w - - 0 1",
          recommendedMoveUci = "d2d4",
          argumentText = "Never underestimate a 1-point pawn! Pushing d2 to d4 attacks BOTH Black's Knight on c5 and Bishop on e5 at the exact same time—winning a full 3-point piece!",
          highlights = listOf(
            SquareHighlight(sq("d2"), ShadowColor.SAPPHIRE, "d2: Pawn"),
            SquareHighlight(sq("d4"), ShadowColor.EMERALD, "d4: Pawn Fork!"),
            SquareHighlight(sq("c5"), ShadowColor.CRIMSON, "c5: Trapped Knight"),
            SquareHighlight(sq("e5"), ShadowColor.CRIMSON, "e5: Trapped Bishop"),
          ),
          arrows = listOf(
            BoardArrow(sq("d2"), sq("d4"), ShadowColor.EMERALD),
            BoardArrow(sq("d4"), sq("c5"), ShadowColor.CRIMSON, dashed = true),
            BoardArrow(sq("d4"), sq("e5"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "te01_d1",
          prompt = "Execute the Royal Fork! Jump your Knight to attack Black's King on e8 and Rook on a8 at the same time.",
          fen = "r1b1kb1r/ppp2ppp/3p1n2/1N2p3/2B1P2q/3P4/PPP2PPP/R1BQK2R w KQkq - 0 7",
          acceptedMovesUci = setOf("b5c7"),
          hintText = "Capture the c7 pawn with your b5 Knight (Nb5xc7+).",
          hintHighlights = listOf(
            SquareHighlight(sq("b5"), ShadowColor.SAPPHIRE, "b5: Knight"),
            SquareHighlight(sq("c7"), ShadowColor.EMERALD, "c7: Fork Square"),
          ),
          hintArrows = listOf(BoardArrow(sq("b5"), sq("c7"), ShadowColor.EMERALD)),
          successExplanation = "Royal Fork landed! Nxc7+ forces Black's King to move, winning the a8 Rook cleanly (+5 material).",
          wrongMoveGuidance = "Look at c7—it forks both Black's King on e8 and Rook on a8! Move Nb5 to c7.",
        ),
        InteractiveDrill(
          id = "te01_d2",
          prompt = "Execute the Pawn Fork! Advance one pawn to attack BOTH Black's Knight on c5 and Bishop on e5.",
          fen = "6k1/5ppp/8/2n1b3/8/8/3P1PPP/6K1 w - - 0 1",
          acceptedMovesUci = setOf("d2d4"),
          hintText = "Push your d2 pawn two squares straight to d4!",
          hintHighlights = listOf(
            SquareHighlight(sq("d2"), ShadowColor.SAPPHIRE, "d2: Pawn"),
            SquareHighlight(sq("d4"), ShadowColor.EMERALD, "d4: Fork Both Pieces!"),
          ),
          hintArrows = listOf(BoardArrow(sq("d2"), sq("d4"), ShadowColor.EMERALD)),
          successExplanation = "Crisp Pawn Fork! d4 attacks both c5 and e5 simultaneously—Black must lose a full 3-point minor piece!",
          wrongMoveGuidance = "Push your d2 pawn two squares to d4 so it attacks c5 and e5 diagonally at once.",
        ),
      ),
      realGameFen = "r1b1kb1r/ppp2ppp/3p1n2/1N2p3/2B1P2q/3P4/PPP2PPP/R1BQK2R w KQkq - 0 7",
      realGameGoal = "Execute Nxc7+ and convert your extra Rook into a victory against Maia (~950)!",
      sparringElo = 950f,
      sparringTemp = 0.85f,
    ),

    // -------------------------------------------------------------------------
    // TE-02: THE PIN & THE SKEWER
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "te_02_pin_skewer",
      code = "TE-02",
      chapterNumber = 18,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "The Pin & The Skewer (Line Tactics)",
      subtitle = "Freeze pieces in front of the King/Queen (Pin) or X-ray through a valuable piece (Skewer).",
      conceptTag = "Pins & Skewers",
      objective = "Immobilize enemy pieces using Absolute Pins and win high-value targets behind Kings using Skewers.",
      completionStandard = "Deliver a winning Absolute Pin and a Back-Rank Skewer cleanly.",
      notices = listOf(
        AviationNotice(NoticeSeverity.NOTE, "Only long-range sliding pieces (Bishops, Rooks, Queens) can create Pins and Skewers."),
        AviationNotice(NoticeSeverity.NOTE, "PIN = Less valuable piece in FRONT, more valuable piece BEHIND. SKEWER = More valuable piece (like King) in FRONT, target BEHIND."),
        AviationNotice(NoticeSeverity.NOTE, "PP on the PP = 'Put Pressure on the Pinned Piece!' Once an enemy piece is frozen, pile a pawn or second attacker onto it to win it for free."),
      ),
      briefingParagraphs = listOf(
        "A Pin freezes an enemy piece in place because moving it exposes an even more valuable piece behind it. If the piece behind is the King, it is an 'Absolute Pin'—moving the front piece is literally ILLEGAL!",
        "Once you freeze a piece with a Pin, don't immediately trade if it's defended—instead, attack it AGAIN with a cheaper piece (like a Pawn!). Because the pinned piece cannot run away, you win it effortlessly.",
        "A Skewer is a reverse Pin: you check the opponent's King (or attack their Queen) along a file/rank/diagonal, forcing the King to step aside so you capture the Rook or Queen standing directly behind it!"
      ),
      procedureSteps = listOf(
        "Scan for enemy pieces aligned on the same file, rank, or diagonal as their King or Queen.",
        "Slide your Rook, Bishop, or Queen onto that line to establish the Pin or Skewer.",
        "Against a Pin, add a second attacker (especially a pawn) to win the frozen piece.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Pinning a piece to the Queen without noticing the pinning square is undefended.",
          consequence = "The opponent captures your pinning Bishop/Rook instead.",
          correctiveAction = "Ensure your pinning piece is protected or outside enemy counter-capture range.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Absolute Pin Freezing Black's Queen!",
          fen = "4k3/4q3/8/8/8/8/8/3R2K1 w - - 0 1",
          recommendedMoveUci = "d1e1",
          argumentText = "Black's Queen on e7 stands directly in front of Black's King on e8! Sliding Rd1 to e1 pins the Queen to the King—Black's Queen CANNOT move off the e-file and is lost for a Rook (+4 net profit)!",
          highlights = listOf(
            SquareHighlight(sq("d1"), ShadowColor.SAPPHIRE, "d1: Rook"),
            SquareHighlight(sq("e1"), ShadowColor.EMERALD, "e1: Absolute Pin!"),
            SquareHighlight(sq("e7"), ShadowColor.CRIMSON, "e7: Frozen Queen"),
            SquareHighlight(sq("e8"), ShadowColor.AMBER, "e8: King Behind"),
          ),
          arrows = listOf(
            BoardArrow(sq("d1"), sq("e1"), ShadowColor.EMERALD),
            BoardArrow(sq("e1"), sq("e8"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: The Skewer (Reverse Pin Winning a Rook!)",
          fen = "4k2r/8/8/8/8/8/8/R5K1 w - - 0 1",
          recommendedMoveUci = "a1a8",
          argumentText = "Black's King on e8 sits in FRONT of Black's Rook on h8 along the 8th rank! Sliding Ra1 to a8+ checks the King—forcing the King off the 8th rank so White captures the free Rook on h8!",
          highlights = listOf(
            SquareHighlight(sq("a1"), ShadowColor.SAPPHIRE, "a1: White Rook"),
            SquareHighlight(sq("a8"), ShadowColor.EMERALD, "a8: Skewer Check!"),
            SquareHighlight(sq("e8"), ShadowColor.AMBER, "e8: King Forced Aside"),
            SquareHighlight(sq("h8"), ShadowColor.CRIMSON, "h8: Free Rook Behind!"),
          ),
          arrows = listOf(
            BoardArrow(sq("a1"), sq("a8"), ShadowColor.EMERALD),
            BoardArrow(sq("a8"), sq("h8"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "te02_d1",
          prompt = "Pin Black's Queen to the King! Slide your Rook onto the e-file to freeze the Queen permanently.",
          fen = "4k3/4q3/8/8/8/8/8/3R2K1 w - - 0 1",
          acceptedMovesUci = setOf("d1e1"),
          hintText = "Move Rd1 one square right to e1 to pin Black's e7 Queen against the e8 King!",
          hintHighlights = listOf(
            SquareHighlight(sq("d1"), ShadowColor.SAPPHIRE, "d1: Rook"),
            SquareHighlight(sq("e1"), ShadowColor.EMERALD, "e1: Winning Pin!"),
          ),
          hintArrows = listOf(BoardArrow(sq("d1"), sq("e1"), ShadowColor.EMERALD)),
          successExplanation = "Absolute Pin locked! Black's 9-point Queen is frozen against the King and must trade for your 5-point Rook (+4 net win).",
          wrongMoveGuidance = "Align your Rook on the same vertical file as Black's Queen (e7) and King (e8): play Rd1 to e1!",
        ),
        InteractiveDrill(
          id = "te02_d2",
          prompt = "Execute the Skewer! Check Black's King on the 8th rank so you win the undefended Rook hiding on h8.",
          fen = "4k2r/8/8/8/8/8/8/R5K1 w - - 0 1",
          acceptedMovesUci = setOf("a1a8"),
          hintText = "Slide your Rook straight up to a8 to skewer Black's King and h8 Rook!",
          hintHighlights = listOf(
            SquareHighlight(sq("a1"), ShadowColor.SAPPHIRE, "a1: Rook"),
            SquareHighlight(sq("a8"), ShadowColor.EMERALD, "a8: Skewer Check!"),
          ),
          hintArrows = listOf(BoardArrow(sq("a1"), sq("a8"), ShadowColor.EMERALD)),
          successExplanation = "Clean Skewer! Black's King must move off the 8th rank, handing you the h8 Rook for free!",
          wrongMoveGuidance = "Slide your Rook from a1 to a8 to check Black's King through to the h8 Rook!",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game against Maia (~1000)—hunt for Pins & Skewers on open lines!",
      sparringElo = 1000f,
      sparringTemp = 0.85f,
    ),

    // -------------------------------------------------------------------------
    // TE-03: DISCOVERED ATTACKS & REMOVING THE DEFENDER
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "te_03_discovered_defender",
      code = "TE-03",
      chapterNumber = 19,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "Discovered Attacks & Removing the Defender",
      subtitle = "Unleash hidden check/attack batteries and eliminate the single piece holding enemy defenses together.",
      conceptTag = "Advanced Tactics",
      objective = "Execute a Discovered Check that wins an enemy Queen and eliminate key enemy defenders cleanly.",
      completionStandard = "Complete both a Discovered Check tactic and a Removing-the-Defender drill.",
      notices = listOf(
        AviationNotice(NoticeSeverity.NOTE, "A Discovered Check is devastating because the front piece gets a 'FREE MOVE' to capture anything while the hidden slider forces the enemy King to respond!"),
        AviationNotice(NoticeSeverity.NOTE, "Before accepting that an enemy piece is 'protected,' check how many pieces protect it—if only ONE piece guards it, capture or chase that guard!"),
      ),
      briefingParagraphs = listOf(
        "A Discovered Attack happens when you move one piece out of the way to uncover a hidden attack from a Rook, Bishop, or Queen waiting directly behind it.",
        "When the uncovered attack is a CHECK (Discovered Check), your opponent MUST save their King—allowing the piece that stepped out of the way to capture an enemy Queen or Rook with total impunity!",
        "Removing the Defender is equally practical against beginners: spot an enemy piece defended by only ONE guard, capture that guard first, and then sweep up the newly undefended prize!"
      ),
      procedureSteps = listOf(
        "Look for a friendly Rook, Bishop, or Queen aimed toward the enemy King with one friendly piece in between.",
        "Move the middle piece to a square that captures or attacks a high-value enemy piece—unleashing the hidden Check!",
        "Alternatively, when an enemy piece has only 1 defender, check if you can capture or deflect that sole defender first.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Moving the front piece of a discovered battery to a passive square instead of a winning capture.",
          consequence = "Wastes a free tempo when you could have won a Queen or Rook.",
          correctiveAction = "Check every capture and attack available to the front piece before stepping aside.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Discovered Check Wins the Queen!",
          fen = "4k3/8/8/3q4/4B3/8/8/4R1K1 w - - 0 1",
          recommendedMoveUci = "e4d5",
          argumentText = "White's Rook on e1 lines up with Black's King on e8 behind White's Bishop on e4! Moving Be4xd5 captures Black's Queen AND unleashes a Discovered Check from Re1—Black can't even recapture!",
          highlights = listOf(
            SquareHighlight(sq("e1"), ShadowColor.SAPPHIRE, "e1: Hidden Rook"),
            SquareHighlight(sq("e4"), ShadowColor.SAPPHIRE, "e4: Stepping Bishop"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Free Queen (+9)!"),
            SquareHighlight(sq("e8"), ShadowColor.CRIMSON, "e8: Discovered Check!"),
          ),
          arrows = listOf(
            BoardArrow(sq("e4"), sq("d5"), ShadowColor.EMERALD),
            BoardArrow(sq("e1"), sq("e8"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Removing the Sole Defender",
          fen = "6k1/5ppp/2n5/1B6/3r4/8/5PPP/3R2K1 w - - 0 1",
          recommendedMoveUci = "b5c6",
          argumentText = "Black's Knight on c6 is the ONLY piece protecting Black's Rook on d4. Capturing Bxc6 removes the sole defender—so Rxd4 wins the Rook cleanly on the next move!",
          highlights = listOf(
            SquareHighlight(sq("b5"), ShadowColor.SAPPHIRE, "b5: White Bishop"),
            SquareHighlight(sq("c6"), ShadowColor.EMERALD, "c6: Remove Sole Guard!"),
            SquareHighlight(sq("d4"), ShadowColor.CRIMSON, "d4: Newly Undefended Rook"),
          ),
          arrows = listOf(
            BoardArrow(sq("b5"), sq("c6"), ShadowColor.EMERALD),
            BoardArrow(sq("d1"), sq("d4"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "te03_d1",
          prompt = "Unleash the Discovered Check! Move your e4 Bishop to capture Black's Queen on d5 while uncovering check from your e1 Rook!",
          fen = "4k3/8/8/3q4/4B3/8/8/4R1K1 w - - 0 1",
          acceptedMovesUci = setOf("e4d5"),
          hintText = "Capture Black's Queen on d5 with your e4 Bishop—your e1 Rook simultaneously checks e8!",
          hintHighlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.SAPPHIRE, "e4: Bishop"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Capture Queen + Check!"),
            SquareHighlight(sq("e1"), ShadowColor.SAPPHIRE, "e1: Uncovered Rook"),
          ),
          hintArrows = listOf(
            BoardArrow(sq("e4"), sq("d5"), ShadowColor.EMERALD),
            BoardArrow(sq("e1"), sq("e8"), ShadowColor.CRIMSON, dashed = true),
          ),
          successExplanation = "Lethal Discovered Check! Bxd5+ wins the Queen while Black's King must immediately dodge the e1 Rook!",
          wrongMoveGuidance = "Move your e4 Bishop onto d5 to capture the Queen and uncover check from Re1!",
        ),
        InteractiveDrill(
          id = "te03_d2",
          prompt = "Remove the Defender! Black's Knight on c6 is the ONLY piece guarding Black's Rook on d4. Capture the c6 Knight with your Bishop first!",
          fen = "6k1/5ppp/2n5/1B6/3r4/8/5PPP/3R2K1 w - - 0 1",
          acceptedMovesUci = setOf("b5c6"),
          hintText = "Take Black's Knight on c6 with your b5 Bishop (Bb5xc6)—Black's Rook on d4 is now completely undefended!",
          hintHighlights = listOf(
            SquareHighlight(sq("b5"), ShadowColor.SAPPHIRE, "b5: Bishop"),
            SquareHighlight(sq("c6"), ShadowColor.EMERALD, "c6: Remove Sole Guard!"),
            SquareHighlight(sq("d4"), ShadowColor.CRIMSON, "d4: Next Free Rook!"),
          ),
          hintArrows = listOf(
            BoardArrow(sq("b5"), sq("c6"), ShadowColor.EMERALD),
            BoardArrow(sq("d1"), sq("d4"), ShadowColor.CRIMSON, dashed = true),
          ),
          successExplanation = "Brilliant removal! Bxc6 eliminates the sole guard of d4—now Rxd4 wins a whole Rook cleanly!",
          wrongMoveGuidance = "Black's c6 Knight guards the d4 Rook. Capture the c6 Knight first with Bb5xc6!",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game against Maia (~1100)—look for hidden batteries and overloaded defenders!",
      sparringElo = 1100f,
      sparringTemp = 0.80f,
    ),

    // -------------------------------------------------------------------------
    // TE-04: MECHANICAL CHECKMATE PROCEDURES (LADDER MATE & QUEEN BOX MATE)
    // -------------------------------------------------------------------------
    CurriculumLesson(
      id = "te_04_endgame_mates",
      code = "TE-04",
      chapterNumber = 20,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "Checkmate Procedures: Ladder & Queen Box",
      subtitle = "Mechanical, zero-guesswork endgame techniques to finish every won game without stalemate.",
      conceptTag = "Endgame Checkmates",
      objective = "Execute the Two-Rook Ladder Mate and Queen+King Box Mate mechanically with zero stalemate risk.",
      completionStandard = "Complete a Two-Rook Ladder Mate and a Queen+King Box Mate finish cleanly.",
      notices = listOf(
        AviationNotice(NoticeSeverity.WARNING, "In Queen+King vs. King endgames, NEVER trap the King on the edge with your Queen alone while your own King is far away—that causes Stalemate!"),
        AviationNotice(NoticeSeverity.NOTE, "Two-Rook Ladder Mate ('Lawnmower'): One Rook acts as a wall; the second Rook jumps one rank past it to give Check, driving the King straight off the edge!"),
      ),
      briefingParagraphs = listOf(
        "Winning material means nothing if you cannot deliver checkmate at the end. Master these two mechanical procedures and you will convert 100% of your winning beginner endgames:",
        "1. THE TWO-ROOK LADDER MATE: Keep your Rooks on neighboring files (like a-file and b-file). One Rook holds the 7th rank as an invisible fence while the other slides to the 8th rank for instant Checkmate—no King needed!",
        "2. THE QUEEN + KING BOX MATE: First, use your Queen at a Knight's distance from the enemy King to shrink its cage until it touches the edge of the board. STOP moving your Queen (leaving the King 2 edge squares so it's NOT stalemate!), march your own King directly opposite the enemy King, and then land your Queen right in front of the enemy King for Checkmate!"
      ),
      procedureSteps = listOf(
        "LADDER MATE: Place Rook #1 one rank below the enemy King as a barrier fence.",
        "LADDER MATE: Slide Rook #2 one rank past Rook #1 to check the King and push it to the edge.",
        "QUEEN + KING MATE: Shrink the enemy King to the edge leaving it 2 safe squares (no stalemate!).",
        "QUEEN + KING MATE: March your King directly facing the enemy King, then deliver Queen checkmate adjacent to it.",
      ),
      commonErrors = listOf(
        CommonErrorEntry(
          error = "Chasing the lone King with endless random Queen checks instead of bringing your own King to help.",
          consequence = "Burns moves toward the 50-move draw rule and risks accidental Stalemate.",
          correctiveAction = "Hold the enemy King on the edge, march your King in, then finish cleanly.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: The Two-Rook Ladder Mate ('Lawnmower')",
          fen = "4k3/1R6/8/8/8/8/R7/6K1 w - - 0 1",
          recommendedMoveUci = "a2a8",
          argumentText = "Rook #1 on b7 seals off the ENTIRE 7th rank like a laser wall. Sliding Rook #2 from a2 straight to a8 delivers instant Ladder Checkmate!",
          highlights = listOf(
            SquareHighlight(sq("b7"), ShadowColor.SAPPHIRE, "b7: Barrier Wall (Rank 7)"),
            SquareHighlight(sq("a2"), ShadowColor.SAPPHIRE, "a2: Jumping Rook"),
            SquareHighlight(sq("a8"), ShadowColor.EMERALD, "a8: Ladder Checkmate!"),
            SquareHighlight(sq("e8"), ShadowColor.CRIMSON, "e8: Trapped King"),
          ),
          arrows = listOf(
            BoardArrow(sq("a2"), sq("a8"), ShadowColor.EMERALD),
            BoardArrow(sq("b7"), sq("h7"), ShadowColor.SAPPHIRE, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: Queen + King Final Delivery",
          fen = "4k3/8/4K3/8/8/8/1Q6/8 w - - 0 1",
          recommendedMoveUci = "b2b8",
          argumentText = "White's King on e6 stands directly opposite Black's King on e8—sealing off d7, e7, and f7. Sliding Qb2 straight to b8 delivers clean Checkmate along the 8th rank!",
          highlights = listOf(
            SquareHighlight(sq("e6"), ShadowColor.SAPPHIRE, "e6: King Seals d7/e7/f7"),
            SquareHighlight(sq("b2"), ShadowColor.SAPPHIRE, "b2: Queen"),
            SquareHighlight(sq("b8"), ShadowColor.EMERALD, "b8: Checkmate!"),
            SquareHighlight(sq("e8"), ShadowColor.CRIMSON, "e8: Trapped King"),
          ),
          arrows = listOf(
            BoardArrow(sq("b2"), sq("b8"), ShadowColor.EMERALD),
            BoardArrow(sq("b8"), sq("e8"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
      ),
      drills = listOf(
        InteractiveDrill(
          id = "te04_d1",
          prompt = "Finish the Two-Rook Ladder Mate! Your b7 Rook already seals the 7th rank—deliver Checkmate on the 8th rank with your a2 Rook!",
          fen = "4k3/1R6/8/8/8/8/R7/6K1 w - - 0 1",
          acceptedMovesUci = setOf("a2a8"),
          hintText = "Slide Ra2 straight up the a-file to a8 for instant Ladder Checkmate!",
          hintHighlights = listOf(
            SquareHighlight(sq("a2"), ShadowColor.SAPPHIRE, "a2: Rook"),
            SquareHighlight(sq("a8"), ShadowColor.EMERALD, "a8: Ladder Mate!"),
          ),
          hintArrows = listOf(BoardArrow(sq("a2"), sq("a8"), ShadowColor.EMERALD)),
          successExplanation = "Checkmate! The Two-Rook Ladder works on every board—barrier wall + jumping rook = 100% guaranteed win.",
          wrongMoveGuidance = "Slide your a2 Rook straight up to a8 while your b7 Rook seals off the 7th rank!",
          requireCheckmate = true,
        ),
        InteractiveDrill(
          id = "te04_d2",
          prompt = "Finish the Queen + King Box Mate! Your King on e6 already blocks d7, e7, and f7—deliver Checkmate in 1 with your Queen!",
          fen = "4k3/8/4K3/8/8/8/1Q6/8 w - - 0 1",
          acceptedMovesUci = setOf("b2b8", "b2h8"),
          hintText = "Slide your Queen from b2 to b8 (or h8)—your e6 King takes away every escape square on the 7th rank!",
          hintHighlights = listOf(
            SquareHighlight(sq("b2"), ShadowColor.SAPPHIRE, "b2: Queen"),
            SquareHighlight(sq("b8"), ShadowColor.EMERALD, "b8: Checkmate!"),
            SquareHighlight(sq("e6"), ShadowColor.SAPPHIRE, "e6: Guarding King"),
          ),
          hintArrows = listOf(BoardArrow(sq("b2"), sq("b8"), ShadowColor.EMERALD)),
          successExplanation = "Clean Box Checkmate! Your King on e6 and Queen on the 8th rank leave zero escape squares.",
          wrongMoveGuidance = "Send your Queen to the 8th rank (Qb2 to b8) while your King seals d7, e7, and f7!",
          requireCheckmate = true,
        ),
      ),
      realGameFen = "4k3/8/8/8/8/8/R6R/4K3 w - - 0 1",
      realGameGoal = "Execute the full Two-Rook Ladder Mate from scratch against Maia!",
      sparringElo = 1000f,
      sparringTemp = 0.80f,
    ),
  )
}
