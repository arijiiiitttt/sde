package com.sd.hld.algo;

import com.sd.common.T;
import java.util.*;

/** Rendezvous (HRW) hashing: each key goes to the node with the highest hash(node,key). No ring, trivially supports weights & top-N replicas. O(N) lookup. */
public class RendezvousHashing {
    private final Set<String> nodes = new HashSet<>();
    void add(String n) { nodes.add(n); } void remove(String n) { nodes.remove(n); }
    List<String> top(String key, int n) { return nodes.stream().sorted(Comparator.comparingInt((String x) -> -ConsistentHashing.hash(x + "|" + key))).limit(n).toList(); }
    public static void main(String[] args) {
        RendezvousHashing r = new RendezvousHashing(); for (String n : List.of("A", "B", "C", "D")) r.add(n);
        Map<String, String> before = new HashMap<>(); for (int i = 0; i < 5000; i++) before.put("k" + i, r.top("k" + i, 1).get(0));
        r.remove("B"); int moved = 0;
        for (var e : before.entrySet()) { String now = r.top(e.getKey(), 1).get(0); if (!now.equals(e.getValue())) { moved++; T.eq("B", e.getValue(), "only B's keys move"); } }
        T.check(moved > 0, "B had keys");
    }
}
