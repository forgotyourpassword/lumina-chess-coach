# Learning module

A lesson is a deck of 8 to 12 short steps. Each step has one idea, one visual that fills most of the screen, and at most
35 words. There are no tabs and no text-only screens. The learner touches the board at least three times in every lesson.

Lessons are data: one JSON file per lesson in `app/src/main/assets/lessons/`, named `<lesson id>.json`. The app plays
them, `tools/check_lessons.py` checks the chess, and a 3D renderer can read the same files.

## Decisions

| Topic | Decision | Reason |
|---|---|---|
| Structure | One deck of steps replaces Guide, See It Live and Try It | The Guide tab taught square names with no board on screen |
| Motion | The app draws looping board animations. No GIF files | Sharp at any size, follows the board theme, tiny, and every move can be checked |
| Content | JSON files, not Kotlin | Checked in seconds without a build, and shared with other tools |
| Drills | Use positions the lesson has not shown, and play out the payoff | The old drills repeated the demo and stopped before the capture |
| App navigation | Hidden while a lesson is open | Gives the board the space |
| Generated art | Openers and part headers only | Image models draw positions wrongly |
| Progress | `completed_chapters` is unchanged. New key per lesson: `lesson_step_<id>` | Nobody loses progress |

## File format

```json
{
  "id": "gs_06_knight",
  "minutes": 4,
  "steps": [ ... ]
}
```

Every step has `kind`, `title` (7 words or fewer) and `text` (35 words or fewer). Squares are `"e4"`. Moves are UCI
(`"g1f3"`, `"d7d8q"`).

| kind | Other fields | Use |
|---|---|---|
| `art` | `art` (drawable name), `alt` | Lesson opener. First step only |
| `clip` | `clip` | A looping board animation |
| `compare` | `left`, `right`: each `{label, good, clip}`, label 5 words or fewer | Right and wrong, or two cases, side by side |
| `scale` | `left`, `right`: lists of piece letters; `leftLabel`, `rightLabel` | Piece values on a balance |
| `tap` | `fen`, `answer`, `need`, `wrong`, `done`, optional `view` | Tap the squares |
| `drill` | `drill` | Play the move |
| `recap` | `points`: exactly 3 of `{text, clip}` | Last step only. `text` of the step itself says what to try next |

### clip

```json
{
  "fen": "4k2r/8/8/8/8/8/8/R5K1 w - - 0 1",
  "view": "white",
  "beats": [
    { "say": "The king stands in front of the rook.", "marks": {"e8": "key", "h8": "target"} },
    { "say": "The rook checks along the rank.", "move": "a1a8", "ray": "a8h8", "claims": ["check", "skewer:a8:e8:h8"] },
    { "say": "The king has to step off the rank.", "move": "e8d7", "grade": "reply" },
    { "say": "Now the rook behind it is free.", "move": "a8h8", "claims": ["wins:5"] }
  ]
}
```

`view` is `white` (default) or `black`, the side at the bottom. A clip has 1 to 6 beats. Beat fields, all optional
except `say` (14 words or fewer):

