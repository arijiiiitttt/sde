package com.sd.lld.concurrency;

import com.sd.common.T;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;

/** Bank transfer without deadlock: (1) consistent lock ordering, (2) tryLock with timeout + retry. */
public class DeadlockAvoidance {
    static class Account {
        final int id; long balance; final ReentrantLock lock = new ReentrantLock();
        Account(int id, long b) { this.id = id; balance = b; }
    }
    static boolean transfer(Account from, Account to, long amt) {
        Account first = from.id < to.id ? from : to, second = first == from ? to : from;          // ordering by id
        first.lock.lock();
        try { second.lock.lock(); try { if (from.balance < amt) return false; from.balance -= amt; to.balance += amt; return true; } finally { second.lock.unlock(); } }
        finally { first.lock.unlock(); }
    }
    static boolean transferTry(Account from, Account to, long amt) throws InterruptedException { // alternative: back off instead of waiting forever
        if (from.lock.tryLock(50, TimeUnit.MILLISECONDS)) {
            try { if (to.lock.tryLock(50, TimeUnit.MILLISECONDS)) { try { from.balance -= amt; to.balance += amt; return true; } finally { to.lock.unlock(); } } }
            finally { from.lock.unlock(); }
        }
        return false; // caller retries with jitter
    }
    public static void main(String[] args) throws Exception {
        Account a = new Account(1, 1000), b = new Account(2, 1000); ExecutorService ex = Executors.newFixedThreadPool(2);
        Future<?> f1 = ex.submit(() -> { for (int i = 0; i < 5000; i++) transfer(a, b, 1); });
        Future<?> f2 = ex.submit(() -> { for (int i = 0; i < 5000; i++) transfer(b, a, 1); });   // opposite direction = classic deadlock
        f1.get(10, TimeUnit.SECONDS); f2.get(10, TimeUnit.SECONDS); ex.shutdown();
        T.eq(2000L, a.balance + b.balance, "money conserved, no deadlock");
        T.check(transferTry(a, b, 1), "tryLock path");
    }
}
