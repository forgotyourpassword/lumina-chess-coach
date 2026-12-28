"""Tests for the lesson checker. Set STOCKFISH to include engine tests."""

from contextlib import redirect_stdout
from io import StringIO
import json
import os
from pathlib import Path
import shutil
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import patch

import chess

from check_lessons import (
    LESSON_IDS, EngineCheck, PositionAnalysis, check_lessons, check_with_engine, claim_holds, main,
)


ROOK = "4k2r/8/8/8/8/8/8/R5K1 w - - 0 1"
MATE = "6k1/5ppp/8/8/8/8/8/3R2K1 w - - 0 1"


def clip(fen=ROOK, **beat):
    return {"fen": fen, "beats": [{"say": "Watch the board.", **beat}]}


def step(kind, **fields):
    return {"kind": kind, "title": "Look at the board", "text": "Look closely.", **fields}


def ply(*moves, square="d1", **fields):
    return {"accept": list(moves), "nudge": {"square": square, "text": "Look again."},
            "show": {}, "yes": "Well played.", "no": "Try again.", **fields}


def lesson(identifier="sample"):
    tap = step("tap", fen=ROOK, answer={"squares": ["a1"]}, need=1, wrong="Try again.", done="Good.")
    return {
        "id": identifier, "minutes": 4,
        "steps": [
            step("art", art="opener", alt="A chessboard"),
            step("clip", clip=clip(move="a1a8", ray="a8h8", claims=["check", "skewer:a8:e8:h8"],
                                   say="The rook moves to a8.")),
            step("compare", left={"label": "First", "good": True, "clip": clip()},
                 right={"label": "Second", "good": False, "clip": clip()}),
            step("scale", left=["Q"], right=["P", "P", "P"], leftLabel="Queen", rightLabel="Three pawns"),
            tap,
            step("tap", fen=ROOK, answer={"reach": "a1"}, need=1, wrong="Try again.", done="Good."),
            step("drill", drill={"id": f"{identifier}_d1", "fen": MATE, "mate": True,
                                 "plies": [ply("d1d8")]}),
            step("recap", points=[{"text": "Watch the board.", "clip": clip()} for _ in range(3)]),
        ],
    }


