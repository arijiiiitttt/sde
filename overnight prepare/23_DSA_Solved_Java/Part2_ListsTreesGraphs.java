import java.util.*;

/** Java solutions - Part 2: linked list, stack, tree, heap, graph.
 *  Run: java -ea Part2_ListsTreesGraphs.java */
public class Part2_ListsTreesGraphs {

    static class ListNode { int val; ListNode next; ListNode(int v) { val = v; } ListNode(int v, ListNode n) { val = v; next = n; } }
    static class TreeNode { int val; TreeNode left, right; TreeNode(int v) { val = v; } }

    static ListNode build(int... a) { ListNode d = new ListNode(0), t = d; for (int x : a) { t.next = new ListNode(x); t = t.next; } return d.next; }
    static List<Integer> toList(ListNode h) { List<Integer> r = new ArrayList<>(); for (; h != null; h = h.next) r.add(h.val); return r; }

    // 21. Reverse Linked List
    static ListNode reverse(ListNode head) {
        ListNode prev = null;
        while (head != null) { ListNode nx = head.next; head.next = prev; prev = head; head = nx; }
        return prev;
    }
    // 22. Merge Two Sorted Lists
    static ListNode mergeTwo(ListNode a, ListNode b) {
        ListNode d = new ListNode(0), t = d;
        while (a != null && b != null) {
            if (a.val <= b.val) { t.next = a; a = a.next; } else { t.next = b; b = b.next; }
            t = t.next;
        }
        t.next = a != null ? a : b;
        return d.next;
    }
    // 23. Cycle detection (start node)
    static ListNode detectCycle(ListNode head) {
        ListNode s = head, f = head;
        while (f != null && f.next != null) {
            s = s.next; f = f.next.next;
            if (s == f) { s = head; while (s != f) { s = s.next; f = f.next; } return s; }
        }
        return null;
    }
    // 24. Remove Nth from end
    static ListNode removeNth(ListNode head, int n) {
        ListNode d = new ListNode(0, head), fast = d, slow = d;
        for (int i = 0; i <= n; i++) fast = fast.next;
        while (fast != null) { fast = fast.next; slow = slow.next; }
        slow.next = slow.next.next;
        return d.next;
    }
    // Reorder list, middle, palindrome list
    static ListNode middle(ListNode h) { ListNode s = h, f = h; while (f != null && f.next != null) { s = s.next; f = f.next.next; } return s; }
    static boolean isPalindromeList(ListNode h) {
        ListNode mid = middle(h), second = reverse(mid);
        for (ListNode p = h, q = second; q != null; p = p.next, q = q.next) if (p.val != q.val) return false;
        return true;
    }
    // Add Two Numbers
    static ListNode addTwo(ListNode a, ListNode b) {
        ListNode d = new ListNode(0), t = d; int carry = 0;
        while (a != null || b != null || carry > 0) {
            int s = carry + (a != null ? a.val : 0) + (b != null ? b.val : 0);
            t.next = new ListNode(s % 10); carry = s / 10; t = t.next;
            if (a != null) a = a.next; if (b != null) b = b.next;
        }
        return d.next;
    }

    // 25. LRU Cache - LinkedHashMap version AND manual DLL version
    static class LRUCache extends LinkedHashMap<Integer, Integer> {
        private final int cap;
        LRUCache(int cap) { super(16, 0.75f, true); this.cap = cap; }
        public int getOrDefaultKey(int k) { return getOrDefault(k, -1); }
        @Override protected boolean removeEldestEntry(Map.Entry<Integer, Integer> e) { return size() > cap; }
    }
    static class LRUManual {
        class Node { int k, v; Node prev, next; Node(int k, int v) { this.k = k; this.v = v; } }
        Map<Integer, Node> map = new HashMap<>(); Node head = new Node(0, 0), tail = new Node(0, 0); int cap;
        LRUManual(int cap) { this.cap = cap; head.next = tail; tail.prev = head; }
        void remove(Node n) { n.prev.next = n.next; n.next.prev = n.prev; }
        void addFront(Node n) { n.next = head.next; n.prev = head; head.next.prev = n; head.next = n; }
        int get(int k) { Node n = map.get(k); if (n == null) return -1; remove(n); addFront(n); return n.v; }
        void put(int k, int v) {
            Node n = map.get(k);
            if (n != null) remove(n);
            n = new Node(k, v); map.put(k, n); addFront(n);
            if (map.size() > cap) { Node lru = tail.prev; remove(lru); map.remove(lru.k); }
        }
    }

