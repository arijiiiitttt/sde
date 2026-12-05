package com.sd.hld.messaging;

import com.sd.common.T;
import java.util.*;

/**
 * Transactional Outbox: the dual-write problem ("save order to DB AND publish event") can't be atomic across DB and broker.
 * Fix: in ONE local DB transaction write business row + outbox row; a relay publishes outbox rows afterwards (at-least-once);
 * consumers de-duplicate with an inbox table keyed by event id => effectively-once processing.
 */
public class OutboxPattern {
    record Event(String id, String type, String payload) {}
    static class OrderService {
        final Map<String, String> orders = new LinkedHashMap<>(); final Deque<Event> outbox = new ArrayDeque<>(); private int seq;
        synchronized void placeOrder(String orderId) { orders.put(orderId, "PLACED"); outbox.add(new Event("evt-" + (++seq), "OrderPlaced", orderId)); }   // atomic pair (DB transaction)
    }
    static class Broker { final List<Event> log = new ArrayList<>(); void publish(Event e) { log.add(e); } }
    static class Relay {
        final OrderService svc; final Broker broker; boolean crashAfterPublish;
        Relay(OrderService s, Broker b) { svc = s; broker = b; }
        void pump() { Event e; while ((e = svc.outbox.peek()) != null) { broker.publish(e); if (crashAfterPublish) { crashAfterPublish = false; throw new IllegalStateException("crash before marking sent"); } svc.outbox.poll(); } }
    }
    static class Consumer { final Set<String> inbox = new HashSet<>(); int sideEffects; void handle(Event e) { if (!inbox.add(e.id())) return; sideEffects++; } }
    public static void main(String[] args) {
        OrderService svc = new OrderService(); Broker broker = new Broker(); Relay relay = new Relay(svc, broker); Consumer c = new Consumer();
        svc.placeOrder("o1"); svc.placeOrder("o2"); relay.crashAfterPublish = true;
        try { relay.pump(); } catch (IllegalStateException expected) { } relay.pump();                       // restart: o1 re-published (duplicate!)
        T.eq(3, broker.log.size(), "at-least-once => duplicate on the wire"); broker.log.forEach(c::handle); T.eq(2, c.sideEffects, "inbox dedup => each event processed once");
    }
}
