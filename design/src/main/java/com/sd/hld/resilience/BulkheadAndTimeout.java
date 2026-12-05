package com.sd.hld.resilience;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Bulkhead = isolate resources per dependency so one slow service can't exhaust all threads (ship compartments). Plus timeouts and hedged requests to cut tail latency. */
public class BulkheadAndTimeout {
    static class Bulkhead {
        private final Semaphore permits; Bulkhead(int max) { permits = new Semaphore(max); }
        <V> V call(Callable<V> c) throws Exception { if (!permits.tryAcquire()) throw new RejectedExecutionException("bulkhead full"); try { return c.call(); } finally { permits.release(); } }
    }
    static <V> V withTimeout(Callable<V> c, long ms, ExecutorService ex) throws Exception {
        Future<V> f = ex.submit(c); try { return f.get(ms, TimeUnit.MILLISECONDS); } catch (TimeoutException e) { f.cancel(true); throw e; }
    }
    static <V> V hedged(Callable<V> c, long hedgeAfterMs, ExecutorService ex) throws Exception {            // send a 2nd request if the 1st is slow; first response wins
        CompletableFuture<V> first = CompletableFuture.supplyAsync(() -> { try { return c.call(); } catch (Exception e) { throw new CompletionException(e); } }, ex);
        try { return first.get(hedgeAfterMs, TimeUnit.MILLISECONDS); } catch (TimeoutException slow) {
            CompletableFuture<V> second = CompletableFuture.supplyAsync(() -> { try { return c.call(); } catch (Exception e) { throw new CompletionException(e); } }, ex);
            return (V) CompletableFuture.anyOf(first, second).get(); }
    }
    public static void main(String[] args) throws Exception {
        ExecutorService ex = Executors.newCachedThreadPool(); Bulkhead payments = new Bulkhead(2); CountDownLatch inside = new CountDownLatch(2), release = new CountDownLatch(1);
        for (int i = 0; i < 2; i++) ex.submit(() -> payments.call(() -> { inside.countDown(); release.await(); return 1; })); inside.await();
        try { payments.call(() -> 1); T.check(false, "must be rejected"); } catch (RejectedExecutionException ok) { } release.countDown();
        try { withTimeout(() -> { Thread.sleep(2000); return 1; }, 50, ex); T.check(false, "timeout"); } catch (TimeoutException ok) { }
        AtomicInteger calls = new AtomicInteger(); String r = hedged(() -> { if (calls.incrementAndGet() == 1) Thread.sleep(500); return "fast"; }, 30, ex);
        T.eq("fast", r, "hedge beat the slow first attempt"); ex.shutdownNow();
    }
}
