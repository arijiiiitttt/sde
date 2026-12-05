package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.LongSupplier;

/** LLD: In-memory KV store with TTL (Redis-lite). Lazy expiry on read + active sweep using a min-heap of expiry times. Injected clock for tests. */
public class KvStoreWithTtl<K, V> {
    private record Entry<V>(V v, long expiresAt) {}
    private final ConcurrentHashMap<K, Entry<V>> map = new ConcurrentHashMap<>(); private final PriorityQueue<Object[]> heap = new PriorityQueue<>(Comparator.comparingLong(a -> (long) a[0])); private final LongSupplier clock;
    KvStoreWithTtl(LongSupplier clock) { this.clock = clock; }
    synchronized void put(K k, V v, long ttlMs) { long exp = ttlMs <= 0 ? Long.MAX_VALUE : clock.getAsLong() + ttlMs; map.put(k, new Entry<>(v, exp)); if (ttlMs > 0) heap.add(new Object[]{exp, k}); }
    V get(K k) { Entry<V> e = map.get(k); if (e == null) return null; if (e.expiresAt() <= clock.getAsLong()) { map.remove(k, e); return null; } return e.v(); }
    @SuppressWarnings("unchecked")
    synchronized int sweep() {                                                  // background janitor: pop everything due; check entry still matches (key may have been overwritten)
        int removed = 0; long now = clock.getAsLong();
        while (!heap.isEmpty() && (long) heap.peek()[0] <= now) { Object[] top = heap.poll(); K k = (K) top[1]; Entry<V> e = map.get(k); if (e != null && e.expiresAt() == (long) top[0]) { map.remove(k); removed++; } }
        return removed;
    }
    public static void main(String[] args) {
        long[] now = {0}; KvStoreWithTtl<String, String> kv = new KvStoreWithTtl<>(() -> now[0]); kv.put("a", "1", 100); kv.put("b", "2", 0); kv.put("c", "3", 50);
        now[0] = 60; T.eq(null, kv.get("c"), "lazy expiry"); T.eq("1", kv.get("a"), "a alive"); kv.put("a", "1b", 1000); now[0] = 150;
        T.eq(0, kv.sweep(), "overwritten key's old heap record ignored"); T.eq("1b", kv.get("a"), "a refreshed"); T.eq("2", kv.get("b"), "no ttl");
    }
}
