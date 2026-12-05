package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

/** LLD: In-memory Pub/Sub. Each subscriber has its own single-thread executor => per-subscriber ordering, isolation from slow consumers. */
public class PubSubSystem {
    private static class Sub { final String id; final Consumer<String> handler; final ExecutorService ex = Executors.newSingleThreadExecutor(); Sub(String id, Consumer<String> h) { this.id = id; handler = h; } }
    private final Map<String, List<Sub>> topics = new ConcurrentHashMap<>();
    void subscribe(String topic, String id, Consumer<String> h) { topics.computeIfAbsent(topic, t -> new CopyOnWriteArrayList<>()).add(new Sub(id, h)); }
    void publish(String topic, String msg) { for (Sub s : topics.getOrDefault(topic, List.of())) s.ex.submit(() -> { try { s.handler.accept(msg); } catch (RuntimeException e) { /* poison message must not kill subscriber */ } }); }
    void shutdown() throws InterruptedException { for (var l : topics.values()) for (Sub s : l) { s.ex.shutdown(); s.ex.awaitTermination(2, TimeUnit.SECONDS); } }
    public static void main(String[] args) throws Exception {
        PubSubSystem bus = new PubSubSystem(); List<String> a = new CopyOnWriteArrayList<>(), b = new CopyOnWriteArrayList<>();
        bus.subscribe("orders", "billing", a::add); bus.subscribe("orders", "email", m -> { if (m.equals("bad")) throw new RuntimeException(); b.add(m); });
        for (String m : List.of("o1", "bad", "o2")) bus.publish("orders", m);
        bus.shutdown(); T.eq(List.of("o1", "bad", "o2"), a, "ordered delivery to billing"); T.eq(List.of("o1", "o2"), b, "failure isolated to one subscriber");
    }
}
