package com.sd.hld.distributed;

import com.sd.common.T;
import java.util.*;

/** Failure detection (adaptive heartbeat timeout = mean + 4*stddev of observed intervals, phi-accrual flavour) and the Bully leader election (highest alive id wins). */
public class FailureDetectionAndElection {
    static class Detector {
        private final Map<String, Deque<Long>> intervals = new HashMap<>(); private final Map<String, Long> last = new HashMap<>();
        void heartbeat(String node, long now) { Long prev = last.put(node, now); if (prev != null) { Deque<Long> d = intervals.computeIfAbsent(node, k -> new ArrayDeque<>()); d.add(now - prev); if (d.size() > 100) d.poll(); } }
        boolean suspect(String node, long now) {
            Deque<Long> d = intervals.getOrDefault(node, new ArrayDeque<>()); if (d.size() < 3) return now - last.get(node) > 5000;
            double mean = d.stream().mapToLong(x -> x).average().orElse(1000), var = d.stream().mapToDouble(x -> (x - mean) * (x - mean)).average().orElse(0);
            return now - last.get(node) > mean + 4 * Math.sqrt(var) + 1;
        }
    }
    static int bully(Set<Integer> alive, int initiator) {          // initiator challenges all higher ids; any alive higher node takes over and repeats
        int cur = initiator;
        while (true) { final int c = cur; Optional<Integer> higher = alive.stream().filter(i -> i > c).min(Integer::compare); if (higher.isEmpty()) return cur; cur = higher.get(); }
    }
    public static void main(String[] args) {
        Detector d = new Detector(); for (int i = 0; i < 20; i++) d.heartbeat("steady", i * 1000L); for (int i = 0; i < 20; i++) d.heartbeat("jittery", i * 1000L + (i % 2 == 0 ? 0 : 400));
        T.check(!d.suspect("steady", 19_000 + 900) && d.suspect("steady", 19_000 + 3000), "steady node suspected quickly after a miss");
        T.check(!d.suspect("jittery", 19_400 + 1500), "jittery node gets a more tolerant threshold (adaptive)");
        T.eq(9, bully(new TreeSet<>(List.of(1, 2, 4, 9)), 2), "highest alive id becomes coordinator"); T.eq(4, bully(new TreeSet<>(List.of(1, 2, 4)), 1), "9 crashed -> 4 wins");
    }
}
