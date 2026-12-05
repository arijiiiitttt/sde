package com.sd.hld.distributed;

import com.sd.common.T;
import java.util.*;
import java.util.function.LongSupplier;

/**
 * Distributed lock with leases + FENCING TOKENS (Kleppmann's critique of naive Redis locks).
 * A client can pause (GC, network) after its lease expired and still believe it holds the lock. Each acquisition returns a monotonically increasing token;
 * the protected resource rejects any write carrying a token older than one it has already seen.
 */
public class FencingLock {
    static class LockService {
        private long token; private String holder; private long expiresAt; private final LongSupplier clock; LockService(LongSupplier c) { clock = c; }
        synchronized OptionalLong acquire(String client, long leaseMs) {
            long now = clock.getAsLong(); if (holder != null && now >= expiresAt) holder = null;                  // lease expired
            if (holder != null) return OptionalLong.empty(); holder = client; expiresAt = now + leaseMs; return OptionalLong.of(++token);
        }
        synchronized void release(String client) { if (client.equals(holder)) holder = null; }
    }
    static class Storage { long highest; String value; boolean write(long token, String v) { if (token < highest) return false; highest = token; value = v; return true; } }
    public static void main(String[] args) {
        long[] now = {0}; LockService ls = new LockService(() -> now[0]); Storage st = new Storage();
        long t1 = ls.acquire("c1", 1000).getAsLong(); T.check(ls.acquire("c2", 1000).isEmpty(), "mutual exclusion while lease valid");
        now[0] = 1500;                                                                                           // c1 stalls (GC pause) past its lease
        long t2 = ls.acquire("c2", 1000).getAsLong(); T.check(t2 > t1, "token increases"); T.check(st.write(t2, "from-c2"), "c2 writes");
        T.check(!st.write(t1, "from-zombie-c1"), "zombie c1 wakes up and is FENCED OFF by the resource"); T.eq("from-c2", st.value, "no corruption");
    }
}
