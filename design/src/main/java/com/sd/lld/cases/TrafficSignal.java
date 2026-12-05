package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Traffic signal controller for a 4-way junction. Conflict-free phases; each phase = (green set, duration); all-red clearance between phases. */
public class TrafficSignal {
    enum Light { RED, GREEN, YELLOW }
    record Phase(Set<String> green, int greenSec) {}
    private final List<Phase> phases; private int idx, elapsed; private boolean yellow; static final int YELLOW_SEC = 3;
    TrafficSignal(List<Phase> p) {
        phases = p; Map<String, Set<String>> conflicts = Map.of("N", Set.of("E", "W"), "S", Set.of("E", "W"), "E", Set.of("N", "S"), "W", Set.of("N", "S"));
        for (Phase ph : p) for (String a : ph.green()) for (String b : ph.green()) if (conflicts.get(a).contains(b)) throw new IllegalArgumentException("conflicting greens " + a + b);
    }
    void tick() { elapsed++; Phase cur = phases.get(idx);
        if (!yellow && elapsed >= cur.greenSec()) { yellow = true; elapsed = 0; } else if (yellow && elapsed >= YELLOW_SEC) { yellow = false; elapsed = 0; idx = (idx + 1) % phases.size(); } }
    Light light(String dir) { Phase cur = phases.get(idx); return !cur.green().contains(dir) ? Light.RED : yellow ? Light.YELLOW : Light.GREEN; }
    public static void main(String[] args) {
        TrafficSignal s = new TrafficSignal(List.of(new Phase(Set.of("N", "S"), 10), new Phase(Set.of("E", "W"), 6)));
        T.eq(Light.GREEN, s.light("N"), "NS green"); T.eq(Light.RED, s.light("E"), "EW red");
        for (int i = 0; i < 10; i++) s.tick(); T.eq(Light.YELLOW, s.light("N"), "yellow after 10s");
        for (int i = 0; i < 3; i++) s.tick(); T.eq(Light.GREEN, s.light("E"), "EW green next"); T.eq(Light.RED, s.light("N"), "NS red");
        try { new TrafficSignal(List.of(new Phase(Set.of("N", "E"), 5))); T.check(false, "conflict"); } catch (IllegalArgumentException ok) { }
    }
}
