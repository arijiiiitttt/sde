# DSA - Interview Questions & Answers

**Q1. Array vs linked list?**
Array: contiguous memory, O(1) random access, cache-friendly, O(n) insert/delete in middle. Linked list: non-contiguous, O(1) insert/delete given node, O(n) access, extra pointer memory, poor cache locality.

**Q2. How does a HashMap work internally? What happens on collision?**
Key -> hash -> index = hash % capacity. Collisions handled by chaining (linked list/tree per bucket; Java converts long chains to red-black trees at 8) or open addressing (linear/quadratic probing, double hashing). On exceeding load factor (0.75) it resizes (rehash) -> O(n) occasionally, amortized O(1).

**Q3. Stack vs Queue? Real uses?**
Stack LIFO (call stack, undo, expression eval, DFS). Queue FIFO (BFS, task scheduling, buffering, message queues).

**Q4. Time complexity of building a heap?**
O(n) via bottom-up heapify (not O(n log n)), because most nodes are near leaves and sift-down cost is small.

**Q5. BFS vs DFS - when to use which?**
BFS: shortest path in unweighted graph, level order; uses O(width) memory. DFS: path existence, cycle detection, topological sort, backtracking; O(depth) memory. 

**Q6. How do you detect a cycle in a linked list/directed graph/undirected graph?**
LL: Floyd tortoise-hare. Directed graph: DFS with recursion-stack (gray) set, or Kahn's algorithm (if processed < V -> cycle). Undirected: DFS tracking parent, or DSU (edge connects nodes already in same set).

**Q7. Dijkstra vs Bellman-Ford vs BFS?**
BFS: unweighted. Dijkstra: non-negative weights, greedy w/ min-heap. Bellman-Ford: handles negative edges, detects negative cycles, slower O(VE). 0-1 BFS: weights 0/1 using deque.

**Q8. Quick sort vs merge sort?**
Quick: in-place, avg O(n log n), worst O(n^2) (bad pivot), unstable, great cache behaviour. Merge: guaranteed O(n log n), stable, O(n) extra space, good for linked lists/external sorting. Use random pivot / median-of-three to avoid worst case.

**Q9. What is memoization vs tabulation?**
Memo: top-down recursion caching results; computes only needed states; recursion overhead. Tabulation: bottom-up iterative fill; no recursion limit; easier space optimization.

**Q10. When does greedy work vs DP?**
Greedy needs "greedy choice property" + "optimal substructure" (provable via exchange argument). Coin change with arbitrary coins fails greedy (coins {1,3,4}, amount 6: greedy 4+1+1=3 coins; optimal 3+3=2) -> DP.

**Q11. Explain two pointers and sliding window.**
Two pointers: two indices moving toward each other or in the same direction to avoid O(n^2) nested loop (needs sorted order or structure). Sliding window: maintain a contiguous range with running state; expand right, shrink left while invalid -> O(n).

**Q12. How to find kth largest element?**
Sort O(n log n); min-heap of size k O(n log k); quickselect avg O(n), worst O(n^2).

**Q13. Design an LRU cache.**
HashMap key->node + doubly linked list (most recent at head). get: move to head. put: insert at head; if over capacity evict tail. Both O(1). (Python: OrderedDict.)

**Q14. What is a balanced BST and why needed?**
Keeps height O(log n) so operations stay O(log n). AVL (strict, rotations on insert/delete), Red-Black (looser; used in Java TreeMap, C++ map).

**Q15. B-tree/B+ tree vs BST - why DBs use B+ trees?**
High fan-out reduces disk reads (height 3-4 for millions of rows); B+ tree stores data only in leaves linked together -> efficient range scans.

**Q16. What is a trie? When is it better than hash map?**
Prefix tree. Better for prefix queries, autocomplete, lexicographic ordering. Costs more memory.

**Q17. Explain Union-Find optimizations.**
Path compression (flatten during find) + union by rank/size -> near O(1) amortized (inverse Ackermann).

**Q18. How do you detect if a number is a power of 2?**
`n > 0 and (n & (n-1)) == 0`.

**Q19. Difference between recursion and iteration? Tail recursion?**
Recursion uses call stack (risk of stack overflow, O(depth) space); iteration uses loops. Tail recursion = last operation is recursive call; compilers may optimize into loop (Python/Java generally don't).

**Q20. Amortized analysis - example?**
Dynamic array append: occasional O(n) resize but averaged over n inserts = O(1) each.

**Q21. In-place vs out-of-place algorithms?**
In-place uses O(1) extra space (excluding input), e.g., reverse array with swaps, quicksort partition.

**Q22. How to sort 1 million integers in a 1 GB file with 100 MB RAM?**
External merge sort: sort chunks that fit memory, write runs to disk, k-way merge using heap.

**Q23. Detect palindrome / reverse a string / check anagram?** 
Two pointers for palindrome; counter arrays/hashmap or sorting for anagram (O(n) with 26-array).

**Q24. Find the missing number / single number / duplicates?**
Missing: sum formula or XOR with indices. Single number: XOR all. Duplicate in [1..n]: Floyd cycle on index mapping, or use marking by negating.

**Q25. What is topological sort? Applications?**
Linear ordering of DAG vertices such that u precedes v for edge u->v. Build systems, course scheduling, dependency resolution.

**Q26. What is the difference between DFS recursion limit issues and how to handle?**
Deep recursion (1e5) crashes in Python (default ~1000). Use iterative stack or `sys.setrecursionlimit` cautiously.

**Q27. Binary search on a rotated array - explain.**
Compare `a[mid]` with `a[lo]`: if left half sorted and target in [a[lo], a[mid]) go left, else right; symmetric otherwise.

**Q28. Space-optimize DP?**
If dp[i] depends only on dp[i-1], keep two variables/rows. For 0/1 knapsack, 1D array iterating capacity downward.

**Q29. How do you approach an unseen problem?**
Use the framework: clarify -> brute force -> pattern match -> optimize -> dry run -> code -> test -> complexity.

**Q30. Stable sort - why does it matter?**
Preserves relative order of equal keys; essential when sorting by multiple keys (sort by name then by age).
