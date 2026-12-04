import java.util.*;
import java.util.concurrent.*;

/** Rate limiters: token bucket + sliding window log, one interface, thread-safe. Run: java -ea RateLimiter.java */
public class RateLimiter {
    interface Limiter { boolean allow(String key, long nowMs); }

    static class TokenBucket implements Limiter {
        private final double ratePerSec; private final double capacity; private final Map<String, double[]> buckets = new ConcurrentHashMap<>(); // [tokens, lastMs]
        TokenBucket(double ratePerSec, double capacity) { this.ratePerSec = ratePerSec; this.capacity = capacity; }
        public boolean allow(String key, long now) {
            double[] b = buckets.computeIfAbsent(key, k -> new double[]{capacity, now});
            synchronized (b) {                                     // per-key lock => no global bottleneck
                b[0] = Math.min(capacity, b[0] + (now - b[1]) / 1000.0 * ratePerSec); b[1] = now;
                if (b[0] >= 1) { b[0] -= 1; return true; }
                return false;
            }
        }
    }
    static class SlidingWindowLog implements Limiter {
        private final int limit; private final long windowMs; private final Map<String, Deque<Long>> logs = new ConcurrentHashMap<>();
        SlidingWindowLog(int limit, long windowMs) { this.limit = limit; this.windowMs = windowMs; }
        public boolean allow(String key, long now) {
            Deque<Long> q = logs.computeIfAbsent(key, k -> new ArrayDeque<>());
            synchronized (q) {
                while (!q.isEmpty() && now - q.peekFirst() >= windowMs) q.pollFirst();
                if (q.size() < limit) { q.addLast(now); return true; }
                return false;
            }
        }
    }
    public static void main(String[] a) {
        Limiter tb = new TokenBucket(1, 3);
        assert tb.allow("u", 0) && tb.allow("u", 0) && tb.allow("u", 0) && !tb.allow("u", 0);
        assert tb.allow("u", 1000);                                   // refilled 1 token after 1s
        Limiter sw = new SlidingWindowLog(2, 1000);
        assert sw.allow("k", 0) && sw.allow("k", 100) && !sw.allow("k", 200) && sw.allow("k", 1100);
        System.out.println("RateLimiter OK");
    }
}
