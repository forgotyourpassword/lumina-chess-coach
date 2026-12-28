"""Validate the lesson JSON and its chess examples."""

import argparse
from collections import defaultdict
from concurrent.futures import ThreadPoolExecutor
from contextlib import ExitStack
from dataclasses import dataclass
import json
import os
from pathlib import Path
from queue import SimpleQueue
import re
import shutil
from threading import local

import chess
import chess.engine


LESSONS = Path(__file__).resolve().parents[1] / "app/src/main/assets/lessons"
LESSON_IDS = set("""
gs_01_board gs_02_rook gs_03_bishop gs_04_queen gs_05_king gs_06_knight gs_07_pawn
cf_01_values cf_02_protection cf_03_check cf_04_mate1 cf_05_special
bs_01_opening_preflight bs_02_refute_traps bs_03_cca_checklist bs_04_winning_strategy
te_01_fork te_02_pin_skewer te_03_discovered_defender te_04_endgame_mates
""".split())
STEP_FIELDS = {
    "art": "art alt", "clip": "clip", "compare": "left right",
    "scale": "left right leftLabel rightLabel", "tap": "fen answer need wrong done",
    "drill": "drill", "recap": "points",
}
STEP_EXTRA_FIELDS = " ".join(STEP_FIELDS.values()) + " view"
BEAT_FIELDS = "move grade bump marks labels arrows reach tally escape ray lock claims"
COLORS = {"piece", "good", "key", "target", "danger"}
VIEWS = {"white", "black"}
GRADES = {"good", "mistake", "reply"}
SQUARE = re.compile(r"[a-h][1-8]")
TEXT_MOVE = re.compile(
    r"\b(?:[a-h][1-8][a-h][1-8][qrbn]?|"
    r"(?:[kqrbn](?:[a-h][1-8]|[a-h]|[1-8])?x?|[a-h]x)?[a-h][1-8](?:=?[qrbn])?)\b",
    re.IGNORECASE | re.ASCII,
)
PIECE_WORD = r"(pawn|knight|bishop|rook|queen|king)"
PIECE_COLOR = r"(?:(white|black)\s+)?"
TEXT_PIECE = re.compile(
    rf"\b(?:{PIECE_COLOR}{PIECE_WORD}\s+(?:on|at)\s+([a-h][1-8])|"
    rf"([a-h][1-8])\s+{PIECE_COLOR}{PIECE_WORD})\b",
    re.ASCII,
)
HYPOTHETICAL_PIECE = re.compile(r"\b(?:would|could)\b[^.!?;]*\b(?:a|an)\s+$")
UCI = re.compile(r"[a-h][1-8][a-h][1-8][qrbn]?")
PIECE_VALUES = dict(zip(range(1, 7), (1, 3, 3, 5, 9, 0)))


def turn_for(board, color):
    position = board.copy(stack=False)
    if position.turn != color:
        position.turn = color
        position.ep_square = None
    return position


def legal_moves(board, **masks):
    # A hypothetical change of turn can put the other king in check.
    enemy_king = board.king(not board.turn)
    return (move for move in board.generate_legal_moves(**masks)
            if move.to_square != enemy_king)


def reach(board, square):
    piece = board.piece_at(square)
    if piece is None:
        return set()
    position = turn_for(board, piece.color)
    return {move.to_square for move in legal_moves(position, from_mask=chess.BB_SQUARES[square])}


def counts(board, square):
    piece = board.piece_at(square)
    return (len(board.attackers(not piece.color, square)),
            len(board.attackers(piece.color, square)))


def material(board, side):
    return sum(value * (len(board.pieces(kind, side)) - len(board.pieces(kind, not side)))
               for kind, value in PIECE_VALUES.items())


def exchange(board, move):
    """Net gain from a legal capture, with either side free to stop recapturing."""
    side = board.turn
    before = material(board, side)
    board.push(move)
    try:
        recaptures = legal_moves(board, to_mask=chess.BB_SQUARES[move.to_square])
        counter = max((exchange(board, reply) for reply in recaptures), default=0)
        return material(board, side) - before - max(0, counter)
    finally:
        board.pop()


def best_capture(board):
    return max(0, max((exchange(board, move) for move in board.generate_legal_captures()), default=0))


def capture_square(board, move):
    if board.is_en_passant(move):
        return move.to_square + (-8 if board.turn == chess.WHITE else 8)
    return move.to_square


def material_gain(board, start, side):
    gain = material(board, side) - material(start, side)
    return gain - best_capture(board) if board.turn != side else gain


def captures_of(board, square):
    captures = list(legal_moves(board, to_mask=chess.BB_SQUARES[square]))
    if board.ep_square is not None:
        victim = board.ep_square + (-8 if board.turn == chess.WHITE else 8)
        if victim == square:
            captures.extend(board.generate_legal_ep())
    return captures


def capture_lines(board, square):
    """Return the direct attackers and defenders that can capture or recapture."""
    piece = board.piece_at(square)
    attackers = turn_for(board, not piece.color)
    if piece.piece_type == chess.KING:
        # A king is checked rather than captured.
        return (board.attackers(not piece.color, square), board.attackers(piece.color, square))
    captures = captures_of(attackers, square)
    sources = chess.SquareSet(move.from_square for move in captures if move.to_square == square)
    defenders = chess.SquareSet()
    for move in captures:
        if move.to_square == square:
            after = after_move(attackers, move)
            defenders.update(reply.from_square for reply in captures_of(after, square))
    if not sources:
        # Test protection even when nobody can take the piece in this position.
        position = turn_for(board, piece.color)
        position.set_piece_at(square, chess.Piece(chess.PAWN, not piece.color))
        defenders.update(move.from_square for move in captures_of(position, square))
        enemy_king = attackers.king(attackers.turn)
        own_king = board.king(piece.color)
        if (enemy_king in attackers.attackers(attackers.turn, square)
                and own_king in board.attackers(piece.color, square)):
            # The enemy king cannot take a piece protected by our king. Check whether
            # it has support on the square after vacating its original square.
            after = after_move(attackers, chess.Move(enemy_king, square))
            if not after.attackers(attackers.turn, square):
                defenders.add(own_king)
    return sources, defenders & board.attackers(piece.color, square)


