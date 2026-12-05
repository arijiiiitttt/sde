package com.sd.hld.microservices;

import com.sd.common.T;
import java.util.*;
import java.util.function.Consumer;

/**
 * Event Sourcing: store the sequence of immutable EVENTS, not current state; state = fold(events). Gives audit log, time travel, replayable projections.
 * CQRS: separate WRITE model (commands -> validate -> events) from READ models (projections optimised for queries, updated asynchronously => eventual consistency).
 * Optimistic concurrency: append(expectedVersion) fails if someone else appended first.
 */
public class EventSourcingCqrs {
    sealed interface Event permits Deposited, Withdrawn {}
    record Deposited(long amount) implements Event {} record Withdrawn(long amount) implements Event {}
    static class EventStore {
        final Map<String, List<Event>> streams = new HashMap<>(); final List<Consumer<Event>> subscribers = new ArrayList<>();
        synchronized void append(String id, long expectedVersion, List<Event> es) {
            List<Event> s = streams.computeIfAbsent(id, k -> new ArrayList<>()); if (s.size() != expectedVersion) throw new IllegalStateException("concurrent modification: expected v" + expectedVersion + " but is v" + s.size());
            s.addAll(es); es.forEach(e -> subscribers.forEach(c -> c.accept(e)));
        }
        List<Event> load(String id) { return streams.getOrDefault(id, List.of()); }
    }
    static long balance(List<Event> events) { long b = 0; for (Event e : events) b += switch (e) { case Deposited d -> d.amount(); case Withdrawn w -> -w.amount(); }; return b; }   // the fold
    static void withdraw(EventStore store, String acct, long amt) {                                                                                       // command handler
        List<Event> h = store.load(acct); if (balance(h) < amt) throw new IllegalStateException("insufficient funds"); store.append(acct, h.size(), List.of(new Withdrawn(amt)));
    }
    public static void main(String[] args) {
        EventStore es = new EventStore(); long[] readModelTotal = {0}; es.subscribers.add(e -> readModelTotal[0] += e instanceof Deposited d ? d.amount() : -((Withdrawn) e).amount());     // projection
        es.append("acc1", 0, List.of(new Deposited(100))); withdraw(es, "acc1", 30); T.eq(70L, balance(es.load("acc1")), "state rebuilt from events"); T.eq(70L, readModelTotal[0], "projection updated");
        T.eq(100L, balance(es.load("acc1").subList(0, 1)), "time travel: balance as of event #1");
        try { withdraw(es, "acc1", 1000); T.check(false, "invariant"); } catch (IllegalStateException ok) { }
        try { es.append("acc1", 1, List.of(new Deposited(5))); T.check(false, "stale version"); } catch (IllegalStateException ok) { }
    }
}
