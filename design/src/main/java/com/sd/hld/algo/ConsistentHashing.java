package com.sd.hld.algo;

import com.sd.common.T;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.*;

/** Consistent hashing ring with virtual nodes (Dynamo, Cassandra, memcached clients). Adding/removing a node moves only ~1/N of keys. */
public class ConsistentHashing {
    private final TreeMap<Integer, String> ring = new TreeMap<>(); private final int vnodes;
    public ConsistentHashing(int vnodes) { this.vnodes = vnodes; }
    public static int hash(String s) {
        try { return ByteBuffer.wrap(MessageDigest.getInstance("MD5").digest(s.getBytes())).getInt(); } catch (Exception e) { throw new RuntimeException(e); }
    }
    public void addNode(String n) { for (int i = 0; i < vnodes; i++) ring.put(hash(n + "#" + i), n); }
    public void removeNode(String n) { for (int i = 0; i < vnodes; i++) ring.remove(hash(n + "#" + i)); }
    public String nodeFor(String key) { var e = ring.ceilingEntry(hash(key)); return (e != null ? e : ring.firstEntry()).getValue(); }  // clockwise successor, wrap around
    /** Replication: next N DISTINCT physical nodes clockwise (preference list). */
    public List<String> preferenceList(String key, int n) {
        LinkedHashSet<String> out = new LinkedHashSet<>(); Integer h = ring.ceilingKey(hash(key)); if (h == null) h = ring.firstKey();
        for (var e : ring.tailMap(h, true).values()) { out.add(e); if (out.size() == n) return new ArrayList<>(out); }
        for (var e : ring.values()) { out.add(e); if (out.size() == n) break; }
        return new ArrayList<>(out);
    }
    public static void main(String[] args) {
        ConsistentHashing ch = new ConsistentHashing(200); for (String n : List.of("A", "B", "C", "D")) ch.addNode(n);
        Map<String, String> before = new HashMap<>(); Map<String, Integer> load = new TreeMap<>();
        for (int i = 0; i < 20_000; i++) { String k = "key" + i; String n = ch.nodeFor(k); before.put(k, n); load.merge(n, 1, Integer::sum); }
        for (int c : load.values()) T.check(c > 3500 && c < 6500, "balanced load " + load);
        ch.addNode("E"); int moved = 0;
        for (var e : before.entrySet()) { String now = ch.nodeFor(e.getKey()); if (!now.equals(e.getValue())) { moved++; T.eq("E", now, "keys only move TO the new node"); } }
        T.check(moved > 2000 && moved < 6500, "~1/5 of keys move, moved=" + moved + " (mod-N hashing would move ~80%)");
        T.eq(3, ch.preferenceList("key1", 3).size(), "3 distinct replicas");
    }
}
