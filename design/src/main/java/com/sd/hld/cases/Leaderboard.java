package com.sd.hld.cases;

import com.sd.common.T;
import java.util.*;

/** HLD case: Gaming leaderboard (Redis ZSET semantics). Map for O(1) score lookup + sorted set for ordering. Rank here is O(n) via headSet; Redis uses a skip list with spans for O(log n); at huge scale shard by score range or use approximate percentile buckets. */
public class Leaderboard {
    record Entry(String user, long score) {}
    private final Map<String, Long> scores = new HashMap<>(); private final TreeSet<Entry> sorted = new TreeSet<>(Comparator.comparingLong(Entry::score).reversed().thenComparing(Entry::user));
    synchronized void addScore(String user, long delta) { Long old = scores.get(user); if (old != null) sorted.remove(new Entry(user, old)); long now = (old == null ? 0 : old) + delta; scores.put(user, now); sorted.add(new Entry(user, now)); }
    synchronized List<Entry> top(int k) { return sorted.stream().limit(k).toList(); }
    synchronized int rank(String user) { return sorted.headSet(new Entry(user, scores.get(user))).size() + 1; }
    synchronized List<Entry> around(String user, int k) { int r = rank(user); return sorted.stream().skip(Math.max(0, r - 1 - k)).limit(2L * k + 1).toList(); }
    public static void main(String[] args) {
        Leaderboard lb = new Leaderboard(); for (int i = 0; i < 100; i++) lb.addScore("p" + i, i * 10); lb.addScore("p5", 1000);
        T.eq("p5", lb.top(1).get(0).user(), "update moves player to top"); T.eq(1, lb.rank("p5"), "rank"); T.eq(2, lb.rank("p99"), "pushed down by one"); T.eq(5, lb.around("p50", 2).size(), "window around me");
        T.eq(52, lb.rank("p49"), "p49 (490) trails p50..p99 and boosted p5 = 51 players"); 
    }
}
