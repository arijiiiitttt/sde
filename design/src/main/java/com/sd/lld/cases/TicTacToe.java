package com.sd.lld.cases;

import com.sd.common.T;

/** LLD: Tic-Tac-Toe NxN with O(1) win detection via row/col/diagonal counters (+1 for X, -1 for O). */
public class TicTacToe {
    enum Result { IN_PROGRESS, X_WINS, O_WINS, DRAW }
    private final int n; private final char[][] board; private final int[] rows, cols; private int diag, anti, moves; private char turn = 'X'; private Result result = Result.IN_PROGRESS;
    TicTacToe(int n) { this.n = n; board = new char[n][n]; rows = new int[n]; cols = new int[n]; }
    Result move(int r, int c) {
        if (result != Result.IN_PROGRESS) throw new IllegalStateException("game over");
        if (r < 0 || c < 0 || r >= n || c >= n || board[r][c] != 0) throw new IllegalArgumentException("invalid move");
        board[r][c] = turn; int d = turn == 'X' ? 1 : -1; moves++;
        rows[r] += d; cols[c] += d; if (r == c) diag += d; if (r + c == n - 1) anti += d;
        if (Math.abs(rows[r]) == n || Math.abs(cols[c]) == n || Math.abs(diag) == n || Math.abs(anti) == n) result = turn == 'X' ? Result.X_WINS : Result.O_WINS;
        else if (moves == n * n) result = Result.DRAW;
        turn = turn == 'X' ? 'O' : 'X'; return result;
    }
    public static void main(String[] args) {
        TicTacToe g = new TicTacToe(3); int[][] mv = {{0, 0}, {0, 1}, {1, 1}, {0, 2}, {2, 2}}; Result r = null;
        for (int[] m : mv) r = g.move(m[0], m[1]);
        T.eq(Result.X_WINS, r, "diagonal win");
        try { g.move(2, 0); T.check(false, "game over"); } catch (IllegalStateException ok) { }
    }
}
