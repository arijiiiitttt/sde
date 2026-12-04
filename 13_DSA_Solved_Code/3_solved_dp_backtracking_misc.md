# Solved DSA Problems (Python) - Part 3: DP, Backtracking, Greedy, Trie, Bits

## 41. Climbing Stairs / House Robber (1D DP)
```python
def climb(n):
    a, b = 1, 1
    for _ in range(n-1): a, b = b, a+b
    return b
def rob(nums):
    prev = cur = 0
    for x in nums: prev, cur = cur, max(cur, prev + x)
    return cur
```
House Robber II (circular): `max(rob(nums[1:]), rob(nums[:-1]))` (handle len 1).

## 42. Coin Change (min coins)
```python
def coin_change(coins, amt):
    INF = amt + 1; dp = [0] + [INF]*amt
    for a in range(1, amt+1):
        for c in coins:
            if c <= a: dp[a] = min(dp[a], dp[a-c] + 1)
    return dp[amt] if dp[amt] != INF else -1
```
Count ways variant: loop coins outer, amount inner -> `dp[a] += dp[a-c]`.

## 43. Longest Increasing Subsequence (O(n log n))
```python
from bisect import bisect_left
def lis(a):
    tails = []
    for x in a:
        i = bisect_left(tails, x)
        if i == len(tails): tails.append(x)
        else: tails[i] = x
    return len(tails)
```

## 44. Word Break / Decode Ways
```python
def word_break(s, words):
    W = set(words); dp = [True] + [False]*len(s)
    for i in range(1, len(s)+1):
        dp[i] = any(dp[j] and s[j:i] in W for j in range(i))
    return dp[-1]

def num_decodings(s):
    n = len(s); dp = [0]*(n+1); dp[0] = 1
    for i in range(1, n+1):
        if s[i-1] != '0': dp[i] += dp[i-1]
        if i > 1 and 10 <= int(s[i-2:i]) <= 26: dp[i] += dp[i-2]
    return dp[n]
```

## 45. Unique Paths / Min Path Sum (grid DP)
```python
def unique_paths(m, n):
    row = [1]*n
    for _ in range(m-1):
        for j in range(1, n): row[j] += row[j-1]
    return row[-1]
```

## 46. LCS and Edit Distance (2D DP)
```python
def lcs(a, b):
    dp = [[0]*(len(b)+1) for _ in range(len(a)+1)]
    for i in range(1, len(a)+1):
        for j in range(1, len(b)+1):
            dp[i][j] = dp[i-1][j-1] + 1 if a[i-1] == b[j-1] else max(dp[i-1][j], dp[i][j-1])
    return dp[-1][-1]

def edit_distance(a, b):
    m, n = len(a), len(b); dp = [[0]*(n+1) for _ in range(m+1)]
    for i in range(m+1): dp[i][0] = i
    for j in range(n+1): dp[0][j] = j
    for i in range(1, m+1):
        for j in range(1, n+1):
            if a[i-1] == b[j-1]: dp[i][j] = dp[i-1][j-1]
            else: dp[i][j] = 1 + min(dp[i-1][j], dp[i][j-1], dp[i-1][j-1])  # del, ins, replace
    return dp[m][n]
```

## 47. Partition Equal Subset Sum (0/1 knapsack)
```python
def can_partition(nums):
    s = sum(nums)
    if s % 2: return False
    t = s // 2; dp = [True] + [False]*t
    for x in nums:
        for j in range(t, x-1, -1): dp[j] = dp[j] or dp[j-x]
    return dp[t]
```

## 48. Longest Palindromic Substring (expand around center)
```python
def longest_pal(s):
    best = ""
    for c in range(len(s)):
        for l, r in ((c, c), (c, c+1)):
            while l >= 0 and r < len(s) and s[l] == s[r]: l -= 1; r += 1
            if r-l-1 > len(best): best = s[l+1:r]
    return best
```

## 49. Stock with Cooldown (state DP) & Max Product Subarray
```python
def max_profit_cooldown(p):
    hold, sold, rest = float('-inf'), 0, 0
    for x in p:
        hold, sold, rest = max(hold, rest - x), hold + x, max(rest, sold)
    return max(sold, rest)

def max_product(a):
    cur_max = cur_min = best = a[0]
    for x in a[1:]:
        cands = (x, cur_max*x, cur_min*x)
        cur_max, cur_min = max(cands), min(cands); best = max(best, cur_max)
    return best
```

## 50. Subsets, Permutations, Combination Sum (backtracking)
```python
def subsets(nums):
    res = []
    def bt(i, path):
        if i == len(nums): res.append(path[:]); return
        bt(i+1, path); path.append(nums[i]); bt(i+1, path); path.pop()
    bt(0, []); return res

def permutations(nums):
    res = []
    def bt(path, used):
        if len(path) == len(nums): res.append(path[:]); return
        for i, x in enumerate(nums):
            if used[i]: continue
            used[i] = True; path.append(x); bt(path, used); path.pop(); used[i] = False
    bt([], [False]*len(nums)); return res

def combination_sum(c, target):
    res = []
    def bt(i, path, rem):
        if rem == 0: res.append(path[:]); return
        for j in range(i, len(c)):
            if c[j] <= rem:
                path.append(c[j]); bt(j, path, rem - c[j]); path.pop()
    bt(0, [], target); return res
```

