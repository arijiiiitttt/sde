# DSA - Concepts & Patterns

## 0. Complexity (Big-O) cheat sheet

| Structure | Access | Search | Insert | Delete | Notes |
|---|---|---|---|---|---|
| Array | O(1) | O(n) | O(n) | O(n) | append amortized O(1) in dynamic arrays |
| Linked list | O(n) | O(n) | O(1) at known node | O(1) at known node | no random access |
| Hash map | - | O(1) avg, O(n) worst | O(1) avg | O(1) avg | collisions: chaining / open addressing |
| Stack / Queue | - | O(n) | O(1) | O(1) | |
| Binary heap | peek O(1) | O(n) | O(log n) | O(log n) | build-heap O(n) |
| BST (balanced) | - | O(log n) | O(log n) | O(log n) | skewed BST = O(n) |
| Trie | - | O(L) | O(L) | O(L) | L = word length |

| Algorithm | Time | Space | Stable |
|---|---|---|---|
| Bubble/Insertion/Selection | O(n^2) | O(1) | B,I yes; S no |
| Merge sort | O(n log n) | O(n) | yes |
| Quick sort | avg O(n log n), worst O(n^2) | O(log n) | no |
| Heap sort | O(n log n) | O(1) | no |
| Counting/Radix | O(n+k) / O(d(n+k)) | O(n+k) | yes |

**Rules of thumb:** n <= 20 -> exponential/bitmask OK; n <= 500 -> O(n^3); n <= 5000 -> O(n^2); n <= 1e5-1e6 -> O(n log n)/O(n); n >= 1e9 -> O(log n)/O(1).

**Space complexity** includes recursion stack (DFS depth).

## 1. Arrays & Strings
- Techniques: prefix sums, in-place swaps, two pointers, sliding window, Kadane, sorting + scan.
- Kadane (max subarray): `cur = max(x, cur + x); best = max(best, cur)`.
- Prefix sum: `pre[i+1] = pre[i] + a[i]`; range sum = `pre[r+1] - pre[l]`.
- Subarray sum = K: running prefix + hashmap of counts (`count[prefix-K]`).
- Strings: immutable in Python/Java/JS - building in a loop with `+` is O(n^2); use list/StringBuilder.

## 2. Hashing
- HashMap/HashSet for O(1) lookup, frequency counting, grouping (anagram -> sorted key), two-sum complement.
- Good hash: uniform, deterministic. Resize at load factor ~0.75.

## 3. Two pointers
- Sorted array pair sum, remove duplicates, container with most water, 3Sum (sort + fix one + two pointers), partitioning (Dutch flag), fast/slow pointer on linked lists.

## 4. Sliding window
```python
# variable window template
l = 0
for r in range(len(s)):
    add(s[r])
    while invalid():
        remove(s[l]); l += 1
    ans = max(ans, r - l + 1)
```
Use when: contiguous subarray/substring + condition that is monotonic when window grows/shrinks.

## 5. Binary search
```python
lo, hi = 0, n - 1
while lo <= hi:
    mid = lo + (hi - lo) // 2
    if a[mid] == target: return mid
    if a[mid] < target: lo = mid + 1
    else: hi = mid - 1
```
- **Binary search on answer:** if `feasible(x)` is monotonic (F F F T T T), search smallest x that is feasible (Koko bananas, ship packages, split array largest sum).
- Rotated sorted array: one half is always sorted - decide which side to keep.

## 6. Linked list
- Reverse: `prev=None; while cur: nxt=cur.next; cur.next=prev; prev=cur; cur=nxt`.
- Cycle detect: Floyd (slow/fast). Cycle start: reset one pointer to head, move both 1 step.
- Middle: slow/fast. Merge two sorted lists: dummy node. Remove nth from end: gap of n between pointers.
- LRU cache = hashmap + doubly linked list (O(1) get/put).

## 7. Stack & Queue
- Stack: parentheses, undo, DFS, monotonic stack (next greater element, daily temperatures, largest rectangle).
- Queue: BFS, sliding window maximum (monotonic deque), level order, scheduling.
- Implement queue using two stacks (amortized O(1)).

## 8. Recursion & Backtracking
```python
def backtrack(path, choices):
    if done(path): ans.append(path[:]); return
    for c in choices:
        if not valid(c): continue
        path.append(c); backtrack(path, next_choices); path.pop()
```
- Subsets (2^n), permutations (n!), combinations, N-Queens, sudoku. Prune early; skip duplicates by sorting and `if i>start and a[i]==a[i-1]: continue`.

