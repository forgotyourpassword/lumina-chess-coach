# Lesson checker

Run from the repository root with Python 3.12 or newer, the `chess` 2.1 module, and Stockfish.

```sh
python tools/check_lessons.py
python tools/check_lessons.py gs_06_knight app/src/main/assets/lessons/gs_07_pawn.json
python tools/check_lessons.py --engine /path/to/stockfish --complete
python tools/check_lessons.py --no-engine
python -m unittest discover -s tools -v
```

With no names, the checker reads every file in `app/src/main/assets/lessons/`. With `--complete`, the checked files must
match all 20 lesson filenames in [the learning module](../docs/learning-module.md). Stockfish is resolved from
`--engine`, then `STOCKFISH`, then `stockfish` on PATH. `--no-engine` explicitly runs only format and chess-rule checks.
Exit codes are 0 for a pass, 1 for lesson problems, and 2 for command-line or engine failures. The unittest engine
tests use `STOCKFISH` or PATH and report a skip when neither provides an engine.

## Engine thresholds

The checker uses Stockfish WDL at the position's ply, with win expectation equal to wins plus half the draws. It
converts each pawn threshold into an expectation difference between equality and that positive score at the same
ply. A good move, accepted move, or reply fails when its expectation drops by more than the 0.90-pawn equivalent
against the best move. A mistake must lose at least the 1.50-pawn equivalent. A move that permits a forced mate when
the best line has no forced mate against the mover also counts as clearly worse, even in an already losing position.

A drill alternative qualifies within the 0.30-pawn equivalent of the best accepted move, or by giving an equally fast
or faster mate if the accepted move forces mate. An alternative that forces a win by mate also qualifies against an
accepted move without a proven mate. When the accepted line has at least 90% win expectation and gains material,
an alternative must also gain at least as much material over its principal variation, using piece values 1, 3, 3,
5, and 9. In lessons `gs_01` through `gs_07`, non-capturing, non-promoting, non-checking demonstrations on boards with
fewer than six pieces are graded on material loss using the engine line and immediate legal captures.

Independent positions use up to six single-threaded Stockfish processes (CPU count minus two, with a minimum of
one). Analysis is shared for repeated positions, starts at 0.15 seconds per search, and confirms suspected problems
at one second per search.
