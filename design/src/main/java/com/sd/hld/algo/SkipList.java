package com.sd.hld.algo;

import com.sd.common.T;
import java.util.*;

/** Skip list: probabilistic balanced ordered structure, O(log n) expected. Backbone of Redis sorted sets & LevelDB/RocksDB memtables (lock-free friendly). */
public class SkipList<K extends Comparable<K>, V> {
    private static final int MAX = 16; private final Random rnd = new Random(42); private int level = 1, size;
    private class Node { final K k; V v; final Node[] next; @SuppressWarnings("unchecked") Node(K k, V v, int lvl) { this.k = k; this.v = v; next = (Node[]) java.lang.reflect.Array.newInstance(Node.class, lvl); } }
    private final Node head = new Node(null, null, MAX);
    private int randomLevel() { int l = 1; while (l < MAX && rnd.nextBoolean()) l++; return l; }
    @SuppressWarnings("unchecked")
    public void put(K k, V v) {
        Node[] update = (Node[]) java.lang.reflect.Array.newInstance(Node.class, MAX); Node x = head;
        for (int i = level - 1; i >= 0; i--) { while (x.next[i] != null && x.next[i].k.compareTo(k) < 0) x = x.next[i]; update[i] = x; }
        Node cand = x.next[0]; if (cand != null && cand.k.compareTo(k) == 0) { cand.v = v; return; }
        int lvl = randomLevel(); if (lvl > level) { for (int i = level; i < lvl; i++) update[i] = head; level = lvl; }
        Node n = new Node(k, v, lvl); for (int i = 0; i < lvl; i++) { n.next[i] = update[i].next[i]; update[i].next[i] = n; } size++;
    }
    public V get(K k) { Node x = head; for (int i = level - 1; i >= 0; i--) while (x.next[i] != null && x.next[i].k.compareTo(k) < 0) x = x.next[i]; x = x.next[0]; return x != null && x.k.compareTo(k) == 0 ? x.v : null; }
    public boolean remove(K k) {
        @SuppressWarnings("unchecked") Node[] update = (Node[]) java.lang.reflect.Array.newInstance(Node.class, MAX); Node x = head;
        for (int i = level - 1; i >= 0; i--) { while (x.next[i] != null && x.next[i].k.compareTo(k) < 0) x = x.next[i]; update[i] = x; }
        x = x.next[0]; if (x == null || x.k.compareTo(k) != 0) return false;
        for (int i = 0; i < level; i++) if (update[i].next[i] == x) update[i].next[i] = x.next[i]; size--; return true;
    }
    public List<K> range(K from, K to) { List<K> out = new ArrayList<>(); Node x = head; for (int i = level - 1; i >= 0; i--) while (x.next[i] != null && x.next[i].k.compareTo(from) < 0) x = x.next[i];
        for (x = x.next[0]; x != null && x.k.compareTo(to) <= 0; x = x.next[0]) out.add(x.k); return out; }
    public int size() { return size; }
    public static void main(String[] args) {
        SkipList<Integer, String> s = new SkipList<>(); List<Integer> keys = new ArrayList<>(); for (int i = 0; i < 5000; i++) keys.add(i); Collections.shuffle(keys, new Random(3)); for (int k : keys) s.put(k, "v" + k);
        T.eq(5000, s.size(), "size"); T.eq("v123", s.get(123), "get"); T.check(s.remove(123) && s.get(123) == null, "remove"); T.eq(List.of(10, 11, 12), s.range(10, 12), "range scan in order");
    }
}
