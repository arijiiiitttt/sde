package com.sd.hld.resilience;

import com.sd.common.T;
import java.util.function.*;

/** Circuit breaker: CLOSED (normal) -> OPEN after N consecutive failures (fail fast, protect the dependency) -> HALF_OPEN after cool-down (allow 1 probe) -> CLOSED on success / OPEN on failure. */
public class CircuitBreaker {
    enum State { CLOSED, OPEN, HALF_OPEN }
    private State state = State.CLOSED; private int failures; private long openedAt; private final int threshold; private final long coolDownMs; private final LongSupplier clock;
    CircuitBreaker(int threshold, long coolDownMs, LongSupplier clock) { this.threshold = threshold; this.coolDownMs = coolDownMs; this.clock = clock; }
    synchronized <V> V call(Supplier<V> op, Supplier<V> fallback) {
        if (state == State.OPEN) { if (clock.getAsLong() - openedAt >= coolDownMs) state = State.HALF_OPEN; else return fallback.get(); }   // fail fast
        try { V v = op.get(); failures = 0; state = State.CLOSED; return v; }
        catch (RuntimeException e) { if (state == State.HALF_OPEN || ++failures >= threshold) { state = State.OPEN; openedAt = clock.getAsLong(); } return fallback.get(); }
    }
    State state() { return state; }
    public static void main(String[] args) {
        long[] now = {0}; int[] calls = {0}; boolean[] down = {true}; CircuitBreaker cb = new CircuitBreaker(3, 1000, () -> now[0]);
        Supplier<String> op = () -> { calls[0]++; if (down[0]) throw new RuntimeException("dependency down"); return "ok"; };
        for (int i = 0; i < 3; i++) T.eq("fallback", cb.call(op, () -> "fallback"), "failure -> fallback"); T.eq(State.OPEN, cb.state(), "tripped");
        int before = calls[0]; for (int i = 0; i < 100; i++) cb.call(op, () -> "fallback"); T.eq(before, calls[0], "OPEN: dependency not called at all (fail fast)");
        now[0] = 1500; T.eq("fallback", cb.call(op, () -> "fallback"), "probe fails"); T.eq(State.OPEN, cb.state(), "re-opened");
        now[0] = 3000; down[0] = false; T.eq("ok", cb.call(op, () -> "fallback"), "probe succeeds"); T.eq(State.CLOSED, cb.state(), "recovered");
    }
}
