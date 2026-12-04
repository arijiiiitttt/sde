/** N x N Tic-Tac-Toe with O(1) win detection. Run: java -ea TicTacToe.java */
public class TicTacToe {
    private final int n; private final int[] rows, cols; private int d1, d2, moves; private final char[][] board; private int winner;
    TicTacToe(int n) { this.n = n; rows = new int[n]; cols = new int[n]; board = new char[n][n]; for (char[] r : board) java.util.Arrays.fill(r, '.'); }
    /** player: 1 (X) or -1 (O). Returns winner (1/-1) or 0 if none yet. */
    int move(int r, int c, int player) {
        if (winner != 0) throw new IllegalStateException("game over");
        if (board[r][c] != '.') throw new IllegalArgumentException("cell taken");
        board[r][c] = player == 1 ? 'X' : 'O'; moves++;
        rows[r] += player; cols[c] += player;
        if (r == c) d1 += player;
        if (r + c == n - 1) d2 += player;
        if (Math.abs(rows[r]) == n || Math.abs(cols[c]) == n || Math.abs(d1) == n || Math.abs(d2) == n) winner = player;
        return winner;
    }
    boolean isDraw() { return moves == n * n && winner == 0; }
    public static void main(String[] a) {
        TicTacToe g = new TicTacToe(3); int p = 1, w = 0;
        int[][] seq = {{0, 0}, {1, 0}, {0, 1}, {1, 1}, {0, 2}};
        for (int[] m : seq) { w = g.move(m[0], m[1], p); p = -p; }
        assert w == 1;
        System.out.println("TicTacToe OK");
    }
}