def open_shape(piece, source, target, *, ray=False):
    if piece is None or source == target:
        return False
    dx = abs(chess.square_file(source) - chess.square_file(target))
    dy = chess.square_rank(target) - chess.square_rank(source)
    if piece.piece_type == chess.PAWN:
        forward = dy if piece.color == chess.WHITE else -dy
        return forward == 1 and dx <= 1 or forward == 2 and dx == 0
    if ray and piece.piece_type not in (chess.BISHOP, chess.ROOK, chess.QUEEN):
        return False
    empty = chess.Board.empty()
    empty.set_piece_at(source, piece)
    return target in empty.attacks(source)


def castle_shape(board, move):
    piece = board.piece_at(move.from_square)
    if piece is None or piece.piece_type != chess.KING or move.promotion is not None:
        return False
    rank = 0 if piece.color == chess.WHITE else 7
    if move.from_square != chess.square(4, rank):
        return False
    for king_file, rook_file in ((2, 0), (6, 7)):
        if move.to_square == chess.square(king_file, rank):
            return board.piece_at(chess.square(rook_file, rank)) == chess.Piece(chess.ROOK, piece.color)
    return False


def win_target(claim):
    match = re.fullmatch(r"wins:([0-9]+)", claim)
    if match:
        target = match[1].lstrip("0") or "0"
        if len(target) <= 3:
            return int(target)
    return None


def claim_holds(claim, board, start):
    states = {"check": board.is_check, "mate": board.is_checkmate,
              "stalemate": board.is_stalemate}
    if claim in states:
        return states[claim]()
    name, *args = claim.split(":")
    if name == "wins":
        target = win_target(claim)
        return target is not None and material_gain(board, start, start.turn) >= target
    if not args or not SQUARE.fullmatch(args[0]):
        return False
    square = chess.parse_square(args[0])
    piece = board.piece_at(square)
    if piece is None:
        return False
    if name in ("loose", "guarded") and len(args) == 1:
        _, defenders = capture_lines(board, square)
        return bool(board.attackers(not piece.color, square)) and not defenders if name == "loose" else bool(defenders)
    if name in ("tally", "reach"):
        expected = counts(board, square) if name == "tally" else (len(reach(board, square)),)
        return len(args) == len(expected) + 1 and all(
            re.fullmatch(r"[0-9]+", count) and (count.lstrip("0") or "0") == str(value)
            for count, value in zip(args[1:], expected)
        )
    if name == "fork" and len(args) == 2:
        names = args[1].split(",")
        if len(set(names)) < 2 or len(set(names)) != len(names) or not all(map(SQUARE.fullmatch, names)):
            return False
        targets = chess.SquareSet(chess.parse_square(target) for target in names)
        attacked_enemies = board.attacks(square) & chess.SquareSet(board.occupied_co[not piece.color])
        if targets - attacked_enemies:
            return False
        position = turn_for(board, piece.color)
        reachable = reach(position, square)
        king = position.king(not piece.color)
        if king in targets and king in position.pin(piece.color, square):
            reachable.add(king)
        if targets - reachable:
            return False
        position = turn_for(board, not piece.color)
        return not any(exchange(position, move) >= (0 if move.from_square in targets else 1)
                       for move in captures_of(position, square))
    if name == "pin" and len(args) == 2 and SQUARE.fullmatch(args[1]):
        slider = chess.parse_square(args[1])
        king = board.king(piece.color)
        attacker = board.piece_at(slider)
        return (king is not None and attacker is not None and attacker.color != piece.color
                and open_shape(attacker, slider, king, ray=True)
                and chess.between(slider, king) & board.occupied == chess.BB_SQUARES[square])
    if name == "skewer" and len(args) == 3 and all(map(SQUARE.fullmatch, args[1:])):
        front, rear = map(chess.parse_square, args[1:])
        enemy = chess.SquareSet(board.occupied_co[not piece.color])
        return (front in enemy and rear in enemy and front in board.attacks(square)
                and open_shape(piece, square, rear, ray=True)
                and chess.between(square, rear) & board.occupied == chess.BB_SQUARES[front])
    return False


@dataclass
class EngineCheck:
    where: str
    board: chess.Board
    moves: tuple
    grade: str
    quiet_demo: bool = False
    implicit_moves: frozenset = frozenset()
    explained_moves: frozenset = frozenset()


@dataclass(frozen=True)
class WinCheck:
    where: str
    board: chess.Board
    claim: str
    target: int
    learner: chess.Color
    starting_balance: int
    capturers: frozenset