class LessonTests(unittest.TestCase):
    def setUp(self):
        temp = TemporaryDirectory(dir=Path(__file__).resolve().parent)
        self.addCleanup(temp.cleanup)
        self.directory = Path(temp.name)
        self.data = lesson()
        self.steps = self.data["steps"]
        self.clip = self.steps[1]["clip"]
        self.beat = self.clip["beats"][0]
        self.tap = self.steps[4]
        self.drill = self.steps[6]["drill"]
        self.ply = self.drill["plies"][0]

    def write(self, data=None):
        data = self.data if data is None else data
        path = self.directory / f"{data['id']}.json"
        path.write_text(json.dumps(data), encoding="utf-8")
        return path

    def assert_problems(self, *messages):
        problems, _ = check_lessons([self.write()])
        for message in messages:
            self.assertIn(message, "\n".join(problems))

    def test_valid_lesson_and_cli(self):
        path = self.write()
        self.assertEqual([], check_lessons([path])[0])
        with patch("check_lessons.LESSONS", self.directory), redirect_stdout(StringIO()) as out:
            self.assertEqual(0, main(["--no-engine"]))
            self.assertEqual(0, main(["sample", "--no-engine"]))
        self.assertIn("1 lesson file(s), 0 problem(s) (engine disabled)", out.getvalue())

    def test_reports_problems_across_broken_files(self):
        bad = self.directory / "broken.json"
        bad.write_text("{", encoding="utf-8")
        self.beat.update(move="a1b2", say="The rook moves to e5.")
        with redirect_stdout(StringIO()) as out:
            self.assertEqual(1, main([str(bad), str(self.write()), "--no-engine"]))
        for message in ("cannot read lesson JSON", "step 2 (Look at the board) beat 1: illegal move",
                        "say names e5", "2 lesson file(s)"):
            self.assertIn(message, out.getvalue())

    def test_missing_engine_exits_two(self):
        with redirect_stdout(StringIO()) as out:
            self.assertEqual(2, main(["--engine", str(self.directory / "does-not-exist.exe")]))
        self.assertIn("Stockfish not found", out.getvalue())

    def test_complete_set(self):
        paths = [self.write(lesson(identifier)) for identifier in sorted(LESSON_IDS)]
        self.assertEqual([], check_lessons(paths, complete=True)[0])
        problems, _ = check_lessons(paths[1:] + [self.write()], complete=True)
        self.assertIn("missing lesson", problems[0])
        self.assertIn("unexpected file", problems[1])

    def test_unknown_keys_at_every_object_level(self):
        objects = [self.data, self.steps[0], self.clip, self.beat, self.steps[2]["left"],
                   self.tap["answer"], self.drill, self.ply, self.ply["nudge"],
                   self.ply["show"], self.steps[-1]["points"][0]]
        for data in objects:
            data["typo"] = True
        problems, _ = check_lessons([self.write()])
        self.assertEqual(len(objects), sum(" key 'typo'" in problem for problem in problems))

    def test_required_fields_types_and_enums(self):
        del self.data["minutes"]
        del self.beat["say"]
        self.steps[0]["kind"] = "video"
        self.steps[0]["title"] = 1
        self.steps[3]["left"] = ["horse"]
        self.steps[2]["left"]["good"] = 1
        self.clip["view"] = "south"
        self.tap["need"] = True
        self.ply["show"] = []
        self.beat.update(grade="bad", marks={"a1": "purple"}, escape=False)
        self.assert_problems("missing minutes", "missing say", "invalid kind", "title must be str",
                             "invalid piece letter", "good must be bool", "invalid view",
                             "need must be int", "show must be an object", "invalid grade",
                             "invalid a1", "escape must be true")

    def test_word_limits_label_count_and_punctuation(self):
        self.steps[1].update(title="one " * 8, text="one " * 36)
        self.beat.update(say="one " * 15, labels={"a1": "one two three", "b2": "two",
                                                "c3": "three", "d4": "four"})
        self.steps[0]["alt"] = "A board!"
        self.ply["yes"] = "Yes!"
        self.ply["no"] = "Wait — again."
        self.tap["done"] = "Good – very good."
        self.assert_problems("at most 7 words", "at most 35 words", "at most 14 words",
                             "at most 2 words", "at most 3 entries",
                             "no contains an em dash or en dash",
                             "done contains an em dash or en dash", "at most one exclamation")

    def test_step_layout_and_beats(self):
        self.steps[0], self.steps[1] = self.steps[1], self.steps[0]
        self.steps[2], self.steps[-1] = self.steps[-1], self.steps[2]
        self.steps[2]["points"].pop()
        self.steps.pop(4)
        self.clip["beats"] = []
        self.assert_problems("steps must have 8 to 12", "art must appear as the first step only",
                             "recap must appear as the last step only", "at least 3 tap or drill",
                             "points must have exactly 3", "beats must have 1 to 6")
        self.clip["beats"] = [self.beat] * 7
        self.assert_problems("beats must have 1 to 6")

    def test_squares_ray_and_arrows(self):
        self.beat.update(marks={"i4": "key"}, labels={"a0": "Here"}, ray="a8b7",
                         reach="a2", tally="a3", lock=["a4"], arrows=["a8b7", "a8i8"])
        self.assert_problems("invalid square 'i4'", "invalid square 'a0'", "sliding piece's line",
                             "reach square a2", "tally square a3", "lock square a4",
                             "arrow 'a8b7' is not", "invalid arrow 'a8i8'")

    def test_arrows_can_show_defence_and_future_moves(self):
        self.clip["fen"] = "4k3/8/8/8/8/P7/8/R5K1 w - - 0 1"
        self.clip["beats"] = [{"say": "Look at b8.", "arrows": ["a1a3:good", "a1b1", "b1b8:danger:dashed"]}]
        self.assertEqual([], check_lessons([self.write()])[0])
        self.clip["beats"][0]["arrows"].remove("a1b1")
        self.assert_problems("arrow 'b1b8:danger:dashed' is not")

    def test_illegal_move_and_same_side_does_not_move_twice(self):
        self.clip["beats"].append({"say": "One more move.", "move": "a8a7"})
        self.assert_problems("beat 2: illegal move a8a7")
        self.beat["move"] = "a1b2"
        self.assert_problems("beat 1: illegal move a1b2")

    def test_bump_may_be_by_either_side_but_must_be_illegal_and_in_shape(self):
        self.clip["beats"] = [{"say": "The white rook cannot pass the pawn.", "bump": "a1a3"}]
        self.clip["fen"] = "4k3/8/8/8/8/8/P7/R5K1 b - - 0 1"
        self.assertEqual([], check_lessons([self.write()])[0])
        self.clip["beats"][0]["bump"] = "a1b1"
        self.assert_problems("bump a1b1 is legal")
        self.clip["beats"][0]["bump"] = "a1b2"
        self.assert_problems("outside the piece's movement shape")

    def test_invalid_fen_and_missing_kings(self):
        self.clip["fen"] = "8/8/8/8/8/8/8/6K1 w - - 0 1"
        self.tap["fen"] = "4k3/8/8/8/8/8/4R3/6K1 w - - 0 1"
        self.drill["fen"] = "broken"
        self.assert_problems("must contain both kings", "invalid FEN position", "invalid FEN:")

    def test_insufficient_material_is_valid(self):
        self.clip["fen"] = "4k3/8/8/8/8/8/8/6K1 w - - 0 1"
        self.clip["beats"] = [{"say": "Only the kings remain."}]
        self.assertEqual([], check_lessons([self.write()])[0])

    def test_text_squares_per_beat_and_step(self):
        self.steps[1]["text"] = "Notice b3."
        self.clip["beats"].append({"say": "Look at b3.", "marks": {"b3": "key"}})
        self.assertEqual([], check_lessons([self.write()])[0])
        self.beat["say"] = "Look at B3."
        self.tap["text"] = "Tap e5."
        self.steps[6]["text"] = "Look at a4."
        self.assert_problems("beat 1: say names b3", "text names e5", "text names a4")

    def test_tap_answers(self):
        self.tap.update(answer={"reach": "b1", "squares": ["a1"]}, need=0,
                        done="Good. Keep going.")
        self.steps[5]["answer"] = {"loose": "white"}
        self.assert_problems("exactly one of reach, squares or loose", "reach square must hold a piece",
                             "need must be between", "reach and loose answers must not be empty",
                             "done must be one sentence")

    def test_duplicate_drill_ids_and_clip_position(self):
        other = lesson("other")
        other["steps"][6]["drill"]["id"] = self.drill["id"]
        self.steps[2]["right"]["clip"]["fen"] = MATE.replace("0 1", "1 2")
        problems, _ = check_lessons([self.write(), self.write(other)])
        self.assertIn("repeats a clip position", problems[0])
        self.assertIn("duplicate drill id", problems[1])

    def test_drill_mate_and_feedback(self):
        self.ply.update(accept=["d1e1", "d1h5"], noFor={"g1g3": "Try again."},
                        nudge={"square": "g8", "text": " "}, yes="", no="")
        self.assert_problems("does not give mate", "mating move Rd8# must be accepted",
                             "illegal accept move", "illegal noFor move", "side to move",
                             "text must not be empty", "yes must not be empty", "no must not be empty")

    def test_drill_reply_must_follow_every_accepted_move(self):
        position = chess.Board()
        position.push_san("e4")
        position.push_san("e5")
        self.drill.update(fen=position.fen(), mate=False, plies=[
            ply("d2d4", "a2a3", square="d2", reply="e5d4"),
            ply("d1d4", square="d1"),
        ])
        self.assert_problems("illegal reply e5d4 after a2a3")
        self.drill["plies"][0].pop("reply")
        self.assert_problems("missing reply")

    def test_drill_stalemate_and_ply_count(self):
        self.drill.update(fen="k7/4Q3/2K5/8/8/8/8/8 w - - 0 1", mate=False,
                          plies=[ply("e7c7", square="e7")])
        self.assert_problems("accepted move e7c7 gives stalemate")
        self.drill["plies"] = []
        self.assert_problems("plies must have 1 to 2")

    def test_compare_uses_grade_not_pane(self):
        pane = self.steps[2]["right"]
        pane["clip"]["beats"][0]["move"] = "a1a8"
        _, checks = check_lessons([self.write()])
        self.assertEqual(["good"], [check.grade for check in checks if " right " in check.where])


