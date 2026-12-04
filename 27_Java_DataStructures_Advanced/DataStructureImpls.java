import java.util.*;

/** Implement core data structures yourself (frequent interview asks). Run: java -ea DataStructureImpls.java */
public class DataStructureImpls {

    // ---- MyArrayList (dynamic array, amortized O(1) add) ----
    static class MyArrayList<T> {
        private Object[] a = new Object[4]; private int size;
        void add(T x) { if (size == a.length) a = Arrays.copyOf(a, size * 2); a[size++] = x; }
        @SuppressWarnings("unchecked") T get(int i) { if (i < 0 || i >= size) throw new IndexOutOfBoundsException(); return (T) a[i]; }
        T removeAt(int i) { T old = get(i); System.arraycopy(a, i + 1, a, i, size - i - 1); a[--size] = null; return old; }
        int size() { return size; }
    }

    // ---- MyHashMap (separate chaining, resize at load factor 0.75) ----
    static class MyHashMap<K, V> {
        static class Entry<K, V> { final K k; V v; Entry<K, V> next; Entry(K k, V v, Entry<K, V> n) { this.k = k; this.v = v; next = n; } }
        private Entry<K, V>[] table = newTable(16); private int size;
        @SuppressWarnings("unchecked") private static <K, V> Entry<K, V>[] newTable(int n) { return (Entry<K, V>[]) new Entry[n]; }
        private int idx(Object k, int n) { int h = k == null ? 0 : k.hashCode(); h ^= (h >>> 16); return (n - 1) & h; }
        V get(K k) { for (Entry<K, V> e = table[idx(k, table.length)]; e != null; e = e.next) if (Objects.equals(e.k, k)) return e.v; return null; }
        void put(K k, V v) {
            int i = idx(k, table.length);
            for (Entry<K, V> e = table[i]; e != null; e = e.next) if (Objects.equals(e.k, k)) { e.v = v; return; }
            table[i] = new Entry<>(k, v, table[i]); if (++size > table.length * 0.75) resize();
        }
        V remove(K k) {
            int i = idx(k, table.length); Entry<K, V> prev = null;
            for (Entry<K, V> e = table[i]; e != null; prev = e, e = e.next) if (Objects.equals(e.k, k)) { if (prev == null) table[i] = e.next; else prev.next = e.next; size--; return e.v; }
            return null;
        }
        private void resize() {
            Entry<K, V>[] nt = newTable(table.length * 2);
            for (Entry<K, V> head : table) for (Entry<K, V> e = head; e != null; ) { Entry<K, V> nx = e.next; int i = idx(e.k, nt.length); e.next = nt[i]; nt[i] = e; e = nx; }
            table = nt;
        }
        int size() { return size; }
    }

    // ---- MinHeap (binary heap in array) ----
    static class MinHeap {
        private int[] h = new int[8]; private int n;
        void push(int x) { if (n == h.length) h = Arrays.copyOf(h, n * 2); h[n] = x; up(n++); }
        int pop() { int top = h[0]; h[0] = h[--n]; down(0); return top; }
        int peek() { return h[0]; } boolean isEmpty() { return n == 0; }
        private void up(int i) { while (i > 0 && h[(i - 1) / 2] > h[i]) { swap(i, (i - 1) / 2); i = (i - 1) / 2; } }
        private void down(int i) { while (true) { int l = 2 * i + 1, r = l + 1, m = i; if (l < n && h[l] < h[m]) m = l; if (r < n && h[r] < h[m]) m = r; if (m == i) return; swap(i, m); i = m; } }
        private void swap(int i, int j) { int t = h[i]; h[i] = h[j]; h[j] = t; }
        static int[] heapSort(int[] a) { MinHeap m = new MinHeap(); for (int x : a) m.push(x); int[] r = new int[a.length]; for (int i = 0; i < r.length; i++) r[i] = m.pop(); return r; }
    }

    // ---- BST with insert/search/delete/inorder ----
    static class BST {
        class Node { int v; Node l, r; Node(int v) { this.v = v; } } Node root;
        void insert(int v) { root = ins(root, v); }
        private Node ins(Node n, int v) { if (n == null) return new Node(v); if (v < n.v) n.l = ins(n.l, v); else if (v > n.v) n.r = ins(n.r, v); return n; }
        boolean contains(int v) { Node n = root; while (n != null) { if (v == n.v) return true; n = v < n.v ? n.l : n.r; } return false; }
        void delete(int v) { root = del(root, v); }
        private Node del(Node n, int v) {
            if (n == null) return null;
            if (v < n.v) n.l = del(n.l, v); else if (v > n.v) n.r = del(n.r, v);
            else { if (n.l == null) return n.r; if (n.r == null) return n.l; Node m = n.r; while (m.l != null) m = m.l; n.v = m.v; n.r = del(n.r, m.v); }
            return n;
        }
        List<Integer> inorder() { List<Integer> out = new ArrayList<>(); in(root, out); return out; }
        private void in(Node n, List<Integer> o) { if (n == null) return; in(n.l, o); o.add(n.v); in(n.r, o); }
    }

