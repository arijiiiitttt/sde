# DSA at a glance

## Pattern -> trigger words
| Trigger in problem | Pattern | Complexity |
|---|---|---|
| sorted array, pair/triplet sum | two pointers | O(n) |
| contiguous subarray/substring, longest/shortest with condition | sliding window | O(n) |
| subarray sum equals k, range sums | prefix sum + hashmap | O(n) |
| sorted / monotonic answer, "minimum x such that" | binary search (on answer) | O(log n) |
| next greater / smaller, histogram | monotonic stack | O(n) |
| top-k, kth largest, median stream | heap | O(n log k) |
| shortest path unweighted / levels | BFS | O(V+E) |
| connectivity, islands, cycle, topo order | DFS / union-find / Kahn | O(V+E) |
| weighted shortest path | Dijkstra (heap) | O((V+E) log V) |
| all subsets/permutations/combinations | backtracking | O(2^n) / O(n!) |
| count ways / min cost / optimal substructure + overlapping | DP | state count x transition |
| intervals | sort + merge / greedy by end | O(n log n) |
| prefix search | trie | O(L) |
| unique/single element, bits | XOR / bit tricks | O(n) |
| linked list cycle / middle | fast-slow pointers | O(n) |

## Complexities
Sort O(n log n); hash O(1) avg; heap push/pop O(log n), build O(n); BST balanced O(log n); BFS/DFS O(V+E); binary search O(log n); quickselect avg O(n).
Quick sort worst O(n^2); merge sort O(n) space and stable; DP table size = states.

## Templates (recall)
- Binary search `lo<=hi, mid=lo+(hi-lo)//2`. - Sliding window: expand r, shrink l while invalid. - BFS: queue + visited. - DFS: recursion/stack + visited. - Backtrack: choose, explore, un-choose. - DP: state, transition, base, order. - Dijkstra: heap of (dist,node), skip stale. - DSU: find with compression + union by rank.

## Top mistakes
Off-by-one in binary search; forgetting visited set (infinite loop); mutating list while iterating; not handling empty/single input; integer overflow; recursion depth; using `NOT IN`-like logic on wrong sets; forgetting to copy path in backtracking (`path[:]`).

## Say this in the interview
"Brute force is O(n^2); we can optimize using a hash map to O(n) time at O(n) space. Let me dry-run on an example, then code, then test edge cases: empty, one element, duplicates, negatives."
