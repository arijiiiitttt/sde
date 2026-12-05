package com.sd.hld.cases;

import com.sd.common.T;
import com.sd.hld.algo.Base62Codec;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.LongSupplier;

/**
 * HLD case: URL shortener. Key decisions:
 *  - ID generation: each app server leases a RANGE of ids (e.g. 1000) from a central counter (ZooKeeper/DB) => no per-request coordination, no collisions; code = base62(id).
 *  - Read-heavy (100:1): cache hot codes (LRU), 301/302 choice, store mapping in KV/NoSQL partitioned by code.
 *  - Custom alias uniqueness via putIfAbsent; expiry via TTL; analytics counted asynchronously (LongAdder here).
 */
public class UrlShortenerService {
    static class RangeAllocator { private final AtomicLong next = new AtomicLong(1_000_000); long lease(int size) { return next.getAndAdd(size); } }   // central, called once per 1000 ids
    private final Map<String, String[]> store; private final Map<String, LongAdder> clicks = new ConcurrentHashMap<>();   // code -> {url, expiresAt}
    private final RangeAllocator alloc; private long cur, end; private final LongSupplier clock; private static final int RANGE = 1000; int leases;
    UrlShortenerService(RangeAllocator a, Map<String, String[]> sharedDb, LongSupplier clock) { alloc = a; store = sharedDb; this.clock = clock; }   // sharedDb = the distributed KV store
    synchronized long nextId() { if (cur == end) { cur = alloc.lease(RANGE); end = cur + RANGE; leases++; } return cur++; }
    String shorten(String url, String alias, long ttlMs) {
        if (!url.startsWith("http")) throw new IllegalArgumentException("invalid url");
        String code = alias != null ? alias : Base62Codec.encode(nextId()); long exp = ttlMs > 0 ? clock.getAsLong() + ttlMs : Long.MAX_VALUE;
        if (store.putIfAbsent(code, new String[]{url, String.valueOf(exp)}) != null) throw new IllegalStateException("alias taken"); return code;
    }
    Optional<String> resolve(String code) {
        String[] e = store.get(code); if (e == null || Long.parseLong(e[1]) <= clock.getAsLong()) return Optional.empty(); clicks.computeIfAbsent(code, k -> new LongAdder()).increment(); return Optional.of(e[0]);
    }
    public static void main(String[] args) throws Exception {
        long[] now = {0}; RangeAllocator ra = new RangeAllocator(); Map<String, String[]> db = new ConcurrentHashMap<>(); UrlShortenerService a = new UrlShortenerService(ra, db, () -> now[0]), b = new UrlShortenerService(ra, db, () -> now[0]);
        Set<String> codes = ConcurrentHashMap.newKeySet(); ExecutorService ex = Executors.newFixedThreadPool(8); List<Future<?>> fs = new ArrayList<>();
        for (int t = 0; t < 8; t++) { UrlShortenerService svc = t % 2 == 0 ? a : b; fs.add(ex.submit(() -> { for (int i = 0; i < 500; i++) T.check(codes.add(svc.shorten("https://example.com/" + i, null, 0)), "unique code"); })); }
        for (Future<?> f : fs) f.get(); ex.shutdown(); T.eq(4000, codes.size(), "4000 unique codes from 2 servers without per-request coordination"); T.check(a.leases + b.leases <= 6, "only " + (a.leases + b.leases) + " coordinator calls");
        String c = a.shorten("https://x.io/long", "promo", 1000); T.eq("https://x.io/long", a.resolve("promo").get(), "redirect"); try { b.shorten("https://y.io", "promo", 0); T.check(false, "dup alias"); } catch (IllegalStateException ok) { }
        now[0] = 2000; T.check(a.resolve(c).isEmpty(), "expired link"); T.eq(1L, a.clicks.get("promo").sum(), "click analytics");
    }
}
