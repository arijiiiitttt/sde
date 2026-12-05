package com.sd.lld.basics;

import com.sd.common.T;
import java.util.*;

/** Immutable objects = thread-safe by construction. Defensive copies, final fields, records. */
public class Immutability {
    static final class Money {
        private final long cents; private final String currency;
        Money(long cents, String currency) { this.cents = cents; this.currency = currency; }
        Money plus(Money o) { if (!currency.equals(o.currency)) throw new IllegalArgumentException(); return new Money(cents + o.cents, currency); }
        long cents() { return cents; }
    }
    static final class Order {
        private final List<String> items;
        Order(List<String> items) { this.items = List.copyOf(items); }      // defensive copy in
        List<String> items() { return items; }                              // already unmodifiable
    }
    record Point(int x, int y) { Point { if (x < 0 || y < 0) throw new IllegalArgumentException(); } Point withX(int nx) { return new Point(nx, y); } }

    public static void main(String[] args) {
        Money a = new Money(100, "USD"), b = a.plus(new Money(50, "USD"));
        T.eq(100L, a.cents(), "original untouched"); T.eq(150L, b.cents(), "new instance");
        List<String> src = new ArrayList<>(List.of("a")); Order o = new Order(src); src.add("b");
        T.eq(1, o.items().size(), "defensive copy");
        try { o.items().add("x"); T.check(false, "should be immutable"); } catch (UnsupportedOperationException ok) { }
        T.eq(new Point(5, 2), new Point(1, 2).withX(5), "record equality");
    }
}
