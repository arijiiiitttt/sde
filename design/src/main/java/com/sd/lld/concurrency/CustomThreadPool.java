package com.sd.lld.concurrency;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** A minimal fixed thread pool: worker threads pull Runnables from a blocking queue; graceful shutdown. */
public class CustomThreadPool {
    private final BlockingQueue<Runnable> queue; private final List<Thread> workers = new ArrayList<>();
    private volatile boolean shutdown;
    public CustomThreadPool(int n, int queueCap) {
        queue = new LinkedBlockingQueue<>(queueCap);
        for (int i = 0; i < n; i++) {
            Thread t = new Thread(() -> {
                while (!shutdown || !queue.isEmpty()) {
                    try { Runnable r = queue.poll(50, TimeUnit.MILLISECONDS); if (r != null) r.run(); }
                    catch (InterruptedException e) { return; }
                    catch (RuntimeException e) { /* never let a task kill the worker */ }
                }
            }, "worker-" + i);
            t.start(); workers.add(t);
        }
    }
    public void execute(Runnable r) {
        if (shutdown) throw new RejectedExecutionException("shutdown");
        if (!queue.offer(r)) throw new RejectedExecutionException("queue full (backpressure)");   // reject policy
    }
    public void shutdownAndAwait() throws InterruptedException { shutdown = true; for (Thread t : workers) t.join(); }

    public static void main(String[] args) throws Exception {
        CustomThreadPool pool = new CustomThreadPool(4, 10_000); AtomicInteger done = new AtomicInteger();
        for (int i = 0; i < 5000; i++) pool.execute(done::incrementAndGet);
        pool.execute(() -> { throw new RuntimeException("boom"); });
        pool.shutdownAndAwait();
        T.eq(5000, done.get(), "all tasks ran");
        try { pool.execute(() -> {}); T.check(false, "reject after shutdown"); } catch (RejectedExecutionException ok) { }
    }
}
