import java.util.*;

/** Java solutions - Part 3: DP, backtracking, greedy, intervals, trie, bits, math, sorting.
 *  Run: java -ea Part3_DP_Backtracking_Greedy.java */
public class Part3_DP_Backtracking_Greedy {

    // ---------- DP ----------
    static int climbStairs(int n) { int a = 1, b = 1; for (int i = 2; i <= n; i++) { int t = a + b; a = b; b = t; } return b; }
    static int rob(int[] nums) { int prev = 0, cur = 0; for (int x : nums) { int t = Math.max(cur, prev + x); prev = cur; cur = t; } return cur; }
    static int robCircular(int[] a) {
        if (a.length == 1) return a[0];
        return Math.max(rob(Arrays.copyOfRange(a, 1, a.length)), rob(Arrays.copyOfRange(a, 0, a.length - 1)));
    }
    static int coinChange(int[] coins, int amt) {
        int[] dp = new int[amt + 1]; Arrays.fill(dp, amt + 1); dp[0] = 0;
        for (int a = 1; a <= amt; a++) for (int c : coins) if (c <= a) dp[a] = Math.min(dp[a], dp[a - c] + 1);
        return dp[amt] > amt ? -1 : dp[amt];
    }
    static int coinWays(int[] coins, int amt) {           // number of combinations
        int[] dp = new int[amt + 1]; dp[0] = 1;
        for (int c : coins) for (int a = c; a <= amt; a++) dp[a] += dp[a - c];
        return dp[amt];
    }
    static int lis(int[] a) {
        int[] tails = new int[a.length]; int size = 0;
        for (int x : a) {
            int i = Arrays.binarySearch(tails, 0, size, x);
            if (i < 0) i = -(i + 1);
            tails[i] = x; if (i == size) size++;
        }
        return size;
    }
    static boolean wordBreak(String s, List<String> words) {
        Set<String> W = new HashSet<>(words); boolean[] dp = new boolean[s.length() + 1]; dp[0] = true;
        for (int i = 1; i <= s.length(); i++) for (int j = 0; j < i; j++) if (dp[j] && W.contains(s.substring(j, i))) { dp[i] = true; break; }
        return dp[s.length()];
    }
    static int numDecodings(String s) {
        int n = s.length(); int[] dp = new int[n + 1]; dp[0] = 1;
        for (int i = 1; i <= n; i++) {
            if (s.charAt(i - 1) != '0') dp[i] += dp[i - 1];
            if (i > 1) { int two = Integer.parseInt(s.substring(i - 2, i)); if (two >= 10 && two <= 26) dp[i] += dp[i - 2]; }
        }
        return dp[n];
    }
    static int uniquePaths(int m, int n) { int[] row = new int[n]; Arrays.fill(row, 1); for (int i = 1; i < m; i++) for (int j = 1; j < n; j++) row[j] += row[j - 1]; return row[n - 1]; }
    static int minPathSum(int[][] g) {
        int R = g.length, C = g[0].length; int[][] dp = new int[R][C]; dp[0][0] = g[0][0];
        for (int i = 1; i < R; i++) dp[i][0] = dp[i - 1][0] + g[i][0];
        for (int j = 1; j < C; j++) dp[0][j] = dp[0][j - 1] + g[0][j];
        for (int i = 1; i < R; i++) for (int j = 1; j < C; j++) dp[i][j] = g[i][j] + Math.min(dp[i - 1][j], dp[i][j - 1]);
        return dp[R - 1][C - 1];
    }
    static int lcs(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 1; i <= a.length(); i++) for (int j = 1; j <= b.length(); j++)
            dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1] + 1 : Math.max(dp[i - 1][j], dp[i][j - 1]);
        return dp[a.length()][b.length()];
    }
    static int editDistance(String a, String b) {
        int m = a.length(), n = b.length(); int[][] dp = new int[m + 1][n + 1];
        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;
        for (int i = 1; i <= m; i++) for (int j = 1; j <= n; j++)
            dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1] : 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
        return dp[m][n];
    }
    static boolean canPartition(int[] nums) {
        int s = Arrays.stream(nums).sum(); if (s % 2 != 0) return false;
        int t = s / 2; boolean[] dp = new boolean[t + 1]; dp[0] = true;
        for (int x : nums) for (int j = t; j >= x; j--) dp[j] |= dp[j - x];
        return dp[t];
    }
    static int knapsack01(int[] w, int[] v, int cap) {
        int[] dp = new int[cap + 1];
        for (int i = 0; i < w.length; i++) for (int c = cap; c >= w[i]; c--) dp[c] = Math.max(dp[c], dp[c - w[i]] + v[i]);
        return dp[cap];
    }
    static int maxProfitCooldown(int[] p) {
        int hold = Integer.MIN_VALUE / 2, sold = 0, rest = 0;
        for (int x : p) { int nh = Math.max(hold, rest - x), ns = hold + x, nr = Math.max(rest, sold); hold = nh; sold = ns; rest = nr; }
        return Math.max(sold, rest);
    }
    static int maxProduct(int[] a) {
        int mx = a[0], mn = a[0], best = a[0];
        for (int i = 1; i < a.length; i++) {
            int x = a[i], c1 = mx * x, c2 = mn * x; mx = Math.max(x, Math.max(c1, c2)); mn = Math.min(x, Math.min(c1, c2)); best = Math.max(best, mx);
        }
        return best;
    }
    static int longestPalSubseq(String s) {
        int n = s.length(); int[][] dp = new int[n][n];
        for (int i = n - 1; i >= 0; i--) { dp[i][i] = 1; for (int j = i + 1; j < n; j++) dp[i][j] = s.charAt(i) == s.charAt(j) ? dp[i + 1][j - 1] + 2 : Math.max(dp[i + 1][j], dp[i][j - 1]); }
        return dp[0][n - 1];
    }

    // ---------- Backtracking ----------
    static List<List<Integer>> subsets(int[] nums) { List<List<Integer>> res = new ArrayList<>(); bt(nums, 0, new ArrayList<>(), res); return res; }
    static void bt(int[] a, int i, List<Integer> path, List<List<Integer>> res) {
        if (i == a.length) { res.add(new ArrayList<>(path)); return; }
        bt(a, i + 1, path, res); path.add(a[i]); bt(a, i + 1, path, res); path.remove(path.size() - 1);
    }
    static List<List<Integer>> permutations(int[] nums) { List<List<Integer>> res = new ArrayList<>(); perm(nums, new boolean[nums.length], new ArrayList<>(), res); return res; }
    static void perm(int[] a, boolean[] used, List<Integer> path, List<List<Integer>> res) {
        if (path.size() == a.length) { res.add(new ArrayList<>(path)); return; }
        for (int i = 0; i < a.length; i++) { if (used[i]) continue; used[i] = true; path.add(a[i]); perm(a, used, path, res); path.remove(path.size() - 1); used[i] = false; }
    }
    static List<List<Integer>> combinationSum(int[] c, int target) { List<List<Integer>> res = new ArrayList<>(); cs(c, 0, target, new ArrayList<>(), res); return res; }
    static void cs(int[] c, int i, int rem, List<Integer> path, List<List<Integer>> res) {
        if (rem == 0) { res.add(new ArrayList<>(path)); return; }
        for (int j = i; j < c.length; j++) if (c[j] <= rem) { path.add(c[j]); cs(c, j, rem - c[j], path, res); path.remove(path.size() - 1); }
    }
    static boolean exist(char[][] b, String w) {
        for (int i = 0; i < b.length; i++) for (int j = 0; j < b[0].length; j++) if (dfs(b, w, i, j, 0)) return true;
        return false;
    }
    static boolean dfs(char[][] b, String w, int r, int c, int k) {
        if (k == w.length()) return true;
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] != w.charAt(k)) return false;
        char t = b[r][c]; b[r][c] = '#';
        boolean ok = dfs(b, w, r + 1, c, k + 1) || dfs(b, w, r - 1, c, k + 1) || dfs(b, w, r, c + 1, k + 1) || dfs(b, w, r, c - 1, k + 1);
        b[r][c] = t; return ok;
    }
    static List<List<String>> solveNQueens(int n) {
        List<List<String>> res = new ArrayList<>(); nq(n, 0, new int[n], new boolean[n], new boolean[2 * n], new boolean[2 * n], res); return res;
    }
    static void nq(int n, int r, int[] pos, boolean[] col, boolean[] d1, boolean[] d2, List<List<String>> res) {
        if (r == n) {
            List<String> board = new ArrayList<>();
            for (int i = 0; i < n; i++) { char[] row = new char[n]; Arrays.fill(row, '.'); row[pos[i]] = 'Q'; board.add(new String(row)); }
            res.add(board); return;
        }
        for (int c = 0; c < n; c++) {
            if (col[c] || d1[r - c + n] || d2[r + c]) continue;
            col[c] = d1[r - c + n] = d2[r + c] = true; pos[r] = c;
            nq(n, r + 1, pos, col, d1, d2, res);
            col[c] = d1[r - c + n] = d2[r + c] = false;
        }
    }
    static List<String> letterCombinations(String digits) {
        if (digits.isEmpty()) return new ArrayList<>();
        String[] map = {"", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"}; List<String> res = new ArrayList<>(); lc(digits, 0, new StringBuilder(), map, res); return res;
    }
    static void lc(String d, int i, StringBuilder sb, String[] map, List<String> res) {
        if (i == d.length()) { res.add(sb.toString()); return; }
        for (char c : map[d.charAt(i) - '0'].toCharArray()) { sb.append(c); lc(d, i + 1, sb, map, res); sb.deleteCharAt(sb.length() - 1); }
    }
    static List<List<String>> partitionPalindromes(String s) { List<List<String>> res = new ArrayList<>(); pp(s, 0, new ArrayList<>(), res); return res; }
    static void pp(String s, int i, List<String> path, List<List<String>> res) {
        if (i == s.length()) { res.add(new ArrayList<>(path)); return; }
        for (int j = i; j < s.length(); j++) if (isPal(s, i, j)) { path.add(s.substring(i, j + 1)); pp(s, j + 1, path, res); path.remove(path.size() - 1); }
    }
    static boolean isPal(String s, int l, int r) { while (l < r) if (s.charAt(l++) != s.charAt(r--)) return false; return true; }

    // ---------- Greedy & intervals ----------
    static boolean canJump(int[] a) { int far = 0; for (int i = 0; i < a.length; i++) { if (i > far) return false; far = Math.max(far, i + a[i]); } return true; }
    static int jump(int[] a) { int jumps = 0, end = 0, far = 0; for (int i = 0; i < a.length - 1; i++) { far = Math.max(far, i + a[i]); if (i == end) { jumps++; end = far; } } return jumps; }
    static int canCompleteCircuit(int[] gas, int[] cost) {
        int total = 0, tank = 0, start = 0;
        for (int i = 0; i < gas.length; i++) { int d = gas[i] - cost[i]; total += d; tank += d; if (tank < 0) { start = i + 1; tank = 0; } }
        return total < 0 ? -1 : start;
    }
    static int eraseOverlapIntervals(int[][] iv) {
        Arrays.sort(iv, (a, b) -> Integer.compare(a[1], b[1])); int end = Integer.MIN_VALUE, cnt = 0;
        for (int[] i : iv) { if (i[0] >= end) end = i[1]; else cnt++; }
        return cnt;
    }
    static int minMeetingRooms(int[][] iv) {
        Arrays.sort(iv, (a, b) -> a[0] - b[0]); PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int[] i : iv) { if (!pq.isEmpty() && pq.peek() <= i[0]) pq.poll(); pq.add(i[1]); }
        return pq.size();
    }
    static int leastInterval(char[] tasks, int n) {
        int[] c = new int[26]; for (char t : tasks) c[t - 'A']++;
        int mx = Arrays.stream(c).max().getAsInt(), cnt = 0; for (int x : c) if (x == mx) cnt++;
        return Math.max(tasks.length, (mx - 1) * (n + 1) + cnt);
    }
    static int[][] insertInterval(int[][] iv, int[] nw) {
        List<int[]> res = new ArrayList<>(); int i = 0;
        while (i < iv.length && iv[i][1] < nw[0]) res.add(iv[i++]);
        while (i < iv.length && iv[i][0] <= nw[1]) { nw[0] = Math.min(nw[0], iv[i][0]); nw[1] = Math.max(nw[1], iv[i][1]); i++; }
        res.add(nw); while (i < iv.length) res.add(iv[i++]);
        return res.toArray(new int[0][]);
    }

    // ---------- Trie ----------
    static class Trie {
        class Node { Node[] next = new Node[26]; boolean end; }
        Node root = new Node();
        void insert(String w) { Node n = root; for (char c : w.toCharArray()) { if (n.next[c - 'a'] == null) n.next[c - 'a'] = new Node(); n = n.next[c - 'a']; } n.end = true; }
        boolean search(String w) { Node n = walk(w); return n != null && n.end; }
        boolean startsWith(String p) { return walk(p) != null; }
        Node walk(String s) { Node n = root; for (char c : s.toCharArray()) { n = n.next[c - 'a']; if (n == null) return null; } return n; }
    }

    // ---------- Bits & math ----------
    static int singleNumber(int[] a) { int r = 0; for (int x : a) r ^= x; return r; }
    static int countBits(int n) { int c = 0; while (n != 0) { n &= n - 1; c++; } return c; }
    static int missingNumber(int[] a) { int r = a.length; for (int i = 0; i < a.length; i++) r ^= i ^ a[i]; return r; }
    static boolean isPowerOfTwo(int n) { return n > 0 && (n & (n - 1)) == 0; }
    static long power(long x, long n, long mod) { long r = 1; x %= mod; while (n > 0) { if ((n & 1) == 1) r = r * x % mod; x = x * x % mod; n >>= 1; } return r; }
    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }
    static List<Integer> sieve(int n) {
        boolean[] comp = new boolean[n + 1]; List<Integer> res = new ArrayList<>();
        for (int i = 2; i <= n; i++) { if (!comp[i]) { res.add(i); for (long j = (long) i * i; j <= n; j += i) comp[(int) j] = true; } }
        return res;
    }

    // ---------- Sorting ----------
    static void mergeSort(int[] a, int l, int r) {
        if (l >= r) return; int m = (l + r) >>> 1; mergeSort(a, l, m); mergeSort(a, m + 1, r);
        int[] tmp = new int[r - l + 1]; int i = l, j = m + 1, k = 0;
        while (i <= m && j <= r) tmp[k++] = a[i] <= a[j] ? a[i++] : a[j++];
        while (i <= m) tmp[k++] = a[i++]; while (j <= r) tmp[k++] = a[j++];
        System.arraycopy(tmp, 0, a, l, tmp.length);
    }
    static void quickSort(int[] a, int lo, int hi) {
        if (lo >= hi) return; int p = a[lo + new Random().nextInt(hi - lo + 1)], i = lo, j = hi;
        while (i <= j) { while (a[i] < p) i++; while (a[j] > p) j--; if (i <= j) { int t = a[i]; a[i] = a[j]; a[j] = t; i++; j--; } }
        quickSort(a, lo, j); quickSort(a, i, hi);
    }

    public static void main(String[] args) {
        assert climbStairs(5) == 8 && rob(new int[]{2, 7, 9, 3, 1}) == 12 && robCircular(new int[]{2, 3, 2}) == 3;
        assert coinChange(new int[]{1, 2, 5}, 11) == 3 && coinChange(new int[]{2}, 3) == -1 && coinWays(new int[]{1, 2, 5}, 5) == 4;
        assert lis(new int[]{10, 9, 2, 5, 3, 7, 101, 18}) == 4;
        assert wordBreak("leetcode", List.of("leet", "code")) && numDecodings("226") == 3 && uniquePaths(3, 7) == 28;
        assert minPathSum(new int[][]{{1, 3, 1}, {1, 5, 1}, {4, 2, 1}}) == 7;
        assert lcs("abcde", "ace") == 3 && editDistance("horse", "ros") == 3 && canPartition(new int[]{1, 5, 11, 5});
        assert knapsack01(new int[]{1, 3, 4, 5}, new int[]{1, 4, 5, 7}, 7) == 9;
        assert maxProfitCooldown(new int[]{1, 2, 3, 0, 2}) == 3 && maxProduct(new int[]{2, 3, -2, 4}) == 6 && longestPalSubseq("bbbab") == 4;
        assert subsets(new int[]{1, 2, 3}).size() == 8 && permutations(new int[]{1, 2, 3}).size() == 6;
        assert combinationSum(new int[]{2, 3, 6, 7}, 7).size() == 2;
        assert exist(new char[][]{"ABCE".toCharArray(), "SFCS".toCharArray(), "ADEE".toCharArray()}, "ABCCED");
        assert solveNQueens(6).size() == 4 && solveNQueens(8).size() == 92;
        assert letterCombinations("23").size() == 9 && partitionPalindromes("aab").size() == 2;
        assert canJump(new int[]{2, 3, 1, 1, 4}) && !canJump(new int[]{3, 2, 1, 0, 4}) && jump(new int[]{2, 3, 1, 1, 4}) == 2;
        assert canCompleteCircuit(new int[]{1, 2, 3, 4, 5}, new int[]{3, 4, 5, 1, 2}) == 3;
        assert eraseOverlapIntervals(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 3}}) == 1;
        assert minMeetingRooms(new int[][]{{0, 30}, {5, 10}, {15, 20}}) == 2;
        assert leastInterval(new char[]{'A', 'A', 'A', 'B', 'B', 'B'}, 2) == 8;
        assert Arrays.deepEquals(insertInterval(new int[][]{{1, 3}, {6, 9}}, new int[]{2, 5}), new int[][]{{1, 5}, {6, 9}});
        Trie tr = new Trie(); tr.insert("apple"); assert tr.search("apple") && !tr.search("app") && tr.startsWith("app");
        assert singleNumber(new int[]{4, 1, 2, 1, 2}) == 4 && countBits(11) == 3 && missingNumber(new int[]{3, 0, 1}) == 2;
        assert isPowerOfTwo(16) && !isPowerOfTwo(18) && power(2, 10, 1_000_000_007L) == 1024 && gcd(48, 18) == 6;
        assert sieve(30).equals(List.of(2, 3, 5, 7, 11, 13, 17, 19, 23, 29));
        int[] a = {5, 2, 9, 1, 5, 6}, b = a.clone(); mergeSort(a, 0, a.length - 1); quickSort(b, 0, b.length - 1);
        assert Arrays.equals(a, new int[]{1, 2, 5, 5, 6, 9}) && Arrays.equals(b, a);
        System.out.println("Part3: all tests passed");
    }
}
