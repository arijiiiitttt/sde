package com.sd.lld.concurrency;

import com.sd.common.T;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** volatile (visibility), CAS loops (lock-free), LongAdder (contention), ABA problem & AtomicStampedReference. */
public class AtomicsAndMemoryModel {
    static volatile boolean stop;                                   // without volatile the reader may never see the write

    static class LockFreeStack<E> {                                // Treiber stack: CAS on head
        private record Node<E>(E v, Node<E> next) {}
        private final AtomicReference<Node<E>> head = new AtomicReference<>();
        void push(E e) { Node<E> h; Node<E> n; do { h = head.get(); n = new Node<>(e, h); } while (!head.compareAndSet(h, n)); }
        E pop() { Node<E> h; do { h = head.get(); if (h == null) return null; } while (!head.compareAndSet(h, h.next())); return h.v(); }
    }
    public static void main(String[] args) throws Exception {
        Thread t = new Thread(() -> { long spins = 0; while (!stop) spins++; }); t.start(); T.sleep(20); stop = true; t.join(1000);
        T.check(!t.isAlive(), "volatile write became visible");
        LongAdder adder = new LongAdder(); AtomicLong atomic = new AtomicLong(); LockFreeStack<Integer> st = new LockFreeStack<>();
        ExecutorService ex = Executors.newFixedThreadPool(8); CountDownLatch l = new CountDownLatch(8);
        for (int i = 0; i < 8; i++) ex.submit(() -> { for (int j = 0; j < 10_000; j++) { adder.increment(); atomic.incrementAndGet(); st.push(j); } l.countDown(); });
        l.await(); ex.shutdown();
        T.eq(80_000L, adder.sum(), "LongAdder"); T.eq(80_000L, atomic.get(), "AtomicLong");
        int popped = 0; while (st.pop() != null) popped++; T.eq(80_000, popped, "lock-free stack lost nothing");
        AtomicStampedReference<String> ref = new AtomicStampedReference<>("A", 0); int[] stamp = new int[1];
        String cur = ref.get(stamp); ref.compareAndSet("A", "B", 0, 1); ref.compareAndSet("B", "A", 1, 2);   // A->B->A
        T.check(!ref.compareAndSet(cur, "C", stamp[0], stamp[0] + 1), "stamp defeats ABA");
    }
}
