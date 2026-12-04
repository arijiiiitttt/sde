# DSA - Exercises (curated ~110 problems, by pattern)

Difficulty: E = easy, M = medium, H = hard. Solve in order. Search each title on LeetCode.
Tick them off as you go: `[ ]` -> `[x]`.

## Arrays & Hashing
- [ ] Two Sum (E)
- [ ] Contains Duplicate (E)
- [ ] Valid Anagram (E)
- [ ] Group Anagrams (M)
- [ ] Top K Frequent Elements (M)
- [ ] Product of Array Except Self (M)
- [ ] Longest Consecutive Sequence (M)
- [ ] Subarray Sum Equals K (M)
- [ ] Encode and Decode Strings (M)
- [ ] Set Matrix Zeroes (M)
- [ ] Rotate Image (M)
- [ ] Spiral Matrix (M)

## Two Pointers
- [ ] Valid Palindrome (E)
- [ ] Two Sum II - Sorted (M)
- [ ] 3Sum (M)
- [ ] Container With Most Water (M)
- [ ] Trapping Rain Water (H)
- [ ] Sort Colors (M)

## Sliding Window
- [ ] Best Time to Buy and Sell Stock (E)
- [ ] Longest Substring Without Repeating Characters (M)
- [ ] Longest Repeating Character Replacement (M)
- [ ] Permutation in String (M)
- [ ] Minimum Window Substring (H)
- [ ] Sliding Window Maximum (H)
- [ ] Maximum Subarray (M, Kadane)

## Binary Search
- [ ] Binary Search (E)
- [ ] Search a 2D Matrix (M)
- [ ] Koko Eating Bananas (M)
- [ ] Find Minimum in Rotated Sorted Array (M)
- [ ] Search in Rotated Sorted Array (M)
- [ ] Time Based Key-Value Store (M)
- [ ] Median of Two Sorted Arrays (H)

## Stack / Monotonic Stack
- [ ] Valid Parentheses (E)
- [ ] Min Stack (M)
- [ ] Evaluate Reverse Polish Notation (M)
- [ ] Daily Temperatures (M)
- [ ] Next Greater Element I/II (E/M)
- [ ] Car Fleet (M)
- [ ] Largest Rectangle in Histogram (H)

## Linked List
- [ ] Reverse Linked List (E)
- [ ] Merge Two Sorted Lists (E)
- [ ] Linked List Cycle I / II (E/M)
- [ ] Reorder List (M)
- [ ] Remove Nth Node From End of List (M)
- [ ] Add Two Numbers (M)
- [ ] Copy List with Random Pointer (M)
- [ ] LRU Cache (M)
- [ ] Merge k Sorted Lists (H)
- [ ] Reverse Nodes in k-Group (H)

## Trees
- [ ] Invert Binary Tree (E)
- [ ] Maximum Depth of Binary Tree (E)
- [ ] Diameter of Binary Tree (E)
- [ ] Balanced Binary Tree (E)
- [ ] Same Tree / Subtree of Another Tree (E)
- [ ] Lowest Common Ancestor of a BST / Binary Tree (M)
- [ ] Binary Tree Level Order Traversal (M)
- [ ] Binary Tree Right Side View (M)
- [ ] Validate Binary Search Tree (M)
- [ ] Kth Smallest Element in a BST (M)
- [ ] Construct Binary Tree from Preorder and Inorder (M)
- [ ] Binary Tree Maximum Path Sum (H)
- [ ] Serialize and Deserialize Binary Tree (H)

## Heap / Priority Queue
- [ ] Kth Largest Element in an Array (M)
- [ ] K Closest Points to Origin (M)
- [ ] Task Scheduler (M)
- [ ] Find Median from Data Stream (H)
- [ ] Meeting Rooms II (M)

