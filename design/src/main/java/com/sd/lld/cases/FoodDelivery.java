package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Food delivery order flow. Cart pricing with coupon Strategy, validated order state machine, nearest partner assignment. */
public class FoodDelivery {
    enum Status { PLACED, ACCEPTED, PREPARING, READY, PICKED_UP, DELIVERED, CANCELLED }
    private static final Map<Status, Set<Status>> ALLOWED = Map.of(
        Status.PLACED, Set.of(Status.ACCEPTED, Status.CANCELLED), Status.ACCEPTED, Set.of(Status.PREPARING, Status.CANCELLED), Status.PREPARING, Set.of(Status.READY),
        Status.READY, Set.of(Status.PICKED_UP), Status.PICKED_UP, Set.of(Status.DELIVERED), Status.DELIVERED, Set.of(), Status.CANCELLED, Set.of());
    record Line(String item, int price, int qty) {}
    interface Coupon { long apply(long subtotal); }
    static final Coupon FLAT_100 = s -> s >= 500 ? 100 : 0; static final Coupon PCT_10 = s -> Math.min(s / 10, 150);
    static class Order {
        final List<Line> lines; Status status = Status.PLACED; String partner;
        Order(List<Line> l) { lines = l; }
        long subtotal() { return lines.stream().mapToLong(l -> (long) l.price() * l.qty()).sum(); }
        long total(Coupon c, int deliveryFee) { return subtotal() - c.apply(subtotal()) + deliveryFee; }
        void to(Status s) { if (!ALLOWED.get(status).contains(s)) throw new IllegalStateException(status + " -> " + s); status = s; }
    }
    static String assign(Map<String, Double> partnerDistKm) { return partnerDistKm.entrySet().stream().min(Map.Entry.comparingByValue()).orElseThrow().getKey(); }
    public static void main(String[] args) {
        Order o = new Order(List.of(new Line("pizza", 300, 2), new Line("coke", 50, 1)));
        T.eq(650L, o.subtotal(), "subtotal"); T.eq(615L, o.total(FLAT_100, 65), "flat coupon"); T.eq(635L, o.total(PCT_10, 50), "pct coupon (65 off + 50 fee)");
        o.to(Status.ACCEPTED); o.to(Status.PREPARING); try { o.to(Status.CANCELLED); T.check(false, "cannot cancel while preparing"); } catch (IllegalStateException ok) { }
        o.to(Status.READY); o.partner = assign(Map.of("p1", 2.5, "p2", 0.8)); T.eq("p2", o.partner, "nearest partner"); o.to(Status.PICKED_UP); o.to(Status.DELIVERED);
    }
}