class ClaimTests(unittest.TestCase):
    def test_all_claims_true_and_false(self):
        fork = "r3k3/2N5/8/8/8/8/8/6K1 b - - 0 1"
        tally = "4k3/8/2p1p3/3N4/2P5/8/8/6K1 w - - 0 1"
        checks = [
            (ROOK, ["a1a8"], "check", "mate"),
            (MATE, ["d1d8"], "mate", "stalemate"),
            ("k7/2Q5/2K5/8/8/8/8/8 b - - 0 1", [], "stalemate", "check"),
            (tally.replace("/2P5/", "/8/"), [], "loose:d5", "guarded:d5"),
            (tally, [], "guarded:d5", "loose:d5"),
            (tally, [], "tally:d5:2:1", "tally:d5:1:2"),
            ("4k3/P7/8/8/8/8/8/6K1 b - - 0 1", [], "reach:a7:1", "reach:a7:4"),
            (fork, [], "fork:c7:e8,a8", "fork:c7:e8,b8"),
            ("4k3/4n3/8/8/8/8/8/4R1K1 w - - 0 1", [], "pin:e7:e1", "pin:e7:g1"),
            (ROOK, ["a1a8"], "skewer:a8:e8:h8", "skewer:a8:h8:e8"),
            (ROOK, ["a1a8", "e8d7", "a8h8"], "wins:5", "wins:6"),
        ]
        for fen, moves, true, false in checks:
            with self.subTest(claim=true):
                start = chess.Board(fen)
                board = start.copy()
                for move in moves:
                    board.push_uci(move)
                self.assertTrue(claim_holds(true, board, start))
                self.assertFalse(claim_holds(false, board, start))

    def test_fork_exchange_distinguishes_free_capture_and_recapture(self):
        exposed = chess.Board("r1r1k3/2N5/8/8/8/8/8/6K1 b - - 0 1")
        defended = chess.Board("r1r1k3/2N5/8/8/8/8/8/2R3K1 b - - 0 1")
        claim = "fork:c7:e8,a8"
        self.assertFalse(claim_holds(claim, exposed, exposed))
        self.assertTrue(claim_holds(claim, defended, defended))

    def test_en_passant_can_take_a_forking_pawn_for_free(self):
        board = chess.Board("4k3/8/8/3r1r2/3pP3/8/8/6K1 b - e3 0 1")
        self.assertFalse(claim_holds("fork:e4:d5,f5", board, board))


