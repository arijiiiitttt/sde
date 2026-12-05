package com.sd.lld.patterns.behavioral;

import com.sd.common.T;
import java.util.*;
import java.util.function.Consumer;

/** Observer: one-to-many notification (event bus, MVC, pub/sub). Typed generic subject. */
public class ObserverPattern {
    static class EventSource<E> {
        private final List<Consumer<E>> subs = new ArrayList<>();
        Runnable subscribe(Consumer<E> c) { subs.add(c); return () -> subs.remove(c); }  // returns unsubscribe handle
        void publish(E e) { new ArrayList<>(subs).forEach(s -> s.accept(e)); }          // copy: observers may unsubscribe
    }
    record StockTick(String sym, double price) {}
    public static void main(String[] args) {
        EventSource<StockTick> feed = new EventSource<>(); List<String> a = new ArrayList<>(), b = new ArrayList<>();
        Runnable unsubA = feed.subscribe(t -> a.add(t.sym() + t.price())); feed.subscribe(t -> b.add(t.sym()));
        feed.publish(new StockTick("AAPL", 1)); unsubA.run(); feed.publish(new StockTick("MSFT", 2));
        T.eq(List.of("AAPL1.0"), a, "a unsubscribed"); T.eq(List.of("AAPL", "MSFT"), b, "b got both");
    }
}
