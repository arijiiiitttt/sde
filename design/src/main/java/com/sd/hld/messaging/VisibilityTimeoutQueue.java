package com.sd.hld.messaging;

import com.sd.common.T;
import java.util.*;
import java.util.function.LongSupplier;

/** SQS-style queue: receive() hides a message for a visibility timeout; consumer must delete(ack) it, otherwise it reappears (at-least-once). After maxReceives it moves to a Dead Letter Queue. */
public class VisibilityTimeoutQueue {
    private static class Msg { final String id, body; int receives; long visibleAt; Msg(String id, String body) { this.id = id; this.body = body; } }
    private final LinkedHashMap<String, Msg> msgs = new LinkedHashMap<>(); final List<String> dlq = new ArrayList<>(); private final long visibilityMs; private final int maxReceives; private final LongSupplier clock; private int seq;
    VisibilityTimeoutQueue(long visibilityMs, int maxReceives, LongSupplier clock) { this.visibilityMs = visibilityMs; this.maxReceives = maxReceives; this.clock = clock; }
    synchronized String send(String body) { Msg m = new Msg("m" + (++seq), body); msgs.put(m.id, m); return m.id; }
    synchronized Optional<String[]> receive() {                                               // returns {id, body}
        long now = clock.getAsLong();
        for (Iterator<Msg> it = msgs.values().iterator(); it.hasNext(); ) { Msg m = it.next(); if (m.visibleAt > now) continue;
            if (m.receives >= maxReceives) { it.remove(); dlq.add(m.body); continue; }         // poison message quarantined
            m.receives++; m.visibleAt = now + visibilityMs; return Optional.of(new String[]{m.id, m.body}); }
        return Optional.empty();
    }
    synchronized void delete(String id) { msgs.remove(id); }
    public static void main(String[] args) {
        long[] now = {0}; VisibilityTimeoutQueue q = new VisibilityTimeoutQueue(1000, 3, () -> now[0]); q.send("good"); q.send("poison");
        String[] g = q.receive().get(); T.eq("good", g[1], "FIFO"); q.delete(g[0]);
        for (int i = 0; i < 3; i++) { String[] m = q.receive().get(); T.eq("poison", m[1], "delivered"); T.check(q.receive().isEmpty(), "invisible while being processed"); now[0] += 1001; /* consumer crashed, no ack */ }
        T.check(q.receive().isEmpty(), "4th delivery refused"); T.eq(List.of("poison"), q.dlq, "moved to DLQ after 3 failed receives");
    }
}
