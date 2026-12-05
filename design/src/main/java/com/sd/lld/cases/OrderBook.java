package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Stock exchange matching engine. Price-time priority: best price first, FIFO within a price. Partial fills, cancel (lazy removal). */
public class OrderBook {
    enum Side { BUY, SELL }
    static class Order { final long id; final Side side; final long price; long qty; boolean cancelled; Order(long id, Side s, long p, long q) { this.id = id; side = s; price = p; qty = q; } }
    record Trade(long buyId, long sellId, long price, long qty) {}
    private final PriorityQueue<Order> bids = new PriorityQueue<>(Comparator.<Order>comparingLong(o -> -o.price).thenComparingLong(o -> o.id));
    private final PriorityQueue<Order> asks = new PriorityQueue<>(Comparator.<Order>comparingLong(o -> o.price).thenComparingLong(o -> o.id));
    private final Map<Long, Order> byId = new HashMap<>(); private long seq;
    List<Trade> submit(Side side, long price, long qty) {
        Order o = new Order(++seq, side, price, qty); byId.put(o.id, o); List<Trade> trades = new ArrayList<>();
        PriorityQueue<Order> opp = side == Side.BUY ? asks : bids;
        while (o.qty > 0 && !opp.isEmpty()) {
            Order best = opp.peek(); if (best.cancelled) { opp.poll(); continue; }
            boolean crosses = side == Side.BUY ? best.price <= price : best.price >= price; if (!crosses) break;
            long q = Math.min(o.qty, best.qty); o.qty -= q; best.qty -= q;                    // trade executes at the RESTING order's price
            trades.add(side == Side.BUY ? new Trade(o.id, best.id, best.price, q) : new Trade(best.id, o.id, best.price, q));
            if (best.qty == 0) opp.poll();
        }
        if (o.qty > 0) (side == Side.BUY ? bids : asks).add(o);
        return trades;
    }
    void cancel(long id) { Order o = byId.get(id); if (o != null) o.cancelled = true; }
    public static void main(String[] args) {
        OrderBook b = new OrderBook(); b.submit(Side.SELL, 101, 5); b.submit(Side.SELL, 100, 5); b.submit(Side.SELL, 100, 3);
        List<Trade> t = b.submit(Side.BUY, 101, 10);
        T.eq(List.of(new Trade(4, 2, 100, 5), new Trade(4, 3, 100, 3), new Trade(4, 1, 101, 2)), t, "best price, then time priority, partial fill");
        b.cancel(1); T.eq(0, b.submit(Side.BUY, 101, 1).size(), "remaining 3 @101 cancelled? (qty left=3 but cancelled)");
    }
}