class Lesson:
    def __init__(self, path, problems, drill_ids, engine_checks):
        self.path = path
        self.problems = problems
        self.drill_ids = drill_ids
        self.engine_checks = engine_checks
        self.step = ""
        self.detail = ""
        self.exclamations = 0
        self.id = None
        self.clips = set()
        self.drills = []
        self.clip_moves = []

    @property
    def where(self):
        return f"{self.path}{self.step}{self.detail}"

    def error(self, message):
        self.problems.append(f"{self.where}: {message}")

    def fields(self, value, required, optional="", name="object"):
        if not isinstance(value, dict):
            self.error(f"{name} must be an object")
            return False
        required = set(required.split())
        for key in sorted(required - value.keys()):
            self.error(f"{name} is missing {key}")
        for key in sorted(value.keys() - required - set(optional.split())):
            self.error(f"unknown {name} key {key!r}")
        return True

    def typed(self, obj, key, expected):
        if key not in obj:
            return None
        value = obj[key]
        if type(value) is not expected:
            self.error(f"{key} must be {expected.__name__}")
            return None
        return value

    def prose(self, obj, key, limit=None, *, nonempty=False):
        value = self.typed(obj, key, str)
        if value is None:
            return ""
        if nonempty and not value.strip():
            self.error(f"{key} must not be empty")
        if limit is not None and len(value.split()) > limit:
            self.error(f"{key} must have at most {limit} words")
        if "—" in value or "–" in value:
            self.error(f"{key} contains an em dash or en dash")
        self.exclamations += value.count("!")
        return value

    def choice(self, obj, key, choices, default=None):
        value = self.typed(obj, key, str)
        if value is not None and value not in choices:
            self.error(f"invalid {key} {value!r}")
            return default
        return default if value is None else value

    def array(self, obj, key, low=None, high=None):
        value = self.typed(obj, key, list)
        if value is None:
            return []
        if low is not None and (len(value) < low or high is not None and len(value) > high):
            size = f"exactly {low}" if low == high else f"{low} to {high}" if high else f"at least {low}"
            self.error(f"{key} must have {size} entries")
        return value

    def square(self, value, name):
        if not isinstance(value, str) or not SQUARE.fullmatch(value):
            self.error(f"{name} has invalid square {value!r}")
            return None
        return chess.parse_square(value)

    def move(self, value, name):
        if not isinstance(value, str) or not UCI.fullmatch(value):
            self.error(f"{name} has invalid UCI move {value!r}")
            return None
        return chess.Move.from_uci(value)

    def board(self, obj):
        fen = self.typed(obj, "fen", str)
        if fen is None:
            return None
        try:
            board = chess.Board(fen)
        except ValueError as exc:
            self.error(f"invalid FEN: {exc}")
            return None
        if board.king(chess.WHITE) is None or board.king(chess.BLACK) is None:
            self.error("FEN must contain both kings")
        elif board.is_valid():
            return board
        else:
            self.error(f"invalid FEN position ({board.status().name})")
        return None

    def board_text(self, value, visible, positions, field, *, hypothetical=False):
        if not positions:
            return
        names = {square for match in TEXT_MOVE.findall(value)
                 for square in SQUARE.findall(match.lower())}
        shown = {chess.square_name(square) for square in visible}
        text = value.lower()
        for match in TEXT_PIECE.finditer(text):
            color, kind, name, square_first, color_after, kind_after = match.groups()
            if square_first:
                color, kind, name = color_after, kind_after, square_first
            square = chess.parse_square(name)
            piece_type = chess.PIECE_NAMES.index(kind)
            colors = (color == "white",) if color else (chess.WHITE, chess.BLACK)
            if any(square in board.pieces(piece_type, side) for board in positions for side in colors):
                continue
            if (hypothetical and HYPOTHETICAL_PIECE.search(text[:match.start()])
                    and any(square in reach(board, source) for board in positions for side in colors
                            for source in board.pieces(piece_type, side))):
                shown.add(name)
            else:
                description = " ".join(filter(None, (color, kind, "on", name)))
                self.error(f"{field} names a {description}, which is not shown on the board")
        for name in sorted(names - shown):
            self.error(f"{field} names {name}, which is not shown on the board")

    def mark_map(self, obj, key):
        table = self.typed(obj, key, dict)
        if table is None:
            return set()
        if key == "labels" and len(table) > 3:
            self.error("labels must have at most 3 entries")
        squares = set()
        for name in table:
            square = self.square(name, key)
            if square is not None:
                squares.add(square)
            if key == "labels":
                self.prose(table, name, 2)
            else:
                self.choice(table, name, COLORS)
        return squares

    def arrows(self, obj, before, after, accepted=None):
        arrows = []
        for value in self.array(obj, "arrows"):
            if not isinstance(value, str) or not re.fullmatch(
                    r"[a-h][1-8][a-h][1-8](?::(?:piece|good|key|target|danger))?(?::dashed)?", value):
                self.error(f"invalid arrow {value!r}")
                continue
            source = chess.parse_square(value[:2])
            target = chess.parse_square(value[2:4])
            if accepted is not None and value.split(":")[1:2] == ["good"] and (source, target) not in accepted:
                self.error(f"show arrow {value!r} does not point to an accepted move")
            arrows.append((source, target, value.endswith(":dashed"), value))
        if before is not None:
            future = defaultdict(list)
            future_sources = {source for source, _, dashed, _ in arrows if dashed}
            for source, target, _, _ in arrows:
                if target not in future_sources:
                    continue
                for board in (before, after):
                    piece = board.piece_at(source)
                    if piece is not None:
                        position = turn_for(board, piece.color)
                        moves = legal_moves(position, from_mask=chess.BB_SQUARES[source],
                                            to_mask=chess.BB_SQUARES[target])
                        future[target].extend(after_move(position, move) for move in moves)
            for source, target, dashed, value in arrows:
                positions = (before, after, *future[source]) if dashed else (before, after)
                if any(target in board.attacks(source) or target in reach(board, source)
                       for board in positions):
                    continue
                self.error(f"arrow {value!r} is not a move, attack or defence")
        return {square for source, target, _, _ in arrows for square in (source, target)}

    def check_tally(self, board, square):
        piece = board.piece_at(square)
        attackers, defenders = capture_lines(board, square)
        for role, color, usable in (("attacker", not piece.color, attackers),
                                    ("defender", piece.color, defenders)):
            for source in board.attackers(color, square) - usable - board.pieces(chess.KING, color):
                self.error(f"tally {chess.square_name(square)} shows {role} "
                           f"on {chess.square_name(source)}, which cannot take there")

    def beat(self, beat, board, win_claims):
        if not self.fields(beat, "say", BEAT_FIELDS, "beat"):
            return board, set()
        say = self.prose(beat, "say", 14)
        grade = self.choice(beat, "grade", GRADES, "good")
        before = board
        visible = set(chess.scan_forward(before.occupied)) if before is not None else set()
        for key in ("move", "bump"):
            if key not in beat:
                continue
            move = self.move(beat[key], key)
            if move is None:
                continue
            visible.update((move.from_square, move.to_square))
            if before is None:
                continue
            if key == "bump":
                piece = before.piece_at(move.from_square)
                if not (open_shape(piece, move.from_square, move.to_square) or castle_shape(before, move)):
                    self.error(f"bump {move} is outside the piece's movement shape")
                elif move.to_square in reach(before, move.from_square):
                    self.error(f"bump {move} is legal")
            elif before.is_legal(move) and (not before.is_castling(move) or castle_shape(before, move)):
                board = after_move(before, move)
                self.clips.add(position_key(board))
                self.clip_moves.append((before, move, grade, self.where))
                demo = self.id and re.match(r"gs_0[1-7](?:_|$)", self.id)
                quiet = (demo and before.occupied.bit_count() < 6
                         and not before.is_capture(move) and not move.promotion and not board.is_check())
                if demo and grade != "mistake" and board.is_stalemate():
                    self.error(f"{grade} move {before.san(move)} gives stalemate")
                else:
                    self.engine_checks.append(EngineCheck(self.where, before, (move,), grade, bool(quiet)))
            else:
                self.error(f"illegal move {move}")
        if board is not None:
            visible.update(chess.scan_forward(board.occupied))
        visible.update(self.mark_map(beat, "marks"))
        visible.update(self.mark_map(beat, "labels"))
        visible.update(self.arrows(beat, before, board))
        tallies = set()
        for key in ("reach", "tally", "lock"):
            values = self.array(beat, key) if key == "lock" else [beat[key]] if key in beat else []
            for value in values:
                square = self.square(value, key)
                if square is not None:
                    visible.add(square)
                    if board is not None and board.piece_at(square) is None:
                        self.error(f"{key} square {value} must hold a piece")
                    elif board is not None and key == "tally":
                        tallies.add(square)
        if "ray" in beat:
            ray = beat["ray"]
            if not isinstance(ray, str) or not re.fullmatch(r"[a-h][1-8][a-h][1-8]", ray):
                self.error(f"invalid ray {ray!r}")
            elif board is not None:
                source, target = chess.parse_square(ray[:2]), chess.parse_square(ray[2:])
                if not open_shape(board.piece_at(source), source, target, ray=True):
                    self.error(f"ray {ray} must follow a sliding piece's line")
        if self.typed(beat, "escape", bool) is False:
            self.error("escape must be true when present")
        for claim in self.array(beat, "claims"):
            if not isinstance(claim, str):
                self.error("claim must be a string")
            elif board is not None:
                target = win_target(claim)
                if target is not None:
                    win_claims.append((self.where, board, claim, target))
                elif not claim_holds(claim, board, before):
                    self.error(f"claim fails: {claim}")
                if claim.startswith("tally:"):
                    name = claim.split(":", 2)[1]
                    if SQUARE.fullmatch(name) and board.piece_at(chess.parse_square(name)):
                        tallies.add(chess.parse_square(name))
        for square in sorted(tallies):
            self.check_tally(board, square)
        self.board_text(say, visible, (before, board) if before is not None else (), "say")
        return board, visible

    def clip(self, data):
        visible = set()
        positions = []
        if not self.fields(data, "fen beats", "view", "clip"):
            return visible, positions
        view = self.choice(data, "view", VIEWS, "white")
        start = board = self.board(data)
        if start is not None:
            self.clips.add(position_key(start))
            visible.update(chess.scan_forward(start.occupied))
            positions.append(start)
        win_claims = []
        first_move = len(self.clip_moves)
        detail = self.detail
        for index, beat in enumerate(self.array(data, "beats", 1, 6), 1):
            self.detail = f"{detail} beat {index}"
            board, squares = self.beat(beat, board, win_claims)
            if board is not None and board is not positions[-1]:
                positions.append(board)
            visible.update(squares)
        self.detail = detail
        learner = next((before.turn for before, _, grade, _ in self.clip_moves[first_move:] if grade == "good"),
                       view == "white")
        if not win_claims:
            return visible, positions
        capturers = set()
        capture_positions = {start.ply(): frozenset()}
        for before, after in zip(positions, positions[1:]):
            move = after.peek()
            if before.turn == learner:
                if move.from_square in capturers or before.is_capture(move):
                    capturers.discard(move.from_square)
                    capturers.add(move.to_square)
            elif before.is_capture(move):
                capturers.discard(capture_square(before, move))
            capture_positions[after.ply()] = frozenset(capturers)
        starting_balance = material(start, learner)
        for where, after, claim, target in win_claims:
            gain = material_gain(after, start, learner)
            if gain < target:
                self.problems.append(f"{where}: claim fails: {claim} (net material gain is {gain})")
            elif capture_positions[after.ply()] and not after.is_game_over():
                self.engine_checks.append(WinCheck(where, after, claim, target, learner,
                                                   starting_balance, capture_positions[after.ply()]))
        return visible, positions

    def tap(self, step):
        self.choice(step, "view", VIEWS)
        feedback = {}
        for key in ("wrong", "done"):
            feedback[key] = self.prose(step, key, 25, nonempty=True)
            if len(re.findall(r"[.!?]+[\"')]*(?=\s+\S)", feedback[key])) > 1:
                self.error(f"{key} must be one or two sentences")
        board = self.board(step)
        positions = [board] if board is not None else []
        visible = set(chess.scan_forward(board.occupied)) if board is not None else set()
        need = self.typed(step, "need", int)
        answer = step.get("answer")
        if "answer" not in step or not self.fields(answer, "", "reach squares loose", "answer"):
            return visible, positions
        if len(answer.keys() & {"reach", "squares", "loose"}) != 1:
            self.error("answer must specify exactly one of reach, squares or loose")
        answers = set()
        if "reach" in answer:
            square = self.square(answer["reach"], "answer reach")
            if square is not None:
                visible.add(square)
                if board is not None:
                    if board.piece_at(square) is None:
                        self.error("answer reach square must hold a piece")
                    answers.update(reach(board, square))
        if "loose" in answer:
            color = self.choice(answer, "loose", VIEWS)
            if board is not None and color is not None:
                pieces = board.occupied_co[color == "white"] & ~board.kings
                answers.update(square for square in chess.scan_forward(pieces)
                               if claim_holds(f"loose:{chess.square_name(square)}", board, board))
        for value in self.array(answer, "squares"):
            square = self.square(value, "answer")
            if square is not None:
                answers.add(square)
        if board is not None:
            if not answers and ("reach" in answer or "loose" in answer):
                self.error("reach and loose answers must not be empty")
            if need is not None and not 1 <= need <= len(answers):
                self.error(f"need must be between 1 and the number of answers ({len(answers)})")
        elif need is not None and need < 1:
            self.error("need must be at least 1")
        visible.update(answers)
        for key, value in feedback.items():
            self.board_text(value, visible, positions, key, hypothetical=True)
        return visible, positions

    def drill(self, data):
        visible = set()
        shown = []
        if not self.fields(data, "id fen plies", "mate view", "drill"):
            return visible, shown
        self.choice(data, "view", VIEWS)
        identifier = self.typed(data, "id", str)
        if identifier == "":
            self.error("drill id must not be empty")
        elif identifier is not None:
            previous = self.drill_ids.setdefault(identifier, self.where)
            if previous != self.where:
                self.error(f"duplicate drill id {identifier!r}, first used at {previous}")
        board = self.board(data)
        mate = self.typed(data, "mate", bool)
        positions = []
        if board is not None:
            self.drills.append((position_key(board), self.where))
            visible.update(chess.scan_forward(board.occupied))
            positions.append(board)
            shown.append(board)
        plies = self.array(data, "plies", 1, 2)
        for index, ply in enumerate(plies, 1):
            self.detail = f" ply {index}"
            positions, squares = self.drill_ply(ply, positions, index == len(plies), mate, shown)
            visible.update(squares)
        self.detail = ""
        return visible, shown

    def drill_ply(self, ply, positions, last, mate, shown):
        visible = set()
        if not self.fields(ply, "accept nudge show yes no" + ("" if last else " reply"),
                           "noFor reply" if last else "noFor", "ply"):
            return [], visible
        feedback = [(key, self.prose(ply, key, nonempty=True)) for key in ("yes", "no")]
        accepted = [move for value in self.array(ply, "accept", 1)
                    if (move := self.move(value, "accept")) is not None]
        if len(set(accepted)) != len(accepted):
            self.error("accept contains duplicate moves")
        rejected = set()
        for value in self.typed(ply, "noFor", dict) or {}:
            feedback.append((f"noFor[{value}]", self.prose(ply["noFor"], value)))
            move = self.move(value, "noFor")
            if move is not None:
                rejected.add(move)
        for move in sorted(set(accepted) & rejected, key=chess.Move.uci):
            self.error(f"accepted move {move} also appears in noFor")
        reply = self.move(ply["reply"], "reply") if "reply" in ply else None
        for move in (*accepted, *rejected, reply):
            if move is not None:
                visible.update((move.from_square, move.to_square))
        square = None
        if "nudge" in ply and self.fields(ply["nudge"], "square text", name="nudge"):
            nudge = ply["nudge"]
            feedback.append(("nudge.text", self.prose(nudge, "text", nonempty=True)))
            if "square" in nudge:
                square = self.square(nudge["square"], "nudge")
                if square is not None:
                    visible.add(square)
        show = ply.get("show")
        if "show" in ply and self.fields(show, "", "marks arrows", "show"):
            visible.update(self.mark_map(show, "marks"))
            if not positions:
                visible.update(self.arrows(show, None, None))
        else:
            show = {}
        next_positions = {}
        ply_positions = list(positions)
        for board in positions:
            visible.update(chess.scan_forward(board.occupied))
            if square is not None and board.color_at(square) != board.turn:
                self.error(f"nudge square {chess.square_name(square)} must hold a piece of the side to move")
            legal = set(board.legal_moves)
            for move in sorted((set(accepted) | rejected) - legal, key=chess.Move.uci):
                field = "accept" if move in accepted else "noFor"
                self.error(f"illegal {field} move {move}")
            mates = mating_moves(board) if mate else set()
            for move in sorted((mates & rejected) - set(accepted), key=chess.Move.uci):
                self.error(f"mating move {board.san(move)} also appears in noFor")
            candidates = tuple(dict.fromkeys(move for move in accepted if move in legal))
            valid_show = set(candidates) | mates
            pairs = {(move.from_square, move.to_square) for move in valid_show}
            visible.update(self.arrows(show, board, board, accepted=pairs))
            landings = {target for _, target in pairs}
            for move in valid_show:
                if board.is_castling(move):
                    after = after_move(board, move)
                    landings.update(after.pieces(chess.ROOK, board.turn) - board.pieces(chess.ROOK, board.turn))
            marks = show.get("marks")
            if isinstance(marks, dict):
                for name, color in marks.items():
                    if SQUARE.fullmatch(name) and color == "good" and chess.parse_square(name) not in landings:
                        self.error(f"show mark {name} is not a landing square of an accepted move")
            if candidates and not (mate and last):
                self.engine_checks.append(EngineCheck(self.where, board, candidates, "accept",
                                                      implicit_moves=frozenset(mates),
                                                      explained_moves=frozenset(rejected)))
            for move in dict.fromkeys((*candidates, *sorted(mates, key=chess.Move.uci))):
                after = after_move(board, move)
                ply_positions.append(after)
                visible.update(chess.scan_forward(after.occupied))
                if mate and last and move not in mates:
                    self.error(f"accepted move {move} does not give mate")
                if after.is_stalemate():
                    self.error(f"accepted move {move} gives stalemate")
                if reply is None or move in mates:
                    continue
                if not after.is_legal(reply) or after.is_castling(reply) and not castle_shape(after, reply):
                    self.error(f"illegal reply {reply} after {move}")
                    continue
                self.engine_checks.append(EngineCheck(self.where, after, (reply,), "reply"))
                continuation = after_move(after, reply)
                ply_positions.append(continuation)
                visible.update(chess.scan_forward(continuation.occupied))
                next_positions[continuation.fen()] = continuation
        for field, value in feedback:
            self.board_text(value, visible, ply_positions, field, hypothetical=field == "nudge.text")
        shown.extend(ply_positions)
        return list(next_positions.values()), visible

    def check_step(self, step):
        if not self.fields(step, "kind title text", STEP_EXTRA_FIELDS, "step"):
            return None
        self.prose(step, "title", 7)
        body = self.prose(step, "text", 35)
        kind = self.choice(step, "kind", STEP_FIELDS)
        if kind is None:
            return None
        extra = set(STEP_FIELDS[kind].split())
        for key in sorted(extra - step.keys()):
            self.error(f"{kind} step is missing {key}")
        all_extra = set(STEP_EXTRA_FIELDS.split())
        allowed = extra | ({"view"} if kind == "tap" else set())
        for key in sorted(step.keys() & (all_extra - allowed)):
            self.error(f"unknown {kind} step key {key!r}")
        visible, positions = set(), []
        self.clip_moves.clear()
        if kind == "art":
            self.typed(step, "art", str)
            self.prose(step, "alt")
        elif kind == "clip" and "clip" in step:
            visible, positions = self.clip(step["clip"])
        elif kind == "tap":
            visible, positions = self.tap(step)
        elif kind == "drill" and "drill" in step:
            visible, positions = self.drill(step["drill"])
        elif kind == "scale":
            for side in ("left", "right"):
                self.prose(step, f"{side}Label", 5)
                for piece in self.array(step, side):
                    if not isinstance(piece, str) or not re.fullmatch(r"[pnbrqkPNBRQK]", piece):
                        self.error(f"{side} has invalid piece letter {piece!r}")
        elif kind == "compare":
            for side in ("left", "right"):
                self.detail = f" {side}"
                if side in step and self.fields(step[side], "label good clip", name="pane"):
                    pane = step[side]
                    label = self.prose(pane, "label", 5)
                    self.typed(pane, "good", bool)
                    if "clip" in pane:
                        squares, boards = self.clip(pane["clip"])
                        self.board_text(label, squares, boards, "label")
                        visible.update(squares)
                        positions.extend(boards)
        elif kind == "recap":
            for index, point in enumerate(self.array(step, "points", 3, 3), 1):
                self.detail = f" point {index}"
                if self.fields(point, "text clip", name="point"):
                    point_text = self.prose(point, "text", 35)
                    if "clip" in point:
                        squares, boards = self.clip(point["clip"])
                        self.board_text(point_text, squares, boards, "text")
        self.detail = ""
        self.board_text(body, visible, positions, "text", hypothetical=kind == "tap")
        self.check_clip_mates()
        return kind

    def check_clip_mates(self):
        shown = {position_key(board) for board, move, _, _ in self.clip_moves
                 if after_move(board, move).is_checkmate()}
        for board, move, grade, where in self.clip_moves:
            if grade != "good" or position_key(board) in shown:
                continue
            mates = mating_moves(board)
            if mates:
                alternatives = ", ".join(sorted(board.san(mate) for mate in mates))
                self.problems.append(f"{where}: good move {board.san(move)} misses mate in one ({alternatives})")

    def json_object(self, pairs):
        result = {}
        for key, value in pairs:
            if key in result:
                self.error(f"duplicate JSON key {key!r}")
            result[key] = value
        return result

    def check(self):
        try:
            data = json.loads(self.path.read_text(encoding="utf-8"), object_pairs_hook=self.json_object)
        except (OSError, ValueError, RecursionError) as exc:
            self.error(f"cannot read lesson JSON: {exc}")
            return None
        if not self.fields(data, "id minutes steps", name="lesson"):
            return None
        self.id = self.typed(data, "id", str)
        if self.id is not None and self.path.name != f"{self.id}.json":
            self.error(f"lesson id {self.id!r} must match its JSON filename")
        minutes = self.typed(data, "minutes", int)
        if minutes is not None and minutes < 1:
            self.error("minutes must be positive")
        steps = self.array(data, "steps", 8, 12)
        interactions = 0
        for index, step in enumerate(steps, 1):
            title = step.get("title") if isinstance(step, dict) else None
            heading = " ".join(title.splitlines()) if isinstance(title, str) else "untitled"
            self.step = f": step {index} ({heading})"
            kind = self.check_step(step)
            if (index == 1) != (kind == "art"):
                self.error("art must appear as the first step only")
            if (index == len(steps)) != (kind == "recap"):
                self.error("recap must appear as the last step only")
            interactions += kind in ("tap", "drill")
        self.step = ""
        if interactions < 3:
            self.error("lesson must have at least 3 tap or drill steps")
        if self.exclamations > 1:
            self.error("lesson must have at most one exclamation mark")
        for fen, where in self.drills:
            if fen in self.clips:
                self.problems.append(f"{where}: drill FEN repeats a clip position")
        return self.id


