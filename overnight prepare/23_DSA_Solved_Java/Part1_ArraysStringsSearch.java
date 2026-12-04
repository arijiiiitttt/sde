import java.util.*;

/** Java solutions - Part 1: arrays, hashing, two pointers, sliding window, binary search, intervals.
 *  Run: java -ea Part1_ArraysStringsSearch.java   (asserts run as self-tests) */
public class Part1_ArraysStringsSearch {

    // 1. Two Sum - hash map O(n)
    static int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            Integer j = seen.get(target - nums[i]);
            if (j != null) return new int[]{j, i};
            seen.put(nums[i], i);
        }
        return new int[0];
    }

    // 2. Group Anagrams - key = 26-count signature
    static List<List<String>> groupAnagrams(String[] words) {
        Map<String, List<String>> g = new HashMap<>();
        for (String w : words) {
            int[] c = new int[26];
            for (char ch : w.toCharArray()) c[ch - 'a']++;
            g.computeIfAbsent(Arrays.toString(c), k -> new ArrayList<>()).add(w);
        }
        return new ArrayList<>(g.values());
    }

    // 3. Top K Frequent - bucket sort O(n)
    static int[] topKFrequent(int[] nums, int k) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int x : nums) freq.merge(x, 1, Integer::sum);
        List<Integer>[] buckets = new List[nums.length + 1];
        for (var e : freq.entrySet()) {
            if (buckets[e.getValue()] == null) buckets[e.getValue()] = new ArrayList<>();
            buckets[e.getValue()].add(e.getKey());
        }
        int[] res = new int[k]; int p = 0;
        for (int c = buckets.length - 1; c > 0 && p < k; c--)
            if (buckets[c] != null) for (int x : buckets[c]) { if (p < k) res[p++] = x; }
        return res;
    }

    // 4. Product of Array Except Self - O(n), O(1) extra
    static int[] productExceptSelf(int[] a) {
        int n = a.length; int[] res = new int[n];
        int left = 1;
        for (int i = 0; i < n; i++) { res[i] = left; left *= a[i]; }
        int right = 1;
        for (int i = n - 1; i >= 0; i--) { res[i] *= right; right *= a[i]; }
        return res;
    }

    // 5. Longest Consecutive Sequence
    static int longestConsecutive(int[] nums) {
        Set<Integer> s = new HashSet<>();
        for (int x : nums) s.add(x);
        int best = 0;
        for (int x : s) {
            if (!s.contains(x - 1)) {
                int y = x;
                while (s.contains(y + 1)) y++;
                best = Math.max(best, y - x + 1);
            }
        }
        return best;
    }

    // 6. Subarray Sum Equals K - prefix sums + map
    static int subarraySum(int[] nums, int k) {
        Map<Integer, Integer> cnt = new HashMap<>();
        cnt.put(0, 1);
        int pre = 0, ans = 0;
        for (int x : nums) {
            pre += x;
            ans += cnt.getOrDefault(pre - k, 0);
            cnt.merge(pre, 1, Integer::sum);
        }
        return ans;
    }

    // 7. Kadane - maximum subarray
    static int maxSubArray(int[] a) {
        int cur = a[0], best = a[0];
        for (int i = 1; i < a.length; i++) {
            cur = Math.max(a[i], cur + a[i]);
            best = Math.max(best, cur);
        }
        return best;
    }

    // 8. 3Sum - sort + two pointers
    static List<List<Integer>> threeSum(int[] a) {
        Arrays.sort(a);
        List<List<Integer>> res = new ArrayList<>();
        for (int i = 0; i < a.length - 2; i++) {
            if (i > 0 && a[i] == a[i - 1]) continue;
            int l = i + 1, r = a.length - 1;
            while (l < r) {
                int s = a[i] + a[l] + a[r];
                if (s < 0) l++;
                else if (s > 0) r--;
                else {
                    res.add(Arrays.asList(a[i], a[l], a[r]));
                    l++;
                    while (l < r && a[l] == a[l - 1]) l++;
                }
            }
        }
        return res;
    }

    // 9. Container With Most Water
    static int maxArea(int[] h) {
        int l = 0, r = h.length - 1, best = 0;
        while (l < r) {
            best = Math.max(best, Math.min(h[l], h[r]) * (r - l));
            if (h[l] < h[r]) l++; else r--;
        }
        return best;
    }

    // 10. Trapping Rain Water
    static int trap(int[] h) {
        int l = 0, r = h.length - 1, lm = 0, rm = 0, water = 0;
        while (l < r) {
            if (h[l] < h[r]) { lm = Math.max(lm, h[l]); water += lm - h[l]; l++; }
            else { rm = Math.max(rm, h[r]); water += rm - h[r]; r--; }
        }
        return water;
    }

    // 11. Sort Colors - Dutch national flag
    static void sortColors(int[] a) {
        int lo = 0, mid = 0, hi = a.length - 1;
        while (mid <= hi) {
            if (a[mid] == 0) { swap(a, lo++, mid++); }
            else if (a[mid] == 1) mid++;
            else swap(a, mid, hi--);
        }
    }
    static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    // 12. Best Time to Buy and Sell Stock
    static int maxProfit(int[] p) {
        int lo = Integer.MAX_VALUE, best = 0;
        for (int x : p) { lo = Math.min(lo, x); best = Math.max(best, x - lo); }
        return best;
    }

    // 13. Longest Substring Without Repeating Characters
    static int lengthOfLongestSubstring(String s) {
        Map<Character, Integer> last = new HashMap<>();
        int l = 0, best = 0;
        for (int r = 0; r < s.length(); r++) {
            char c = s.charAt(r);
            if (last.containsKey(c) && last.get(c) >= l) l = last.get(c) + 1;
            last.put(c, r);
            best = Math.max(best, r - l + 1);
        }
        return best;
    }

    // 14. Minimum Window Substring
    static String minWindow(String s, String t) {
        int[] need = new int[128];
        for (char c : t.toCharArray()) need[c]++;
        int missing = t.length(), l = 0, bestLen = Integer.MAX_VALUE, bestStart = 0;
        for (int r = 0; r < s.length(); r++) {
            if (need[s.charAt(r)]-- > 0) missing--;
            while (missing == 0) {
                if (r - l + 1 < bestLen) { bestLen = r - l + 1; bestStart = l; }
                if (++need[s.charAt(l++)] > 0) missing++;
            }
        }
        return bestLen == Integer.MAX_VALUE ? "" : s.substring(bestStart, bestStart + bestLen);
    }

    // 15. Sliding Window Maximum - monotonic deque
    static int[] maxSlidingWindow(int[] a, int k) {
        Deque<Integer> dq = new ArrayDeque<>();
        int[] res = new int[a.length - k + 1];
        for (int i = 0; i < a.length; i++) {
            while (!dq.isEmpty() && a[dq.peekLast()] <= a[i]) dq.pollLast();
            dq.addLast(i);
            if (dq.peekFirst() <= i - k) dq.pollFirst();
            if (i >= k - 1) res[i - k + 1] = a[dq.peekFirst()];
        }
        return res;
    }

    // 16. Search in Rotated Sorted Array
    static int searchRotated(int[] a, int t) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int m = lo + (hi - lo) / 2;
            if (a[m] == t) return m;
            if (a[lo] <= a[m]) {
                if (a[lo] <= t && t < a[m]) hi = m - 1; else lo = m + 1;
            } else {
                if (a[m] < t && t <= a[hi]) lo = m + 1; else hi = m - 1;
            }
        }
        return -1;
    }

    // 17. Koko Eating Bananas - binary search on answer
    static int minEatingSpeed(int[] piles, int h) {
        int lo = 1, hi = Arrays.stream(piles).max().getAsInt();
        while (lo < hi) {
            int m = lo + (hi - lo) / 2;
            long hours = 0;
            for (int p : piles) hours += (p + m - 1) / m;
            if (hours <= h) hi = m; else lo = m + 1;
        }
        return lo;
    }

    // 18. Median of Two Sorted Arrays - O(log min(m,n))
    static double findMedian(int[] A, int[] B) {
        if (A.length > B.length) return findMedian(B, A);
        int m = A.length, n = B.length, lo = 0, hi = m;
        while (lo <= hi) {
            int i = (lo + hi) / 2, j = (m + n + 1) / 2 - i;
            int Al = i == 0 ? Integer.MIN_VALUE : A[i - 1], Ar = i == m ? Integer.MAX_VALUE : A[i];
            int Bl = j == 0 ? Integer.MIN_VALUE : B[j - 1], Br = j == n ? Integer.MAX_VALUE : B[j];
            if (Al <= Br && Bl <= Ar) {
                if ((m + n) % 2 == 1) return Math.max(Al, Bl);
                return (Math.max(Al, Bl) + (double) Math.min(Ar, Br)) / 2.0;
            }
            if (Al > Br) hi = i - 1; else lo = i + 1;
        }
        return 0;
    }

    // 19. Rotate Image (in place) and Spiral Matrix
    static void rotate(int[][] m) {
        int n = m.length;
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) { int t = m[i][j]; m[i][j] = m[j][i]; m[j][i] = t; }
        for (int[] row : m) for (int i = 0, j = n - 1; i < j; i++, j--) { int t = row[i]; row[i] = row[j]; row[j] = t; }
    }
    static List<Integer> spiral(int[][] m) {
        List<Integer> res = new ArrayList<>();
        int top = 0, bot = m.length - 1, left = 0, right = m[0].length - 1;
        while (top <= bot && left <= right) {
            for (int j = left; j <= right; j++) res.add(m[top][j]);
            top++;
            for (int i = top; i <= bot; i++) res.add(m[i][right]);
            right--;
            if (top <= bot) { for (int j = right; j >= left; j--) res.add(m[bot][j]); bot--; }
            if (left <= right) { for (int i = bot; i >= top; i--) res.add(m[i][left]); left++; }
        }
        return res;
    }

    // 20. Merge Intervals
    static int[][] merge(int[][] iv) {
        Arrays.sort(iv, (a, b) -> Integer.compare(a[0], b[0]));
        List<int[]> out = new ArrayList<>();
        for (int[] cur : iv) {
            if (out.isEmpty() || out.get(out.size() - 1)[1] < cur[0]) out.add(cur);
            else out.get(out.size() - 1)[1] = Math.max(out.get(out.size() - 1)[1], cur[1]);
        }
        return out.toArray(new int[0][]);
    }

    // 21. Set Matrix Zeroes (O(1) space) and Encode/Decode strings
    static void setZeroes(int[][] m) {
        int R = m.length, C = m[0].length; boolean r0 = false, c0 = false;
        for (int i = 0; i < R; i++) if (m[i][0] == 0) c0 = true;
        for (int j = 0; j < C; j++) if (m[0][j] == 0) r0 = true;
        for (int i = 1; i < R; i++) for (int j = 1; j < C; j++) if (m[i][j] == 0) { m[i][0] = 0; m[0][j] = 0; }
        for (int i = 1; i < R; i++) for (int j = 1; j < C; j++) if (m[i][0] == 0 || m[0][j] == 0) m[i][j] = 0;
        if (c0) for (int i = 0; i < R; i++) m[i][0] = 0;
        if (r0) for (int j = 0; j < C; j++) m[0][j] = 0;
    }
    static String encode(List<String> strs) {
        StringBuilder sb = new StringBuilder();
        for (String s : strs) sb.append(s.length()).append('#').append(s);
        return sb.toString();
    }
    static List<String> decode(String s) {
        List<String> res = new ArrayList<>(); int i = 0;
        while (i < s.length()) {
            int j = s.indexOf('#', i), len = Integer.parseInt(s.substring(i, j));
            res.add(s.substring(j + 1, j + 1 + len)); i = j + 1 + len;
        }
        return res;
    }

    // 22. Valid Palindrome, Longest Palindromic Substring
    static boolean isPalindrome(String s) {
        int l = 0, r = s.length() - 1;
        while (l < r) {
            while (l < r && !Character.isLetterOrDigit(s.charAt(l))) l++;
            while (l < r && !Character.isLetterOrDigit(s.charAt(r))) r--;
            if (Character.toLowerCase(s.charAt(l++)) != Character.toLowerCase(s.charAt(r--))) return false;
        }
        return true;
    }
    static String longestPalindrome(String s) {
        int bs = 0, bl = 0;
        for (int c = 0; c < s.length(); c++)
            for (int k = 0; k < 2; k++) {
                int l = c, r = c + k;
                while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) { l--; r++; }
                if (r - l - 1 > bl) { bl = r - l - 1; bs = l + 1; }
            }
        return s.substring(bs, bs + bl);
    }

    // ------------- self-tests -------------
    public static void main(String[] args) {
        assert Arrays.equals(twoSum(new int[]{2, 7, 11, 15}, 9), new int[]{0, 1});
        assert groupAnagrams(new String[]{"eat", "tea", "tan", "ate", "nat", "bat"}).size() == 3;
        int[] top = topKFrequent(new int[]{1, 1, 1, 2, 2, 3}, 2); Arrays.sort(top);
        assert Arrays.equals(top, new int[]{1, 2});
        assert Arrays.equals(productExceptSelf(new int[]{1, 2, 3, 4}), new int[]{24, 12, 8, 6});
        assert longestConsecutive(new int[]{100, 4, 200, 1, 3, 2}) == 4;
        assert subarraySum(new int[]{1, 1, 1}, 2) == 2;
        assert maxSubArray(new int[]{-2, 1, -3, 4, -1, 2, 1, -5, 4}) == 6;
        assert threeSum(new int[]{-1, 0, 1, 2, -1, -4}).size() == 2;
        assert maxArea(new int[]{1, 8, 6, 2, 5, 4, 8, 3, 7}) == 49;
        assert trap(new int[]{0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1}) == 6;
        int[] colors = {2, 0, 2, 1, 1, 0}; sortColors(colors);
        assert Arrays.equals(colors, new int[]{0, 0, 1, 1, 2, 2});
        assert maxProfit(new int[]{7, 1, 5, 3, 6, 4}) == 5;
        assert lengthOfLongestSubstring("abcabcbb") == 3;
        assert minWindow("ADOBECODEBANC", "ABC").equals("BANC");
        assert Arrays.equals(maxSlidingWindow(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3), new int[]{3, 3, 5, 5, 6, 7});
        assert searchRotated(new int[]{4, 5, 6, 7, 0, 1, 2}, 0) == 4;
        assert minEatingSpeed(new int[]{3, 6, 7, 11}, 8) == 4;
        assert findMedian(new int[]{1, 3}, new int[]{2}) == 2.0;
        assert findMedian(new int[]{1, 2}, new int[]{3, 4}) == 2.5;
        int[][] mat = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}; rotate(mat);
        assert Arrays.deepEquals(mat, new int[][]{{7, 4, 1}, {8, 5, 2}, {9, 6, 3}});
        assert spiral(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}).equals(List.of(1, 2, 3, 6, 9, 8, 7, 4, 5));
        assert Arrays.deepEquals(merge(new int[][]{{1, 3}, {2, 6}, {8, 10}}), new int[][]{{1, 6}, {8, 10}});
        int[][] z = {{1, 1, 1}, {1, 0, 1}, {1, 1, 1}}; setZeroes(z);
        assert Arrays.deepEquals(z, new int[][]{{1, 0, 1}, {0, 0, 0}, {1, 0, 1}});
        assert decode(encode(List.of("he#llo", "", "world"))).equals(List.of("he#llo", "", "world"));
        assert isPalindrome("A man, a plan, a canal: Panama");
        assert longestPalindrome("babad").length() == 3;
        System.out.println("Part1: all tests passed");
    }
}
