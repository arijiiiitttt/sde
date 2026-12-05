package com.sd.hld.cases;

import com.sd.common.T;
import java.util.*;
import java.util.function.Consumer;

/**
 * HLD case: Chat (WhatsApp/Slack). Ideas implemented:
 *  - Persistent connection per online user (WebSocket) => server PUSHES; offline users get messages queued and flushed on reconnect (in order).
 *  - Per-conversation monotonically increasing sequence number => ordering + gap detection + idempotent client dedupe (conv,seq).
 *  - Group fan-out to members; history store allows sync(afterSeq) after reconnect.   - Presence = heartbeat with TTL (not a permanent flag).
 */
public class ChatServer {
    record Msg(String conv, long seq, String from, String text) {}
    private final Map<String, List<String>> members = new HashMap<>(); private final Map<String, Long> seq = new HashMap<>(); private final Map<String, List<Msg>> history = new HashMap<>();
    private final Map<String, Consumer<Msg>> online = new HashMap<>(); private final Map<String, Deque<Msg>> offline = new HashMap<>(); private final Map<String, Long> lastBeat = new HashMap<>();
    void createConv(String id, String... users) { members.put(id, List.of(users)); }
    synchronized void connect(String user, Consumer<Msg> sink, long now) { online.put(user, sink); lastBeat.put(user, now); Deque<Msg> q = offline.remove(user); if (q != null) q.forEach(sink); }
    synchronized void disconnect(String user) { online.remove(user); }
    synchronized void heartbeat(String user, long now) { lastBeat.put(user, now); }
    boolean isOnline(String user, long now, long ttl) { Long t = lastBeat.get(user); return online.containsKey(user) && t != null && now - t <= ttl; }
    synchronized long send(String conv, String from, String text) {
        long s = seq.merge(conv, 1L, Long::sum); Msg m = new Msg(conv, s, from, text); history.computeIfAbsent(conv, k -> new ArrayList<>()).add(m);   // persist FIRST, then deliver
        for (String u : members.get(conv)) { if (u.equals(from)) continue; Consumer<Msg> sink = online.get(u); if (sink != null) sink.accept(m); else offline.computeIfAbsent(u, k -> new ArrayDeque<>()).add(m); }
        return s;
    }
    List<Msg> sync(String conv, long afterSeq) { return history.getOrDefault(conv, List.of()).stream().filter(m -> m.seq() > afterSeq).toList(); }
    public static void main(String[] args) {
        ChatServer cs = new ChatServer(); cs.createConv("g1", "a", "b", "c"); List<Msg> bi = new ArrayList<>(), ci = new ArrayList<>(); cs.connect("a", m -> {}, 0); cs.connect("c", ci::add, 0);
        cs.send("g1", "a", "hello"); cs.send("g1", "a", "anyone?"); T.eq(2, ci.size(), "online member gets push"); T.eq(0, bi.size(), "offline b: queued");
        cs.connect("b", bi::add, 100); T.eq(List.of(1L, 2L), bi.stream().map(Msg::seq).toList(), "queued messages flushed in order on reconnect");
        T.eq(List.of("anyone?"), cs.sync("g1", 1).stream().map(Msg::text).toList(), "sync(afterSeq) closes gaps"); T.check(cs.isOnline("b", 1000, 5000) && !cs.isOnline("b", 9000, 5000), "presence expires without heartbeats");
    }
}