def position_key(board):
    return " ".join(board.fen().split()[:4])


def after_move(board, move):
    after = board.copy(stack=False)
    after.push(move)
    return after


def mating_moves(board):
    return {move for move in board.legal_moves
            if board.gives_check(move) and after_move(board, move).is_checkmate()}


FAST = 0.15
CONFIRM = 1.0


class PositionAnalysis:
    def __init__(self, engine, board):
        self.engine = engine
        self.board = board
        self.cache = {}

    def lines(self, seconds, roots=None, count=1):
        key = (seconds, roots, count)
        if key not in self.cache:
            lines = self.engine.analyse(
                self.board, chess.engine.Limit(time=seconds), multipv=count,
                root_moves=roots, info=chess.engine.INFO_SCORE | chess.engine.INFO_PV,
            )
            if not lines or any(not line.get("pv") or "score" not in line for line in lines):
                raise chess.engine.EngineError(f"no scored line for {self.board.fen()}")
            self.cache[key] = lines
        return self.cache[key]

    def line(self, move, seconds):
        best = self.lines(seconds)[0]
        if best["pv"][0] == move:
            return best
        return self.lines(seconds, (move,))[0]

    def expectation(self, score):
        return score.wdl(model="sf", ply=self.board.ply()).expectation()

    def threshold(self, centipawns):
        return self.expectation(chess.engine.Cp(centipawns)) - 0.5

    def score(self, line):
        return line["score"].pov(self.board.turn)

    def gain(self, line):
        board = self.board.copy(stack=False)
        for move in line["pv"]:
            board.push(move)
        return material(board, self.board.turn) - material(self.board, self.board.turn)

    def quiet_material(self, line, *, credit_capture=True):
        board = self.board.copy(stack=False)
        quiet_plies = 0
        for ply, move in enumerate(line["pv"], 1):
            noisy = board.is_capture(move) or move.promotion or board.is_check()
            board.push(move)
            quiet_plies = 0 if noisy or board.is_check() else quiet_plies + 1
            # Give the mover a turn to collect a payoff, then stop once play settles.
            if ply >= 3 and quiet_plies >= 2:
                break
        # The engine line may stop before a profitable capture or recapture.
        balance = material(board, self.board.turn)
        if board.turn != self.board.turn:
            return balance - best_capture(board)
        return balance + best_capture(board) if credit_capture else balance

    def immediate_material(self, move):
        return material_gain(after_move(self.board, move), self.board, self.board.turn)

    def reply_exchange_issue(self, move):
        loss = -self.immediate_material(move)
        if loss < 2:
            return None
        # Prefer showing a safer move with the same piece.
        roots = sorted(self.board.legal_moves, key=lambda root: root.from_square != move.from_square)
        alternative = next((root for root in roots
                            if root != move and self.immediate_material(root) > -2), None)
        if alternative is not None:
            return (f"reply move {self.board.san(move)} is worse than {self.board.san(alternative)} "
                    f"(loses {loss} material point(s) immediately)")
        return None

    def win_issue(self, check, seconds):
        board = self.board.copy(stack=False)
        capturers = set(check.capturers)
        lost_capturer = False
        quiet_plies = 0
        for ply, move in enumerate(self.lines(seconds)[0]["pv"][:10], 1):
            capture = board.is_capture(move)
            if board.turn == check.learner and move.from_square in capturers:
                capturers.remove(move.from_square)
                capturers.add(move.to_square)
            elif board.turn != check.learner and capture and capture_square(board, move) in capturers:
                capturers.remove(capture_square(board, move))
                lost_capturer = True
            noisy = capture or move.promotion or board.is_check()
            board.push(move)
            quiet_plies = 0 if noisy or board.is_check() else quiet_plies + 1
            if (lost_capturer and quiet_plies >= 2) or (not lost_capturer and ply >= 8):
                break
        gain = material(board, check.learner) - check.starting_balance
        if lost_capturer and gain <= check.target - 2:
            return f"claim fails: {check.claim} (net material gain is {gain} after the engine continuation)"
        return None

    def exposed_piece_issue(self, check, move, seconds, best_expectation):
        """Compare ways to make the same capture when one leaves another piece hanging."""
        after = after_move(self.board, move)
        exposed = max((exchange(after, reply) for reply in after.generate_legal_captures()
                       if capture_square(after, reply) != move.to_square), default=0)
        if exposed <= 0:
            return None
        actual_gain = self.immediate_material(move)
        for alternative in captures_of(self.board, capture_square(self.board, move)):
            if alternative == move:
                continue
            alternative_board = after_move(self.board, alternative)
            if best_capture(alternative_board) >= exposed or self.immediate_material(alternative) <= actual_gain:
                continue
            if best_expectation - self.expectation(self.score(self.line(alternative, seconds))) <= self.threshold(90):
                return (f"{check.grade} move {self.board.san(move)} allows an immediate capture "
                        f"worth {exposed} material point(s) compared with {self.board.san(alternative)}")
        return None

    def grade_issue(self, check, move, seconds):
        actual = self.line(move, seconds)
        best = self.lines(seconds)[0]
        san = self.board.san(move)
        if check.quiet_demo:
            after = after_move(self.board, move)
            replies = [reply for reply in after.legal_moves if after.is_capture(reply)]
            loses = self.gain(actual) < 0 or any(exchange(after, reply) > 0 for reply in replies)
            if check.grade == "mistake":
                return f"mistake {san} does not lose material" if not loses else None
            return f"{check.grade} move {san} loses material" if loses else None
        best_expectation = self.expectation(self.score(best))
        actual_expectation = self.expectation(self.score(actual))
        loss = best_expectation - actual_expectation
        best_mate = self.score(best).mate()
        actual_mate = self.score(actual).mate()
        avoidable_mate = actual_mate is not None and actual_mate < 0 and best_mate is None
        if check.grade == "mistake":
            if loss >= self.threshold(150) or avoidable_mate:
                return None
            # A forced-mate PV can ignore a capture that wins material but gives up a faster mate.
            immediate_loss = self.immediate_material(best["pv"][0]) - self.immediate_material(move)
            if max(immediate_loss, self.quiet_material(best) - self.quiet_material(actual)) >= 2:
                return None
            return f"mistake {san} is not clearly worse than {self.board.san(best['pv'][0])}"
        elif loss > self.threshold(90) or avoidable_mate:
            return f"{check.grade} move {san} is clearly worse than {self.board.san(best['pv'][0])}"
        else:
            saturated = best_expectation < 0.1 or min(best_expectation, actual_expectation) > 0.9
            fast_mate = (actual_mate is not None and actual_mate > 0
                         and (best_mate is None or best_mate <= 0 or actual_mate <= best_mate))
            if (saturated and check.grade in ("good", "accept") and self.board.is_capture(move)
                    and (not fast_mate or actual_mate > 3)):
                message = self.exposed_piece_issue(check, move, seconds, best_expectation)
                if message:
                    return message
            if saturated and not fast_mate:
                # Near the ends of the WDL scale, use material to distinguish comparable lines.
                actual_balance = self.quiet_material(actual)
                start_balance = material(self.board, self.board.turn)
                after = after_move(self.board, move)
                actual_capture = best_capture(after)
                actual_immediate = material(after, self.board.turn) - start_balance - actual_capture
                lines = {line["pv"][0]: line for line in (*self.lines(seconds, count=3), best)}
                points, reference = 0, actual
                for root, line in lines.items():
                    if (root == move or best_expectation - self.expectation(self.score(line)) > self.threshold(90)
                            or best_mate is None and self.score(line).is_mate()):
                        continue
                    difference = self.quiet_material(line) - actual_balance
                    if check.grade == "reply":
                        difference = max(difference, self.immediate_material(root) - actual_immediate)
                    elif difference < 2:
                        # Require an immediate capture that leaves a worse net result.
                        difference = 0
                        if actual_immediate < 0 and actual_capture:
                            alternative = after_move(self.board, root)
                            alternative_capture = best_capture(alternative)
                            alternative_immediate = material(alternative, self.board.turn) - start_balance
                            if (actual_capture > alternative_capture
                                    and alternative_immediate - alternative_capture > actual_immediate):
                                difference = 1
                    if difference > points:
                        points, reference = difference, line
                if points >= (3 if check.grade == "reply" else 1):
                    return (f"{check.grade} move {san} ends {points} material point(s) worse than "
                            f"{self.board.san(reference['pv'][0])}")
        return None

    def also_good(self, candidate, accepted, *, confirm=False):
        score = self.score(candidate)
        reference = self.score(accepted)
        mate = score.mate()
        accepted_mate = reference.mate()
        if accepted_mate is not None and 0 < accepted_mate <= 3:
            return mate is not None and 0 < mate <= accepted_mate
        if accepted_mate is not None and accepted_mate > 3:
            # Compare material kept in play without crediting a further optional capture.
            return (self.expectation(score) >= 0.9
                    and self.immediate_material(candidate["pv"][0]) >= 0
                    and self.quiet_material(candidate, credit_capture=False)
                    >= self.quiet_material(accepted, credit_capture=False))
        if mate is not None and mate > 0:
            return True
        if mate is not None:
            return accepted_mate is not None and mate <= accepted_mate <= 0
        winning = self.expectation(reference) >= 0.9
        candidate_winning = self.expectation(score) >= 0.9
        accepted_move, candidate_move = accepted["pv"][0], candidate["pv"][0]
        if winning and candidate_winning and all(self.board.is_capture(move) for move in (accepted_move, candidate_move)):
            accepted_gain = self.immediate_material(accepted_move)
            if 0 < accepted_gain <= self.immediate_material(candidate_move):
                return True
        if winning and self.gain(accepted) > 0:
            return candidate_winning and self.gain(candidate) >= self.gain(accepted)
        if confirm and accepted_mate is None:
            return reference.score() - score.score() <= 20
        return self.expectation(reference) - self.expectation(score) <= self.threshold(30)

    def accepted_line(self, moves, seconds):
        def rank(line):
            score = self.score(line)
            mate = score.mate()
            # Prefer earlier wins and later losses when the WDL values are identical.
            mate_rank = (1 if mate > 0 else -1, -mate) if mate is not None else (0, 0)
            return self.expectation(score), mate_rank, self.gain(line)

        return max((self.line(move, seconds) for move in moves), key=rank)

    def missing_moves(self, check):
        roots = tuple(move for move in self.board.legal_moves
                      if move not in check.moves and move not in check.implicit_moves
                      and move not in check.explained_moves)
        if not roots:
            return
        accepted = self.accepted_line(check.moves, FAST)
        best = self.lines(FAST)[0]
        # Keep the unrestricted line: a wide MultiPV search may miss a tactic it found.
        candidates = {line["pv"][0]: line for line in self.lines(FAST, roots, len(roots))}
        if best["pv"][0] in candidates:
            candidates[best["pv"][0]] = best
        suspicious = [move for move in roots if move in candidates and self.also_good(candidates[move], accepted)]
        if not suspicious:
            return
        accepted = self.accepted_line(check.moves, CONFIRM)
        for move in suspicious:
            if self.also_good(self.line(move, CONFIRM), accepted, confirm=True):
                yield f"also good: {self.board.san(move)}"

    def check(self, check):
        if isinstance(check, WinCheck):
            if self.win_issue(check, FAST):
                message = self.win_issue(check, CONFIRM)
                if message:
                    yield message
            return
        for move in check.moves:
            if check.grade == "reply":
                message = self.reply_exchange_issue(move)
                if message:
                    yield message
                    continue
            if self.grade_issue(check, move, FAST):
                message = self.grade_issue(check, move, CONFIRM)
                if message:
                    yield message
        if check.grade == "accept":
            yield from self.missing_moves(check)


