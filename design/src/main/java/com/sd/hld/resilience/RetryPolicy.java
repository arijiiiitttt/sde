package com.sd.hld.resilience;

import com.sd.common.T;
import java.util.*;
import java.util.function.*;

/** Retries done right: only for idempotent+transient errors, capped attempts, exponential backoff with FULL JITTER (sleep = random(0, min(cap, base*2^n))) to avoid synchronized retry storms. */
public class RetryPolicy {
    static class TransientException extends RuntimeException { TransientException(String m) { super(m); } }
    private final int maxAttempts; private final long baseMs, capMs; private final Random rnd; private final LongConsumer sleeper;
    RetryPolicy(int maxAttempts, long baseMs, long capMs, Random rnd, LongConsumer sleeper) { this.maxAttempts = maxAttempts; this.baseMs = baseMs; this.capMs = capMs; this.rnd = rnd; this.sleeper = sleeper; }
    interface LongConsumer { void accept(long ms); }
    <V> V run(Supplier<V> op) {
        for (int attempt = 1; ; attempt++) {
            try { return op.get(); }
            catch (TransientException e) { if (attempt >= maxAttempts) throw e;                                  // permanent errors (IllegalArgument, 4xx) propagate immediately
                long ceiling = Math.min(capMs, baseMs << (attempt - 1)); sleeper.accept((long) (rnd.nextDouble() * ceiling)); }
        }
    }
    public static void main(String[] args) {
        List<Long> sleeps = new ArrayList<>(); RetryPolicy p = new RetryPolicy(5, 100, 1000, new Random(1), sleeps::add); int[] n = {0};
        T.eq("done", p.run(() -> { if (++n[0] < 4) throw new TransientException("503"); return "done"; }), "succeeds on 4th attempt"); T.eq(3, sleeps.size(), "3 backoffs");
        for (int i = 0; i < 3; i++) T.check(sleeps.get(i) <= Math.min(1000, 100L << i), "bounded by exponential ceiling: " + sleeps);
        try { p.run(() -> { throw new TransientException("always"); }); T.check(false, "exhausted"); } catch (TransientException ok) { }
        int[] m = {0}; try { p.run(() -> { m[0]++; throw new IllegalArgumentException("400"); }); } catch (IllegalArgumentException ok) { } T.eq(1, m[0], "non-transient not retried");
    }
}
