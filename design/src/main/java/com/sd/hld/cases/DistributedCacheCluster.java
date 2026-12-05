package com.sd.hld.cases;

import com.sd.common.T;
import com.sd.hld.algo.ConsistentHashing;
import java.util.*;

/** HLD case: Distributed cache (Memcached/Redis cluster). Client-side consistent hashing picks owner; replication factor RF writes to the next RF distinct nodes; reads fail over to replicas when a node is down => no cold-cache stampede on the DB. */
public class DistributedCacheCluster {
    static class Node { final Map<String, String> data = new HashMap<>(); boolean up = true; }
    private final ConsistentHashing ring = new ConsistentHashing(100); final Map<String, Node> nodes = new HashMap<>(); private final int rf;
    DistributedCacheCluster(int rf, String... names) { this.rf = rf; for (String n : names) { nodes.put(n, new Node()); ring.addNode(n); } }
    void put(String k, String v) { for (String n : ring.preferenceList(k, rf)) if (nodes.get(n).up) nodes.get(n).data.put(k, v); }
    String get(String k) { for (String n : ring.preferenceList(k, rf)) if (nodes.get(n).up) { String v = nodes.get(n).data.get(k); if (v != null) return v; } return null; }
    public static void main(String[] args) {
        for (int rf : new int[]{1, 2}) {
            DistributedCacheCluster c = new DistributedCacheCluster(rf, "n1", "n2", "n3", "n4"); for (int i = 0; i < 2000; i++) c.put("k" + i, "v" + i);
            c.nodes.get("n2").up = false; int hits = 0; for (int i = 0; i < 2000; i++) if (c.get("k" + i) != null) hits++;
            if (rf == 1) T.check(hits < 2000 && hits > 1200, "RF=1: node loss => ~25% misses -> DB spike; hits=" + hits); else T.eq(2000, hits, "RF=2: replicas absorb the failure, 100% hits");
        }
    }
}
