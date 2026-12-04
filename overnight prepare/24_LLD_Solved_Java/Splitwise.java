import java.util.*;

/** Splitwise - Strategy for splits + min-transfer settlement with heaps. Run: java -ea Splitwise.java */
public class Splitwise {
    interface SplitStrategy { Map<String, Double> shares(double amount, List<String> users); }
    static class EqualSplit implements SplitStrategy {
        public Map<String, Double> shares(double amount, List<String> users) {
            Map<String, Double> m = new LinkedHashMap<>(); double base = Math.round(amount / users.size() * 100) / 100.0, used = 0;
            for (int i = 0; i < users.size(); i++) { double s = i == 0 ? 0 : base; m.put(users.get(i), s); used += s; }
            m.put(users.get(0), Math.round((amount - used) * 100) / 100.0); return m;
        }
    }
    static class PercentSplit implements SplitStrategy {
        private final Map<String, Double> pct; PercentSplit(Map<String, Double> pct) { this.pct = pct; }
        public Map<String, Double> shares(double amount, List<String> users) {
            double sum = pct.values().stream().mapToDouble(Double::doubleValue).sum(); if (Math.abs(sum - 100) > 0.01) throw new IllegalArgumentException("percent != 100");
            Map<String, Double> m = new LinkedHashMap<>(); pct.forEach((u, p) -> m.put(u, Math.round(amount * p) / 100.0)); return m;
        }
    }
    static class ExactSplit implements SplitStrategy {
        private final Map<String, Double> exact; ExactSplit(Map<String, Double> e) { exact = e; }
        public Map<String, Double> shares(double amount, List<String> users) {
            if (Math.abs(exact.values().stream().mapToDouble(Double::doubleValue).sum() - amount) > 0.01) throw new IllegalArgumentException("sum mismatch"); return exact;
        }
    }
    private final Map<String, Double> balance = new HashMap<>();      // + => others owe this user
    void addExpense(String payer, double amount, List<String> users, SplitStrategy s) {
        s.shares(amount, users).forEach((u, share) -> { if (!u.equals(payer)) { balance.merge(payer, share, Double::sum); balance.merge(u, -share, Double::sum); } });
    }
    record Transfer(String from, String to, double amount) {}
    List<Transfer> simplify() {
        PriorityQueue<Map.Entry<String, Double>> cred = new PriorityQueue<>((a, b) -> Double.compare(b.getValue(), a.getValue()));
        PriorityQueue<Map.Entry<String, Double>> debt = new PriorityQueue<>(Comparator.comparingDouble(Map.Entry::getValue));
        for (var e : balance.entrySet()) { if (e.getValue() > 0.005) cred.add(new AbstractMap.SimpleEntry<>(e)); else if (e.getValue() < -0.005) debt.add(new AbstractMap.SimpleEntry<>(e)); }
        List<Transfer> out = new ArrayList<>();
        while (!cred.isEmpty() && !debt.isEmpty()) {
            var c = cred.poll(); var d = debt.poll(); double pay = Math.min(c.getValue(), -d.getValue());
            out.add(new Transfer(d.getKey(), c.getKey(), Math.round(pay * 100) / 100.0));
            c.setValue(c.getValue() - pay); d.setValue(d.getValue() + pay);
            if (c.getValue() > 0.005) cred.add(c); if (d.getValue() < -0.005) debt.add(d);
        }
        return out;
    }
    public static void main(String[] args) {
        Splitwise s = new Splitwise(); List<String> all = List.of("A", "B", "C");
        s.addExpense("A", 300, all, new EqualSplit());      // B, C owe A 100 each
        s.addExpense("B", 150, all, new EqualSplit());      // A, C owe B 50 each
        List<Transfer> t = s.simplify();
        assert t.size() == 1 && t.get(0).from().equals("C") && t.get(0).to().equals("A") && t.get(0).amount() == 150.0 : t;
        System.out.println("Splitwise OK " + t);
    }
}
