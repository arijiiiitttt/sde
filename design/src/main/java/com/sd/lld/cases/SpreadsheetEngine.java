package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Spreadsheet formulas ("=A1+B2*2"). Dependency graph evaluated recursively with memo + cycle detection (DFS "visiting" set). */
public class SpreadsheetEngine {
    private final Map<String, String> raw = new HashMap<>();
    void set(String cell, String content) { raw.put(cell, content); }
    double get(String cell) { return eval(cell, new HashMap<>(), new HashSet<>()); }
    private double eval(String cell, Map<String, Double> memo, Set<String> visiting) {
        if (memo.containsKey(cell)) return memo.get(cell);
        if (!visiting.add(cell)) throw new IllegalStateException("circular reference at " + cell);
        String c = raw.getOrDefault(cell, "0"); double v;
        if (!c.startsWith("=")) v = Double.parseDouble(c);
        else {                                                                 // tokens: term (+|-) term ..., term := factor (* factor)*
            String[] addParts = c.substring(1).replace(" ", "").split("(?=[+-])"); v = 0;
            for (String part : addParts) { int sign = part.startsWith("-") ? -1 : 1; String t = part.replaceFirst("^[+-]", ""); double prod = 1; for (String f : t.split("\\*")) prod *= f.matches("[A-Z]+\\d+") ? eval(f, memo, visiting) : Double.parseDouble(f); v += sign * prod; }
        }
        visiting.remove(cell); memo.put(cell, v); return v;
    }
    public static void main(String[] args) {
        SpreadsheetEngine s = new SpreadsheetEngine(); s.set("A1", "10"); s.set("B1", "=A1*2"); s.set("C1", "=A1+B1-5"); T.eq(25.0, s.get("C1"), "chain");
        s.set("A1", "1"); T.eq(-2.0, s.get("C1"), "recalc after edit: 1 + 2 - 5"); s.set("X1", "=Y1+1"); s.set("Y1", "=X1+1");
        try { s.get("X1"); T.check(false, "cycle"); } catch (IllegalStateException ok) { }
    }
}
