package com.sd.hld.messaging;

import com.sd.common.T;
import java.util.*;

/**
 * Kafka-style log broker (in-memory):
 *  Topic = N partitions; partition = append-only ordered log; offset = position.   Ordering is guaranteed ONLY within a partition (so partition by key).
 *  Producer: key -> hash -> partition (same key => same partition => ordered).
 *  Consumer group: each partition is consumed by exactly ONE member of the group (parallelism = #partitions); different groups each get all messages.
 *  Offsets are committed per (group, partition). Commit AFTER processing => at-least-once; before => at-most-once. Exactly-once = idempotent consumer / transactions.
 *  Rebalance: when members join/leave, partitions are re-assigned.
 */
public class MiniKafka {
    record Record(long offset, String key, String value) {}
    static class Topic {
        final List<List<Record>> partitions = new ArrayList<>(); Topic(int n) { for (int i = 0; i < n; i++) partitions.add(new ArrayList<>()); }
        synchronized Record append(String key, String value) { int p = Math.floorMod(key.hashCode(), partitions.size()); List<Record> log = partitions.get(p); Record r = new Record(log.size(), key, value); log.add(r); return r; }
    }
    private final Map<String, Topic> topics = new HashMap<>(); private final Map<String, Long> committed = new HashMap<>();              // "group/topic/partition" -> next offset
    private final Map<String, List<String>> members = new HashMap<>();                                                                    // "group/topic" -> members
    void createTopic(String t, int partitions) { topics.put(t, new Topic(partitions)); }
    void produce(String t, String key, String value) { topics.get(t).append(key, value); }
    void join(String group, String topic, String member) { List<String> m = members.computeIfAbsent(group + "/" + topic, k -> new ArrayList<>()); if (!m.contains(member)) m.add(member); Collections.sort(m); }
    void leave(String group, String topic, String member) { members.get(group + "/" + topic).remove(member); }                            // triggers rebalance implicitly
    List<Integer> assignment(String group, String topic, String member) {                                                                // range assignor: partition p -> member[p % members]
        List<String> m = members.get(group + "/" + topic); int idx = m.indexOf(member); List<Integer> mine = new ArrayList<>();
        for (int p = 0; p < topics.get(topic).partitions.size(); p++) if (p % m.size() == idx) mine.add(p); return mine;
    }
    List<Record> poll(String group, String topic, String member, int max) {
        List<Record> out = new ArrayList<>();
        for (int p : assignment(group, topic, member)) { List<Record> log = topics.get(topic).partitions.get(p); long off = committed.getOrDefault(group + "/" + topic + "/" + p, 0L);
            for (long o = off; o < log.size() && out.size() < max; o++) out.add(log.get((int) o)); }
        return out;
    }
    void commit(String group, String topic, int partition, long nextOffset) { committed.put(group + "/" + topic + "/" + partition, nextOffset); }
    int partitionOf(String topic, String key) { return Math.floorMod(key.hashCode(), topics.get(topic).partitions.size()); }

    public static void main(String[] args) {
        MiniKafka k = new MiniKafka(); k.createTopic("orders", 4);
        for (int i = 0; i < 20; i++) k.produce("orders", "user" + (i % 5), "event" + i);
        // per-key ordering inside a partition
        List<Record> p = k.topics.get("orders").partitions.get(k.partitionOf("orders", "user1")); List<String> user1 = p.stream().filter(r -> r.key().equals("user1")).map(Record::value).toList(); T.eq(List.of("event1", "event6", "event11", "event16"), user1, "per-key order preserved");
        k.join("billing", "orders", "c1"); List<Record> all = k.poll("billing", "orders", "c1", 100); T.eq(20, all.size(), "single consumer owns all partitions");
        k.join("billing", "orders", "c2"); List<Integer> a1 = k.assignment("billing", "orders", "c1"), a2 = k.assignment("billing", "orders", "c2");
        T.check(Collections.disjoint(a1, a2) && a1.size() + a2.size() == 4, "rebalance: partitions split disjointly " + a1 + a2);
        // at-least-once: without commit the same records are delivered again
        int first = k.poll("billing", "orders", "c1", 100).size(); int again = k.poll("billing", "orders", "c1", 100).size(); T.eq(first, again, "no commit => redelivery");
        for (int part : a1) k.commit("billing", "orders", part, k.topics.get("orders").partitions.get(part).size()); T.eq(0, k.poll("billing", "orders", "c1", 100).size(), "committed => nothing new");
        k.join("audit", "orders", "a1"); T.eq(20, k.poll("audit", "orders", "a1", 100).size(), "independent group reads everything again");
    }
}
