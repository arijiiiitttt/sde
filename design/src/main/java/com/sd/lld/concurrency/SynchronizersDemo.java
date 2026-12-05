package com.sd.lld.concurrency;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** CountDownLatch (wait for N events), CyclicBarrier (N threads meet), Semaphore (N permits), Phaser omitted for brevity. */
public class SynchronizersDemo {
    public static void main(String[] args) throws Exception {
        ExecutorService ex = Executors.newFixedThreadPool(8);
        // 1) CountDownLatch: main waits until 5 workers finished warm-up.
        CountDownLatch ready = new CountDownLatch(5);
        for (int i = 0; i < 5; i++) ex.submit(ready::countDown);
        T.check(ready.await(2, TimeUnit.SECONDS), "latch released");
        // 2) CyclicBarrier: all 3 threads finish phase 1 before any starts phase 2; barrier action runs once per trip.
        AtomicInteger phase1 = new AtomicInteger(), violations = new AtomicInteger(), trips = new AtomicInteger();
        CyclicBarrier barrier = new CyclicBarrier(3, trips::incrementAndGet);
        List<Future<?>> fs = new ArrayList<>();
        for (int i = 0; i < 3; i++) fs.add(ex.submit(() -> { phase1.incrementAndGet(); barrier.await(); if (phase1.get() != 3) violations.incrementAndGet(); return null; }));
        for (Future<?> f : fs) f.get();
        T.eq(0, violations.get(), "barrier ordering"); T.eq(1, trips.get(), "barrier tripped once");
        // 3) Semaphore: limit concurrent access to 2 (e.g. connection limit) and record the max concurrency seen.
        Semaphore sem = new Semaphore(2); AtomicInteger cur = new AtomicInteger(), max = new AtomicInteger(); fs.clear();
        for (int i = 0; i < 6; i++) fs.add(ex.submit(() -> { sem.acquire(); try { int c = cur.incrementAndGet(); max.accumulateAndGet(c, Math::max); T.sleep(20); cur.decrementAndGet(); } finally { sem.release(); } return null; }));
        for (Future<?> f : fs) f.get();
        T.check(max.get() <= 2, "never more than 2 concurrent, saw " + max.get());
        ex.shutdown();
    }
}
