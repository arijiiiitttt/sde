package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: LRU cache, O(1) get/put with HashMap + doubly linked list (sentinels avoid null checks). Thread-safe via synchronized. */
public class LruCache<K, V> {
    private class Node { K k; V v; Node prev, next; Node(K k, V v) { this.k = k; this.v = v; } }
    private final int cap; private final Map<K, Node> map = new HashMap<>(); private final Node head = new Node(null, null), tail = new Node(null, null);
    public LruCache(int cap) { this.cap = cap; head.next = tail; tail.prev = head; }
    private void unlink(Node n) { n.prev.next = n.next; n.next.prev = n.prev; }
    private void addFront(Node n) { n.next = head.next; n.prev = head; head.next.prev = n; head.next = n; }
    public synchronized V get(K k) { Node n = map.get(k); if (n == null) return null; unlink(n); addFront(n); return n.v; }
    public synchronized void put(K k, V v) {
        Node n = map.get(k);
        if (n != null) { n.v = v; unlink(n); addFront(n); return; }
        if (map.size() == cap) { Node lru = tail.prev; unlink(lru); map.remove(lru.k); }
        n = new Node(k, v); map.put(k, n); addFront(n);
    }
    public synchronized int size() { return map.size(); }
    public static void main(String[] args) {
        LruCache<Integer, String> c = new LruCache<>(2); c.put(1, "a"); c.put(2, "b"); c.get(1); c.put(3, "c");
        T.eq(null, c.get(2), "2 was LRU -> evicted"); T.eq("a", c.get(1), "1 kept"); T.eq("c", c.get(3), "3 present"); T.eq(2, c.size(), "size");
        // Shortcut in interviews: new LinkedHashMap<>(16, .75f, true){ removeEldestEntry -> size()>cap }
    }
}
