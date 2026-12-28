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
    CONFIRM, FAST, LESSON_IDS, EngineCheck, PositionAnalysis, WinCheck, check_lessons, claim_holds, main,
)


ROOK = "4k2r/8/8/8/8/8/8/R5K1 w - - 0 1"
MATE = "6k1/5ppp/8/8/8/8/8/3R2K1 w - - 0 1"
LOSING = "6k1/5ppp/8/2n1b3/8/8/3P1PPP/6K1 w - - 0 1"
PAYOFF = "6k1/pp3ppp/8/2r1r3/8/2P5/PP1P1PPP/5RK1 w - - 0 1"
ROOK_CAPTURES = "6k1/5pp1/Q4n1p/1r6/4P3/2N5/5PPP/6K1 w - - 0 1"
TRAPPED = "r2k4/ppN2ppp/8/8/8/8/PP3PPP/6K1 w - - 0 1"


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

    def test_compare_and_scale_labels_have_five_words(self):
        compare, scale = self.steps[2:4]
        five = "one two three four five"
        for side in ("left", "right"):
            compare[side]["label"] = scale[f"{side}Label"] = five
        self.beat["labels"] = {"a8": "Two words"}
        self.assertEqual([], check_lessons([self.write()])[0])
        for side in ("left", "right"):
            compare[side]["label"] += " six"
            scale[f"{side}Label"] += " six"
        self.assert_problems("left: label must have at most 5 words",
                             "right: label must have at most 5 words",
                             "leftLabel must have at most 5 words", "rightLabel must have at most 5 words")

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
        self.tap.update(answer={"reach": "b1", "squares": ["a1"]}, need=0)
        self.steps[5]["answer"] = {"loose": "white"}
        self.assert_problems("exactly one of reach, squares or loose", "reach square must hold a piece",
                             "need must be between", "reach and loose answers must not be empty")

    def test_tap_feedback_limits(self):
        for key in ("wrong", "done"):
            with self.subTest(field=key):
                self.tap[key] = '"Look here." ' + "word " * 22 + "again."
                self.assertEqual([], check_lessons([self.write()])[0])
                self.tap[key] += " Again."
                self.assert_problems(f"{key} must have at most 25 words", f"{key} must be one or two sentences")
                self.tap[key] = "Look again."

    def test_drill_view(self):
        for view in ("white", "black"):
            self.drill["view"] = view
            self.assertEqual([], check_lessons([self.write()])[0])
        self.drill["view"] = "south"
        self.assert_problems("invalid view 'south'")
        self.drill["view"] = True
        self.assert_problems("view must be str")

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
        self.assert_problems("does not give mate",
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

    def test_wins_counts_net_material_and_uses_learner_side(self):
        self.clip["fen"] = "3r2k1/5ppp/3r4/8/8/8/5PPP/3R2K1 w - - 0 1"
        self.beat.clear()
        self.beat.update(say="Watch the board.", move="d1d6", claims=["wins:5"])
        self.assert_problems("claim fails: wins:5 (net material gain is 0)")
        self.beat["claims"] = ["wins:0"]
        self.assertEqual([], check_lessons([self.write()])[0])
        self.clip.update(fen="6k1/5ppp/8/3r4/8/8/5PPP/3Q2K1 b - - 0 1", view="black", beats=[
            {"say": "Watch the board.", "move": "d5d2", "grade": "mistake"},
            {"say": "Watch the board.", "move": "d1d2", "claims": ["wins:5"]},
        ])
        self.assertEqual([], check_lessons([self.write()])[0])
        self.clip["beats"][1]["grade"] = "reply"
        self.assert_problems("net material gain is -5")
        self.clip["view"] = "white"
        self.assertEqual([], check_lessons([self.write()])[0])

    def test_text_squares_in_move_notation(self):
        self.clip["beats"] = [{"say": "Now Qxh7 and Nxc7 win."}]
        self.steps[1]["text"] = "Play Bxf6 then e2e4."
        self.assert_problems("say names h7", "say names c7", "text names f6", "text names e2", "text names e4")
        self.clip["beats"][0]["marks"] = dict.fromkeys(("h7", "c7", "f6", "e2", "e4"), "key")
        self.assertEqual([], check_lessons([self.write()])[0])

    def test_text_piece_name_and_color(self):
        self.steps[1].update(clip=clip("6k1/5ppp/8/3n4/8/8/5PPP/3R2K1 w - - 0 1",
                                       say="The queen on d5 has no defender."),
                             text="Take the rook on d5.")
        self.assert_problems("say names a queen on d5", "text names a rook on d5")
        beat = self.steps[1]["clip"]["beats"][0]
        beat["say"] = "The white knight on d5 has no defender."
        self.assert_problems("say names a white knight on d5")
        self.steps[1]["text"] = "Take the knight on d5."
        beat.update(say="The black knight on d5 falls to the white rook on d5.", move="d1d5")
        self.assertEqual([], check_lessons([self.write()])[0])

    def test_text_piece_name_before_or_after_square(self):
        self.steps[1].update(clip=clip("6k1/5ppp/8/3n4/8/8/5PPP/3R2K1 w - - 0 1",
                                       say="The d5 pawn has no guard."),
                             text="Your queen at d1 sees the d5 rook.")
        self.assert_problems("say names a pawn on d5", "text names a queen on d1", "text names a rook on d5")
        self.steps[1]["text"] = "Your rook at d1 sees the d5 knight."
        self.steps[1]["clip"]["beats"][0]["say"] = "The d5 black knight has no guard."
        self.assertEqual([], check_lessons([self.write()])[0])

    def test_hypothetical_piece_requires_a_legal_move_to_the_square(self):
        fen = "8/pp1k3p/2p5/7r/4N3/8/PP3PPP/6K1 w - - 0 1"
        question = "Where would a knight on f6 attack?"
        self.tap.update(fen=fen, answer={"squares": ["f6"]}, text=question, wrong=question)
        self.drill.update(fen=fen, mate=False, plies=[ply("e4d6", square="e4")])
        nudge = self.drill["plies"][0]["nudge"]
        nudge["text"] = question
        self.assertEqual([], check_lessons([self.write()])[0])
        self.tap["wrong"] = "Where would a bishop on f6 attack?"
        nudge["text"] = "Where would a knight on f4 attack?"
        self.assert_problems("wrong names a bishop on f6", "nudge.text names a knight on f4")

    def test_text_squares_in_labels_recap_and_feedback(self):
        self.steps[2]["left"]["label"] = "Jump to e5"
        self.steps[2]["right"]["clip"]["beats"][0]["marks"] = {"e5": "key"}
        points = self.steps[-1]["points"]
        points[0]["text"] = "Remember the square e5."
        points[1]["clip"]["beats"][0]["marks"] = {"e5": "key"}
        self.ply.update(yes="Your queen on e5 wins.", no="Try e5.", noFor={"d1d7": "Try e5."})
        self.ply["nudge"]["text"] = "Look at e5."
        self.tap.update(wrong="Try e5.", done="You found e5.")
        self.assert_problems("left: label names e5", "point 1: text names e5", "yes names e5", "no names e5",
                             "noFor[d1d7] names e5", "nudge.text names e5", "wrong names e5", "done names e5")
        self.steps[2]["left"]["label"] = points[0]["text"] = "Look at a1."
        self.ply.update(yes="The rook is on d8.", no="Try d8.", noFor={"d1d7": "Try d8."})
        self.ply["nudge"]["text"] = "Look at d1."
        self.tap.update(wrong="Try a1.", done="You found a1.")
        self.assertEqual([], check_lessons([self.write()])[0])

    def test_drill_repeats_position_after_clip_move(self):
        self.clip.update(fen="6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1", beats=[
            {"say": "Move the rook.", "move": "a1d1"},
            {"say": "King steps.", "move": "g8f8", "grade": "reply"},
        ])
        self.drill["fen"] = "5k2/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1"
        self.assert_problems("drill FEN repeats a clip position")

    def test_tally_warns_about_pinned_pieces(self):
        for fen, target, source, role, tally in [
            ("7k/8/5n2/3r4/8/8/1B6/3R2K1 w - - 0 1", "d5", "f6", "defender", "1:1"),
            ("4r2k/8/8/2r5/4N3/8/8/4K3 w - - 0 1", "c5", "e4", "attacker", "1:0"),
        ]:
            with self.subTest(target=target):
                self.steps[1]["clip"] = clip(fen, claims=[f"guarded:{target}", f"tally:{target}:{tally}"],
                                              tally=target)
                self.assert_problems(f"claim fails: guarded:{target}",
                                     f"tally {target} shows {role} on {source}, which cannot take there")
                self.steps[1]["clip"] = clip(fen, claims=[f"loose:{target}"])
                self.assertEqual([], check_lessons([self.write()])[0])

    def test_tally_counts_king_without_warning_about_unsafe_recapture(self):
        fen = "8/4k3/3n4/8/8/B7/8/3R2K1 w - - 0 1"
        self.steps[1]["clip"] = clip(fen, tally="d6", claims=["tally:d6:2:1", "loose:d6"])
        self.assertEqual([], check_lessons([self.write()])[0])
        self.steps[1]["clip"]["beats"][0]["claims"] = ["guarded:d6"]
        self.assert_problems("claim fails: guarded:d6")
        self.assertEqual(1, len(check_lessons([self.write()])[0]))

    def test_good_clip_move_misses_mate_unless_shown_in_same_step(self):
        fen = "6k1/5ppp/8/3r4/8/8/5PPP/3QR1K1 w - - 0 1"
        self.steps[1]["clip"] = clip(fen, move="d1d5", claims=["wins:5"])
        self.assert_problems("good move Qxd5 misses mate in one")
        compare = self.steps[2]
        compare["right"]["clip"] = clip(fen, move="e1e8", claims=["mate"])
        self.assert_problems("good move Qxd5 misses mate in one")
        compare["left"]["clip"] = self.steps[1]["clip"]
        self.steps[1]["clip"] = clip()
        self.assertEqual([], check_lessons([self.write()])[0])

    def test_quiet_demo_stalemate(self):
        self.data["id"] = "gs_04_queen"
        self.steps[1]["clip"] = clip("k7/8/2K5/8/8/8/8/1Q6 w - - 0 1", move="b1b6")
        self.assert_problems("good move Qb6 gives stalemate")
        self.steps[1]["clip"]["beats"][0]["move"] = "b1b7"
        self.assertEqual([], check_lessons([self.write()])[0])

    def test_show_good_overlays_point_to_accepted_moves(self):
        self.ply["show"] = {"marks": {"d7": "good"}, "arrows": ["d1d7:good"]}
        self.assert_problems("show mark d7 is not a landing square", "show arrow 'd1d7:good' does not point")
        self.ply["show"] = {"marks": {"d8": "good"}, "arrows": ["d1d8:good"]}
        self.assertEqual([], check_lessons([self.write()])[0])

    def test_tap_loose_excludes_king_in_check(self):
        self.tap.update(fen="4k3/8/8/8/8/8/8/r3K2N w - - 0 1", answer={"loose": "white"}, need=2)
        self.assert_problems("need must be between 1 and the number of answers (0)")
        self.tap.update(fen="4k3/8/8/8/8/8/N7/r3K3 w - - 0 1", need=1)
        self.assertEqual([], check_lessons([self.write()])[0])

    def test_mate_true_implicitly_accepts_other_mating_moves(self):
        self.drill["fen"] = "6k1/5ppp/8/8/8/8/8/3RR1K1 w - - 0 1"
        self.ply["show"] = {"marks": {"e8": "good"}, "arrows": ["e1e8:good"]}
        problems, checks = check_lessons([self.write()])
        self.assertEqual([], problems)
        self.assertFalse(any(check.grade == "accept" for check in checks))
        self.ply["noFor"] = {"e1e8": "Try again."}
        self.assert_problems("mating move Re8# also appears in noFor")
        self.drill["plies"] = [ply("d1d7", reply="f7f6"), ply("e1e8", square="e1")]
        problems, checks = check_lessons([self.write()])
        self.assertEqual([], problems)
        first_ply = next(check for check in checks if check.grade == "accept")
        self.assertEqual({chess.Move.from_uci("e1e8"), chess.Move.from_uci("d1d8")}, first_ply.implicit_moves)

    def test_castling_uci_and_bump(self):
        fen = "4k3/8/8/8/8/8/8/4K2R w K - 0 1"
        self.steps[1]["clip"] = clip(fen, move="e1h1")
        self.assert_problems("illegal move e1h1")
        self.steps[1]["clip"] = clip(fen, move="e1g1")
        self.assertEqual([], check_lessons([self.write()])[0])
        self.steps[1]["clip"] = clip(fen, bump="e1g1")
        self.assert_problems("bump e1g1 is legal")
        self.steps[1]["clip"] = clip("4k3/8/8/8/8/8/8/4KB1R w K - 0 1", bump="e1g1")
        self.assertEqual([], check_lessons([self.write()])[0])
        self.steps[1]["clip"] = clip("4k3/8/8/8/8/8/8/4KB2 w - - 0 1", bump="e1g1")
        self.assert_problems("bump e1g1 is outside the piece's movement shape")


class ClaimTests(unittest.TestCase):
    def test_king_guards_against_unsupported_enemy_king(self):
        mate = chess.Board("2k5/2Q5/3K4/8/8/8/8/8 b - - 0 1")
        self.assertTrue(mate.is_checkmate())
        self.assertTrue(claim_holds("guarded:c7", mate, mate))
        self.assertFalse(claim_holds("loose:c7", mate, mate))
        supported = chess.Board("2k5/2Q4r/3K4/8/8/8/8/8 b - - 0 1")
        self.assertFalse(claim_holds("guarded:c7", supported, supported))
        self.assertTrue(claim_holds("loose:c7", supported, supported))

    def test_fork_rejects_a_pinned_forker_and_an_even_trade_by_a_target(self):
        pinned = chess.Board("4r2k/8/8/2r3r1/4N3/3P4/8/4K3 w - - 0 1")
        self.assertFalse(claim_holds("fork:e4:c5,g5", pinned, pinned))
        exchange = chess.Board("r2q2k1/p4ppp/8/8/8/2P1Q3/5PPP/R5K1 w - - 0 1")
        exchange.push_uci("e3d4")
        self.assertFalse(claim_holds("fork:d4:d8,a7", exchange, exchange))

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
    def test_win_claim_counts_the_capturing_knight_trapped_in_the_corner(self):
        data = lesson()
        data["steps"][1]["clip"] = clip(TRAPPED, move="c7a8", claims=["wins:5"])
        with TemporaryDirectory(dir=Path(__file__).resolve().parent) as directory:
            path = Path(directory) / "sample.json"
            path.write_text(json.dumps(data), encoding="utf-8")
            problems, checks = check_lessons([path])
        self.assertEqual([], problems)
        check = next(check for check in checks if isinstance(check, WinCheck))
        analysis = PositionAnalysis(None, check.board)
        pv = [chess.Move.from_uci(move) for move in
              ("d8c8", "g1f1", "c8b8", "f1e2", "b8a8", "e2e3", "a8b8")]
        with patch.object(analysis, "lines", return_value=[{"pv": pv}]):
            self.assertEqual(["claim fails: wins:5 (net material gain is 2 after the engine continuation)"],
                             list(analysis.check(check)))

    def test_later_capture_of_an_unrelated_piece_does_not_reduce_win_claim(self):
        board = chess.Board("r2k4/ppN2ppp/8/7n/4B3/8/PP3PPP/6K1 w - - 0 1")
        board.push_uci("c7a8")
        check = WinCheck("", board, "wins:5", 5, chess.WHITE, -2, frozenset({chess.A8}))
        pv = [chess.Move.from_uci(move) for move in ("h5f6", "g1f1", "f6e4")]
        analysis = PositionAnalysis(None, board)
        with patch.object(analysis, "lines", return_value=[{"pv": pv}]):
            self.assertEqual([], list(analysis.check(check)))

    def test_mate_speed_only_required_for_short_accepted_mates(self):
        board = chess.Board(ROOK_CAPTURES)
        analysis = PositionAnalysis(None, board)
        accepted = {"score": chess.engine.PovScore(chess.engine.Mate(11), board.turn),
                    "pv": [chess.Move.from_uci("c3b5")]}
        candidate = {"score": chess.engine.PovScore(chess.engine.Cp(1100), board.turn),
                     "pv": [chess.Move.from_uci("a6b5")]}
        self.assertTrue(analysis.also_good(candidate, accepted, confirm=True))
        losing = dict(candidate, score=chess.engine.PovScore(chess.engine.Mate(-12), board.turn))
        self.assertFalse(analysis.also_good(losing, accepted, confirm=True))
        accepted["score"] = chess.engine.PovScore(chess.engine.Mate(3), board.turn)
        self.assertFalse(analysis.also_good(candidate, accepted, confirm=True))

    def test_also_good_confirms_at_twenty_centipawns(self):
        board = chess.Board(MATE)
        analysis = PositionAnalysis(None, board)
        accepted_move = chess.Move.from_uci("d1d2")
        alternative = chess.Move.from_uci("d1d3")
        check = EngineCheck("", board, (accepted_move,), "accept",
                            implicit_moves=frozenset(set(board.legal_moves) - {alternative}))
        accepted = {"score": chess.engine.PovScore(chess.engine.Cp(0), board.turn), "pv": [accepted_move]}
        candidate = {"score": chess.engine.PovScore(chess.engine.Cp(-25), board.turn), "pv": [alternative]}
        with patch.object(analysis, "accepted_line", return_value=accepted) as accepted_line, \
                patch.object(analysis, "lines", side_effect=[[accepted], [candidate]] * 2), \
                patch.object(analysis, "line", return_value=candidate) as line:
            self.assertEqual([], list(analysis.missing_moves(check)))
            line.assert_called_once_with(alternative, CONFIRM)
            accepted_line.assert_called_with(check.moves, CONFIRM)
            candidate["score"] = chess.engine.PovScore(chess.engine.Cp(-20), board.turn)
            self.assertEqual(["also good: Rd3"], list(analysis.missing_moves(check)))

    def test_long_line_pawn_loss_requires_immediate_capture(self):
        board = chess.Board("6k1/1n3pp1/7p/4p3/3R4/8/2P2PPP/6K1 w - - 0 1")
        analysis = PositionAnalysis(None, board)
        played = chess.Move.from_uci("d4a4")
        score = chess.engine.PovScore(chess.engine.Cp(800), board.turn)
        actual = {"score": score, "pv": [played]}
        best = {"score": score, "pv": [chess.Move.from_uci("d4d1")]}
        for grade in ("good", "accept"):
            check = EngineCheck("", board, (played,), grade)
            with self.subTest(grade=grade), patch.object(analysis, "line", return_value=actual), \
                    patch.object(analysis, "lines", return_value=[best]), \
                    patch.object(analysis, "quiet_material", side_effect=[1, 2, 1, 3]):
                self.assertIsNone(analysis.grade_issue(check, played, CONFIRM))
                self.assertIn("ends 2 material point(s) worse", analysis.grade_issue(check, played, CONFIRM))

    def test_even_trade_does_not_confirm_long_line_pawn_loss(self):
        board = chess.Board("3r2k1/p7/8/3q4/8/8/8/3Q2K1 w - - 0 1")
        analysis = PositionAnalysis(None, board)
        played = chess.Move.from_uci("d1d5")
        score = chess.engine.PovScore(chess.engine.Cp(800), board.turn)
        actual = {"score": score, "pv": [played]}
        best = {"score": score, "pv": [chess.Move.from_uci("d1e1")]}
        check = EngineCheck("", board, (played,), "good")
        with patch.object(analysis, "line", return_value=actual), \
                patch.object(analysis, "lines", return_value=[best]), \
                patch.object(analysis, "quiet_material", side_effect=[1, 2]):
            self.assertIsNone(analysis.grade_issue(check, played, CONFIRM))

    def test_winning_material_alternatives(self):
        board = chess.Board("7k/p1p5/8/8/8/8/8/R1R3K1 w - - 0 1")
        analysis = PositionAnalysis(None, board)
        score = chess.engine.PovScore(chess.engine.Cp(600), chess.WHITE)
        accepted = {"score": score, "pv": [chess.Move.from_uci("a1a7")]}
        equally_good = {"score": score, "pv": [chess.Move.from_uci("c1c7")]}
        quiet = {"score": score, "pv": [chess.Move.from_uci("c1c6")]}
        self.assertTrue(analysis.also_good(equally_good, accepted))
        self.assertFalse(analysis.also_good(quiet, accepted))

    def test_material_fallback_extends_short_lines_and_confirms(self):
        board = chess.Board(LOSING)
        analysis = PositionAnalysis(None, board)
        played = chess.Move.from_uci("d2d4")
        check = EngineCheck("", board, (played,), "good")
        for centipawns in (-800, 800):
            with self.subTest(centipawns=centipawns):
                score = chess.engine.PovScore(chess.engine.Cp(centipawns), board.turn)
                best = {"score": score, "pv": [chess.Move.from_uci("g2g3")]}
                actual = {"score": score, "pv": [played]}
                with patch.object(analysis, "lines", side_effect=[[actual], [actual, best]] * 2), \
                        patch.object(analysis, "line", return_value=actual) as line:
                    self.assertEqual(["good move d4 ends 1 material point(s) worse than g3"],
                                     list(analysis.check(check)))
                    self.assertEqual([(played, FAST), (played, CONFIRM)],
                                     [call.args for call in line.call_args_list])
                with patch.object(analysis, "lines", side_effect=[[best], [best], [actual], [actual]]), \
                        patch.object(analysis, "line", return_value=actual):
                    self.assertEqual([], list(analysis.check(check)))

    def test_equally_fast_mate_exempts_material_loss(self):
        board = chess.Board(LOSING)
        analysis = PositionAnalysis(None, board)
        played = chess.Move.from_uci("d2d4")
        check = EngineCheck("", board, (played,), "good")
        score = chess.engine.PovScore(chess.engine.Mate(3), board.turn)
        best = {"score": score, "pv": [chess.Move.from_uci("g2g3")]}
        actual = {"score": score, "pv": [played]}
        with patch.object(analysis, "lines", return_value=[best]), patch.object(analysis, "line", return_value=actual):
            self.assertEqual([], list(analysis.check(check)))
            actual["score"] = chess.engine.PovScore(chess.engine.Mate(4), board.turn)
            self.assertIn("ends 1 material point(s) worse", analysis.grade_issue(check, played, CONFIRM))


class EngineTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        requested = os.environ.get("STOCKFISH") or "stockfish"
        cls.command = shutil.which(requested)
        if cls.command is None:
            raise unittest.SkipTest("Stockfish not found; set STOCKFISH or put stockfish on PATH")
        cls.engine = chess.engine.SimpleEngine.popen_uci(cls.command, timeout=10)
        cls.addClassCleanup(cls.engine.close)
        cls.engine.configure({"Threads": 1})

    def test_valid_lesson_with_engine(self):
        with TemporaryDirectory(dir=Path(__file__).resolve().parent) as directory:
            path = Path(directory) / "sample.json"
            path.write_text(json.dumps(lesson()), encoding="utf-8")
            with redirect_stdout(StringIO()) as out:
                result = main([str(path), "--engine", self.command])
        self.assertEqual(result, 0, out.getvalue())

    def test_fixture_folder_output_repeats(self):
        with TemporaryDirectory(dir=Path(__file__).resolve().parent) as directory:
            folder = Path(directory)
            valid = lesson()
            missing = lesson("missing_mate")
            drill = missing["steps"][6]["drill"]
            drill.update(fen="6k1/5ppp/8/8/8/8/8/3QR1K1 w - - 0 1", mate=False)
            for data in (valid, missing):
                (folder / f"{data['id']}.json").write_text(json.dumps(data), encoding="utf-8")
            outputs = []
            with patch("check_lessons.LESSONS", folder):
                for _ in range(2):
                    with redirect_stdout(StringIO()) as out:
                        self.assertEqual(1, main(["--engine", self.command]), out.getvalue())
                    outputs.append(out.getvalue())
        self.assertEqual(*outputs)
        self.assertIn("also good: Re8#", outputs[0])
        self.assertIn("Checked 2 lesson file(s), 1 problem(s) (engine checked).", outputs[0])

    def test_real_mistakes(self):
        cases = [
            ("r3k3/1pp2ppp/8/8/8/8/PP3PPP/3Q2K1 w - - 0 1", "d1a4"),
            ("4k3/4q3/8/8/8/8/8/3R2K1 w - - 0 1", "d1e1"),
            ("6k1/5ppp/2n5/1B6/3r4/8/5PPP/3R2K1 w - - 0 1", "b5c6"),
        ]
        for fen, uci in cases:
            with self.subTest(move=uci):
                board = chess.Board(fen)
                check = EngineCheck("", board, (chess.Move.from_uci(uci),), "good")
                problems = list(PositionAnalysis(self.engine, board).check(check))
                self.assertTrue(any(problem.startswith("good move") for problem in problems), problems)

    def test_missing_mate(self):
        board = chess.Board("6k1/5ppp/8/8/8/8/8/3QR1K1 w - - 0 1")
        check = EngineCheck("", board, (chess.Move.from_uci("e1e8"),), "accept")
        self.assertEqual(["also good: Qd8#"], list(PositionAnalysis(self.engine, board).check(check)))

    def long_mate_alternatives(self, *accepted):
        data = lesson()
        data["steps"][6]["drill"].update(
            fen="8/2k5/1R6/R7/8/8/8/1K6 w - - 0 1", mate=False,
            plies=[ply(*accepted, square="b6",
                       noFor={move: "Try a different move." for move in ("b6b5", "b6b4", "b6b3", "b6b2")})],
        )
        with TemporaryDirectory(dir=Path(__file__).resolve().parent) as directory:
            path = Path(directory) / "sample.json"
            path.write_text(json.dumps(data), encoding="utf-8")
            problems, checks = check_lessons([path])
        self.assertEqual([], problems)
        check, = (check for check in checks if check.grade == "accept")
        return list(PositionAnalysis(self.engine, check.board).missing_moves(check))

    def test_long_mate_omits_explained_moves_and_moves_that_hang_a_rook(self):
        self.assertEqual([], self.long_mate_alternatives(
            "b6h6", "b6g6", "b6f6", "b6e6", "b6a6", "a5a6", "a5b5"))

    def test_long_mate_reports_unexplained_move_that_keeps_both_rooks(self):
        self.assertEqual(["also good: Re6"], self.long_mate_alternatives(
            "b6h6", "b6g6", "b6f6", "b6a6", "a5a6", "a5b5"))

    def test_mate_in_one_qualifies_against_original_accept(self):
        board = chess.Board("6k1/5ppp/8/8/6b1/8/3Q1PPP/3R2K1 w - - 0 1")
        analysis = PositionAnalysis(self.engine, board)
        accepted = analysis.line(chess.Move.from_uci("d1e1"), CONFIRM)
        mate = analysis.line(chess.Move.from_uci("d2d8"), CONFIRM)
        self.assertEqual(1, analysis.score(mate).mate())
        self.assertTrue(analysis.also_good(mate, accepted))

    def test_losing_side_hangs_a_pawn(self):
        board = chess.Board(LOSING)
        move = chess.Move.from_uci("d2d4")
        analysis = PositionAnalysis(self.engine, board)
        problems = list(analysis.check(EngineCheck("", board, (move,), "good")))
        self.assertEqual(1, len(problems), problems)
        self.assertRegex(problems[0], r"^good move d4 ends [1-9][0-9]* material point")
        accepted = EngineCheck("", board, (move,), "accept")
        self.assertEqual(problems[0].replace("good move", "accept move"),
                         analysis.grade_issue(accepted, move, CONFIRM))

    def test_weak_drill_reply_ignores_a_defence(self):
        board = chess.Board("8/2r1kppp/b7/8/5N2/8/PP3PPP/3R2K1 w - - 0 1")
        board.push_uci("f4d5")
        analysis = PositionAnalysis(self.engine, board)
        weak = chess.Move.from_uci("e7f8")
        sound = chess.Move.from_uci("e7d8")
        self.assertRegex(" ".join(analysis.check(EngineCheck("", board, (weak,), "reply"))),
                         r"reply move Kf8 .* worse than Kd[678]")
        self.assertEqual([], list(analysis.check(EngineCheck("", board, (sound,), "reply"))))

    def test_clip_reply_hangs_rook_in_decided_position(self):
        board = chess.Board("6k1/5ppp/8/3r4/8/8/5PPP/QQ4K1 b - - 0 1")
        move = chess.Move.from_uci("d5d4")
        analysis = PositionAnalysis(self.engine, board)
        self.assertRegex(" ".join(analysis.check(EngineCheck("", board, (move,), "reply"))),
                         r"reply move Rd4 .* worse than R")

    def test_clip_reply_gives_away_the_exchange(self):
        board = chess.Board("3r2k1/5p1p/4p3/8/8/1B6/5PPP/QQ4K1 b - - 0 1")
        move = chess.Move.from_uci("d8d5")
        problems = list(PositionAnalysis(self.engine, board).check(EngineCheck("", board, (move,), "reply")))
        self.assertRegex(" ".join(problems), r"reply move Rd5 .*loses 2 material point")

    def test_capture_exposes_a_pawn_that_another_capture_saves(self):
        board = chess.Board(ROOK_CAPTURES)
        move = chess.Move.from_uci("c3b5")
        problems = list(PositionAnalysis(self.engine, board).check(EngineCheck("", board, (move,), "good")))
        self.assertRegex(" ".join(problems), r"good move Nxb5 allows an immediate capture worth 1 .* Qxb5")

    def test_drill_reports_second_rook_capture_despite_distant_mate(self):
        board = chess.Board(ROOK_CAPTURES)
        move = chess.Move.from_uci("c3b5")
        problems = list(PositionAnalysis(self.engine, board).check(EngineCheck("", board, (move,), "accept")))
        self.assertIn("also good: Qxb5", problems)

    def test_mistake_that_hangs_a_queen_even_when_still_winning(self):
        board = chess.Board("6k1/5ppp/8/3r4/8/8/5PPP/QQ4K1 w - - 0 1")
        analysis = PositionAnalysis(self.engine, board)
        move = chess.Move.from_uci("a1a5")
        self.assertEqual([], list(analysis.check(EngineCheck("", board, (move,), "mistake"))))
        best = analysis.lines(FAST)[0]["pv"][0]
        self.assertRegex(" ".join(analysis.check(EngineCheck("", board, (best,), "mistake"))),
                         r"mistake .* is not clearly worse")

    def test_material_payoff_on_later_move(self):
        data = lesson()
        data["steps"][1]["clip"] = {"fen": PAYOFF, "beats": [
            {"say": "Advance the pawn.", "move": "d2d4", "grade": "good"},
            {"say": "The rook moves away.", "move": "c5b5", "grade": "reply"},
            {"say": "Take the other rook.", "move": "d4e5", "grade": "good"},
        ]}
        with TemporaryDirectory(dir=Path(__file__).resolve().parent) as directory:
            path = Path(directory) / "sample.json"
            path.write_text(json.dumps(data), encoding="utf-8")
            problems, checks = check_lessons([path])
        self.assertEqual([], problems)
        for check in checks[:3]:
            with self.subTest(grade=check.grade, move=check.moves[0]):
                self.assertEqual([], list(PositionAnalysis(self.engine, check.board).check(check)))


if __name__ == "__main__":
    unittest.main()