    // 26. Merge K Sorted Lists - min-heap
    static ListNode mergeK(ListNode[] lists) {
        PriorityQueue<ListNode> pq = new PriorityQueue<>((x, y) -> Integer.compare(x.val, y.val));
        for (ListNode l : lists) if (l != null) pq.add(l);
        ListNode d = new ListNode(0), t = d;
        while (!pq.isEmpty()) { ListNode n = pq.poll(); t.next = n; t = n; if (n.next != null) pq.add(n.next); }
        return d.next;
    }

    // 27. Valid Parentheses, Min Stack
    static boolean validParentheses(String s) {
        Deque<Character> st = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (c == '(' || c == '[' || c == '{') st.push(c);
            else {
                if (st.isEmpty()) return false;
                char o = st.pop();
                if ((c == ')' && o != '(') || (c == ']' && o != '[') || (c == '}' && o != '{')) return false;
            }
        }
        return st.isEmpty();
    }
    static class MinStack {
        Deque<int[]> st = new ArrayDeque<>();
        void push(int x) { st.push(new int[]{x, st.isEmpty() ? x : Math.min(x, st.peek()[1])}); }
        void pop() { st.pop(); }
        int top() { return st.peek()[0]; }
        int getMin() { return st.peek()[1]; }
    }
    // 28. Daily Temperatures
    static int[] dailyTemperatures(int[] t) {
        int[] res = new int[t.length]; Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < t.length; i++) {
            while (!st.isEmpty() && t[st.peek()] < t[i]) { int j = st.pop(); res[j] = i - j; }
            st.push(i);
        }
        return res;
    }
    // 29. Largest Rectangle in Histogram
    static int largestRectangle(int[] h) {
        Deque<Integer> st = new ArrayDeque<>(); int best = 0;
        for (int i = 0; i <= h.length; i++) {
            int cur = i == h.length ? 0 : h[i];
            while (!st.isEmpty() && h[st.peek()] > cur) {
                int height = h[st.pop()];
                int width = st.isEmpty() ? i : i - st.peek() - 1;
                best = Math.max(best, height * width);
            }
            st.push(i);
        }
        return best;
    }
    // Evaluate RPN
    static int evalRPN(String[] tokens) {
        Deque<Integer> st = new ArrayDeque<>();
        for (String t : tokens) {
            switch (t) {
                case "+" -> st.push(st.pop() + st.pop());
                case "-" -> { int b = st.pop(), a = st.pop(); st.push(a - b); }
                case "*" -> st.push(st.pop() * st.pop());
                case "/" -> { int b = st.pop(), a = st.pop(); st.push(a / b); }
                default -> st.push(Integer.parseInt(t));
            }
        }
        return st.pop();
    }

    // 30. Tree basics
    static int maxDepth(TreeNode r) { return r == null ? 0 : 1 + Math.max(maxDepth(r.left), maxDepth(r.right)); }
    static TreeNode invert(TreeNode r) { if (r != null) { TreeNode t = r.left; r.left = invert(r.right); r.right = invert(t); } return r; }
    static int diameterBest;
    static int diameter(TreeNode root) { diameterBest = 0; dh(root); return diameterBest; }
    static int dh(TreeNode n) { if (n == null) return 0; int l = dh(n.left), r = dh(n.right); diameterBest = Math.max(diameterBest, l + r); return 1 + Math.max(l, r); }
    static boolean isBalanced(TreeNode r) { return height(r) != -1; }
    static int height(TreeNode n) {
        if (n == null) return 0;
        int l = height(n.left), r = height(n.right);
        if (l == -1 || r == -1 || Math.abs(l - r) > 1) return -1;
        return 1 + Math.max(l, r);
    }
    static boolean sameTree(TreeNode a, TreeNode b) { if (a == null || b == null) return a == b; return a.val == b.val && sameTree(a.left, b.left) && sameTree(a.right, b.right); }

    // 31. Level order & right side view
    static List<List<Integer>> levelOrder(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>(); if (root == null) return res;
        Queue<TreeNode> q = new LinkedList<>(); q.add(root);
        while (!q.isEmpty()) {
            int sz = q.size(); List<Integer> lvl = new ArrayList<>();
            for (int i = 0; i < sz; i++) { TreeNode n = q.poll(); lvl.add(n.val); if (n.left != null) q.add(n.left); if (n.right != null) q.add(n.right); }
            res.add(lvl);
        }
        return res;
    }
    static List<Integer> rightSideView(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        for (List<Integer> l : levelOrder(root)) res.add(l.get(l.size() - 1));
        return res;
    }
    // Traversals: iterative inorder
    static List<Integer> inorder(TreeNode root) {
        List<Integer> res = new ArrayList<>(); Deque<TreeNode> st = new ArrayDeque<>(); TreeNode cur = root;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) { st.push(cur); cur = cur.left; }
            cur = st.pop(); res.add(cur.val); cur = cur.right;
        }
        return res;
    }

    // 32. Validate BST, Kth smallest
    static boolean isBST(TreeNode n, long lo, long hi) {
        if (n == null) return true;
        return n.val > lo && n.val < hi && isBST(n.left, lo, n.val) && isBST(n.right, n.val, hi);
    }
    static int kthSmallest(TreeNode root, int k) {
        Deque<TreeNode> st = new ArrayDeque<>(); TreeNode cur = root;
        while (true) {
            while (cur != null) { st.push(cur); cur = cur.left; }
            cur = st.pop();
            if (--k == 0) return cur.val;
            cur = cur.right;
        }
    }
    // 33. LCA
    static TreeNode lca(TreeNode root, TreeNode p, TreeNode q) {
        if (root == null || root == p || root == q) return root;
        TreeNode l = lca(root.left, p, q), r = lca(root.right, p, q);
        return l != null && r != null ? root : (l != null ? l : r);
    }
    // 34. Build tree from preorder + inorder
    static int pi;
    static TreeNode buildTree(int[] pre, int[] in) {
        Map<Integer, Integer> pos = new HashMap<>();
        for (int i = 0; i < in.length; i++) pos.put(in[i], i);
        pi = 0; return bt(pre, pos, 0, in.length - 1);
    }
    static TreeNode bt(int[] pre, Map<Integer, Integer> pos, int lo, int hi) {
        if (lo > hi) return null;
        TreeNode n = new TreeNode(pre[pi++]); int m = pos.get(n.val);
        n.left = bt(pre, pos, lo, m - 1); n.right = bt(pre, pos, m + 1, hi);
        return n;
    }
    // 35. Max path sum
    static int bestPath;
    static int maxPathSum(TreeNode root) { bestPath = Integer.MIN_VALUE; gain(root); return bestPath; }
    static int gain(TreeNode n) {
        if (n == null) return 0;
        int l = Math.max(gain(n.left), 0), r = Math.max(gain(n.right), 0);
        bestPath = Math.max(bestPath, n.val + l + r);
        return n.val + Math.max(l, r);
    }
    // 36. Serialize / Deserialize
    static String serialize(TreeNode r) { StringBuilder sb = new StringBuilder(); ser(r, sb); return sb.toString(); }
    static void ser(TreeNode n, StringBuilder sb) { if (n == null) { sb.append("#,"); return; } sb.append(n.val).append(','); ser(n.left, sb); ser(n.right, sb); }
    static TreeNode deserialize(String s) { return des(new LinkedList<>(Arrays.asList(s.split(",")))); }
    static TreeNode des(Queue<String> q) { String v = q.poll(); if (v.equals("#")) return null; TreeNode n = new TreeNode(Integer.parseInt(v)); n.left = des(q); n.right = des(q); return n; }

    // 37. Kth largest, Median finder
    static int kthLargest(int[] nums, int k) {
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int x : nums) { pq.add(x); if (pq.size() > k) pq.poll(); }
        return pq.peek();
    }
    static class MedianFinder {
        PriorityQueue<Integer> lo = new PriorityQueue<>(Collections.reverseOrder()), hi = new PriorityQueue<>();
        void add(int x) { lo.add(x); hi.add(lo.poll()); if (hi.size() > lo.size()) lo.add(hi.poll()); }
        double median() { return lo.size() > hi.size() ? lo.peek() : (lo.peek() + hi.peek()) / 2.0; }
    }
    static int[][] kClosest(int[][] pts, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> (b[0]*b[0] + b[1]*b[1]) - (a[0]*a[0] + a[1]*a[1]));
        for (int[] p : pts) { pq.add(p); if (pq.size() > k) pq.poll(); }
        return pq.toArray(new int[0][]);
    }

    // 38. Number of Islands (DFS) & Rotting Oranges (BFS)
    static int numIslands(char[][] g) {
        int cnt = 0;
        for (int i = 0; i < g.length; i++) for (int j = 0; j < g[0].length; j++) if (g[i][j] == '1') { sink(g, i, j); cnt++; }
        return cnt;
    }
    static void sink(char[][] g, int r, int c) {
        if (r < 0 || c < 0 || r >= g.length || c >= g[0].length || g[r][c] != '1') return;
        g[r][c] = '0'; sink(g, r + 1, c); sink(g, r - 1, c); sink(g, r, c + 1); sink(g, r, c - 1);
    }
    static int orangesRotting(int[][] g) {
        int R = g.length, C = g[0].length, fresh = 0, t = 0; Queue<int[]> q = new LinkedList<>();
        for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) { if (g[i][j] == 2) q.add(new int[]{i, j}); else if (g[i][j] == 1) fresh++; }
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!q.isEmpty() && fresh > 0) {
            for (int s = q.size(); s > 0; s--) {
                int[] c = q.poll();
                for (int[] d : dirs) {
                    int nr = c[0] + d[0], nc = c[1] + d[1];
                    if (nr >= 0 && nc >= 0 && nr < R && nc < C && g[nr][nc] == 1) { g[nr][nc] = 2; fresh--; q.add(new int[]{nr, nc}); }
                }
            }
            t++;
        }
        return fresh == 0 ? t : -1;
    }
    // 39. Course Schedule (Kahn)
    static boolean canFinish(int n, int[][] pre) {
        List<List<Integer>> adj = new ArrayList<>(); int[] indeg = new int[n];
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] p : pre) { adj.get(p[1]).add(p[0]); indeg[p[0]]++; }
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) q.add(i);
        int done = 0;
        while (!q.isEmpty()) { int u = q.poll(); done++; for (int v : adj.get(u)) if (--indeg[v] == 0) q.add(v); }
        return done == n;
    }
    // 40. Dijkstra (Network Delay Time), Union-Find (Redundant Connection)
    static int networkDelay(int[][] times, int n, int k) {
        List<int[]>[] adj = new List[n + 1];
        for (int i = 0; i <= n; i++) adj[i] = new ArrayList<>();
        for (int[] t : times) adj[t[0]].add(new int[]{t[1], t[2]});
        int[] dist = new int[n + 1]; Arrays.fill(dist, Integer.MAX_VALUE); dist[k] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[1] - b[1]); pq.add(new int[]{k, 0});
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            if (cur[1] > dist[cur[0]]) continue;
            for (int[] e : adj[cur[0]]) if (dist[cur[0]] + e[1] < dist[e[0]]) { dist[e[0]] = dist[cur[0]] + e[1]; pq.add(new int[]{e[0], dist[e[0]]}); }
        }
        int max = 0;
        for (int i = 1; i <= n; i++) { if (dist[i] == Integer.MAX_VALUE) return -1; max = Math.max(max, dist[i]); }
        return max;
    }
    static class DSU {
        int[] p, r;
        DSU(int n) { p = new int[n]; r = new int[n]; for (int i = 0; i < n; i++) p[i] = i; }
        int find(int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }
        boolean union(int a, int b) {
            a = find(a); b = find(b); if (a == b) return false;
            if (r[a] < r[b]) { int t = a; a = b; b = t; }
            p[b] = a; if (r[a] == r[b]) r[a]++; return true;
        }
    }
    static int[] redundantConnection(int[][] edges) {
        DSU d = new DSU(edges.length + 1);
        for (int[] e : edges) if (!d.union(e[0], e[1])) return e;
        return new int[0];
    }
    // Word Ladder (BFS)
    static int ladderLength(String begin, String end, List<String> words) {
        Set<String> dict = new HashSet<>(words); if (!dict.contains(end)) return 0;
        Queue<String> q = new LinkedList<>(); q.add(begin); int steps = 1;
        while (!q.isEmpty()) {
            for (int s = q.size(); s > 0; s--) {
                String w = q.poll(); if (w.equals(end)) return steps;
                char[] cs = w.toCharArray();
                for (int i = 0; i < cs.length; i++) {
                    char o = cs[i];
                    for (char c = 'a'; c <= 'z'; c++) {
                        cs[i] = c; String nw = new String(cs);
                        if (dict.remove(nw)) q.add(nw);
                    }
                    cs[i] = o;
                }
            }
            steps++;
        }
        return 0;
    }

    static TreeNode t(int v, TreeNode l, TreeNode r) { TreeNode n = new TreeNode(v); n.left = l; n.right = r; return n; }

    public static void main(String[] args) {
        assert toList(reverse(build(1, 2, 3))).equals(List.of(3, 2, 1));
        assert toList(mergeTwo(build(1, 3, 5), build(2, 4))).equals(List.of(1, 2, 3, 4, 5));
        ListNode c = build(1, 2, 3, 4); c.next.next.next.next = c.next;
        assert detectCycle(c).val == 2;
        assert toList(removeNth(build(1, 2, 3, 4, 5), 2)).equals(List.of(1, 2, 3, 5));
        assert isPalindromeList(build(1, 2, 2, 1)) && !isPalindromeList(build(1, 2, 3));
        assert toList(addTwo(build(2, 4, 3), build(5, 6, 4))).equals(List.of(7, 0, 8));
        LRUCache lc = new LRUCache(2); lc.put(1, 1); lc.put(2, 2); lc.get(1); lc.put(3, 3);
        assert lc.getOrDefaultKey(2) == -1 && lc.getOrDefaultKey(1) == 1;
        LRUManual lm = new LRUManual(2); lm.put(1, 1); lm.put(2, 2); lm.get(1); lm.put(3, 3);
        assert lm.get(2) == -1 && lm.get(1) == 1 && lm.get(3) == 3;
        assert toList(mergeK(new ListNode[]{build(1, 4), build(1, 3), build(2, 6)})).equals(List.of(1, 1, 2, 3, 4, 6));
        assert validParentheses("{[()]}") && !validParentheses("(]");
        MinStack ms = new MinStack(); ms.push(3); ms.push(1); ms.push(2); assert ms.getMin() == 1; ms.pop(); ms.pop(); assert ms.getMin() == 3;
        assert Arrays.equals(dailyTemperatures(new int[]{73, 74, 75, 71, 69, 72, 76, 73}), new int[]{1, 1, 4, 2, 1, 1, 0, 0});
        assert largestRectangle(new int[]{2, 1, 5, 6, 2, 3}) == 10;
        assert evalRPN(new String[]{"2", "1", "+", "3", "*"}) == 9;
        TreeNode root = t(3, t(9, null, null), t(20, t(15, null, null), t(7, null, null)));
        assert maxDepth(root) == 3 && diameter(root) == 3 && isBalanced(root);
        assert levelOrder(root).equals(List.of(List.of(3), List.of(9, 20), List.of(15, 7)));
        assert rightSideView(root).equals(List.of(3, 20, 7));
        TreeNode bst = t(5, t(3, t(2, null, null), t(4, null, null)), t(6, null, null));
        assert isBST(bst, Long.MIN_VALUE, Long.MAX_VALUE) && kthSmallest(bst, 3) == 4 && inorder(bst).equals(List.of(2, 3, 4, 5, 6));
        assert lca(root, root.left, root.right.left) == root;
        TreeNode b = buildTree(new int[]{3, 9, 20, 15, 7}, new int[]{9, 3, 15, 20, 7});
        assert sameTree(b, root);
        assert maxPathSum(t(-10, t(9, null, null), t(20, t(15, null, null), t(7, null, null)))) == 42;
        assert sameTree(deserialize(serialize(root)), root);
        assert sameTree(invert(invert(buildTree(new int[]{3, 9, 20, 15, 7}, new int[]{9, 3, 15, 20, 7}))), root);
        assert kthLargest(new int[]{3, 2, 1, 5, 6, 4}, 2) == 5;
        MedianFinder mf = new MedianFinder(); mf.add(1); mf.add(2); assert mf.median() == 1.5; mf.add(3); assert mf.median() == 2.0;
        assert kClosest(new int[][]{{1, 3}, {-2, 2}}, 1)[0][0] == -2;
        assert numIslands(new char[][]{"11000".toCharArray(), "11000".toCharArray(), "00100".toCharArray(), "00011".toCharArray()}) == 3;
        assert orangesRotting(new int[][]{{2, 1, 1}, {1, 1, 0}, {0, 1, 1}}) == 4;
        assert canFinish(2, new int[][]{{1, 0}}) && !canFinish(2, new int[][]{{1, 0}, {0, 1}});
        assert networkDelay(new int[][]{{2, 1, 1}, {2, 3, 1}, {3, 4, 1}}, 4, 2) == 2;
        assert Arrays.equals(redundantConnection(new int[][]{{1, 2}, {1, 3}, {2, 3}}), new int[]{2, 3});
        assert ladderLength("hit", "cog", List.of("hot", "dot", "dog", "lot", "log", "cog")) == 5;
        System.out.println("Part2: all tests passed");
    }
}
