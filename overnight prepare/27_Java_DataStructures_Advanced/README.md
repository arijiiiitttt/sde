# Java Data Structure Implementations + Advanced Algorithms

- `DataStructureImpls.java` - ArrayList, HashMap (chaining + resize), MinHeap + heap sort, BST with delete, queue via two stacks, LFU cache O(1), graph (BFS, cycle, topo sort).
- `AdvancedAlgorithms.java` - Segment tree, Fenwick tree, KMP, Rabin-Karp, Bellman-Ford, Floyd-Warshall, Kruskal, Prim, bitmask-DP TSP, bridges (Tarjan), sparse table RMQ, reservoir sampling, Fisher-Yates, inversion count.

Run: `java -ea DataStructureImpls.java`, `java -ea AdvancedAlgorithms.java`.

## When to use the advanced ones
| Need | Tool |
|---|---|
| Range sum/min with updates | Segment tree / Fenwick |
| Static range min queries | Sparse table |
| Substring search | KMP / Rabin-Karp / Z-function |
| Negative weights / negative cycle | Bellman-Ford |
| All-pairs shortest path (n <= 400) | Floyd-Warshall |
| Minimum spanning tree | Kruskal (edges, DSU) / Prim (dense, heap) |
| Subset DP n <= 20 | Bitmask DP |
| Critical connections in network | Bridges / articulation points |
| Sample uniformly from a stream | Reservoir sampling |
