package com.sd.hld.ratelimit;

import com.sd.common.T;
import java.util.*;
import java.util.function.LongSupplier;

/**
 * The five classic rate-limiting algorithms (clock injected for deterministic tests).
 *  TokenBucket       : allows bursts up to capacity, sustained rate = refill. Memory O(1)/key. (Stripe, AWS API GW)
 *  LeakyBucket       : smooths output to constant rate; queue of fixed size. (NGINX limit_req)
 *  FixedWindow       : simplest; boundary problem (2x burst at window edge).
 *  SlidingWindowLog  : exact; stores timestamps O(limit)/key.
 *  SlidingWindowCtr  : weighted blend of prev+current window; O(1) memory, ~99.9% accurate (Cloudflare).
 * Distributed: keep state in Redis, do read-modify-write atomically with a Lua script (or INCR+EXPIRE for fixed window).
 */
public class RateLimiters {
    public interface Limiter { boolean allow(); }

    public static class TokenBucket implements Limiter {
        private final double cap, perMs; private double tokens; private long last; private final LongSupplier clock;
        public TokenBucket(double capacity, double refillPerSec, LongSupplier clock) { cap = capacity; perMs = refillPerSec / 1000; tokens = capacity; this.clock = clock; last = clock.getAsLong(); }
        public synchronized boolean allow() { long now = clock.getAsLong(); tokens = Math.min(cap, tokens + (now - last) * perMs); last = now; if (tokens >= 1) { tokens--; return true; } return false; }
    }
    static class LeakyBucket implements Limiter {
        private final int cap; private final double leakPerMs; private double water; private long last; private final LongSupplier clock;
        LeakyBucket(int capacity, double leakPerSec, LongSupplier clock) { cap = capacity; leakPerMs = leakPerSec / 1000; this.clock = clock; last = clock.getAsLong(); }
        public synchronized boolean allow() { long now = clock.getAsLong(); water = Math.max(0, water - (now - last) * leakPerMs); last = now; if (water + 1 <= cap) { water++; return true; } return false; }
    }
    static class FixedWindow implements Limiter {
        private final int limit; private final long windowMs; private long windowStart, count; private final LongSupplier clock;
        FixedWindow(int limit, long windowMs, LongSupplier clock) { this.limit = limit; this.windowMs = windowMs; this.clock = clock; }
        public synchronized boolean allow() { long now = clock.getAsLong(), w = now - now % windowMs; if (w != windowStart) { windowStart = w; count = 0; } return ++count <= limit; }
    }
    static class SlidingWindowLog implements Limiter {
        private final int limit; private final long windowMs; private final ArrayDeque<Long> log = new ArrayDeque<>(); private final LongSupplier clock;
        SlidingWindowLog(int limit, long windowMs, LongSupplier clock) { this.limit = limit; this.windowMs = windowMs; this.clock = clock; }
        public synchronized boolean allow() { long now = clock.getAsLong(); while (!log.isEmpty() && log.peekFirst() <= now - windowMs) log.pollFirst(); if (log.size() < limit) { log.addLast(now); return true; } return false; }
    }
    static class SlidingWindowCounter implements Limiter {
        private final int limit; private final long windowMs; private long curStart, cur, prev; private final LongSupplier clock;
        SlidingWindowCounter(int limit, long windowMs, LongSupplier clock) { this.limit = limit; this.windowMs = windowMs; this.clock = clock; }
        public synchronized boolean allow() {
            long now = clock.getAsLong(), start = now - now % windowMs;
            if (start != curStart) { prev = (start - curStart == windowMs) ? cur : 0; cur = 0; curStart = start; }
            double weight = 1.0 - (double) (now - start) / windowMs; double estimated = prev * weight + cur;          // requests in the rolling window
            if (estimated + 1 > limit) return false; cur++; return true;
        }
    }
    static int burst(Limiter l, int n) { int ok = 0; for (int i = 0; i < n; i++) if (l.allow()) ok++; return ok; }

    public static void main(String[] args) {
        long[] now = {0}; LongSupplier clk = () -> now[0];
        TokenBucket tb = new TokenBucket(10, 5, clk); T.eq(10, burst(tb, 50), "burst up to capacity"); now[0] += 1000; T.eq(5, burst(tb, 50), "refill 5/s"); now[0] += 60_000; T.eq(10, burst(tb, 50), "never above capacity");
        now[0] = 0; LeakyBucket lb = new LeakyBucket(5, 1, clk); T.eq(5, burst(lb, 20), "queue capacity"); now[0] += 2000; T.eq(2, burst(lb, 20), "leaks 1/s");
        now[0] = 0; FixedWindow fw = new FixedWindow(5, 1000, clk); now[0] = 900; T.eq(5, burst(fw, 10), "window 1"); now[0] = 1001; T.eq(5, burst(fw, 10), "boundary problem: 10 requests within 101ms pass");
        now[0] = 0; SlidingWindowLog sl = new SlidingWindowLog(5, 1000, clk); now[0] = 900; T.eq(5, burst(sl, 10), "log w1"); now[0] = 1001; T.eq(0, burst(sl, 10), "log blocks boundary burst");
        now[0] = 1901; T.eq(5, burst(sl, 10), "old entries slid out");
        now[0] = 0; SlidingWindowCounter sc = new SlidingWindowCounter(5, 1000, clk); now[0] = 900; T.eq(5, burst(sc, 10), "ctr w1"); now[0] = 1001; T.check(burst(sc, 10) <= 1, "counter also (almost) blocks boundary burst");
    }
}
