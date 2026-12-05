package com.sd.hld.distributed;

import com.sd.common.T;
import java.util.*;

/**
 * CRDTs (Conflict-free Replicated Data Types): replicas update independently, then MERGE; merge is commutative, associative, idempotent => all replicas converge without coordination
 * (Riak, Redis Enterprise, collaborative editors, shopping carts). Implemented: G-Counter, PN-Counter, LWW-Register, OR-Set (add-wins).
 */
public class Crdts {
    static class GCounter { final Map<String, Long> m = new HashMap<>(); void inc(String node) { m.merge(node, 1L, Long::sum); } long value() { return m.values().stream().mapToLong(x -> x).sum(); }
        GCounter merge(GCounter o) { GCounter r = new GCounter(); r.m.putAll(m); o.m.forEach((k, v) -> r.m.merge(k, v, Math::max)); return r; } }
    static class PNCounter { final GCounter p = new GCounter(), n = new GCounter(); void inc(String x) { p.inc(x); } void dec(String x) { n.inc(x); } long value() { return p.value() - n.value(); }
        PNCounter merge(PNCounter o) { PNCounter r = new PNCounter(); r.p.m.putAll(p.merge(o.p).m); r.n.m.putAll(n.merge(o.n).m); return r; } }
    static class LwwRegister<V> { V value; long ts; String node = "";
        void set(V v, long ts, String node) { if (ts > this.ts || (ts == this.ts && node.compareTo(this.node) > 0)) { value = v; this.ts = ts; this.node = node; } }
        LwwRegister<V> merge(LwwRegister<V> o) { LwwRegister<V> r = new LwwRegister<>(); r.set(value, ts, node); r.set(o.value, o.ts, o.node); return r; } }
    static class OrSet<E> {                                                                                      // each add gets a unique tag; remove deletes only OBSERVED tags => concurrent add wins
        final Map<E, Set<String>> adds = new HashMap<>(); final Set<String> removed = new HashSet<>(); private int seq;
        void add(E e, String node) { adds.computeIfAbsent(e, k -> new HashSet<>()).add(node + ":" + (++seq)); }
        void remove(E e) { Set<String> tags = adds.getOrDefault(e, Set.of()); removed.addAll(tags); }
        boolean contains(E e) { return adds.getOrDefault(e, Set.of()).stream().anyMatch(t -> !removed.contains(t)); }
        OrSet<E> merge(OrSet<E> o) { OrSet<E> r = new OrSet<>(); for (var s : List.of(this, o)) { s.adds.forEach((k, v) -> r.adds.computeIfAbsent(k, x -> new HashSet<>()).addAll(v)); r.removed.addAll(s.removed); } return r; }
    }
    public static void main(String[] args) {
        GCounter a = new GCounter(), b = new GCounter(); for (int i = 0; i < 3; i++) a.inc("A"); for (int i = 0; i < 5; i++) b.inc("B");
        T.eq(8L, a.merge(b).value(), "G-counter union"); T.eq(a.merge(b).value(), b.merge(a).value(), "commutative"); T.eq(8L, a.merge(b).merge(b).value(), "idempotent: duplicate delivery harmless");
        PNCounter c = new PNCounter(), d = new PNCounter(); c.inc("A"); c.inc("A"); d.dec("B"); T.eq(1L, c.merge(d).value(), "PN-counter");
        LwwRegister<String> r1 = new LwwRegister<>(), r2 = new LwwRegister<>(); r1.set("x", 10, "A"); r2.set("y", 20, "B"); T.eq("y", r1.merge(r2).value, "LWW later timestamp wins (clock skew can lose writes!)");
        OrSet<String> s1 = new OrSet<>(), s2 = new OrSet<>(); s1.add("milk", "A"); OrSet<String> s2copy = s1.merge(s2); s2copy.remove("milk");   // replica 2 removes milk
        s1.add("milk", "A");                                                                                        // concurrently replica 1 re-adds milk
        T.check(s1.merge(s2copy).contains("milk"), "concurrent add wins over remove (add-wins OR-Set)");
        OrSet<String> t1 = new OrSet<>(); t1.add("egg", "A"); OrSet<String> t2 = t1.merge(new OrSet<>()); t2.remove("egg"); T.check(!t1.merge(t2).contains("egg"), "remove of observed add works");
    }
}
