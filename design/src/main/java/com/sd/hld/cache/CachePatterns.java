package com.sd.hld.cache;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/**
 * Caching strategies & their trade-offs (all against a counting fake DB):
 *  Cache-Aside    : app reads cache, on miss loads DB and fills cache; writes go to DB + INVALIDATE cache. (default; Memcached/Redis)
 *  Read-Through   : cache itself loads on miss.     Write-Through: write cache+DB synchronously (consistent, slower).
 *  Write-Back     : write cache, flush DB later in batches (fast, risk of data loss on crash).   Write-Around: write DB only, skip cache.
 *  SingleFlight   : de-duplicate concurrent loads of the same key (prevents cache stampede / thundering herd).
 */
public class CachePatterns {
    static class Db { final Map<String, String> rows = new ConcurrentHashMap<>(); final AtomicInteger reads = new AtomicInteger(), writes = new AtomicInteger();
        String read(String k) { reads.incrementAndGet(); T.sleep(5); return rows.get(k); } void write(String k, String v) { writes.incrementAndGet(); rows.put(k, v); } }

    static class CacheAside {
        final Map<String, String> cache = new ConcurrentHashMap<>(); final Db db; CacheAside(Db db) { this.db = db; }
        String get(String k) { String v = cache.get(k); if (v == null) { v = db.read(k); if (v != null) cache.put(k, v); } return v; }
        void put(String k, String v) { db.write(k, v); cache.remove(k); }                  // invalidate, don't update: avoids race that leaves stale data
    }
    static class WriteThrough { final Map<String, String> cache = new ConcurrentHashMap<>(); final Db db; WriteThrough(Db db) { this.db = db; }
        void put(String k, String v) { db.write(k, v); cache.put(k, v); } String get(String k) { return cache.computeIfAbsent(k, db::read); } }
    static class WriteBack {
        final Map<String, String> cache = new ConcurrentHashMap<>(); final Set<String> dirty = ConcurrentHashMap.newKeySet(); final Db db; WriteBack(Db db) { this.db = db; }
        void put(String k, String v) { cache.put(k, v); dirty.add(k); }                    // coalesces many writes to the same key into one DB write
        void flush() { for (String k : new ArrayList<>(dirty)) { db.write(k, cache.get(k)); dirty.remove(k); } }
    }
    static class SingleFlight<V> {
        private final ConcurrentHashMap<String, CompletableFuture<V>> inFlight = new ConcurrentHashMap<>();
        V load(String key, Supplier<V> loader) {
            CompletableFuture<V> mine = new CompletableFuture<>(), existing = inFlight.putIfAbsent(key, mine);
            if (existing != null) return existing.join();                                  // followers wait for the leader's result
            try { V v = loader.get(); mine.complete(v); return v; } catch (RuntimeException e) { mine.completeExceptionally(e); throw e; } finally { inFlight.remove(key); }
        }
    }
    public static void main(String[] args) throws Exception {
        Db db = new Db(); db.rows.put("a", "1"); CacheAside ca = new CacheAside(db);
        ca.get("a"); ca.get("a"); T.eq(1, db.reads.get(), "second read served from cache"); ca.put("a", "2"); T.eq("2", ca.get("a"), "invalidate then reload"); T.eq(2, db.reads.get(), "reload after invalidation");
        Db db2 = new Db(); WriteBack wb = new WriteBack(db2); for (int i = 0; i < 1000; i++) wb.put("hot", "v" + i); wb.flush(); T.eq(1, db2.writes.get(), "1000 writes coalesced into 1 DB write"); T.eq("v999", db2.rows.get("hot"), "latest value flushed");
        Db db3 = new Db(); db3.rows.put("x", "1"); WriteThrough wt = new WriteThrough(db3); wt.put("y", "2"); T.eq(1, db3.writes.get(), "write-through hits DB synchronously");
        // Thundering herd: 100 concurrent misses for the same key => only 1 DB read
        Db db4 = new Db(); db4.rows.put("hot", "v"); SingleFlight<String> sf = new SingleFlight<>(); ExecutorService ex = Executors.newFixedThreadPool(32); List<Future<String>> fs = new ArrayList<>();
        for (int i = 0; i < 100; i++) fs.add(ex.submit(() -> sf.load("hot", () -> { T.sleep(100); return db4.read("hot"); })));
        for (Future<String> f : fs) T.eq("v", f.get(), "all callers get the value"); ex.shutdown(); T.check(db4.reads.get() <= 5, "stampede collapsed: DB reads=" + db4.reads.get() + " (without single-flight: ~100)");
    }
}