- `move`: played on the board. `grade` is `good` (default), `mistake` (a deliberate error, shown in red) or `reply` (the
  other side's move).
- `bump`: a move the piece is not allowed to make, such as `"e7d6"`. The piece starts to go, shakes and returns.
- `marks`: square to colour. `piece` = sapphire, `good` = emerald, `key` = amber, `target` and `danger` = crimson.
- `labels`: square to a tag of 2 words or fewer. At most 3 in a beat.
- `arrows`: `"c4f7:danger"`, with `:dashed` for a threat that has not happened yet.
- `reach`: a square. Lights every square that piece can move to, one after another, and counts them.
- `tally`: a square. Draws a line from every attacker and defender to it, and shows both counts.
- `escape`: `true`. Marks each square around the king of the side to move as open or closed.
- `ray`: a line from a sliding piece that passes through the pieces in between, such as `"e1e8"`.
- `lock`: squares that show a padlock.
- `claims`: facts the checkers prove on the position after the beat's move. See below.

### tap

`answer` is one of `{"reach": "d4"}` (all squares that piece can move to), `{"squares": ["e4"]}` or
`{"loose": "white"}` (every piece of that colour that is attacked and has no defender). `need` is how many the learner has to find.
`wrong` and `done` are one or two sentences, 25 words or fewer.

### drill

```json
{
  "id": "te02_d2",
  "fen": "8/6r1/8/8/3k4/B7/8/5K2 w - - 0 1",
  "plies": [
    {
      "accept": ["a3b2"],
      "nudge": {"square": "a3", "text": "Which diagonal runs through both the king and the rook?"},
      "show": {"marks": {"a3": "piece", "b2": "good"}, "arrows": ["a3b2:good"]},
      "yes": "The king is in check and has to move.",
      "no": "That leaves the king and rook alone. Look for one diagonal through both.",
      "noFor": {"a3f8": "That attacks the rook, but it can simply move away."},
      "reply": "d4e4"
    },
    { "accept": ["b2g7"], "nudge": {}, "show": {}, "yes": "", "no": "" }
  ]
}
```

One or two learner moves. `view` is optional, as in a clip. `reply` is the other side's move after the learner's. The step's `text` is the task. With
`"mate": true` any move that gives checkmate is accepted. A move that is as good as the accepted one must be in `accept`.

### claims

| Claim | Meaning on the position after the beat's move |
|---|---|
| `check`, `mate`, `stalemate` | Game state |
| `loose:d5` | The piece is attacked and has no defender |
| `guarded:g4` | The piece has at least one defender |
| `tally:d4:2:1` | The piece has 2 attackers and 1 defender |
| `reach:e4:8` | The piece can move to exactly 8 squares |
| `fork:c7:e8,a8` | The piece on c7 attacks all of these and cannot be taken for free |
| `pin:e7:e1` | The piece on e7 may not leave the line, because the slider on e1 would then attack its king |
| `skewer:a8:e8:h8` | The slider on a8 attacks e8, and h8 is behind it on the same line |
| `wins:5` | The learner's side has gained at least 5 points since the first beat |

## How it is checked

1. `tools/check_lessons.py` (Python, python-chess, Stockfish). Format and word limits; legal positions and moves; bumps
   that really are illegal; claims; square names in the text that match the board. Stockfish then judges every move:
   a `good` or accepted move may not throw away more than 0.9 pawns, a `mistake` has to lose at least 1.5, and no
   unlisted drill move may be as good as the accepted one, unless its own `noFor` text explains it.
2. `LessonContentTest.kt` (runs with the app's tests). Every file parses and every move and claim holds under the app's
   own rules engine.

3. A person or a second model reads every sentence against the board. The tools prove the moves, not the words: the first
   full read (2026-12-28, 218 steps) changed about 100 sentences that had passed both checks.

## Screen

- **Top bar, 44dp:** back, one progress segment per step (tap a finished one to go back to it), step count.
- **Visual:** as large as possible. **Text:** title 22sp, body 18sp, line height 1.45. **Buttons:** Back and Next, at
  least 48dp high, always in the same place. Swiping left and right also works, except on boards you can touch.
- **Inner screen:** board on top, text under it on the left and buttons on the right. Side by side only when that makes
  the board larger.
- **Cover screen:** board at full width, text under it, buttons fixed at the bottom. `compare` shows one board with a
  two-way switch, and moves to the second by itself once.
- **Tabletop:** board above the hinge, text and buttons below. Nothing within 12dp of the hinge.
- Finishing the last step marks the lesson done. Buttons: Play against Maia, Next lesson, All lessons.

## Motion

- Slide 420ms, ease in and out, with a slight lift. Knight: 520ms arc with its shadow on the board. Castling moves both
  pieces. A captured piece shrinks and fades as the other lands. Bump: 28% of the way, shake, return.
- Arrows and rays draw outward in 240ms. Reach squares light 70ms apart, nearest first.
- Hold each beat 1.2 seconds plus 0.25 seconds a word. Hold the last beat 1.5 seconds longer, then fade and loop.
- Under the board: play or pause, and one dot per beat. Tapping a dot goes to that beat and pauses. Tapping the board
  pauses.
- With system animations off, a clip does not play by itself. The dots become Back and Next for beats, with no pulsing
  or shaking.
- TalkBack: the board describes its pieces and marks, and reads each beat's `say` when the learner changes it. It does
  not read out loops. On `tap` and `drill` boards each square can be focused and says what stands on it.

## Lesson list

A "Continue" card with the lesson's art, title and step. Then four parts, each with a header picture and its count. Each
lesson card has a picture of a real position from that lesson drawn by the app, the title, one line, "9 steps, about 4
min", and progress. The whole card opens the lesson. A small Play button starts the coached game.

## Writing

- Say what to look at, then what it means. "The rook on d8 has no defender. Take it."
- One plain statement as the title: "A pinned piece cannot move." No "X & Y", no colons, no questions unless the learner
  answers it on that step.
- Short, warm and direct, as a good coach would talk. At most one exclamation mark in a lesson. No "Boom", "superpower",
  "crush" or "100% foolproof". No em dashes.
- Use a chess word the first time together with what it means.
- In a clip, name squares only when they are marked on the board at that moment. After lesson 1, a `tap` or `drill` may
  name a square, because finding it is good practice.
- `yes` stays on screen after the other side has replied, so write it to be true then too: "That was check, so the king had
  to move."
- `no` is shown for every wrong move without its own `noFor`, so it has to be true for all of them.
- Say what was gained, not who is ahead, unless the points on the board say so.
- American spelling.
- The caption (`say`) tells what is happening now. The `text` tells why it matters. They never repeat each other.

## The 20 lessons

What each lesson has to make the learner see. "Fix" marks teaching in version 1.2.0 that Stockfish or the rules showed
to be wrong.

| # | id | The visual argument |
|---|---|---|
| 1 | `gs_01_board` | A letter lights a file, a number lights a rank, and they cross on one square. Learner taps named squares. A knight reaches more from the centre than the edge, so the centre matters |
| 2 | `gs_02_rook` | Reach on an empty board is always 14. Own pawns cut it to nothing. Compare the rook shut in a corner with the rook on an open file |
| 3 | `gs_03_bishop` | Reach on one colour only. Two bishops together cover both colours. Compare a bishop behind its own pawns with one in the open. **Fix:** Bxg7 was shown as strong and just loses the bishop to the king; the rook on h7 was called undefended but the king guards it |
| 4 | `gs_04_queen` | Rook reach plus bishop reach makes the queen, 27 squares from the centre. A safe double attack. An early queen gets chased while the other side develops. **Fix:** Qa4+ loses the queen to the rook on a8; in the Qe1+ drill White's own f2 pawn blocks the line to h4 |
| 5 | `gs_05_king` | One step in each direction, and squares it may not enter because they are attacked. Kings keep a square apart. Safe behind pawns early, active in the centre late |
| 6 | `gs_06_knight` | Two and one, always to the other colour. It jumps. Compare 8 squares in the centre with 2 in the corner |
| 7 | `gs_07_pawn` | Moves straight, takes diagonally, gets stuck. Two squares only from the start. A pawn that gets across becomes a queen |
| 8 | `cf_01_values` | The scale: a queen against three pawns, a rook against a bishop. Free piece against guarded piece. **Fix:** the rook on g4 was called unprotected, but the bishop on e6 guards it and the queen is lost |
| 9 | `cf_02_protection` | Four rescues on four boards: take, move, guard, block. Then counting with the tally. **Fix:** the rook drill rejected Qd8, which is checkmate, and the good block f3 |
| 10 | `cf_03_check` | Take, block or run, each on the board. A knight's check cannot be blocked |
| 11 | `cf_04_mate1` | The escape map: every square closed is mate. Back rank, queen with a helper, smothered king. An unguarded queen next to the king just gets taken |
| 12 | `cf_05_special` | Castling moves two pieces. En passant step by step. Stalemate against checkmate, one square apart |
| 13 | `bs_01_opening_preflight` | Compare two sides after 8 moves: one with pieces out and castled, one with edge pawns moved. Play the first moves in order |
| 14 | `bs_02_refute_traps` | Scholar's mate as it happens. Then the same moves with the right defence. Then g6 too early losing the rook |
| 15 | `bs_03_cca_checklist` | One position, four scans in turn: what does their move threaten, my checks, my captures, is my square safe |
| 16 | `bs_04_winning_strategy` | Ahead, trade pieces: 9 against 4 looks bigger once the queens are gone. A rook on the seventh rank attacks along the pawns |
| 17 | `te_01_fork` | One piece attacks two. Knight, pawn and queen forks, each with the payoff capture. A fork square that is guarded fails. A royal fork hits king and queen; the Nxc7+ example hits king and rook, so do not call it royal. **Fix:** the pawn fork d4 could be taken by the bishop on e5 it attacked |
| 18 | `te_02_pin_skewer` | Same line, opposite order. The pinned piece bumps and returns. Attack it again with a pawn. **Fix:** Re1 against a queen on e7 loses the rook to Qxe1+ unless e1 is guarded |
| 19 | `te_03_discovered_defender` | One piece steps aside and the one behind it attacks. Taking the only guard. **Fix:** Bxc6 allowed Rxd1 checkmate |
| 20 | `te_04_endgame_mates` | Two rooks walk the king to the edge, played out move by move. Queen and king shrink the box, with the stalemate trap shown |

## Art

`app/src/main/res/drawable-nodpi/`, WebP, 1344 pixels wide, about 80 KB each. One for each lesson (`l01_board` to
`l20_endgame`) and one for each part (`p1_pieces` to `p4_tactics`). Made with Google's Nano Banana (lessons 2 to 6
and 9 to 11) and ChatGPT's image tool (the rest). The image view also plays animated WebP, so a rendered 3D loop can replace a still later without a code change.
