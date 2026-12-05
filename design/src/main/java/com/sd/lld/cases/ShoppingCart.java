package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: E-commerce cart & pricing. Promotions as Strategy chain applied in order; money in paise (long); inventory reservation. */
public class ShoppingCart {
    record Product(String sku, long price) {}
    record Line(Product p, int qty) { long total() { return p.price() * qty; } }
    interface Promotion { long discount(List<Line> lines, long subtotal); String name(); }
    static Promotion bogo(String sku) { return new Promotion() {                                  // buy 1 get 1 free on a sku
        public long discount(List<Line> l, long s) { return l.stream().filter(x -> x.p().sku().equals(sku)).mapToLong(x -> (x.qty() / 2) * x.p().price()).sum(); } public String name() { return "BOGO " + sku; } }; }
    static Promotion percentOver(long threshold, int pct) { return new Promotion() {
        public long discount(List<Line> l, long s) { return s >= threshold ? s * pct / 100 : 0; } public String name() { return pct + "% over " + threshold; } }; }
    private final Map<String, Line> lines = new LinkedHashMap<>(); private final Map<String, Integer> stock; private final List<Promotion> promos = new ArrayList<>();
    ShoppingCart(Map<String, Integer> stock) { this.stock = stock; }
    void add(Product p, int qty) {
        int have = lines.containsKey(p.sku()) ? lines.get(p.sku()).qty() : 0;
        if (have + qty > stock.getOrDefault(p.sku(), 0)) throw new IllegalStateException("insufficient stock for " + p.sku());
        lines.put(p.sku(), new Line(p, have + qty));
    }
    void promo(Promotion p) { promos.add(p); }
    long total(int taxPct) {
        List<Line> ls = new ArrayList<>(lines.values()); long sub = ls.stream().mapToLong(Line::total).sum(), disc = 0;
        for (Promotion p : promos) { long d = Math.min(p.discount(ls, sub - disc), sub - disc); disc += d; }     // never go negative
        long net = sub - disc; return net + net * taxPct / 100;
    }
    public static void main(String[] args) {
        ShoppingCart c = new ShoppingCart(Map.of("tee", 10, "cap", 1)); Product tee = new Product("tee", 1000), cap = new Product("cap", 500);
        c.add(tee, 3); c.add(cap, 1); try { c.add(cap, 1); T.check(false, "stock"); } catch (IllegalStateException ok) { }
        c.promo(bogo("tee")); c.promo(percentOver(2000, 10));                                    // sub=3500; BOGO -1000 => 2500; 10% => -250 => 2250; tax 18% => 2655
        T.eq(2655L, c.total(18), "stacked promotions + tax");
    }
}