## 9. Trees
- Traversals: inorder (L,root,R) gives sorted order for BST; preorder (root,L,R); postorder (L,R,root); level order via queue.
- Height, diameter, balanced check - post-order returning (height) and updating global.
- BST: search/insert O(h). Validate with (low, high) bounds, NOT just comparing with children.
- LCA: BST -> use values; binary tree -> recursion returning node if found in left & right.
- Iterative inorder with stack. Morris traversal O(1) space.
- Balanced trees: AVL (strict), Red-Black (looser, fewer rotations). B-tree/B+ tree used in DB indexes.

## 10. Heap / Priority queue
- Min-heap/Max-heap, `heapq` (min-heap in Python; negate for max).
- Top-K: keep heap of size k -> O(n log k). Kth largest: min-heap of size k.
- Median of stream: max-heap (lower half) + min-heap (upper half).
- Merge k sorted lists: heap of (value, list index). Task scheduler, meeting rooms II.

## 11. Graphs
- Representations: adjacency list (sparse), matrix (dense). 
- BFS: shortest path in unweighted graph, level traversal. DFS: connected components, cycle detection, topological sort.
- Directed cycle detection: colors (white/gray/black) or Kahn's algorithm (indegree).
- Topological sort: Kahn BFS or DFS post-order reversed.
- Dijkstra: min-heap, non-negative weights, O((V+E) log V). Bellman-Ford: negative edges, O(VE), detects negative cycles. Floyd-Warshall: all pairs O(V^3).
- Union-Find (DSU) with path compression + union by rank: ~O(alpha(n)); used for components, Kruskal MST, redundant connection.
- MST: Kruskal (sort edges + DSU), Prim (heap).
- Grid problems: treat cells as nodes, 4/8 directional moves; mark visited in place.

## 12. Dynamic Programming
Steps: (1) define state, (2) transition, (3) base case, (4) order/memoize, (5) optimize space.
- 1D: climbing stairs, house robber, coin change (min coins), LIS (O(n^2) or O(n log n) with patience), word break, decode ways.
- 2D grid: unique paths, min path sum.
- Two strings: LCS, edit distance, longest palindromic subsequence.
- Knapsack: 0/1 (iterate capacity downward in 1D), unbounded (upward), subset sum / partition equal subset.
- Interval DP: matrix chain, burst balloons. Bitmask DP: TSP (n <= 20). DP on trees; stock buy/sell with states.
- Top-down = recursion + memo (easy to write), bottom-up = table (faster, easy to space-optimize).

## 13. Greedy
- Locally optimal choice leads to global optimum: interval scheduling (sort by end), jump game, gas station, activity selection, Huffman, fractional knapsack. Prove with exchange argument. If counter-examples exist -> DP.

## 14. Intervals
- Sort by start; merge when `cur.start <= last.end`. Meeting rooms II: sort starts and ends or min-heap of end times. Non-overlapping intervals: sort by end, greedy.

## 15. Trie
- Node with children map + `is_end`. Insert/search/startsWith O(L). Autocomplete, word search II (trie + DFS).

## 16. Bit manipulation
- `x & (x-1)` clears lowest set bit; `x & -x` isolates lowest set bit; `x ^ x = 0`; XOR finds single non-duplicate; `1 << i` sets i-th; power of two: `x>0 and x&(x-1)==0`.
- Count bits (Brian Kernighan), subsets via bitmask, swap without temp (XOR).

## 17. Sorting & searching essentials
- Quick select (kth element avg O(n)). Merge sort for counting inversions. Custom comparators. Stable vs unstable. Dutch national flag (sort 0/1/2).

## 18. Math & number theory (frequent small ones)
- GCD (Euclid), sieve of Eratosthenes O(n log log n), fast power (binary exponentiation), modular arithmetic (mod 1e9+7), nCr with Pascal/factorials.

## 19. Problem-solving framework (say this out loud in interviews)
1. Restate + clarify (constraints, edge cases, input size).
2. Brute force first, state its complexity.
3. Optimize: identify pattern (hash? sort? two pointers? DP?).
4. Walk through an example.
5. Code cleanly, test with edge cases (empty, single, duplicates, negatives, overflow).
6. State final time/space complexity.
