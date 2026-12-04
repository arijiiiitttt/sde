# Solved DSA Problems (Python) - Part 1: Arrays, Hashing, Two Pointers, Window, Binary Search

Format: **Pattern -> idea -> code -> complexity.** Type these yourself; don't just read.

## 1. Two Sum (hash map)
Idea: for each x look up `target-x` among seen values.
```python
def two_sum(nums, target):
    seen = {}
    for i, x in enumerate(nums):
        if target - x in seen: return [seen[target - x], i]
        seen[x] = i
```
O(n) time, O(n) space.

## 2. Group Anagrams
Key = sorted word or 26-count tuple.
```python
from collections import defaultdict
def group_anagrams(words):
    g = defaultdict(list)
    for w in words:
        cnt = [0]*26
        for c in w: cnt[ord(c)-97] += 1
        g[tuple(cnt)].append(w)
    return list(g.values())
```
O(n*L).

## 3. Top K Frequent Elements (bucket sort)
```python
def top_k(nums, k):
    freq = {}
    for x in nums: freq[x] = freq.get(x, 0) + 1
    buckets = [[] for _ in range(len(nums)+1)]
    for x, c in freq.items(): buckets[c].append(x)
    res = []
    for c in range(len(buckets)-1, 0, -1):
        for x in buckets[c]:
            res.append(x)
            if len(res) == k: return res
```
O(n). (Heap alternative: `heapq.nlargest(k, freq, key=freq.get)` O(n log k).)

## 4. Product of Array Except Self (no division)
```python
def product_except_self(a):
    n = len(a); res = [1]*n
    left = 1
    for i in range(n): res[i] = left; left *= a[i]
    right = 1
    for i in range(n-1, -1, -1): res[i] *= right; right *= a[i]
    return res
```
O(n) time, O(1) extra.

## 5. Longest Consecutive Sequence
```python
def longest_consecutive(nums):
    s = set(nums); best = 0
    for x in s:
        if x-1 not in s:            # start of a run
            y = x
            while y+1 in s: y += 1
            best = max(best, y-x+1)
    return best
```
O(n).

## 6. Subarray Sum Equals K (prefix + hashmap)
```python
def subarray_sum(nums, k):
    cnt = {0: 1}; pre = 0; ans = 0
    for x in nums:
        pre += x
        ans += cnt.get(pre - k, 0)
        cnt[pre] = cnt.get(pre, 0) + 1
    return ans
```

## 7. Maximum Subarray (Kadane)
```python
def max_subarray(a):
    cur = best = a[0]
    for x in a[1:]:
        cur = max(x, cur + x); best = max(best, cur)
    return best
```

## 8. 3Sum (sort + two pointers)
```python
def three_sum(a):
    a.sort(); res = []
    for i in range(len(a)-2):
        if i and a[i] == a[i-1]: continue
        l, r = i+1, len(a)-1
        while l < r:
            s = a[i] + a[l] + a[r]
            if s < 0: l += 1
            elif s > 0: r -= 1
            else:
                res.append([a[i], a[l], a[r]]); l += 1
                while l < r and a[l] == a[l-1]: l += 1
    return res
```
O(n^2).

## 9. Container With Most Water
```python
def max_area(h):
    l, r, best = 0, len(h)-1, 0
    while l < r:
        best = max(best, min(h[l], h[r]) * (r-l))
        if h[l] < h[r]: l += 1
        else: r -= 1
    return best
```
Move the shorter wall - the only way area can grow.

## 10. Trapping Rain Water
```python
def trap(h):
    l, r = 0, len(h)-1; lm = rm = water = 0
    while l < r:
        if h[l] < h[r]:
            lm = max(lm, h[l]); water += lm - h[l]; l += 1
        else:
            rm = max(rm, h[r]); water += rm - h[r]; r -= 1
    return water
```

