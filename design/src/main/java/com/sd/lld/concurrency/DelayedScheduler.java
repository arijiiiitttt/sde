package com.sd.lld.concurrency;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;

/** Task scheduler: one dispatcher thread + DelayQueue (min-heap by trigger time). Supports delay & fixed-rate. */
public class DelayedScheduler {
    private static class Job implements Delayed {
        final long at; final Runnable r; final long period;
        Job(long at, Runnable r, long period) { this.at = at; this.r = r; this.period = period; }
        public long getDelay(TimeUnit u) { return u.convert(at - System.nanoTime(), TimeUnit.NANOSECONDS); }
        public int compareTo(Delayed o) { return Long.compare(at, ((Job) o).at); }
    }
    private final DelayQueue<Job> q = new DelayQueue<>(); private volatile boolean running = true; private final Thread dispatcher;
    private final ExecutorService workers = Executors.newFixedThreadPool(2);
    public DelayedScheduler() {
        dispatcher = new Thread(() -> {
            while (running) {
                try { Job j = q.poll(50, TimeUnit.MILLISECONDS); if (j == null) continue; workers.submit(j.r);
                      if (j.period > 0) q.add(new Job(j.at + j.period, j.r, j.period)); } catch (InterruptedException | RejectedExecutionException e) { return; }
            }
        }); dispatcher.setDaemon(true); dispatcher.start();
    }
    public void schedule(Runnable r, long delayMs) { q.add(new Job(System.nanoTime() + delayMs * 1_000_000, r, 0)); }
    public void scheduleAtFixedRate(Runnable r, long delayMs, long periodMs) { q.add(new Job(System.nanoTime() + delayMs * 1_000_000, r, periodMs * 1_000_000)); }
    public void shutdown() { running = false; workers.shutdownNow(); }

    public static void main(String[] args) throws Exception {
        DelayedScheduler s = new DelayedScheduler(); List<String> order = Collections.synchronizedList(new ArrayList<>());
        s.schedule(() -> order.add("late"), 120); s.schedule(() -> order.add("early"), 30);
        CountDownLatch ticks = new CountDownLatch(3); s.scheduleAtFixedRate(ticks::countDown, 10, 20);
        T.check(ticks.await(2, TimeUnit.SECONDS), "periodic fired 3x"); T.sleep(150);
        T.eq(List.of("early", "late"), order, "ordered by trigger time"); s.shutdown();
    }
}
