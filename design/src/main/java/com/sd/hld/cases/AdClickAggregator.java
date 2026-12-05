package com.sd.hld.cases;

import com.sd.common.T;
import java.util.*;

/**
 * HLD case: Ad-click aggregation (stream processing, Flink/Kafka Streams style).
 *  Tumbling 1-minute windows by EVENT time (not arrival time); WATERMARK = maxEventTime - allowedLateness; a window is emitted when watermark passes its end;
 *  events later than that go to a late side-output (reconcile in batch/Lambda architecture). De-duplicate by clickId (at-least-once source => idempotent aggregation).
 */
public class AdClickAggregator {
    static final long WINDOW = 60_000, LATENESS = 10_000;
    record Click(String id, String ad, long ts) {}
    private final Map<Long, Map<String, Long>> open = new TreeMap<>(); final Map<String, Long> emitted = new TreeMap<>(); final List<Click> late = new ArrayList<>(); private final Set<String> seenIds = new HashSet<>(); private long maxTs = Long.MIN_VALUE / 2;   // /2 avoids overflow in maxTs - LATENESS
    void onEvent(Click c) {
        if (!seenIds.add(c.id())) return;                                                              // duplicate delivery
        long ws = c.ts() - c.ts() % WINDOW;
        if (ws + WINDOW <= maxTs - LATENESS) { late.add(c); return; }                                  // window already closed
        open.computeIfAbsent(ws, k -> new HashMap<>()).merge(c.ad(), 1L, Long::sum); maxTs = Math.max(maxTs, c.ts());
        for (Iterator<Map.Entry<Long, Map<String, Long>>> it = open.entrySet().iterator(); it.hasNext(); ) { var e = it.next();
            if (e.getKey() + WINDOW <= maxTs - LATENESS) { e.getValue().forEach((ad, n) -> emitted.put(ad + "@" + e.getKey() / 1000, n)); it.remove(); } }
    }
    public static void main(String[] args) {
        AdClickAggregator agg = new AdClickAggregator();
        agg.onEvent(new Click("1", "adA", 5_000)); agg.onEvent(new Click("2", "adA", 20_000)); agg.onEvent(new Click("2", "adA", 20_000));      // duplicate ignored
        agg.onEvent(new Click("3", "adB", 62_000)); agg.onEvent(new Click("4", "adA", 58_000));                                                  // out-of-order but within lateness => counted in window 0
        T.check(agg.emitted.isEmpty(), "window 0 still open (watermark 52s < 60s)"); agg.onEvent(new Click("5", "adB", 75_000));
        T.eq(3L, agg.emitted.get("adA@0"), "window [0,60s) emitted: ids 1,2,4 (dup removed, out-of-order included)");
        agg.onEvent(new Click("6", "adA", 30_000)); T.eq(1, agg.late.size(), "too-late event routed to side output"); T.eq(3L, agg.emitted.get("adA@0"), "emitted result unchanged");
    }
}