def check_with_engine(command, checks):
    groups = defaultdict(list)
    for check in checks:
        groups[check.board.fen()].append(check)
    workers = max(1, min(6, (os.cpu_count() or 1) - 2, len(groups)))
    engines = SimpleQueue()
    thread = local()

    def check_position(group):
        if not hasattr(thread, "engine"):
            thread.engine = engines.get()
        analysis = PositionAnalysis(thread.engine, group[0].board)
        return [f"{check.where}: {message}" for check in group for message in analysis.check(check)]

    with ExitStack() as stack:
        for _ in range(workers):
            engine = chess.engine.SimpleEngine.popen_uci(command, timeout=10)
            stack.callback(engine.close)
            engine.configure({"Threads": 1})
            engines.put(engine)
        with ThreadPoolExecutor(max_workers=workers) as pool:
            return [message for problems in pool.map(check_position, groups.values()) for message in problems]


def lesson_files(names):
    if not names:
        return sorted(path for path in LESSONS.iterdir() if path.is_file()) if LESSONS.exists() else []
    paths = {}
    for name in names:
        path = Path(name)
        if not path.exists() and path.parent == Path("."):
            path = LESSONS / (name if path.suffix else f"{name}.json")
        paths.setdefault(path.resolve(), path)
    return list(paths.values())


