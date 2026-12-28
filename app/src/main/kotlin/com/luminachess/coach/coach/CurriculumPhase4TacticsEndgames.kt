package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.SquareUtil

internal object CurriculumPhase4TacticsEndgames {
  private fun sq(alg: String) = SquareUtil.fromAlgebraic(alg)

  val LESSONS: List<CurriculumLesson> = listOf(
    // LESSON 17
    CurriculumLesson(
      id = "te_01_fork",
      code = "17",
      chapterNumber = 17,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "The Fork (Double Attack)",
      subtitle = "Attack two enemy pieces at once—your opponent can only save one!",
      conceptTag = "Fork Tactic",
      goalSummary = "Spot and play Knight Forks (like c7) and Pawn Forks to win guaranteed pieces.",
      tips = listOf(
        LessonTip(TipKind.PRO_TIP, "A Fork hits two pieces at the same time. Your opponent only gets one move, so you're guaranteed to win the other piece!"),
        LessonTip(TipKind.REMEMBER, "A 'Royal Fork' hits the enemy King plus another big piece—forcing a King move so you win the other piece for sure!"),
      ),
      explanationParagraphs = listOf(
        "The Fork is the most fun—and most winning—tactic in chess! Even a tiny 1-point pawn can fork two big enemy pieces at once.",
        "Knights are the ultimate fork masters because their L-shape jump cannot be blocked, and enemy Queens or Rooks can't strike back along a Knight's path.",
        "Cool shortcut: whenever an enemy King and Queen (or King and Rook) sit on the SAME COLOR square, immediately look for a Knight square that hits both!"
      ),
      quickSteps = listOf(
        "Spot any two big enemy pieces (King, Queen, Rook) sitting on the same square color.",
        "Look for a safe Knight square that reaches both targets in an L-shape.",
        "Check that no enemy pawn or piece guards your landing square.",
        "Jump in, fork both pieces, and collect the winner next turn!",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Jumping into a fork square that an enemy pawn or Queen already guards.",
          whyItHurts = "Your opponent just captures your Knight for free.",
          doThisInstead = "Make sure the fork square is safe before jumping in.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: The Classic c7 Royal Knight Fork",
          fen = "r1b1kb1r/ppp2ppp/3p1n2/1N2p3/2B1P2q/3P4/PPP2PPP/R1BQK2R w KQkq - 0 7",
          recommendedMoveUci = "b5c7",
          argumentText = "Black's King on e8 and Rook on a8 are ripe for a fork—and c7 is undefended! Jumping Nb5xc7+ checks the King AND traps the a8 Rook at once!",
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
          prompt = "Land the Royal Fork! Jump your Knight to attack Black's King on e8 and Rook on a8 at the same time.",
          fen = "r1b1kb1r/ppp2ppp/3p1n2/1N2p3/2B1P2q/3P4/PPP2PPP/R1BQK2R w KQkq - 0 7",
          acceptedMovesUci = setOf("b5c7"),
          hintText = "Capture the c7 pawn with your b5 Knight (Nb5xc7+).",
          hintHighlights = listOf(
            SquareHighlight(sq("b5"), ShadowColor.SAPPHIRE, "b5: Knight"),
            SquareHighlight(sq("c7"), ShadowColor.EMERALD, "c7: Fork Square"),
          ),
          hintArrows = listOf(BoardArrow(sq("b5"), sq("c7"), ShadowColor.EMERALD)),
          successExplanation = "Royal Fork! Nxc7+ forces Black's King to move so you scoop up the a8 Rook next turn (+5 points).",
          wrongMoveGuidance = "Look at c7—it forks both Black's King on e8 and Rook on a8! Move Nb5 to c7.",
        ),
        InteractiveDrill(
          id = "te01_d2",
          prompt = "Play the Pawn Fork! Push one pawn to attack BOTH Black's Knight on c5 and Bishop on e5.",
          fen = "6k1/5ppp/8/2n1b3/8/8/3P1PPP/6K1 w - - 0 1",
          acceptedMovesUci = setOf("d2d4"),
          hintText = "Push your d2 pawn two squares straight up to d4!",
          hintHighlights = listOf(
            SquareHighlight(sq("d2"), ShadowColor.SAPPHIRE, "d2: Pawn"),
            SquareHighlight(sq("d4"), ShadowColor.EMERALD, "d4: Fork Both Pieces!"),
          ),
          hintArrows = listOf(BoardArrow(sq("d2"), sq("d4"), ShadowColor.EMERALD)),
          successExplanation = "Awesome Pawn Fork! d4 hits both c5 and e5 at once—Black has to lose a 3-point piece!",
          wrongMoveGuidance = "Push your d2 pawn two squares to d4 so it attacks c5 and e5 diagonally at once.",
        ),
      ),
      realGameFen = "r1b1kb1r/ppp2ppp/3p1n2/1N2p3/2B1P2q/3P4/PPP2PPP/R1BQK2R w KQkq - 0 7",
      realGameGoal = "Play Nxc7+ and convert your extra Rook into a win against Maia (~950)!",
      sparringElo = 950f,
      sparringTemp = 0.85f,
    ),

