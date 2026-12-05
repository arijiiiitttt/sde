package com.sd.hld.algo;

import com.sd.common.T;
import java.util.*;

/** Bloom filter: "definitely not present" or "probably present". No false negatives. Sizing: m = -n ln p / (ln2)^2, k = (m/n) ln2. Used by LSM trees, CDNs, crawlers. */
public class BloomFilter {
    private final BitSet bits; private final int m, k;
    public BloomFilter(int expectedItems, double fpp) {
        m = (int) Math.ceil(-expectedItems * Math.log(fpp) / (Math.log(2) * Math.log(2))); k = Math.max(1, (int) Math.round((double) m / expectedItems * Math.log(2))); bits = new BitSet(m);
    }
    private int idx(String s, int i) { int h1 = s.hashCode(), h2 = ConsistentHashing.hash(s); return Math.floorMod(h1 + i * h2, m); }    // Kirsch-Mitzenmacher double hashing
    public void add(String s) { for (int i = 0; i < k; i++) bits.set(idx(s, i)); }
    public boolean mightContain(String s) { for (int i = 0; i < k; i++) if (!bits.get(idx(s, i))) return false; return true; }
    public static void main(String[] args) {
        BloomFilter bf = new BloomFilter(10_000, 0.01); for (int i = 0; i < 10_000; i++) bf.add("user" + i);
        for (int i = 0; i < 10_000; i++) T.check(bf.mightContain("user" + i), "no false negatives");
        int fp = 0; for (int i = 0; i < 10_000; i++) if (bf.mightContain("other" + i)) fp++;
        T.check(fp < 300, "false positive rate ~1%, got " + fp / 100.0 + "%  (m=" + bf.m + " bits, k=" + bf.k + ")");
    }
}
