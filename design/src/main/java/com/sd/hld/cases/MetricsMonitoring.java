package com.sd.hld.cases;

import com.sd.common.T;
import java.util.*;

/**
 * HLD case: Metrics/monitoring (Prometheus/Datadog-lite). Time-series store: points bucketed at 10s resolution (sum,count,max), range queries re-aggregate to coarser steps (downsampling = cheap long retention);
 * alert rule: fire only if condition holds for N consecutive windows (avoids flapping on a single spike).
 */
public class MetricsMonitoring {
    static final long RES = 10_000; private final Map<String, TreeMap<Long, double[]>> series = new HashMap<>();   // metric -> bucketStart -> {sum,count,max}
    void ingest(String metric, long ts, double v) { double[] b = series.computeIfAbsent(metric, k -> new TreeMap<>()).computeIfAbsent(ts - ts % RES, k -> new double[]{0, 0, Double.NEGATIVE_INFINITY}); b[0] += v; b[1]++; b[2] = Math.max(b[2], v); }
    enum Agg { AVG, MAX, SUM, COUNT }
    TreeMap<Long, Double> query(String metric, long from, long to, long step, Agg agg) {
        Map<Long, double[]> acc = new TreeMap<>(); for (var e : series.getOrDefault(metric, new TreeMap<>()).subMap(from - from % RES, true, to, true).entrySet()) { double[] a = acc.computeIfAbsent(e.getKey() - e.getKey() % step, k -> new double[]{0, 0, Double.NEGATIVE_INFINITY}); a[0] += e.getValue()[0]; a[1] += e.getValue()[1]; a[2] = Math.max(a[2], e.getValue()[2]); }
        TreeMap<Long, Double> out = new TreeMap<>(); acc.forEach((k, a) -> out.put(k, switch (agg) { case AVG -> a[0] / a[1]; case MAX -> a[2]; case SUM -> a[0]; case COUNT -> a[1]; })); return out;
    }
    boolean alert(String metric, long now, double threshold, int consecutiveWindows, long windowMs) {
        for (int i = 1; i <= consecutiveWindows; i++) { long end = now - (long) (i - 1) * windowMs, start = end - windowMs; var q = query(metric, start, end - 1, windowMs, Agg.AVG); if (q.isEmpty() || q.lastEntry().getValue() <= threshold) return false; } return true;
    }
    public static void main(String[] args) {
        MetricsMonitoring m = new MetricsMonitoring(); for (int s = 0; s < 300; s++) { m.ingest("cpu", s * 1000L, s < 120 ? 20 : 90); m.ingest("cpu", s * 1000L, s < 120 ? 30 : 100); }
        T.eq(25.0, m.query("cpu", 0, 59_999, 60_000, Agg.AVG).get(0L), "1-minute average (downsampled from 10s buckets)"); T.eq(100.0, m.query("cpu", 0, 299_999, 300_000, Agg.MAX).get(0L), "max over 5 minutes"); T.eq(600.0, m.query("cpu", 0, 299_999, 300_000, Agg.COUNT).get(0L), "count");
        T.check(m.alert("cpu", 300_000, 80, 2, 60_000), "avg > 80 for last 2 minutes => FIRE"); T.check(!m.alert("cpu", 180_000, 80, 3, 60_000), "only 1 of 3 windows high => no alert (anti-flap)");
    }
}
