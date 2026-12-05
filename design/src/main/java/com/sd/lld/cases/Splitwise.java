package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Splitwise. Money in cents (never double). Split strategies: EQUAL / EXACT / PERCENT. Debt simplification = min-cash-flow greedy. */
public class Splitwise {
    enum SplitType { EQUAL, EXACT, PERCENT }
    private final Map<String, Long> net = new TreeMap<>();                  // +ve: others owe user; -ve: user owes
    void addExpense(String paidBy, long total, SplitType type, List<String> users, List<Long> values) {
        long[] share = new long[users.size()];
        switch (type) {
            case EQUAL -> { long base = total / users.size(), rem = total % users.size(); for (int i = 0; i < share.length; i++) share[i] = base + (i < rem ? 1 : 0); }
            case EXACT -> { for (int i = 0; i < share.length; i++) share[i] = values.get(i); if (Arrays.stream(share).sum() != total) throw new IllegalArgumentException("exact shares != total"); }
            case PERCENT -> { long acc = 0; for (int i = 0; i < share.length; i++) { share[i] = total * values.get(i) / 100; acc += share[i]; } share[0] += total - acc; if (values.stream().mapToLong(x -> x).sum() != 100) throw new IllegalArgumentException("pct != 100"); }
        }
        net.merge(paidBy, total, Long::sum);
        for (int i = 0; i < share.length; i++) net.merge(users.get(i), -share[i], Long::sum);
    }
    record Transfer(String from, String to, long amount) {}
    List<Transfer> simplify() {
        PriorityQueue<Map.Entry<String, Long>> cred = new PriorityQueue<>((a, b) -> Long.compare(b.getValue(), a.getValue())), debt = new PriorityQueue<>(Comparator.comparingLong(Map.Entry::getValue));
        for (var e : net.entrySet()) { if (e.getValue() > 0) cred.add(new AbstractMap.SimpleEntry<>(e)); else if (e.getValue() < 0) debt.add(new AbstractMap.SimpleEntry<>(e)); }
        List<Transfer> out = new ArrayList<>();
        while (!cred.isEmpty() && !debt.isEmpty()) {
            var c = cred.poll(); var d = debt.poll(); long amt = Math.min(c.getValue(), -d.getValue()); out.add(new Transfer(d.getKey(), c.getKey(), amt));
            c.setValue(c.getValue() - amt); d.setValue(d.getValue() + amt); if (c.getValue() > 0) cred.add(c); if (d.getValue() < 0) debt.add(d);
        }
        return out;
    }
    public static void main(String[] args) {
        Splitwise sw = new Splitwise();
        sw.addExpense("A", 30000, SplitType.EQUAL, List.of("A", "B", "C"), null);          // A paid 300.00
        sw.addExpense("B", 10000, SplitType.EXACT, List.of("A", "B"), List.of(2500L, 7500L));
        sw.addExpense("C", 10001, SplitType.EQUAL, List.of("A", "B", "C"), null);          // odd cents distributed fairly
        List<Transfer> t = sw.simplify(); long settled = t.stream().mapToLong(Transfer::amount).sum();
        long total = sw.net.values().stream().mapToLong(x -> x).sum(); T.eq(0L, total, "ledger sums to zero");
        T.check(t.size() <= 2, "at most n-1 transfers: " + t); T.check(settled > 0, "something to settle");
    }
}