## 51. Word Search & N-Queens
```python
def exist(board, word):
    R, C = len(board), len(board[0])
    def dfs(r, c, i):
        if i == len(word): return True
        if not (0 <= r < R and 0 <= c < C) or board[r][c] != word[i]: return False
        t, board[r][c] = board[r][c], '#'
        ok = any(dfs(r+dr, c+dc, i+1) for dr, dc in ((1,0),(-1,0),(0,1),(0,-1)))
        board[r][c] = t; return ok
    return any(dfs(r, c, 0) for r in range(R) for c in range(C))

def solve_n_queens(n):
    res, cols, d1, d2 = [], set(), set(), set(); pos = []
    def bt(r):
        if r == n: res.append(['.'*c + 'Q' + '.'*(n-c-1) for c in pos]); return
        for c in range(n):
            if c in cols or r-c in d1 or r+c in d2: continue
            cols.add(c); d1.add(r-c); d2.add(r+c); pos.append(c)
            bt(r+1)
            cols.remove(c); d1.remove(r-c); d2.remove(r+c); pos.pop()
    bt(0); return res
```

## 52. Jump Game I/II, Gas Station (greedy)
```python
def can_jump(a):
    far = 0
    for i, x in enumerate(a):
        if i > far: return False
        far = max(far, i + x)
    return True

def jump(a):
    jumps = end = far = 0
    for i in range(len(a)-1):
        far = max(far, i + a[i])
        if i == end: jumps += 1; end = far
    return jumps

def can_complete(gas, cost):
    if sum(gas) < sum(cost): return -1
    tank = start = 0
    for i in range(len(gas)):
        tank += gas[i] - cost[i]
        if tank < 0: start, tank = i+1, 0
    return start
```

## 53. Non-overlapping Intervals & Meeting Rooms II
```python
def erase_overlap(iv):
    iv.sort(key=lambda x: x[1]); end = float('-inf'); cnt = 0
    for s, e in iv:
        if s >= end: end = e
        else: cnt += 1
    return cnt

import heapq
def min_meeting_rooms(iv):
    iv.sort(); h = []
    for s, e in iv:
        if h and h[0] <= s: heapq.heapreplace(h, e)
        else: heapq.heappush(h, e)
    return len(h)
```

## 54. Task Scheduler (greedy formula)
```python
from collections import Counter
def least_interval(tasks, n):
    c = Counter(tasks); mx = max(c.values()); cnt = sum(1 for v in c.values() if v == mx)
    return max(len(tasks), (mx-1)*(n+1) + cnt)
```

## 55. Trie
```python
class Trie:
    def __init__(s): s.root = {}
    def insert(s, w):
        n = s.root
        for ch in w: n = n.setdefault(ch, {})
        n['$'] = True
    def search(s, w):
        n = s._walk(w); return bool(n and '$' in n)
    def starts_with(s, p): return s._walk(p) is not None
    def _walk(s, w):
        n = s.root
        for ch in w:
            if ch not in n: return None
            n = n[ch]
        return n
```

## 56. Bit tricks
```python
def single_number(a):
    r = 0
    for x in a: r ^= x
    return r
def count_bits(n):
    c = 0
    while n: n &= n-1; c += 1
    return c
def missing_number(a):
    r = len(a)
    for i, x in enumerate(a): r ^= i ^ x
    return r
def is_power_of_two(n): return n > 0 and n & (n-1) == 0
```

## 57. Fast power, GCD, Sieve
```python
def power(x, n, mod=None):
    r = 1
    while n:
        if n & 1: r = r*x % mod if mod else r*x
        x = x*x % mod if mod else x*x; n >>= 1
    return r
def gcd(a, b): return a if not b else gcd(b, a % b)
def sieve(n):
    p = [True]*(n+1); p[0:2] = [False, False]
    for i in range(2, int(n**0.5)+1):
        if p[i]:
            for j in range(i*i, n+1, i): p[j] = False
    return [i for i, v in enumerate(p) if v]
```

## 58. Sorting implementations
```python
def merge_sort(a):
    if len(a) <= 1: return a
    m = len(a)//2; L, R = merge_sort(a[:m]), merge_sort(a[m:]); i = j = 0; out = []
    while i < len(L) and j < len(R):
        if L[i] <= R[j]: out.append(L[i]); i += 1
        else: out.append(R[j]); j += 1
    return out + L[i:] + R[j:]

import random
def quick_select(a, k):                # k-th smallest (0-indexed), avg O(n)
    p = random.choice(a); lo = [x for x in a if x < p]; eq = [x for x in a if x == p]; hi = [x for x in a if x > p]
    if k < len(lo): return quick_select(lo, k)
    if k < len(lo)+len(eq): return p
    return quick_select(hi, k - len(lo) - len(eq))
```
