package com.sd.lld.patterns.creational;

import com.sd.common.T;
import java.util.concurrent.*;
import java.util.function.Supplier;

/** Object Pool: reuse expensive objects (DB connections, threads, buffers). */
public class ObjectPoolPattern {
    static class Pool<T> {
        private final BlockingQueue<T> idle;
        Pool(int size, Supplier<T> factory) { idle = new ArrayBlockingQueue<>(size); for (int i = 0; i < size; i++) idle.add(factory.get()); }
        T acquire(long timeoutMs) throws InterruptedException {
            T t = idle.poll(timeoutMs, TimeUnit.MILLISECONDS);
            if (t == null) throw new IllegalStateException("pool exhausted");
            return t;
        }
        void release(T t) { idle.offer(t); }
        int available() { return idle.size(); }
    }
    static class Conn { static int ids; final int id = ++ids; }

    public static void main(String[] args) throws Exception {
        Pool<Conn> pool = new Pool<>(2, Conn::new);
        Conn a = pool.acquire(10), b = pool.acquire(10);
        try { pool.acquire(10); T.check(false, "should be exhausted"); } catch (IllegalStateException ok) { }
        pool.release(a); T.eq(1, pool.available(), "released"); T.check(b != null, "b");
    }
}
