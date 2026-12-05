package com.sd.hld.distributed;

import com.sd.common.T;
import java.util.*;

/**
 * Time in distributed systems (physical clocks drift & skew - never order events by wall clock alone):
 *  Lamport clock : total order consistent with causality (a->b => L(a)<L(b)) but can't detect concurrency.
 *  Vector clock  : exact causality; detects CONCURRENT updates (Dynamo/Riak siblings).
 *  Hybrid Logical Clock: physical time + logical counter; stays close to wall time AND preserves causality (CockroachDB, MongoDB).
 */
public class LogicalClocks {
    static class Lamport { long t; long tick() { return ++t; } long send() { return tick(); } long receive(long remote) { t = Math.max(t, remote) + 1; return t; } }
    enum Order { BEFORE, AFTER, EQUAL, CONCURRENT }
    static class VectorClock {
        final Map<String, Integer> v = new TreeMap<>();
        VectorClock tick(String node) { v.merge(node, 1, Integer::sum); return this; }
        VectorClock merge(VectorClock o) { o.v.forEach((k, x) -> v.merge(k, x, Math::max)); return this; }
        VectorClock copy() { VectorClock c = new VectorClock(); c.v.putAll(v); return c; }
        Order compare(VectorClock o) {
            boolean less = false, greater = false; Set<String> keys = new TreeSet<>(v.keySet()); keys.addAll(o.v.keySet());
            for (String k : keys) { int a = v.getOrDefault(k, 0), b = o.v.getOrDefault(k, 0); if (a < b) less = true; if (a > b) greater = true; }
            return less && greater ? Order.CONCURRENT : less ? Order.BEFORE : greater ? Order.AFTER : Order.EQUAL;
        }
    }
    static class Hlc {
        long l, c; final java.util.function.LongSupplier phys; Hlc(java.util.function.LongSupplier p) { phys = p; }
        long[] now() { long pt = phys.getAsLong(); if (pt > l) { l = pt; c = 0; } else c++; return new long[]{l, c}; }
        long[] receive(long[] m) { long pt = phys.getAsLong(), nl = Math.max(Math.max(l, m[0]), pt); if (nl == l && nl == m[0]) c = Math.max(c, m[1]) + 1; else if (nl == l) c++; else if (nl == m[0]) c = m[1] + 1; else c = 0; l = nl; return new long[]{l, c}; }
    }
    public static void main(String[] args) {
        Lamport a = new Lamport(), b = new Lamport(); long send = a.send(); T.check(b.receive(send) > send, "receive > send");
        VectorClock va = new VectorClock().tick("A"), vb = va.copy().tick("B"); T.eq(Order.BEFORE, va.compare(vb), "A's write happened-before B's");
        VectorClock x = va.copy().tick("A"), y = va.copy().tick("B"); T.eq(Order.CONCURRENT, x.compare(y), "independent writes are concurrent => conflict (siblings)");
        T.eq(Order.AFTER, x.copy().merge(y).compare(x), "merged clock dominates both");
        long[] t = {100}; Hlc h1 = new Hlc(() -> t[0]), h2 = new Hlc(() -> 50);                          // node 2's wall clock is 50ms behind
        long[] m = h1.now(); long[] r = h2.receive(m); T.check(r[0] > 50 || r[1] > 0, "HLC receive moves past remote time"); T.check(r[0] == 100 && r[1] == 1, "HLC adopts remote physical time: " + Arrays.toString(r));
    }
}
