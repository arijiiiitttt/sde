package com.sd.hld.algo;

import com.sd.common.T;
import java.util.*;

/** Streaming / big-data primitives: Space-Saving heavy hitters (Top-K in O(k) memory) and Reservoir sampling (uniform sample of an unbounded stream). */
public class StreamingAlgorithms {
    static class SpaceSaving {
        private final int k; private final Map<String, Long> counts = new HashMap<>();
        SpaceSaving(int k) { this.k = k; }
        void offer(String item) {
            if (counts.containsKey(item) || counts.size() < k) { counts.merge(item, 1L, Long::sum); return; }
            var min = Collections.min(counts.entrySet(), Map.Entry.comparingByValue()); counts.remove(min.getKey()); counts.put(item, min.getValue() + 1);   // evict min, inherit its count (over-estimate)
        }
        List<String> top(int n) { return counts.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(n).map(Map.Entry::getKey).toList(); }
    }
    static <T> List<T> reservoir(Iterator<T> stream, int k, Random rnd) {
        List<T> r = new ArrayList<>(); int i = 0;
        while (stream.hasNext()) { T x = stream.next(); if (i < k) r.add(x); else { int j = rnd.nextInt(i + 1); if (j < k) r.set(j, x); } i++; }
        return r;
    }
    public static void main(String[] args) {
        SpaceSaving ss = new SpaceSaving(10); Random r = new Random(9);
        for (int i = 0; i < 50_000; i++) ss.offer(r.nextInt(10) < 6 ? "hot" + r.nextInt(3) : "cold" + r.nextInt(5000));      // 60% of traffic on 3 hot keys
        T.eq(Set.of("hot0", "hot1", "hot2"), new HashSet<>(ss.top(3)), "heavy hitters found with only 10 counters");
        int[] hits = new int[100]; for (int t = 0; t < 2000; t++) for (int x : reservoir(java.util.stream.IntStream.range(0, 100).iterator(), 10, r)) hits[x]++;
        for (int h : hits) T.check(h > 120 && h < 290, "uniform: each item chosen ~200 times, got " + h);
    }
}