def check_lessons(paths, complete=False):
    problems = []
    drills = {}
    checks = []
    identifiers = set()
    for path in paths:
        if path.suffix != ".json":
            problems.append(f"{path}: lesson files must have a .json extension")
        lesson = Lesson(path, problems, drills, checks)
        identifier = lesson.check()
        if identifier is not None:
            if identifier in identifiers:
                problems.append(f"{path}: duplicate lesson id {identifier!r}")
            identifiers.add(identifier)
    if complete:
        for identifier in sorted(LESSON_IDS - identifiers):
            problems.append(f"{LESSONS / (identifier + '.json')}: missing lesson {identifier}")
        for path in paths:
            if path.name not in {f"{identifier}.json" for identifier in LESSON_IDS}:
                problems.append(f"{path}: unexpected file in complete lesson set")
    return problems, checks


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("lessons", nargs="*", metavar="FILE_OR_ID")
    parser.add_argument("--engine", metavar="PATH")
    parser.add_argument("--no-engine", action="store_true")
    parser.add_argument("--complete", action="store_true")
    args = parser.parse_intermixed_args(argv)
    command = None
    if not args.no_engine:
        requested = args.engine or os.environ.get("STOCKFISH")
        command = requested if requested and Path(requested).is_file() else shutil.which(requested or "stockfish")
        if command is None:
            print("Stockfish not found. Set --engine or STOCKFISH, or explicitly use --no-engine.")
            return 2
    paths = lesson_files(args.lessons)
    problems, checks = check_lessons(paths, complete=args.complete)
    engine_error = False
    if command is not None:
        try:
            problems.extend(check_with_engine(os.path.abspath(command), checks))
        except (OSError, TimeoutError, chess.engine.EngineError) as exc:
            problems.append(f"Stockfish: engine check could not finish: {exc}")
            engine_error = True
    for problem in problems:
        print(problem.replace("\r", "\\r").replace("\n", "\\n"))
    status = "engine unavailable" if engine_error else "engine checked" if command else "engine disabled"
    print(f"Checked {len(paths)} lesson file(s), {len(problems)} problem(s) ({status}).")
    return 2 if engine_error else int(bool(problems))


if __name__ == "__main__":
    raise SystemExit(main())
