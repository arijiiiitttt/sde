package com.sd.hld.distributed;

import com.sd.common.T;
import java.util.*;

/** Gossip / epidemic protocol (Cassandra, Consul, Dynamo membership): each round every node exchanges state with ONE random peer. Information reaches all N nodes in O(log N) rounds, with no coordinator and tolerance to failures. */
public class GossipSimulation {
    static int roundsToConverge(int n, long seed, Set<Integer> dead) {
        Random r = new Random(seed); boolean[] knows = new boolean[n]; knows[0] = true; int rounds = 0;
        while (true) {
            int alive = 0, informed = 0; for (int i = 0; i < n; i++) if (!dead.contains(i)) { alive++; if (knows[i]) informed++; } if (informed == alive) return rounds;
            boolean[] next = knows.clone();
            for (int i = 0; i < n; i++) { if (dead.contains(i)) continue; int peer = r.nextInt(n); if (peer == i || dead.contains(peer)) continue; if (knows[i] || knows[peer]) { next[i] = true; next[peer] = true; } }   // push-pull
            knows = next; rounds++; if (rounds > 1000) throw new IllegalStateException("not converging");
        }
    }
    public static void main(String[] args) {
        for (int n : new int[]{16, 128, 1024}) { int rounds = roundsToConverge(n, 7, Set.of()); T.check(rounds <= 3 * (Math.log(n) / Math.log(2)), "N=" + n + " converged in " + rounds + " rounds (log2 N=" + (int) (Math.log(n) / Math.log(2)) + ")"); }
        Set<Integer> dead = new HashSet<>(); for (int i = 1; i <= 30; i++) dead.add(i * 3); T.check(roundsToConverge(128, 7, dead) < 40, "converges despite 30 dead nodes");
    }
}
