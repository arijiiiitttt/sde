# Solved DSA Problems (Python) - Part 2: Linked List, Stack, Trees, Heap, Graphs

```python
class ListNode:
    def __init__(s, val=0, next=None): s.val, s.next = val, next
class TreeNode:
    def __init__(s, val=0, left=None, right=None): s.val, s.left, s.right = val, left, right
```

## 21. Reverse Linked List
```python
def reverse(head):
    prev = None
    while head:
        head.next, prev, head = prev, head, head.next
    return prev
```

## 22. Merge Two Sorted Lists
```python
def merge_two(a, b):
    d = t = ListNode()
    while a and b:
        if a.val <= b.val: t.next, a = a, a.next
        else: t.next, b = b, b.next
        t = t.next
    t.next = a or b
    return d.next
```

## 23. Linked List Cycle II (find start)
```python
def detect_cycle(head):
    s = f = head
    while f and f.next:
        s, f = s.next, f.next.next
        if s is f:
            s = head
            while s is not f: s, f = s.next, f.next
            return s
```

## 24. Remove Nth Node From End
```python
def remove_nth(head, n):
    d = ListNode(0, head); fast = slow = d
    for _ in range(n+1): fast = fast.next
    while fast: fast, slow = fast.next, slow.next
    slow.next = slow.next.next
    return d.next
```

## 25. LRU Cache (O(1))
```python
from collections import OrderedDict
class LRUCache:
    def __init__(self, cap): self.cap, self.d = cap, OrderedDict()
    def get(self, k):
        if k not in self.d: return -1
        self.d.move_to_end(k); return self.d[k]
    def put(self, k, v):
        self.d[k] = v; self.d.move_to_end(k)
        if len(self.d) > self.cap: self.d.popitem(last=False)
```
(Interview version: implement with your own doubly linked list + dict.)

## 26. Merge K Sorted Lists (heap)
```python
import heapq
def merge_k(lists):
    h = [(n.val, i, n) for i, n in enumerate(lists) if n]; heapq.heapify(h)
    d = t = ListNode()
    while h:
        _, i, n = heapq.heappop(h); t.next = n; t = n
        if n.next: heapq.heappush(h, (n.next.val, i, n.next))
    return d.next
```

## 27. Valid Parentheses & Min Stack
```python
def valid(s):
    pair = {')':'(', ']':'[', '}':'{'}; st = []
    for c in s:
        if c in pair:
            if not st or st.pop() != pair[c]: return False
        else: st.append(c)
    return not st

class MinStack:
    def __init__(s): s.st = []            # (value, min so far)
    def push(s, x): s.st.append((x, min(x, s.st[-1][1] if s.st else x)))
    def pop(s): s.st.pop()
    def top(s): return s.st[-1][0]
    def get_min(s): return s.st[-1][1]
```

## 28. Daily Temperatures / Next Greater (monotonic stack)
```python
def daily_temps(t):
    res = [0]*len(t); st = []
    for i, x in enumerate(t):
        while st and t[st[-1]] < x:
            j = st.pop(); res[j] = i - j
        st.append(i)
    return res
```

## 29. Largest Rectangle in Histogram
```python
def largest_rect(h):
    st, best = [], 0; h = h + [0]
    for i, x in enumerate(h):
        start = i
        while st and st[-1][1] > x:
            idx, ht = st.pop(); best = max(best, ht*(i-idx)); start = idx
        st.append((start, x))
    return best
```

## 30. Tree basics: max depth, invert, diameter, balanced
```python
def max_depth(r): return 0 if not r else 1 + max(max_depth(r.left), max_depth(r.right))
def invert(r):
    if r: r.left, r.right = invert(r.right), invert(r.left)
    return r
def diameter(root):
    best = 0
    def h(n):
        nonlocal best
        if not n: return 0
        l, r = h(n.left), h(n.right); best = max(best, l+r)
        return 1 + max(l, r)
    h(root); return best
```

## 31. Level Order, Right Side View
```python
from collections import deque
def level_order(root):
    if not root: return []
    q, res = deque([root]), []
    while q:
        res.append([n.val for n in q])
        for _ in range(len(q)):
            n = q.popleft()
            if n.left: q.append(n.left)
            if n.right: q.append(n.right)
    return res
```
Right side view = last element of each level.

## 32. Validate BST & Kth Smallest
```python
def is_bst(n, lo=float('-inf'), hi=float('inf')):
    return True if not n else lo < n.val < hi and is_bst(n.left, lo, n.val) and is_bst(n.right, n.val, hi)

def kth_smallest(root, k):
    st = []; cur = root
    while True:
        while cur: st.append(cur); cur = cur.left
        cur = st.pop(); k -= 1
        if k == 0: return cur.val
        cur = cur.right
```

## 33. LCA (binary tree)
```python
def lca(root, p, q):
    if not root or root is p or root is q: return root
    l, r = lca(root.left, p, q), lca(root.right, p, q)
    return root if l and r else l or r
```

