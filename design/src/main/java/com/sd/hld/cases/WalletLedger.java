package com.sd.hld.cases;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * HLD case: Payments/Wallet core. Principles: money as integer minor units; DOUBLE-ENTRY ledger (every transfer = debit + credit, sum always 0);
 * idempotency key per transfer (client retries are safe); atomic with ordered locking (no deadlock); balances never negative; immutable append-only journal = audit trail.
 */
public class WalletLedger {
    record Entry(String txId, String account, long delta) {}
    private final Map<String, Long> balance = new HashMap<>(); private final Map<String, ReentrantLock> locks = new ConcurrentHashMap<>(); private final List<Entry> journal = Collections.synchronizedList(new ArrayList<>());
    private final ConcurrentHashMap<String, String> idem = new ConcurrentHashMap<>();
    void open(String acct, long initial) { balance.put(acct, initial); locks.put(acct, new ReentrantLock()); journal.add(new Entry("open", acct, initial)); }
    String transfer(String idemKey, String from, String to, long amt) {
        String prior = idem.get(idemKey); if (prior != null) return prior;                                // replay => same answer, no second movement
        ReentrantLock a = locks.get(from.compareTo(to) < 0 ? from : to), b = locks.get(from.compareTo(to) < 0 ? to : from); a.lock(); b.lock();
        try { prior = idem.get(idemKey); if (prior != null) return prior;
            String result; if (balance.get(from) < amt) result = "INSUFFICIENT_FUNDS"; else { balance.merge(from, -amt, Long::sum); balance.merge(to, amt, Long::sum); journal.add(new Entry(idemKey, from, -amt)); journal.add(new Entry(idemKey, to, amt)); result = "OK"; }
            idem.put(idemKey, result); return result; } finally { b.unlock(); a.unlock(); }
    }
    public static void main(String[] args) throws Exception {
        WalletLedger w = new WalletLedger(); for (String a : List.of("A", "B", "C")) w.open(a, 1000);
        T.eq("OK", w.transfer("k1", "A", "B", 300), "transfer"); T.eq("OK", w.transfer("k1", "A", "B", 300), "retry with same key"); T.eq(700L, w.balance.get("A"), "money moved once"); T.eq("INSUFFICIENT_FUNDS", w.transfer("k2", "C", "A", 5000), "no overdraft");
        ExecutorService ex = Executors.newFixedThreadPool(8); AtomicInteger n = new AtomicInteger(); List<Future<?>> fs = new ArrayList<>(); String[] ids = {"A", "B", "C"};
        for (int t = 0; t < 8; t++) fs.add(ex.submit(() -> { Random r = new Random(); for (int i = 0; i < 2000; i++) { String f = ids[r.nextInt(3)], to = ids[r.nextInt(3)]; if (!f.equals(to)) w.transfer("tx" + n.incrementAndGet(), f, to, r.nextInt(50)); } })); for (Future<?> f : fs) f.get(); ex.shutdown();
        T.eq(3000L, w.balance.values().stream().mapToLong(x -> x).sum(), "total money conserved under concurrency"); T.check(w.balance.values().stream().allMatch(x -> x >= 0), "no negative balance");
        T.eq(3000L, w.journal.stream().mapToLong(Entry::delta).sum(), "ledger: sum of journal deltas equals total (double-entry nets to zero)");
    }
}
