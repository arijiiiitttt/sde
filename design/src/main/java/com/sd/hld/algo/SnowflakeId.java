package com.sd.hld.algo;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.LongSupplier;

/** Snowflake-style 64-bit ID: [41b timestamp ms][10b worker][12b sequence]. Time-sortable, no coordination, 4096 ids/ms/worker. Handles sequence overflow and clock rollback. */
public class SnowflakeId {
    static final long EPOCH = 1_700_000_000_000L; private final long worker; private final LongSupplier clock; private long lastTs = -1, seq;
    public SnowflakeId(long worker, LongSupplier clock) { if (worker < 0 || worker > 1023) throw new IllegalArgumentException(); this.worker = worker; this.clock = clock; }
    public synchronized long next() {
        long ts = clock.getAsLong();
        if (ts < lastTs) throw new IllegalStateException("clock moved backwards by " + (lastTs - ts) + "ms");        // refuse rather than risk duplicates
        if (ts == lastTs) { seq = (seq + 1) & 4095; if (seq == 0) { while ((ts = clock.getAsLong()) <= lastTs) Thread.onSpinWait(); } } else seq = 0;   // overflow -> wait next ms
        lastTs = ts; return ((ts - EPOCH) << 22) | (worker << 12) | seq;
    }
    public static void main(String[] args) throws Exception {
        SnowflakeId g = new SnowflakeId(7, System::currentTimeMillis); Set<Long> seen = ConcurrentHashMap.newKeySet(); ExecutorService ex = Executors.newFixedThreadPool(8); List<Future<?>> fs = new ArrayList<>();
        for (int t = 0; t < 8; t++) fs.add(ex.submit(() -> { for (int i = 0; i < 20_000; i++) T.check(seen.add(g.next()), "unique"); })); for (Future<?> f : fs) f.get(); ex.shutdown();
        T.eq(160_000, seen.size(), "160k unique ids");
        long[] now = {EPOCH + 1000}; SnowflakeId h = new SnowflakeId(1, () -> now[0]); long a = h.next(); now[0]--; try { h.next(); T.check(false, "rollback"); } catch (IllegalStateException ok) { }
        now[0] += 2; T.check(h.next() > a, "time-sortable");
    }
}
