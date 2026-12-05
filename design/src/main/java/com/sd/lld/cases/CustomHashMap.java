package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD classic: implement HashMap. Separate chaining, power-of-two table with bit-mask index, hash spreading, resize at load factor 0.75. */
public class CustomHashMap<K, V> {
    private static class Node<K, V> { final K k; V v; Node<K, V> next; final int h; Node(K k, V v, int h, Node<K, V> n) { this.k = k; this.v = v; this.h = h; next = n; } }
    private Node<K, V>[] table; private int size;
    @SuppressWarnings("unchecked") public CustomHashMap() { table = (Node<K, V>[]) new Node[16]; }
    private static int hash(Object k) { int h = k == null ? 0 : k.hashCode(); return h ^ (h >>> 16); }          // mix high bits into low bits
    public V put(K k, V v) {
        int h = hash(k), i = h & (table.length - 1);
        for (Node<K, V> n = table[i]; n != null; n = n.next) if (n.h == h && Objects.equals(n.k, k)) { V old = n.v; n.v = v; return old; }
        table[i] = new Node<>(k, v, h, table[i]); if (++size > table.length * 3 / 4) resize(); return null;
    }
    public V get(K k) { int h = hash(k); for (Node<K, V> n = table[h & (table.length - 1)]; n != null; n = n.next) if (n.h == h && Objects.equals(n.k, k)) return n.v; return null; }
    public V remove(K k) {
        int h = hash(k), i = h & (table.length - 1); Node<K, V> prev = null;
        for (Node<K, V> n = table[i]; n != null; prev = n, n = n.next) if (n.h == h && Objects.equals(n.k, k)) { if (prev == null) table[i] = n.next; else prev.next = n.next; size--; return n.v; }
        return null;
    }
    @SuppressWarnings("unchecked") private void resize() {
        Node<K, V>[] old = table; table = (Node<K, V>[]) new Node[old.length * 2];
        for (Node<K, V> head : old) for (Node<K, V> n = head; n != null; ) { Node<K, V> nx = n.next; int i = n.h & (table.length - 1); n.next = table[i]; table[i] = n; n = nx; }
    }
    public int size() { return size; }
    public static void main(String[] args) {
        CustomHashMap<Object, Integer> m = new CustomHashMap<>(); for (int i = 0; i < 10_000; i++) m.put("k" + i, i); m.put(null, -1);
        T.eq(10_001, m.size(), "size after resizes"); T.eq(777, m.get("k777"), "get"); T.eq(-1, m.get(null), "null key"); T.eq(5, m.remove("k5"), "remove"); T.eq(null, m.get("k5"), "gone");
        T.eq(1, m.put("k1", 99), "overwrite returns old");
    }
}
