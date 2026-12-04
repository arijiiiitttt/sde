"""N x N Tic-Tac-Toe with O(1) win check using row/col/diagonal counters."""
class TicTacToe:
    def __init__(self, n=3):
        self.n = n; self.rows = [0]*n; self.cols = [0]*n; self.d1 = self.d2 = 0
        self.board = [['.']*n for _ in range(n)]; self.moves = 0; self.winner = None
    def move(self, r, c, player):                  # player: 1 or -1
        if self.winner: raise ValueError("game over")
        if self.board[r][c] != '.': raise ValueError("cell taken")
        self.board[r][c] = 'X' if player == 1 else 'O'; self.moves += 1
        self.rows[r] += player; self.cols[c] += player
        if r == c: self.d1 += player
        if r + c == self.n - 1: self.d2 += player
        if n_abs(self.rows[r], self.cols[c], self.d1, self.d2, self.n):
            self.winner = player
        return self.winner
    def is_draw(self): return self.moves == self.n*self.n and not self.winner
def n_abs(a, b, c, d, n): return any(abs(x) == n for x in (a, b, c, d))

if __name__ == "__main__":
    g = TicTacToe(); p = 1
    for r, c in [(0,0),(1,0),(0,1),(1,1),(0,2)]:
        w = g.move(r, c, p); p = -p
    print("winner:", w)    # 1 (X)
