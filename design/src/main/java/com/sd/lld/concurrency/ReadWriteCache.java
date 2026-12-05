package com.sd.lld.concurrency;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.locks.*;

/** Read-heavy cache: ReadWriteLock (many readers / one writer) and StampedLock optimistic reads. */
public class ReadWriteCache<K, V> {
    private final Map<K, V> map = new HashMap<>(); private final ReadWriteLock rw = new ReentrantReadWriteLock();
    public V get(K k) { rw.readLock().lock(); try { return map.get(k); } finally { rw.readLock().unlock(); } }
    public void put(K k, V v) { rw.writeLock().lock(); try { map.put(k, v); } finally { rw.writeLock().unlock(); } }

    static class Point {                                   // StampedLock: optimistic read avoids locking in the common case
        private double x, y; private final StampedLock sl = new StampedLock();
        void move(double dx, double dy) { long s = sl.writeLock(); try { x += dx; y += dy; } finally { sl.unlockWrite(s); } }
        double dist() {
            long s = sl.tryOptimisticRead(); double cx = x, cy = y;
            if (!sl.validate(s)) { s = sl.readLock(); try { cx = x; cy = y; } finally { sl.unlockRead(s); } }
            return Math.sqrt(cx * cx + cy * cy);
        }
    }
    public static void main(String[] args) throws Exception {
        ReadWriteCache<String, Integer> c = new ReadWriteCache<>(); c.put("a", 1); T.eq(1, c.get("a"), "rw cache");
        Point p = new Point(); p.move(3, 4); T.eq(5.0, p.dist(), "stamped");
    }
}
