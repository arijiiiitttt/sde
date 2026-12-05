package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * LLD: Movie ticket booking. KEY PROBLEM = double booking under concurrency.
 * Solution: 2-phase booking: (1) HOLD seats atomically with TTL, (2) CONFIRM after payment. Expired holds are lazily released.
 * In production the hold is a DB row with unique(show_id, seat) or Redis SET NX PX; here a per-show lock gives all-or-nothing semantics.
 */
public class BookMyShow {
    record Hold(String user, long expiresAt) {}
    static class Show {
        final String id; final Map<String, Hold> holds = new HashMap<>(); final Map<String, String> booked = new HashMap<>();
        Show(String id) { this.id = id; }
        synchronized boolean hold(String user, List<String> seats, long now, long ttl) {
            for (String s : seats) { Hold h = holds.get(s); if (booked.containsKey(s) || (h != null && h.expiresAt() > now && !h.user().equals(user))) return false; }
            for (String s : seats) holds.put(s, new Hold(user, now + ttl)); return true;                     // all-or-nothing
        }
        synchronized boolean confirm(String user, List<String> seats, long now) {
            for (String s : seats) { Hold h = holds.get(s); if (h == null || !h.user().equals(user) || h.expiresAt() <= now) return false; }
            for (String s : seats) { booked.put(s, user); holds.remove(s); } return true;
        }
    }
    public static void main(String[] args) throws Exception {
        Show show = new Show("s1");
        T.check(show.hold("ann", List.of("A1", "A2"), 0, 1000), "ann holds");
        T.check(!show.hold("bob", List.of("A2", "A3"), 10, 1000), "bob blocked, and A3 NOT held (atomic)");
        T.check(show.hold("bob", List.of("A3"), 10, 1000), "A3 still free");
        T.check(show.hold("bob", List.of("A1"), 2000, 1000), "ann's hold expired -> seat released");
        T.check(!show.confirm("ann", List.of("A2"), 2500), "late confirm fails");
        // Concurrency: 50 users race for the same seat -> exactly one winner.
        Show hot = new Show("hot"); AtomicInteger wins = new AtomicInteger(); ExecutorService ex = Executors.newFixedThreadPool(16); List<Future<?>> fs = new ArrayList<>();
        for (int i = 0; i < 50; i++) { String u = "u" + i; fs.add(ex.submit(() -> { if (hot.hold(u, List.of("Z9"), 0, 5000) && hot.confirm(u, List.of("Z9"), 1)) wins.incrementAndGet(); })); }
        for (Future<?> f : fs) f.get(); ex.shutdown(); T.eq(1, wins.get(), "exactly one booking succeeds");
    }
}
