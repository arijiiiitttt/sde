# DSA Solved in Java (Java 17+; tested on Java 21)

Every file has asserts as self-tests. Run with assertions enabled:

```bash
java -ea Part1_ArraysStringsSearch.java      # single-file source launcher, no javac step
java -ea Part2_ListsTreesGraphs.java
java -ea Part3_DP_Backtracking_Greedy.java
```
Or compile normally: `javac Part1_ArraysStringsSearch.java && java -ea Part1_ArraysStringsSearch`.

| File | Problems (~85 total) |
|---|---|
| `Part1_ArraysStringsSearch.java` | Two Sum, Group Anagrams, Top K Frequent, Product Except Self, Longest Consecutive, Subarray Sum K, Kadane, 3Sum, Container With Most Water, Trapping Rain Water, Dutch Flag, Stock, Longest Substring, Min Window, Sliding Window Max, Rotated Search, Koko, Median of Two Arrays, Rotate Image, Spiral, Merge Intervals, Set Zeroes, Encode/Decode, Palindromes |
| `Part2_ListsTreesGraphs.java` | Reverse/Merge/Cycle/Remove-Nth/Add Two Numbers/Palindrome list, LRU (LinkedHashMap + manual DLL), Merge K lists, Valid Parentheses, Min Stack, Daily Temps, Histogram, RPN, tree depth/invert/diameter/balanced, level order, right view, inorder, Validate BST, Kth smallest, LCA, build tree, max path sum, serialize, kth largest, median finder, K closest, Islands, Rotting Oranges, Course Schedule, Dijkstra, DSU, Word Ladder |
| `Part3_DP_Backtracking_Greedy.java` | Climb stairs, House Robber I/II, Coin Change (min + ways), LIS, Word Break, Decode Ways, grid DP, LCS, Edit Distance, Partition Subset, 0/1 Knapsack, Stock Cooldown, Max Product, LPS, Subsets, Permutations, Combination Sum, Word Search, N-Queens, Letter Combos, Palindrome Partition, Jump Game I/II, Gas Station, Intervals, Meeting Rooms, Task Scheduler, Trie, Bits, Fast power, GCD, Sieve, Merge sort, Quick sort |

## Java tips for DSA rounds
- `int mid = lo + (hi - lo) / 2;` avoids overflow. Use `long` for sums/products when constraints are large.
- `Arrays.sort(int[][], (a, b) -> Integer.compare(a[0], b[0]))` - never `a[0] - b[0]` if values can overflow.
- `PriorityQueue` is a min-heap; max-heap: `new PriorityQueue<>(Collections.reverseOrder())`.
- `ArrayDeque` for stack/queue (not `Stack` / `LinkedList`).
- `Map.merge(k, 1, Integer::sum)`, `computeIfAbsent(k, x -> new ArrayList<>()).add(v)`.
- Strings are immutable: use `StringBuilder` in loops; `char[]` for in-place edits.
- `List<Integer>` removal: `list.remove(Integer.valueOf(x))` vs `list.remove(int index)`.
- `Integer` comparison with `==` is only safe in -128..127: use `.equals`.
- Know `Arrays.fill`, `Arrays.copyOfRange`, `Collections.swap`, `List.of` (immutable), `Arrays.asList` (fixed-size).