    // ---- Queue using two stacks, Stack using queues ----
    static class MyQueue { Deque<Integer> in = new ArrayDeque<>(), out = new ArrayDeque<>();
        void push(int x) { in.push(x); } int pop() { move(); return out.pop(); } int peek() { move(); return out.peek(); }
        private void move() { if (out.isEmpty()) while (!in.isEmpty()) out.push(in.pop()); } }

    // ---- LFU Cache O(1) ----
    static class LFUCache {
        final int cap; int minFreq; final Map<Integer, Integer> vals = new HashMap<>(), freq = new HashMap<>(); final Map<Integer, LinkedHashSet<Integer>> byFreq = new HashMap<>();
        LFUCache(int cap) { this.cap = cap; }
        int get(int k) { if (!vals.containsKey(k)) return -1; touch(k); return vals.get(k); }
        void put(int k, int v) {
            if (cap == 0) return;
            if (vals.containsKey(k)) { vals.put(k, v); touch(k); return; }
            if (vals.size() == cap) { int ev = byFreq.get(minFreq).iterator().next(); byFreq.get(minFreq).remove(ev); vals.remove(ev); freq.remove(ev); }
            vals.put(k, v); freq.put(k, 1); byFreq.computeIfAbsent(1, f -> new LinkedHashSet<>()).add(k); minFreq = 1;
        }
        private void touch(int k) {
            int f = freq.get(k); byFreq.get(f).remove(k); if (byFreq.get(f).isEmpty() && minFreq == f) minFreq++;
            freq.put(k, f + 1); byFreq.computeIfAbsent(f + 1, x -> new LinkedHashSet<>()).add(k);
        }
    }

    // ---- Graph with adjacency list: BFS, DFS, cycle detection (directed), topological sort ----
    static class Graph {
        final int n; final List<List<Integer>> adj = new ArrayList<>();
        Graph(int n) { this.n = n; for (int i = 0; i < n; i++) adj.add(new ArrayList<>()); }
        void edge(int u, int v) { adj.get(u).add(v); }
        List<Integer> bfs(int s) { List<Integer> o = new ArrayList<>(); boolean[] seen = new boolean[n]; Deque<Integer> q = new ArrayDeque<>(); q.add(s); seen[s] = true; while (!q.isEmpty()) { int u = q.poll(); o.add(u); for (int v : adj.get(u)) if (!seen[v]) { seen[v] = true; q.add(v); } } return o; }
        boolean hasCycle() { int[] color = new int[n]; for (int i = 0; i < n; i++) if (color[i] == 0 && dfsCycle(i, color)) return true; return false; }
        private boolean dfsCycle(int u, int[] c) { c[u] = 1; for (int v : adj.get(u)) { if (c[v] == 1) return true; if (c[v] == 0 && dfsCycle(v, c)) return true; } c[u] = 2; return false; }
        List<Integer> topo() { boolean[] seen = new boolean[n]; Deque<Integer> st = new ArrayDeque<>(); for (int i = 0; i < n; i++) if (!seen[i]) dfsTopo(i, seen, st); return new ArrayList<>(st); }
        private void dfsTopo(int u, boolean[] seen, Deque<Integer> st) { seen[u] = true; for (int v : adj.get(u)) if (!seen[v]) dfsTopo(v, seen, st); st.push(u); }
    }

    public static void main(String[] args) {
        MyArrayList<Integer> al = new MyArrayList<>(); for (int i = 0; i < 100; i++) al.add(i); assert al.size() == 100 && al.get(99) == 99 && al.removeAt(0) == 0 && al.get(0) == 1;
        MyHashMap<String, Integer> hm = new MyHashMap<>(); for (int i = 0; i < 1000; i++) hm.put("k" + i, i); hm.put("k5", 50);
        assert hm.size() == 1000 && hm.get("k5") == 50 && hm.remove("k7") == 7 && hm.get("k7") == null && hm.size() == 999;
        assert Arrays.equals(MinHeap.heapSort(new int[]{5, 2, 9, 1, 5, 6}), new int[]{1, 2, 5, 5, 6, 9});
        BST t = new BST(); for (int x : new int[]{5, 3, 8, 1, 4, 7, 9}) t.insert(x); t.delete(5); assert t.inorder().equals(List.of(1, 3, 4, 7, 8, 9)) && t.contains(8) && !t.contains(5);
        MyQueue q = new MyQueue(); q.push(1); q.push(2); assert q.pop() == 1 && q.peek() == 2;
        LFUCache lfu = new LFUCache(2); lfu.put(1, 1); lfu.put(2, 2); lfu.get(1); lfu.put(3, 3); assert lfu.get(2) == -1 && lfu.get(1) == 1 && lfu.get(3) == 3;
        Graph g = new Graph(4); g.edge(0, 1); g.edge(0, 2); g.edge(1, 3); g.edge(2, 3); assert g.bfs(0).equals(List.of(0, 1, 2, 3)) && !g.hasCycle() && g.topo().get(0) == 0; g.edge(3, 0); assert g.hasCycle();
        System.out.println("DataStructureImpls OK");
    }
}
