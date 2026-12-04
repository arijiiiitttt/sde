import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

/** In-memory pub/sub: topics, consumer groups, worker thread per subscriber. Run: java -ea PubSub.java */
public class PubSub {
    private final Map<String, Map<String, List<BlockingQueue<String>>>> topics = new ConcurrentHashMap<>();
    private final List<Thread> workers = new CopyOnWriteArrayList<>();
    void subscribe(String topic, String group, Consumer<String> handler) {
        BlockingQueue<String> q = new LinkedBlockingQueue<>();
        topics.computeIfAbsent(topic, t -> new ConcurrentHashMap<>()).computeIfAbsent(group, g -> new CopyOnWriteArrayList<>()).add(q);
        Thread w = new Thread(() -> { try { while (true) { String m = q.take(); if (m.equals("__STOP__")) return; handler.accept(m); } } catch (InterruptedException ignored) {} });
        w.setDaemon(true); w.start(); workers.add(w);
    }
    void publish(String topic, String msg) {
        topics.getOrDefault(topic, Map.of()).forEach((group, qs) -> qs.get(Math.floorMod(msg.hashCode(), qs.size())).add(msg));   // one consumer per group
    }
    void shutdown() { topics.values().forEach(g -> g.values().forEach(qs -> qs.forEach(q -> q.add("__STOP__")))); }
    public static void main(String[] args) throws Exception {
        PubSub b = new PubSub(); List<String> billing = new CopyOnWriteArrayList<>(), email = new CopyOnWriteArrayList<>();
        b.subscribe("orders", "billing", billing::add); b.subscribe("orders", "email", email::add);
        b.publish("orders", "o1"); b.publish("orders", "o2");
        Thread.sleep(300); b.shutdown();
        assert billing.size() == 2 && email.size() == 2;
        System.out.println("PubSub OK");
    }
}
