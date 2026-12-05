package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: LFU cache with O(1) ops: key->value, key->freq, freq->LinkedHashSet(keys in recency order), minFreq pointer. Ties broken by LRU. */
public class LfuCache<K, V> {
    private final int cap; private int minFreq; private final Map<K, V> vals = new HashMap<>(); private final Map<K, Integer> freq = new HashMap<>();
    private final Map<Integer, LinkedHashSet<K>> buckets = new HashMap<>();
    public LfuCache(int cap) { this.cap = cap; }
    private void touch(K k) {
        int f = freq.merge(k, 1, Integer::sum);
        LinkedHashSet<K> old = buckets.get(f - 1);
        if (old != null) { old.remove(k); if (old.isEmpty()) { buckets.remove(f - 1); if (minFreq == f - 1) minFreq = f; } }
        buckets.computeIfAbsent(f, x -> new LinkedHashSet<>()).add(k);
    }
    public V get(K k) { if (!vals.containsKey(k)) return null; touch(k); return vals.get(k); }
    public void put(K k, V v) {
        if (cap == 0) return;
        if (vals.containsKey(k)) { vals.put(k, v); touch(k); return; }
        if (vals.size() == cap) {
            LinkedHashSet<K> b = buckets.get(minFreq); K victim = b.iterator().next(); b.remove(victim);
            if (b.isEmpty()) buckets.remove(minFreq); vals.remove(victim); freq.remove(victim);
        }
        vals.put(k, v); freq.put(k, 0); minFreq = 0; touch(k); minFreq = 1;
    }
    public static void main(String[] args) {
        LfuCache<Integer, Integer> c = new LfuCache<>(2); c.put(1, 1); c.put(2, 2); c.get(1); c.put(3, 3);
        T.eq(null, c.get(2), "2 least frequently used"); T.eq(3, c.get(3), "3"); c.put(4, 4);
        T.eq(null, c.get(1), "1 (freq 2) vs 3 (freq 2) -> older evicted"); T.eq(4, c.get(4), "4");
    }
}