## 34. Build Tree from Preorder + Inorder
```python
def build(pre, ino):
    pos = {v: i for i, v in enumerate(ino)}; it = iter(pre)
    def go(lo, hi):
        if lo > hi: return None
        v = next(it); n = TreeNode(v); m = pos[v]
        n.left = go(lo, m-1); n.right = go(m+1, hi); return n
    return go(0, len(ino)-1)
```

## 35. Binary Tree Max Path Sum
```python
def max_path_sum(root):
    best = float('-inf')
    def g(n):
        nonlocal best
        if not n: return 0
        l, r = max(g(n.left), 0), max(g(n.right), 0)
        best = max(best, n.val + l + r)
        return n.val + max(l, r)
    g(root); return best
```

## 36. Serialize / Deserialize Binary Tree
```python
def serialize(root):
    out = []
    def go(n):
        if not n: out.append('#'); return
        out.append(str(n.val)); go(n.left); go(n.right)
    go(root); return ','.join(out)
def deserialize(s):
    it = iter(s.split(','))
    def go():
        v = next(it)
        if v == '#': return None
        n = TreeNode(int(v)); n.left = go(); n.right = go(); return n
    return go()
```

## 37. Kth Largest / Find Median from Data Stream
```python
import heapq
def kth_largest(nums, k):
    h = nums[:k]; heapq.heapify(h)
    for x in nums[k:]:
        if x > h[0]: heapq.heapreplace(h, x)
    return h[0]

class MedianFinder:
    def __init__(s): s.lo, s.hi = [], []     # lo = max-heap (negated), hi = min-heap
    def add(s, x):
        heapq.heappush(s.lo, -x); heapq.heappush(s.hi, -heapq.heappop(s.lo))
        if len(s.hi) > len(s.lo): heapq.heappush(s.lo, -heapq.heappop(s.hi))
    def median(s): return -s.lo[0] if len(s.lo) > len(s.hi) else (-s.lo[0] + s.hi[0]) / 2
```

## 38. Number of Islands (DFS) & Rotting Oranges (multi-source BFS)
```python
def num_islands(g):
    R, C = len(g), len(g[0]); n = 0
    def dfs(r, c):
        if not (0 <= r < R and 0 <= c < C) or g[r][c] != '1': return
        g[r][c] = '0'
        for dr, dc in ((1,0),(-1,0),(0,1),(0,-1)): dfs(r+dr, c+dc)
    for r in range(R):
        for c in range(C):
            if g[r][c] == '1': dfs(r, c); n += 1
    return n

from collections import deque
def oranges_rotting(g):
    R, C = len(g), len(g[0]); q = deque(); fresh = 0
    for r in range(R):
        for c in range(C):
            if g[r][c] == 2: q.append((r, c))
            elif g[r][c] == 1: fresh += 1
    t = 0
    while q and fresh:
        for _ in range(len(q)):
            r, c = q.popleft()
            for dr, dc in ((1,0),(-1,0),(0,1),(0,-1)):
                nr, nc = r+dr, c+dc
                if 0 <= nr < R and 0 <= nc < C and g[nr][nc] == 1:
                    g[nr][nc] = 2; fresh -= 1; q.append((nr, nc))
        t += 1
    return t if fresh == 0 else -1
```

## 39. Course Schedule (Kahn topological sort)
```python
from collections import deque, defaultdict
def can_finish(n, prereq):
    adj = defaultdict(list); indeg = [0]*n
    for a, b in prereq: adj[b].append(a); indeg[a] += 1
    q = deque(i for i in range(n) if indeg[i] == 0); done = 0
    while q:
        u = q.popleft(); done += 1
        for v in adj[u]:
            indeg[v] -= 1
            if indeg[v] == 0: q.append(v)
    return done == n
```

## 40. Clone Graph, Network Delay Time, Redundant Connection
```python
def clone_graph(node):
    if not node: return None
    m = {}
    def go(n):
        if n in m: return m[n]
        c = m[n] = Node(n.val)
        c.neighbors = [go(x) for x in n.neighbors]; return c
    return go(node)

import heapq
def network_delay(times, n, k):
    adj = defaultdict(list)
    for u, v, w in times: adj[u].append((v, w))
    dist = {}; h = [(0, k)]
    while h:
        d, u = heapq.heappop(h)
        if u in dist: continue
        dist[u] = d
        for v, w in adj[u]:
            if v not in dist: heapq.heappush(h, (d+w, v))
    return max(dist.values()) if len(dist) == n else -1

def redundant_connection(edges):
    p = list(range(len(edges)+1))
    def find(x):
        while p[x] != x: p[x] = p[p[x]]; x = p[x]
        return x
    for a, b in edges:
        ra, rb = find(a), find(b)
        if ra == rb: return [a, b]
        p[ra] = rb
```