## 11. Sort Colors (Dutch national flag)
```python
def sort_colors(a):
    lo, mid, hi = 0, 0, len(a)-1
    while mid <= hi:
        if a[mid] == 0: a[lo], a[mid] = a[mid], a[lo]; lo += 1; mid += 1
        elif a[mid] == 1: mid += 1
        else: a[mid], a[hi] = a[hi], a[mid]; hi -= 1
```

## 12. Best Time to Buy and Sell Stock
```python
def max_profit(p):
    lo, best = float('inf'), 0
    for x in p: lo = min(lo, x); best = max(best, x - lo)
    return best
```

## 13. Longest Substring Without Repeating Characters
```python
def length_of_longest(s):
    last = {}; l = best = 0
    for r, c in enumerate(s):
        if c in last and last[c] >= l: l = last[c] + 1
        last[c] = r; best = max(best, r - l + 1)
    return best
```

## 14. Minimum Window Substring
```python
from collections import Counter
def min_window(s, t):
    need = Counter(t); missing = len(t); l = 0; best = (float('inf'), 0, 0)
    for r, c in enumerate(s):
        if need[c] > 0: missing -= 1
        need[c] -= 1
        while missing == 0:
            if r-l+1 < best[0]: best = (r-l+1, l, r+1)
            need[s[l]] += 1
            if need[s[l]] > 0: missing += 1
            l += 1
    return s[best[1]:best[2]] if best[0] != float('inf') else ""
```

## 15. Sliding Window Maximum (monotonic deque)
```python
from collections import deque
def max_sliding(a, k):
    dq, res = deque(), []          # stores indices, values decreasing
    for i, x in enumerate(a):
        while dq and a[dq[-1]] <= x: dq.pop()
        dq.append(i)
        if dq[0] <= i-k: dq.popleft()
        if i >= k-1: res.append(a[dq[0]])
    return res
```

## 16. Binary Search + Search in Rotated Sorted Array
```python
def search_rotated(a, t):
    lo, hi = 0, len(a)-1
    while lo <= hi:
        m = (lo+hi)//2
        if a[m] == t: return m
        if a[lo] <= a[m]:                      # left sorted
            if a[lo] <= t < a[m]: hi = m-1
            else: lo = m+1
        else:                                  # right sorted
            if a[m] < t <= a[hi]: lo = m+1
            else: hi = m-1
    return -1
```

## 17. Koko Eating Bananas (binary search on answer)
```python
import math
def min_eating_speed(piles, h):
    lo, hi = 1, max(piles)
    while lo < hi:
        m = (lo+hi)//2
        if sum(math.ceil(p/m) for p in piles) <= h: hi = m
        else: lo = m+1
    return lo
```

## 18. Median of Two Sorted Arrays (O(log min(m,n)))
```python
def find_median(A, B):
    if len(A) > len(B): A, B = B, A
    m, n = len(A), len(B); lo, hi = 0, m
    while lo <= hi:
        i = (lo+hi)//2; j = (m+n+1)//2 - i
        Al = A[i-1] if i else float('-inf'); Ar = A[i] if i < m else float('inf')
        Bl = B[j-1] if j else float('-inf'); Br = B[j] if j < n else float('inf')
        if Al <= Br and Bl <= Ar:
            if (m+n) % 2: return max(Al, Bl)
            return (max(Al, Bl) + min(Ar, Br)) / 2
        if Al > Br: hi = i-1
        else: lo = i+1
```

## 19. Rotate Image (in place) & Spiral Matrix
```python
def rotate(m):
    m.reverse()
    for i in range(len(m)):
        for j in range(i): m[i][j], m[j][i] = m[j][i], m[i][j]

def spiral(m):
    res = []
    while m:
        res += m.pop(0)
        m = list(zip(*m))[::-1]
    return res
```

## 20. Merge Intervals
```python
def merge(iv):
    iv.sort(); out = [iv[0]]
    for s, e in iv[1:]:
        if s <= out[-1][1]: out[-1][1] = max(out[-1][1], e)
        else: out.append([s, e])
    return out
```
