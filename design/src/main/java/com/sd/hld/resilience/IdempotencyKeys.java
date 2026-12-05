package com.sd.hld.resilience;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Idempotency keys (Stripe-style): client sends a unique key per logical operation; server executes ONCE and replays the stored response for retries/duplicates - even concurrent ones. */
public class IdempotencyKeys {
    private final ConcurrentHashMap<String, CompletableFuture<String>> store = new ConcurrentHashMap<>();
    String execute(String key, java.util.function.Supplier<String> op) {
        CompletableFuture<String> mine = new CompletableFuture<>(), prev = store.putIfAbsent(key, mine);
        if (prev != null) return prev.join();                                      // duplicate: wait for / replay original result
        try { String r = op.get(); mine.complete(r); return r; } catch (RuntimeException e) { store.remove(key); mine.completeExceptionally(e); throw e; }   // failures may be retried
    }
    public static void main(String[] args) throws Exception {
        IdempotencyKeys api = new IdempotencyKeys(); AtomicInteger charges = new AtomicInteger(); ExecutorService ex = Executors.newFixedThreadPool(16); List<Future<String>> fs = new ArrayList<>();
        for (int i = 0; i < 50; i++) fs.add(ex.submit(() -> api.execute("order-123", () -> { T.sleep(30); return "charge-" + charges.incrementAndGet(); })));
        Set<String> results = new HashSet<>(); for (Future<String> f : fs) results.add(f.get()); ex.shutdown();
        T.eq(1, charges.get(), "customer charged exactly once"); T.eq(Set.of("charge-1"), results, "everyone sees the same response");
    }
}