## Graphs
- [ ] Number of Islands (M)
- [ ] Max Area of Island (M)
- [ ] Clone Graph (M)
- [ ] Pacific Atlantic Water Flow (M)
- [ ] Rotting Oranges (M)
- [ ] Course Schedule I / II (M)
- [ ] Redundant Connection (M, DSU)
- [ ] Number of Connected Components in Undirected Graph (M)
- [ ] Word Ladder (H)
- [ ] Network Delay Time (M, Dijkstra)
- [ ] Cheapest Flights Within K Stops (M)
- [ ] Alien Dictionary (H, topo sort)

## Backtracking
- [ ] Subsets / Subsets II (M)
- [ ] Permutations (M)
- [ ] Combination Sum I / II (M)
- [ ] Word Search (M)
- [ ] Palindrome Partitioning (M)
- [ ] Letter Combinations of a Phone Number (M)
- [ ] N-Queens (H)

## Dynamic Programming
- [ ] Climbing Stairs (E)
- [ ] House Robber I / II (M)
- [ ] Coin Change (M)
- [ ] Longest Increasing Subsequence (M)
- [ ] Word Break (M)
- [ ] Decode Ways (M)
- [ ] Unique Paths (M)
- [ ] Longest Common Subsequence (M)
- [ ] Edit Distance (M/H)
- [ ] Partition Equal Subset Sum (M)
- [ ] Longest Palindromic Substring (M)
- [ ] Best Time to Buy and Sell Stock with Cooldown (M)
- [ ] Maximum Product Subarray (M)

## Greedy & Intervals
- [ ] Jump Game I / II (M)
- [ ] Gas Station (M)
- [ ] Merge Intervals (M)
- [ ] Insert Interval (M)
- [ ] Non-overlapping Intervals (M)
- [ ] Meeting Rooms (E)

## Trie
- [ ] Implement Trie (M)
- [ ] Design Add and Search Words Data Structure (M)
- [ ] Word Search II (H)

## Bit Manipulation
- [ ] Single Number (E)
- [ ] Number of 1 Bits (E)
- [ ] Counting Bits (E)
- [ ] Missing Number (E)
- [ ] Reverse Bits (E)
- [ ] Sum of Two Integers (M)

---
## Pen-and-paper drills (no computer)
1. Dry-run binary search on `[1,3,5,7,9,11]` for target 7 and 8 - write lo/mid/hi each step.
2. Dry-run Dijkstra on a 5-node graph of your own - show heap contents each step.
3. Draw the recursion tree of `fib(5)` and mark repeated subproblems.
4. Fill the DP table for LCS("abcde","ace") by hand.
5. Build a min-heap by inserting 9,4,7,1,3,8 then pop twice - draw each state.

## Template code (Python) to memorize
```python
# BFS on grid
from collections import deque
def bfs(grid, sr, sc):
    q = deque([(sr, sc)]); seen = {(sr, sc)}
    while q:
        r, c = q.popleft()
        for dr, dc in ((1,0),(-1,0),(0,1),(0,-1)):
            nr, nc = r+dr, c+dc
            if 0 <= nr < len(grid) and 0 <= nc < len(grid[0]) and (nr,nc) not in seen and grid[nr][nc] == 1:
                seen.add((nr,nc)); q.append((nr,nc))

# Union-Find
class DSU:
    def __init__(s, n): s.p = list(range(n)); s.r = [0]*n
    def find(s, x):
        while s.p[x] != x:
            s.p[x] = s.p[s.p[x]]; x = s.p[x]
        return x
    def union(s, a, b):
        a, b = s.find(a), s.find(b)
        if a == b: return False
        if s.r[a] < s.r[b]: a, b = b, a
        s.p[b] = a
        if s.r[a] == s.r[b]: s.r[a] += 1
        return True

# Dijkstra
import heapq
def dijkstra(adj, src):
    dist = {src: 0}; h = [(0, src)]
    while h:
        d, u = heapq.heappop(h)
        if d > dist.get(u, float('inf')): continue
        for v, w in adj[u]:
            nd = d + w
            if nd < dist.get(v, float('inf')):
                dist[v] = nd; heapq.heappush(h, (nd, v))
    return dist
```
