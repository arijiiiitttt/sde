package com.sd.hld.distributed;

import com.sd.common.T;
import com.sd.hld.algo.ConsistentHashing;
import java.util.*;

/**
 * Sharding (horizontal partitioning) strategies and their trade-offs:
 *  Hash mod N      : even spread, but resharding N->N+1 moves ~N/(N+1) of keys (catastrophic).   Range: great for range scans, risk of hot ranges (monotonic keys).
 *  Directory/lookup: flexible (move a tenant), lookup service is a dependency.   Consistent hashing: moves ~1/N keys.   Hot key mitigation: salt the key into K sub-keys, scatter-gather on read.
 */
public class ShardingStrategies {
    static int hashMod(String key, int n) { return Math.floorMod(ConsistentHashing.hash(key), n); }
    static int range(long id, long[] upperBounds) { int i = Arrays.binarySearch(upperBounds, id); return i >= 0 ? i + 1 : -i - 1; }      // shard i holds ids < upperBounds[i]
    public static void main(String[] args) {
        int moved = 0, total = 10_000; for (int i = 0; i < total; i++) if (hashMod("k" + i, 4) != hashMod("k" + i, 5)) moved++;
        T.check(moved > total * 0.7, "mod-N 4->5 moves " + moved * 100 / total + "% of keys");
        ConsistentHashing ch = new ConsistentHashing(150); for (String n : List.of("s0", "s1", "s2", "s3")) ch.addNode(n); Map<String, String> before = new HashMap<>(); for (int i = 0; i < total; i++) before.put("k" + i, ch.nodeFor("k" + i));
        ch.addNode("s4"); int cMoved = 0; for (var e : before.entrySet()) if (!ch.nodeFor(e.getKey()).equals(e.getValue())) cMoved++; T.check(cMoved < total * 0.35, "consistent hashing moves only " + cMoved * 100 / total + "%");
        long[] bounds = {1000, 2000, 3000}; T.eq(0, range(5, bounds), "range shard 0"); T.eq(2, range(2500, bounds), "range shard 2"); T.eq(3, range(99999, bounds), "last shard");
        Map<String, Integer> directory = new HashMap<>(Map.of("tenantA", 1, "tenantB", 2)); directory.put("tenantA", 3); T.eq(3, directory.get("tenantA"), "directory: move a tenant by updating one row");
        Random r = new Random(1); Map<Integer, Integer> load = new TreeMap<>(); for (int i = 0; i < 4000; i++) load.merge(hashMod("celebrity#" + r.nextInt(8), 8), 1, Integer::sum);
        T.check(load.size() >= 4, "salted hot key spread over " + load.size() + " shards (reads must scatter-gather 8 sub-keys)");
    }
}
