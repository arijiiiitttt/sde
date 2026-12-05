package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Chess (core rules: piece movement, blocking, captures, turns, check detection; omitted: castling, en passant, promotion, mate). */
public class ChessGame {
    enum Color { WHITE, BLACK }
    enum Type {
        ROOK { boolean ok(ChessGame g, int fr, int fc, int tr, int tc, Color c) { return (fr == tr || fc == tc) && g.clear(fr, fc, tr, tc); } },
        BISHOP { boolean ok(ChessGame g, int fr, int fc, int tr, int tc, Color c) { return Math.abs(fr - tr) == Math.abs(fc - tc) && g.clear(fr, fc, tr, tc); } },
        QUEEN { boolean ok(ChessGame g, int fr, int fc, int tr, int tc, Color c) { return (ROOK.ok(g, fr, fc, tr, tc, c) || BISHOP.ok(g, fr, fc, tr, tc, c)); } },
        KNIGHT { boolean ok(ChessGame g, int fr, int fc, int tr, int tc, Color c) { int dr = Math.abs(fr - tr), dc = Math.abs(fc - tc); return dr * dc == 2; } },
        KING { boolean ok(ChessGame g, int fr, int fc, int tr, int tc, Color c) { return Math.max(Math.abs(fr - tr), Math.abs(fc - tc)) == 1; } },
        PAWN { boolean ok(ChessGame g, int fr, int fc, int tr, int tc, Color c) {
            int dir = c == Color.WHITE ? 1 : -1, start = c == Color.WHITE ? 1 : 6; Piece target = g.board[tr][tc];
            if (fc == tc && target == null) return tr - fr == dir || (fr == start && tr - fr == 2 * dir && g.board[fr + dir][fc] == null);
            return Math.abs(fc - tc) == 1 && tr - fr == dir && target != null;                    // diagonal only to capture
        } };
        abstract boolean ok(ChessGame g, int fr, int fc, int tr, int tc, Color c);
    }
    record Piece(Type type, Color color) {}
    final Piece[][] board = new Piece[8][8]; Color turn = Color.WHITE;
    ChessGame() {
        Type[] back = {Type.ROOK, Type.KNIGHT, Type.BISHOP, Type.QUEEN, Type.KING, Type.BISHOP, Type.KNIGHT, Type.ROOK};
        for (int c = 0; c < 8; c++) { board[0][c] = new Piece(back[c], Color.WHITE); board[1][c] = new Piece(Type.PAWN, Color.WHITE); board[6][c] = new Piece(Type.PAWN, Color.BLACK); board[7][c] = new Piece(back[c], Color.BLACK); }
    }
    boolean clear(int fr, int fc, int tr, int tc) {                                                 // squares strictly between are empty
        int dr = Integer.signum(tr - fr), dc = Integer.signum(tc - fc);
        for (int r = fr + dr, c = fc + dc; r != tr || c != tc; r += dr, c += dc) if (board[r][c] != null) return false; return true;
    }
    boolean legal(int fr, int fc, int tr, int tc) {
        Piece p = board[fr][fc]; if (p == null || p.color() != turn) return false; Piece t = board[tr][tc];
        if (t != null && t.color() == p.color()) return false; if (fr == tr && fc == tc) return false;
        return p.type().ok(this, fr, fc, tr, tc, p.color());
    }
    boolean move(int fr, int fc, int tr, int tc) {
        if (!legal(fr, fc, tr, tc)) return false;
        Piece moving = board[fr][fc], captured = board[tr][tc]; board[tr][tc] = moving; board[fr][fc] = null;
        if (inCheck(turn)) { board[fr][fc] = moving; board[tr][tc] = captured; return false; }       // cannot leave own king in check
        turn = turn == Color.WHITE ? Color.BLACK : Color.WHITE; return true;
    }
    boolean inCheck(Color c) {
        int kr = -1, kc = -1; for (int r = 0; r < 8; r++) for (int k = 0; k < 8; k++) if (board[r][k] != null && board[r][k].type() == Type.KING && board[r][k].color() == c) { kr = r; kc = k; }
        Color saved = turn; try { for (int r = 0; r < 8; r++) for (int k = 0; k < 8; k++) { Piece p = board[r][k]; if (p != null && p.color() != c) { turn = p.color(); if (p.type().ok(this, r, k, kr, kc, p.color())) return true; } } } finally { turn = saved; }
        return false;
    }
    public static void main(String[] args) {
        ChessGame g = new ChessGame();
        T.check(g.move(1, 4, 3, 4), "e2-e4"); T.check(g.move(6, 4, 4, 4), "e7-e5"); T.check(!g.move(0, 0, 2, 0), "rook blocked by pawn"); T.check(g.move(0, 6, 2, 5), "Nf3");
        T.check(!g.move(1, 0, 4, 0), "pawn can't triple-step"); T.check(g.move(7, 1, 5, 2), "Nc6"); T.check(!g.inCheck(Color.WHITE), "no check");
    }
}
