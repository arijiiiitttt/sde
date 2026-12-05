package com.sd.hld.distributed;

import com.sd.common.T;
import java.util.*;

/**
 * Dynamo/Cassandra-style leaderless replication: N replicas, write needs W acks, read asks R replicas.
 *   W + R > N  => read set and write set always intersect => a read sees the latest acknowledged write (strong-ish).
 *   W + R <= N => stale reads possible (eventual consistency, lower latency).
 * Read repair fixes stale replicas on read; hinted handoff stores writes for a down replica and replays them on recovery.
 */
public class QuorumKvStore {
    record Versioned(String value, long version) {}
    static class Replica { final String id; boolean up = true; final Map<String, Versioned> data = new HashMap<>(); Replica(String id) { this.id = id; } }
    final List<Replica> replicas = new ArrayList<>(); final int w, r; long clock; final Map<String, List<Object[]>> hints = new HashMap<>();
    QuorumKvStore(int n, int w, int r) { for (int i = 0; i < n; i++) replicas.add(new Replica("r" + i)); this.w = w; this.r = r; }
    boolean put(String k, String v) {
        long ver = ++clock; int acks = 0;
        for (Replica x : replicas) { if (x.up) { x.data.put(k, new Versioned(v, ver)); acks++; } else hints.computeIfAbsent(x.id, h -> new ArrayList<>()).add(new Object[]{k, new Versioned(v, ver)}); }
        return acks >= w;                                                                                          // below W => report failure (data may still exist on some replicas!)
    }
    String get(String k, List<Integer> askOrder) {
        List<Replica> asked = new ArrayList<>(); for (int i : askOrder) if (replicas.get(i).up && asked.size() < r) asked.add(replicas.get(i));
        if (asked.size() < r) throw new IllegalStateException("not enough replicas for R=" + r);
        Versioned best = null; for (Replica x : asked) { Versioned v = x.data.get(k); if (v != null && (best == null || v.version() > best.version())) best = v; }
        if (best != null) for (Replica x : asked) { Versioned v = x.data.get(k); if (v == null || v.version() < best.version()) x.data.put(k, best); }      // read repair
        return best == null ? null : best.value();
    }
    void recover(int i) { Replica x = replicas.get(i); x.up = true; for (Object[] h : hints.getOrDefault(x.id, List.of())) { Versioned v = (Versioned) h[1]; Versioned cur = x.data.get((String) h[0]); if (cur == null || cur.version() < v.version()) x.data.put((String) h[0], v); } hints.remove(x.id); }
    public static void main(String[] args) {
        QuorumKvStore s = new QuorumKvStore(3, 2, 2); s.replicas.get(2).up = false; T.check(s.put("k", "v1"), "W=2 satisfied with one replica down");
        s.replicas.get(2).up = true;                                                                              // returns WITHOUT hint replay: r2 is stale
        T.eq("v1", s.get("k", List.of(2, 0)), "R=2 always intersects the write quorum: stale replica r2 + fresh r0 => latest value"); T.eq("v1", s.replicas.get(2).data.get("k").value(), "read repair healed r2");
        QuorumKvStore weak = new QuorumKvStore(3, 1, 1); weak.replicas.get(1).up = weak.replicas.get(2).up = false; weak.put("k", "v1"); weak.replicas.get(1).up = weak.replicas.get(2).up = true; weak.replicas.get(0).up = false;
        T.eq(null, weak.get("k", List.of(1, 2, 0)), "W=1,R=1 (W+R<=N): stale read - read missed the only replica holding the write");
        QuorumKvStore h = new QuorumKvStore(3, 2, 2); h.replicas.get(1).up = false; h.put("a", "1"); h.recover(1); T.eq("1", h.replicas.get(1).data.get("a").value(), "hinted handoff replayed on recovery");
        QuorumKvStore dead = new QuorumKvStore(3, 2, 2); dead.replicas.get(0).up = dead.replicas.get(1).up = false; T.check(!dead.put("k", "v"), "only 1 ack < W=2 => write rejected");
    }
}
