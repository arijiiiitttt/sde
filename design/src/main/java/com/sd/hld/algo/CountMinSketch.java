package com.sd.hld.algo;

import com.sd.common.T;
import java.util.*;

/** Count-Min Sketch: approximate frequency in sub-linear memory. Never underestimates; error <= eps*N with prob 1-delta. w = e/eps, d = ln(1/delta). */
public class CountMinSketch {
    private final long[][] t; private final int w, d;
    public CountMinSketch(double eps, double delta) { w = (int) Math.ceil(Math.E / eps); d = (int) Math.ceil(Math.log(1 / delta)); t = new long[d][w]; }
    private int h(String s, int row) { return Math.floorMod(ConsistentHashing.hash(s + "/" + row) * 31 + s.hashCode() * (row + 1), w); }
    public void add(String s, long c) { for (int i = 0; i < d; i++) t[i][h(s, i)] += c; }
    public long estimate(String s) { long m = Long.MAX_VALUE; for (int i = 0; i < d; i++) m = Math.min(m, t[i][h(s, i)]); return m; }
    public static void main(String[] args) {
        CountMinSketch c = new CountMinSketch(0.001, 0.01); Random r = new Random(1); Map<String, Long> truth = new HashMap<>(); long n = 0;
        for (int i = 0; i < 100_000; i++) { String k = "item" + (int) Math.abs(r.nextGaussian() * 50); c.add(k, 1); truth.merge(k, 1L, Long::sum); n++; }
        for (var e : truth.entrySet()) { long est = c.estimate(e.getKey()); T.check(est >= e.getValue(), "never underestimates"); T.check(est - e.getValue() <= 0.01 * n, "error within bound"); }
    }
}
