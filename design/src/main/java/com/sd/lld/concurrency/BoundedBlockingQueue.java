package com.sd.lld.concurrency;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.locks.*;
import java.util.concurrent.*;

/** Classic producer/consumer buffer built from Lock + two Conditions (what ArrayBlockingQueue does internally). */
public class BoundedBlockingQueue<E> {
    private final Object[] items; private int head, tail, count;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition(), notEmpty = lock.newCondition();
    public BoundedBlockingQueue(int capacity) { items = new Object[capacity]; }

    public void put(E e) throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (count == items.length) notFull.await();           // while, never if (spurious wakeups)
            items[tail] = e; tail = (tail + 1) % items.length; count++;
            notEmpty.signal();
        } finally { lock.unlock(); }
    }
    @SuppressWarnings("unchecked")
    public E take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (count == 0) notEmpty.await();
            E e = (E) items[head]; items[head] = null; head = (head + 1) % items.length; count--;
            notFull.signal();
            return e;
        } finally { lock.unlock(); }
    }

    public static void main(String[] args) throws Exception {
        BoundedBlockingQueue<Integer> q = new BoundedBlockingQueue<>(3);
        int producers = 3, perProducer = 1000; ExecutorService ex = Executors.newFixedThreadPool(6);
        for (int p = 0; p < producers; p++) ex.submit(() -> { for (int i = 1; i <= perProducer; i++) q.put(i); return null; });
        List<Future<Long>> sums = new ArrayList<>();
        for (int c = 0; c < 3; c++) sums.add(ex.submit(() -> { long s = 0; for (int i = 0; i < perProducer; i++) s += q.take(); return s; }));
        long total = 0; for (Future<Long> f : sums) total += f.get();
        ex.shutdown();
        T.eq(3L * (1000L * 1001 / 2), total, "every produced item consumed exactly once");
    }
}
