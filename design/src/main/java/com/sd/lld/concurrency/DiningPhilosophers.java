package com.sd.lld.concurrency;

import com.sd.common.T;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.*;

/** Deadlock avoidance by global lock ordering: always pick up the lower-numbered fork first. */
public class DiningPhilosophers {
    public static void main(String[] args) throws Exception {
        int n = 5; ReentrantLock[] forks = new ReentrantLock[n]; for (int i = 0; i < n; i++) forks[i] = new ReentrantLock();
        AtomicInteger meals = new AtomicInteger(); ExecutorService ex = Executors.newFixedThreadPool(n);
        for (int p = 0; p < n; p++) {
            final int id = p;
            ex.submit(() -> {
                int a = Math.min(id, (id + 1) % n), b = Math.max(id, (id + 1) % n);   // resource ordering breaks circular wait
                for (int m = 0; m < 200; m++) { forks[a].lock(); forks[b].lock(); try { meals.incrementAndGet(); } finally { forks[b].unlock(); forks[a].unlock(); } }
            });
        }
        ex.shutdown(); T.check(ex.awaitTermination(10, TimeUnit.SECONDS), "no deadlock"); T.eq(1000, meals.get(), "all meals eaten");
    }
}