class EnginePolicyTests(unittest.TestCase):
    def test_winning_material_alternatives(self):
        board = chess.Board("7k/p1p5/8/8/8/8/8/R1R3K1 w - - 0 1")
        analysis = PositionAnalysis(None, board)
        score = chess.engine.PovScore(chess.engine.Cp(600), chess.WHITE)
        accepted = {"score": score, "pv": [chess.Move.from_uci("a1a7")]}
        equally_good = {"score": score, "pv": [chess.Move.from_uci("c1c7")]}
        quiet = {"score": score, "pv": [chess.Move.from_uci("c1c6")]}
        self.assertTrue(analysis.also_good(equally_good, accepted))
        self.assertFalse(analysis.also_good(quiet, accepted))


class EngineTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        requested = os.environ.get("STOCKFISH") or "stockfish"
        cls.engine = shutil.which(requested)
        if cls.engine is None:
            raise unittest.SkipTest("Stockfish not found; set STOCKFISH or put stockfish on PATH")

    def test_valid_lesson_with_engine(self):
        with TemporaryDirectory(dir=Path(__file__).resolve().parent) as directory:
            path = Path(directory) / "sample.json"
            path.write_text(json.dumps(lesson()), encoding="utf-8")
            with redirect_stdout(StringIO()) as out:
                result = main([str(path), "--engine", self.engine])
        self.assertEqual(result, 0, out.getvalue())

    def test_real_mistakes(self):
        cases = [
            ("r3k3/1pp2ppp/8/8/8/8/PP3PPP/3Q2K1 w - - 0 1", "d1a4", "good"),
            ("4k3/4q3/8/8/8/8/8/3R2K1 w - - 0 1", "d1e1", "good"),
            ("6k1/5ppp/2n5/1B6/3r4/8/5PPP/3R2K1 w - - 0 1", "b5c6", "good"),
            ("6k1/5ppp/8/8/6b1/8/3Q1PPP/3R2K1 w - - 0 1", "d1e1", "accept"),
        ]
        checks = [EngineCheck(str(index), chess.Board(fen), (chess.Move.from_uci(move),), grade)
                  for index, (fen, move, grade) in enumerate(cases)]
        problems = check_with_engine(self.engine, checks)
        for index in range(3):
            self.assertTrue(any(problem.startswith(f"{index}: good move") for problem in problems), problems)
        self.assertIn("3: also good: Qd8#", problems)


if __name__ == "__main__":
    unittest.main()
