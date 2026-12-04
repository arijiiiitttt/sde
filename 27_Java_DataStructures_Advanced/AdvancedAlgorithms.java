import java.util.*;

/** Advanced algorithms asked at product companies. Run: java -ea AdvancedAlgorithms.java */
public class AdvancedAlgorithms {

    // ---- Segment tree (range sum, point update) O(log n) ----
    static class SegTree {
        final int n; final long[] t;
        SegTree(int[] a) { n = a.length; t = new long[2 * n]; for (int i = 0; i < n; i++) t[n + i] = a[i]; for (int i = n - 1; i > 0; i--) t[i] = t[2 * i] + t[2 * i + 1]; }
        void update(int i, int v) { for (t[i += n] = v; i > 1; i >>= 1) t[i >> 1] = t[i] + t[i ^ 1]; }
        long query(int l, int r) { long s = 0; for (l += n, r += n + 1; l < r; l >>= 1, r >>= 1) { if ((l & 1) == 1) s += t[l++]; if ((r & 1) == 1) s += t[--r]; } return s; }   // inclusive [l, r]
    }
    // ---- Fenwick tree (BIT) ----
    static class Fenwick {
        final long[] bit; Fenwick(int n) { bit = new long[n + 1]; }
        void add(int i, long d) { for (i++; i < bit.length; i += i & -i) bit[i] += d; }
        long prefix(int i) { long s = 0; for (i++; i > 0; i -= i & -i) s += bit[i]; return s; }
    }
    // ---- KMP string matching O(n+m) ----
    static int kmp(String text, String pat) {
        int[] lps = new int[pat.length()];
        for (int i = 1, k = 0; i < pat.length(); i++) { while (k > 0 && pat.charAt(i) != pat.charAt(k)) k = lps[k - 1]; if (pat.charAt(i) == pat.charAt(k)) k++; lps[i] = k; }
        for (int i = 0, k = 0; i < text.length(); i++) { while (k > 0 && text.charAt(i) != pat.charAt(k)) k = lps[k - 1]; if (text.charAt(i) == pat.charAt(k)) k++; if (k == pat.length()) return i - k + 1; }
        return -1;
    }
    // ---- Rabin-Karp ----
    static int rabinKarp(String s, String p) {
        int n = s.length(), m = p.length(); if (m > n) return -1; final long B = 257, M = 1_000_000_007L; long hp = 0, hs = 0, pw = 1;
        for (int i = 0; i < m; i++) { hp = (hp * B + p.charAt(i)) % M; hs = (hs * B + s.charAt(i)) % M; if (i > 0) pw = pw * B % M; }
        for (int i = 0; ; i++) {
            if (hp == hs && s.startsWith(p, i)) return i;
            if (i + m >= n) return -1;
            hs = ((hs - s.charAt(i) * pw % M + M) * B + s.charAt(i + m)) % M;
        }
    }
    // ---- Bellman-Ford (negative edges, detects negative cycle) ----
    static long[] bellmanFord(int n, int[][] edges, int src) {
        long INF = Long.MAX_VALUE / 4; long[] d = new long[n]; Arrays.fill(d, INF); d[src] = 0;
        for (int i = 0; i < n - 1; i++) for (int[] e : edges) if (d[e[0]] < INF && d[e[0]] + e[2] < d[e[1]]) d[e[1]] = d[e[0]] + e[2];
        for (int[] e : edges) if (d[e[0]] < INF && d[e[0]] + e[2] < d[e[1]]) return null;     // negative cycle
        return d;
    }
    // ---- Floyd-Warshall all pairs ----
    static int[][] floyd(int[][] w) {
        int n = w.length; int[][] d = new int[n][]; for (int i = 0; i < n; i++) d[i] = w[i].clone(); final int INF = 1_000_000_000;
        for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (d[i][k] < INF && d[k][j] < INF) d[i][j] = Math.min(d[i][j], d[i][k] + d[k][j]);
        return d;
    }
    // ---- Kruskal MST & Prim MST ----
    static int kruskal(int n, int[][] edges) {
        int[] p = new int[n]; for (int i = 0; i < n; i++) p[i] = i; Arrays.sort(edges, (a, b) -> a[2] - b[2]); int total = 0, used = 0;
        for (int[] e : edges) { int a = find(p, e[0]), b = find(p, e[1]); if (a != b) { p[a] = b; total += e[2]; used++; } }
        return used == n - 1 ? total : -1;
    }
    static int find(int[] p, int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }
    static int prim(int n, List<int[]>[] adj) {
        boolean[] in = new boolean[n]; PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[1] - b[1]); pq.add(new int[]{0, 0}); int total = 0, cnt = 0;
        while (!pq.isEmpty() && cnt < n) { int[] c = pq.poll(); if (in[c[0]]) continue; in[c[0]] = true; total += c[1]; cnt++; for (int[] e : adj[c[0]]) if (!in[e[0]]) pq.add(new int[]{e[0], e[1]}); }
        return cnt == n ? total : -1;
    }
    // ---- Bitmask DP: Travelling Salesman (n <= 16) ----
    static int tsp(int[][] dist) {
        int n = dist.length, FULL = 1 << n, INF = 1_000_000_000; int[][] dp = new int[FULL][n]; for (int[] r : dp) Arrays.fill(r, INF); dp[1][0] = 0;
        for (int mask = 1; mask < FULL; mask++) for (int u = 0; u < n; u++) { if ((mask & (1 << u)) == 0 || dp[mask][u] == INF) continue;
            for (int v = 0; v < n; v++) if ((mask & (1 << v)) == 0) dp[mask | (1 << v)][v] = Math.min(dp[mask | (1 << v)][v], dp[mask][u] + dist[u][v]); }
        int best = INF; for (int u = 1; u < n; u++) best = Math.min(best, dp[FULL - 1][u] + dist[u][0]); return best;
    }
    // ---- Tarjan bridges / articulation (bridges) ----
    static int timer; static List<int[]> bridges;
    static List<int[]> findBridges(int n, List<Integer>[] adj) {
        bridges = new ArrayList<>(); timer = 0; int[] tin = new int[n], low = new int[n]; Arrays.fill(tin, -1);
        for (int i = 0; i < n; i++) if (tin[i] == -1) dfsB(i, -1, adj, tin, low); return bridges;
    }
    static void dfsB(int u, int p, List<Integer>[] adj, int[] tin, int[] low) {
        tin[u] = low[u] = timer++;
        for (int v : adj[u]) { if (v == p) continue; if (tin[v] != -1) low[u] = Math.min(low[u], tin[v]); else { dfsB(v, u, adj, tin, low); low[u] = Math.min(low[u], low[v]); if (low[v] > tin[u]) bridges.add(new int[]{u, v}); } }
    }
    // ---- Sparse table (RMQ O(1)) ----
    static int[][] sparse(int[] a) { int n = a.length, K = 32 - Integer.numberOfLeadingZeros(n); int[][] st = new int[K][n]; st[0] = a.clone();
        for (int k = 1; k < K; k++) for (int i = 0; i + (1 << k) <= n; i++) st[k][i] = Math.min(st[k - 1][i], st[k - 1][i + (1 << (k - 1))]); return st; }
    static int rmq(int[][] st, int l, int r) { int k = 31 - Integer.numberOfLeadingZeros(r - l + 1); return Math.min(st[k][l], st[k][r - (1 << k) + 1]); }
    // ---- Reservoir sampling & Fisher-Yates ----
    static int reservoir(Iterator<Integer> it, Random rnd) { int pick = 0, i = 0; while (it.hasNext()) { int x = it.next(); if (rnd.nextInt(++i) == 0) pick = x; } return pick; }
    static void shuffle(int[] a, Random r) { for (int i = a.length - 1; i > 0; i--) { int j = r.nextInt(i + 1); int t = a[i]; a[i] = a[j]; a[j] = t; } }
    // ---- Count inversions with merge sort ----
    static long inversions(int[] a) { return sortCount(a.clone(), new int[a.length], 0, a.length - 1); }
    static long sortCount(int[] a, int[] tmp, int l, int r) {
        if (l >= r) return 0; int m = (l + r) / 2; long c = sortCount(a, tmp, l, m) + sortCount(a, tmp, m + 1, r); int i = l, j = m + 1, k = l;
        while (i <= m && j <= r) { if (a[i] <= a[j]) tmp[k++] = a[i++]; else { tmp[k++] = a[j++]; c += m - i + 1; } }
        while (i <= m) tmp[k++] = a[i++]; while (j <= r) tmp[k++] = a[j++]; System.arraycopy(tmp, l, a, l, r - l + 1); return c;
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) {
        SegTree st = new SegTree(new int[]{1, 3, 5, 7, 9}); assert st.query(1, 3) == 15; st.update(2, 10); assert st.query(1, 3) == 20;
        Fenwick f = new Fenwick(5); for (int i = 0; i < 5; i++) f.add(i, i + 1); assert f.prefix(2) == 6;
        assert kmp("abxabcabcaby", "abcaby") == 6 && rabinKarp("hello world", "world") == 6 && kmp("abc", "d") == -1;
        assert Arrays.equals(bellmanFord(3, new int[][]{{0, 1, 4}, {0, 2, 5}, {1, 2, -3}}, 0), new long[]{0, 4, 1}) && bellmanFord(2, new int[][]{{0, 1, 1}, {1, 0, -3}}, 0) == null;
        int INF = 1_000_000_000; int[][] fw = floyd(new int[][]{{0, 3, INF}, {INF, 0, 1}, {2, INF, 0}}); assert fw[0][2] == 4 && fw[1][0] == 3;
        assert kruskal(4, new int[][]{{0, 1, 1}, {1, 2, 2}, {2, 3, 3}, {0, 3, 10}}) == 6;
        List<int[]>[] adj = new List[3]; for (int i = 0; i < 3; i++) adj[i] = new ArrayList<>(); adj[0].add(new int[]{1, 1}); adj[1].add(new int[]{0, 1}); adj[1].add(new int[]{2, 2}); adj[2].add(new int[]{1, 2}); assert prim(3, adj) == 3;
        assert tsp(new int[][]{{0, 10, 15, 20}, {10, 0, 35, 25}, {15, 35, 0, 30}, {20, 25, 30, 0}}) == 80;
        List<Integer>[] g = new List[4]; for (int i = 0; i < 4; i++) g[i] = new ArrayList<>(); int[][] es = {{0, 1}, {1, 2}, {2, 0}, {1, 3}}; for (int[] e : es) { g[e[0]].add(e[1]); g[e[1]].add(e[0]); }
        List<int[]> br = findBridges(4, g); assert br.size() == 1 && br.get(0)[0] == 1 && br.get(0)[1] == 3;
        int[][] sp = sparse(new int[]{4, 2, 7, 1, 9}); assert rmq(sp, 0, 2) == 2 && rmq(sp, 2, 4) == 1;
        int[] arr = {1, 2, 3, 4, 5}; shuffle(arr, new Random(1)); Arrays.sort(arr); assert Arrays.equals(arr, new int[]{1, 2, 3, 4, 5});
        assert inversions(new int[]{2, 4, 1, 3, 5}) == 3;
        int[] counts = new int[3]; Random rnd = new Random(7); for (int i = 0; i < 30000; i++) counts[reservoir(List.of(0, 1, 2).iterator(), rnd)]++; for (int c : counts) assert Math.abs(c - 10000) < 600;
        System.out.println("AdvancedAlgorithms OK");
    }
}