    // LESSON 18
    CurriculumLesson(
      id = "te_02_pin_skewer",
      code = "18",
      chapterNumber = 18,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "The Pin & The Skewer",
      subtitle = "Freeze pieces stuck in front of the King (Pin) or X-ray right through the King (Skewer).",
      conceptTag = "Pins & Skewers",
      goalSummary = "Freeze enemy pieces with Pins and win hidden targets behind enemy Kings with Skewers.",
      tips = listOf(
        LessonTip(TipKind.REMEMBER, "Only sliding pieces (Bishops, Rooks, and Queens) can create Pins and Skewers."),
        LessonTip(TipKind.PRO_TIP, "PIN = smaller piece in front, bigger piece behind. SKEWER = bigger piece (like the King!) in front, prize behind."),
        LessonTip(TipKind.PRO_TIP, "Remember 'PP on the PP' — Put Pressure on the Pinned Piece! Attack a frozen piece again with a pawn to win it for free."),
      ),
      explanationParagraphs = listOf(
        "A Pin freezes an enemy piece in place because moving it would expose a more valuable piece behind it. If the King is behind it, moving the front piece is literally illegal!",
        "Once a piece is pinned, pile another attacker (like a cheap pawn!) onto it. Since it can't run away, you win it cleanly.",
        "A Skewer is an inside-out Pin: you check the King (or attack the Queen) along a straight line or diagonal, forcing it to step out of the way so you capture the Rook or Queen standing right behind it!"
      ),
      quickSteps = listOf(
        "Look for two enemy pieces lined up on the same file, rank, or diagonal.",
        "Slide your Rook, Bishop, or Queen onto that line to pin or skewer them.",
        "Against a Pin, bring a second attacker (especially a pawn) to win the frozen piece.",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Setting up a Pin on a square where the opponent can just capture your pinning piece.",
          whyItHurts = "Loses your Bishop or Rook instead of winning theirs.",
          doThisInstead = "Make sure your pinning piece stands on a safe or defended square.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Freezing Black's Queen Against the King!",
          fen = "4k3/4q3/8/8/8/8/8/3R2K1 w - - 0 1",
          recommendedMoveUci = "d1e1",
          argumentText = "Black's Queen on e7 sits right in front of Black's King on e8! Sliding Rd1 to e1 pins the Queen to the King—she CANNOT step off the e-file, winning you a Queen for a Rook (+4 net profit)!",
          highlights = listOf(
            SquareHighlight(sq("d1"), ShadowColor.SAPPHIRE, "d1: Rook"),
            SquareHighlight(sq("e1"), ShadowColor.EMERALD, "e1: Winning Pin!"),
            SquareHighlight(sq("e7"), ShadowColor.CRIMSON, "e7: Frozen Queen"),
            SquareHighlight(sq("e8"), ShadowColor.AMBER, "e8: King Behind"),
          ),
          arrows = listOf(
            BoardArrow(sq("d1"), sq("e1"), ShadowColor.EMERALD),
            BoardArrow(sq("e1"), sq("e8"), ShadowColor.CRIMSON, dashed = true),
          ),
        ),
        VisualArgumentStep(
          stepTitle = "Step 2: The Skewer (X-Ray Through the King!)",
          fen = "4k2r/8/8/8/8/8/8/R5K1 w - - 0 1",
          recommendedMoveUci = "a1a8",
          argumentText = "Black's King on e8 sits in FRONT of Black's Rook on h8! Slide Ra1 to a8+ to check the King—once the King steps away, you scoop up the free Rook on h8!",
          highlights = listOf(
            SquareHighlight(sq("a1"), ShadowColor.SAPPHIRE, "a1: White Rook"),
            SquareHighlight(sq("a8"), ShadowColor.EMERALD, "a8: Skewer Check!"),
            SquareHighlight(sq("e8"), ShadowColor.AMBER, "e8: King Must Move"),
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
          prompt = "Pin Black's Queen to the King! Slide your Rook onto the e-file to freeze the Queen in place.",
          fen = "4k3/4q3/8/8/8/8/8/3R2K1 w - - 0 1",
          acceptedMovesUci = setOf("d1e1"),
          hintText = "Move Rd1 one square right to e1 to pin Black's e7 Queen against the e8 King!",
          hintHighlights = listOf(
            SquareHighlight(sq("d1"), ShadowColor.SAPPHIRE, "d1: Rook"),
            SquareHighlight(sq("e1"), ShadowColor.EMERALD, "e1: Winning Pin!"),
          ),
          hintArrows = listOf(BoardArrow(sq("d1"), sq("e1"), ShadowColor.EMERALD)),
          successExplanation = "Pinned! Black's 9-point Queen is stuck in front of the King and has to trade for your 5-point Rook.",
          wrongMoveGuidance = "Line up your Rook on the same file as Black's Queen (e7) and King (e8): move Rd1 to e1!",
        ),
        InteractiveDrill(
          id = "te02_d2",
          prompt = "Play the Skewer! Check Black's King on the 8th rank to win the undefended Rook hiding on h8.",
          fen = "4k2r/8/8/8/8/8/8/R5K1 w - - 0 1",
          acceptedMovesUci = setOf("a1a8"),
          hintText = "Slide your Rook straight up to a8 to skewer Black's King and h8 Rook!",
          hintHighlights = listOf(
            SquareHighlight(sq("a1"), ShadowColor.SAPPHIRE, "a1: Rook"),
            SquareHighlight(sq("a8"), ShadowColor.EMERALD, "a8: Skewer Check!"),
          ),
          hintArrows = listOf(BoardArrow(sq("a1"), sq("a8"), ShadowColor.EMERALD)),
          successExplanation = "Clean Skewer! Black's King must move off rank 8, handing you the h8 Rook for free!",
          wrongMoveGuidance = "Slide your Rook from a1 to a8 to check Black's King right through to the h8 Rook!",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game against Maia (~1000)—hunt for Pins & Skewers on open lines!",
      sparringElo = 1000f,
      sparringTemp = 0.85f,
    ),

    // LESSON 19
    CurriculumLesson(
      id = "te_03_discovered_defender",
      code = "19",
      chapterNumber = 19,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "Discovered Attacks & Removing the Guard",
      subtitle = "Unleash sneaky hidden checks and knock out the single defender holding your opponent together.",
      conceptTag = "Sneaky Tactics",
      goalSummary = "Win big pieces with Discovered Checks and spot when taking out a sole guard wins a free piece.",
      tips = listOf(
        LessonTip(TipKind.PRO_TIP, "In a Discovered Check, the piece stepping out of the way gets a 'FREE MOVE' to capture anything while the hidden Rook or Bishop forces the enemy King to react!"),
        LessonTip(TipKind.PRO_TIP, "Whenever an enemy piece only has ONE guard, check if you can capture or chase away that single guard first!"),
      ),
      explanationParagraphs = listOf(
        "A Discovered Attack is like a magic trick: you move one piece out of the way, and suddenly a Rook, Bishop, or Queen waiting right behind it fires at your opponent!",
        "When the hidden attack is a CHECK (a Discovered Check), your opponent MUST save their King—letting the piece that stepped aside grab a Queen or Rook with zero comeback!",
        "Removing the Guard is another beginner favorite: spot a big enemy piece protected by just ONE defender, capture that defender first, and sweep up the unprotected prize!"
      ),
      quickSteps = listOf(
        "Look for your Rook, Bishop, or Queen aimed toward the enemy King with one friendly piece in between.",
        "Move the middle piece to capture or attack something big—unleashing the hidden Check!",
        "Also check enemy pieces with just ONE guard—can you capture that guard first?",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Stepping the front piece aside to a random square instead of grabbing a big target.",
          whyItHurts = "Wastes your free move when you could have won a Queen or Rook.",
          doThisInstead = "Scan every big capture your front piece can make before stepping out of the way.",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: Discovered Check Wins the Queen!",
          fen = "4k3/8/8/3q4/4B3/8/8/4R1K1 w - - 0 1",
          recommendedMoveUci = "e4d5",
          argumentText = "Your Rook on e1 lines up with Black's King behind your e4 Bishop! Moving Be4xd5 captures Black's Queen AND uncovers check from Re1—Black can't even recapture your Bishop!",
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
          stepTitle = "Step 2: Knocking Out the Sole Guard",
          fen = "6k1/5ppp/2n5/1B6/3r4/8/5PPP/3R2K1 w - - 0 1",
          recommendedMoveUci = "b5c6",
          argumentText = "Black's Knight on c6 is the ONLY guard protecting Black's Rook on d4. Taking Bxc6 removes that lone guard—so Rxd4 wins the Rook cleanly next turn!",
          highlights = listOf(
            SquareHighlight(sq("b5"), ShadowColor.SAPPHIRE, "b5: White Bishop"),
            SquareHighlight(sq("c6"), ShadowColor.EMERALD, "c6: Remove Sole Guard!"),
            SquareHighlight(sq("d4"), ShadowColor.CRIMSON, "d4: Newly Free Rook"),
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
          prompt = "Unleash the Discovered Check! Move your e4 Bishop to capture Black's Queen on d5 while uncovering check from Re1!",
          fen = "4k3/8/8/3q4/4B3/8/8/4R1K1 w - - 0 1",
          acceptedMovesUci = setOf("e4d5"),
          hintText = "Capture Black's Queen on d5 with your e4 Bishop—your e1 Rook checks e8 at the exact same moment!",
          hintHighlights = listOf(
            SquareHighlight(sq("e4"), ShadowColor.SAPPHIRE, "e4: Bishop"),
            SquareHighlight(sq("d5"), ShadowColor.EMERALD, "d5: Take Queen + Check!"),
            SquareHighlight(sq("e1"), ShadowColor.SAPPHIRE, "e1: Hidden Rook"),
          ),
          hintArrows = listOf(
            BoardArrow(sq("e4"), sq("d5"), ShadowColor.EMERALD),
            BoardArrow(sq("e1"), sq("e8"), ShadowColor.CRIMSON, dashed = true),
          ),
          successExplanation = "Boom! Bxd5+ wins the Queen while Black's King must immediately dodge your e1 Rook!",
          wrongMoveGuidance = "Move your e4 Bishop onto d5 to capture the Queen and uncover check from Re1!",
        ),
        InteractiveDrill(
          id = "te03_d2",
          prompt = "Remove the Guard! Black's c6 Knight is the ONLY piece protecting Black's d4 Rook. Capture the c6 Knight first!",
          fen = "6k1/5ppp/2n5/1B6/3r4/8/5PPP/3R2K1 w - - 0 1",
          acceptedMovesUci = setOf("b5c6"),
          hintText = "Capture Black's c6 Knight with your b5 Bishop—now Black's Rook on d4 is completely unguarded!",
          hintHighlights = listOf(
            SquareHighlight(sq("b5"), ShadowColor.SAPPHIRE, "b5: Bishop"),
            SquareHighlight(sq("c6"), ShadowColor.EMERALD, "c6: Remove Guard!"),
            SquareHighlight(sq("d4"), ShadowColor.CRIMSON, "d4: Next Free Rook!"),
          ),
          hintArrows = listOf(
            BoardArrow(sq("b5"), sq("c6"), ShadowColor.EMERALD),
            BoardArrow(sq("d1"), sq("d4"), ShadowColor.CRIMSON, dashed = true),
          ),
          successExplanation = "Awesome tactic! Bxc6 knocks out the sole defender of d4—now Rxd4 wins a free Rook!",
          wrongMoveGuidance = "Black's c6 Knight guards the d4 Rook. Capture the c6 Knight first with Bb5xc6!",
        ),
      ),
      realGameFen = ChessBoard.STARTING_FEN,
      realGameGoal = "Play a coached game against Maia (~1100)—look for hidden checks and lone defenders!",
      sparringElo = 1100f,
      sparringTemp = 0.80f,
    ),

    // LESSON 20
    CurriculumLesson(
      id = "te_04_endgame_mates",
      code = "20",
      chapterNumber = 20,
      phase = CurriculumPhase.TACTICS_AND_ENDGAMES,
      title = "Easy Endgames: Ladder & Queen Box Mate",
      subtitle = "Two foolproof ways to checkmate a lone King every single time without stalemate!",
      conceptTag = "Winning Endgames",
      goalSummary = "Close out won games cleanly using the Two-Rook Ladder Mate and the Queen + King Box Mate.",
      tips = listOf(
        LessonTip(TipKind.PRO_TIP, "Two-Rook Ladder ('Lawnmower'): One Rook acts as a wall, the other hops one row past it to give Check—pushing the King straight off the edge!"),
        LessonTip(TipKind.WATCH_OUT, "In Queen + King vs. King, leave the enemy King 2 edge squares while walking your own King over—never trap it alone or you'll cause Stalemate!"),
      ),
      explanationParagraphs = listOf(
        "Winning pieces feels great, and closing out the checkmate cleanly seals the deal! Master these two simple patterns and you'll win every endgame:",
        "1. TWO-ROOK LADDER MATE: Keep your two Rooks on neighboring files (like a-file and b-file). One Rook blocks a whole row like a fence while the other slides one row past it to check—rolling the enemy King straight to the edge!",
        "2. QUEEN + KING BOX MATE: Shrink the enemy King's cage to the edge (leaving it 2 squares to pace back and forth so it's NOT stalemate!), walk your own King right across from it, and deliver Checkmate with your Queen!"
      ),
      quickSteps = listOf(
        "Ladder Mate: Hold one row with Rook #1 like a fence.",
        "Ladder Mate: Slide Rook #2 one row past Rook #1 to check and push the King back.",
        "Queen Box Mate: Push the King to the edge leaving it 2 safe squares (no stalemate!).",
        "Queen Box Mate: Walk your King directly across from theirs, then checkmate with your Queen.",
      ),
      commonMistakes = listOf(
        CommonMistake(
          mistake = "Chasing the lone King with endless Queen checks without bringing your King over.",
          whyItHurts = "Wastes moves and makes it easy to blunder into Stalemate.",
          doThisInstead = "Hold the King on the edge, walk your own King over to help, then finish cleanly!",
        ),
      ),
      visualSteps = listOf(
        VisualArgumentStep(
          stepTitle = "Step 1: The Two-Rook Ladder ('Lawnmower')",
          fen = "4k3/1R6/8/8/8/8/R7/6K1 w - - 0 1",
          recommendedMoveUci = "a2a8",
          argumentText = "Your b7 Rook blocks the ENTIRE 7th rank like a wall. Sliding your a2 Rook straight up to a8 delivers instant Ladder Checkmate—your King doesn't even need to move!",
          highlights = listOf(
            SquareHighlight(sq("b7"), ShadowColor.SAPPHIRE, "b7: Wall on Rank 7"),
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
          stepTitle = "Step 2: Queen + King Final Blow",
          fen = "4k3/8/4K3/8/8/8/1Q6/8 w - - 0 1",
          recommendedMoveUci = "b2b8",
          argumentText = "Your King on e6 stands face-to-face with Black's King on e8—blocking d7, e7, and f7. Slide Qb2 straight up to b8 for clean Checkmate along the 8th rank!",
          highlights = listOf(
            SquareHighlight(sq("e6"), ShadowColor.SAPPHIRE, "e6: King Blocks d7/e7/f7"),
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
          prompt = "Finish the Two-Rook Ladder Mate! Your b7 Rook holds rank 7—deliver Checkmate on rank 8 with your a2 Rook!",
          fen = "4k3/1R6/8/8/8/8/R7/6K1 w - - 0 1",
          acceptedMovesUci = setOf("a2a8"),
          hintText = "Slide Ra2 straight up the a-file to a8 for instant Ladder Checkmate!",
          hintHighlights = listOf(
            SquareHighlight(sq("a2"), ShadowColor.SAPPHIRE, "a2: Rook"),
            SquareHighlight(sq("a8"), ShadowColor.EMERALD, "a8: Ladder Mate!"),
          ),
          hintArrows = listOf(BoardArrow(sq("a2"), sq("a8"), ShadowColor.EMERALD)),
          successExplanation = "Checkmate! Wall + jumping Rook = 100% foolproof Ladder Mate every single time.",
          wrongMoveGuidance = "Slide your a2 Rook straight up to a8 while your b7 Rook blocks rank 7!",
          requireCheckmate = true,
        ),
        InteractiveDrill(
          id = "te04_d2",
          prompt = "Finish the Queen + King Box Mate! Your e6 King blocks d7, e7, and f7—deliver Checkmate in 1 with your Queen!",
          fen = "4k3/8/4K3/8/8/8/1Q6/8 w - - 0 1",
          acceptedMovesUci = setOf("b2b8", "b2h8"),
          hintText = "Slide your Queen from b2 to b8 (or h8)—your e6 King takes away every escape square on rank 7!",
          hintHighlights = listOf(
            SquareHighlight(sq("b2"), ShadowColor.SAPPHIRE, "b2: Queen"),
            SquareHighlight(sq("b8"), ShadowColor.EMERALD, "b8: Checkmate!"),
            SquareHighlight(sq("e6"), ShadowColor.SAPPHIRE, "e6: Helping King"),
          ),
          hintArrows = listOf(BoardArrow(sq("b2"), sq("b8"), ShadowColor.EMERALD)),
          successExplanation = "Clean Checkmate! Your King and Queen worked together like clockwork.",
          wrongMoveGuidance = "Send your Queen to the 8th rank (Qb2 to b8) while your King guards d7, e7, and f7!",
          requireCheckmate = true,
        ),
      ),
      realGameFen = "4k3/8/8/8/8/8/R6R/4K3 w - - 0 1",
      realGameGoal = "Try rolling Black's King to the edge with the Two-Rook Ladder Mate!",
      sparringElo = 1000f,
      sparringTemp = 0.80f,
    ),
  )
}
