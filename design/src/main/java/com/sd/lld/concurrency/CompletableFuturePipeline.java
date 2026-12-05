package com.sd.lld.concurrency;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;

/** Async composition: fan-out, fan-in, timeouts and fallbacks (typical API-aggregation backend). */
public class CompletableFuturePipeline {
    static CompletableFuture<String> call(String svc, int ms, boolean fail, ExecutorService ex) {
        return CompletableFuture.supplyAsync(() -> { T.sleep(ms); if (fail) throw new IllegalStateException(svc + " down"); return svc + "-data"; }, ex);
    }
    public static void main(String[] args) throws Exception {
        ExecutorService ex = Executors.newFixedThreadPool(4);
        var user = call("user", 20, false, ex); var orders = call("orders", 30, false, ex);
        var recs = call("recs", 10, true, ex).exceptionally(t -> "recs-fallback");                    // graceful degradation
        var slow = call("slow", 2000, false, ex).completeOnTimeout("slow-timeout", 100, TimeUnit.MILLISECONDS); // bounded latency
        String page = user.thenCombine(orders, (u, o) -> u + "|" + o).thenCombine(recs, (a, r) -> a + "|" + r).thenCombine(slow, (a, s) -> a + "|" + s).get(3, TimeUnit.SECONDS);
        T.eq("user-data|orders-data|recs-fallback|slow-timeout", page, "aggregated");
        CompletableFuture<Object> any = CompletableFuture.anyOf(call("a", 200, false, ex), call("b", 10, false, ex));
        T.eq("b-data", any.get(), "first wins (hedged request)");
        ex.shutdownNow();
    }
}
