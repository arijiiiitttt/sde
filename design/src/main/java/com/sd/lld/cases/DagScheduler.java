package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;

/** LLD: Job scheduler with dependencies (build system / Airflow core). Kahn's topological sort + cycle detection + parallel execution by readiness. */
public class DagScheduler {
    private final Map<String, Set<String>> deps = new LinkedHashMap<>();
    void task(String name, String... dependsOn) { deps.put(name, new LinkedHashSet<>(Arrays.asList(dependsOn))); for (String d : dependsOn) deps.putIfAbsent(d, new LinkedHashSet<>()); }
    List<String> order() {
        Map<String, Integer> indeg = new HashMap<>(); Map<String, List<String>> rev = new HashMap<>();
        deps.forEach((t, ds) -> { indeg.put(t, ds.size()); ds.forEach(d -> rev.computeIfAbsent(d, k -> new ArrayList<>()).add(t)); });
        Deque<String> q = new ArrayDeque<>(); indeg.forEach((t, d) -> { if (d == 0) q.add(t); }); List<String> out = new ArrayList<>();
        while (!q.isEmpty()) { String t = q.poll(); out.add(t); for (String n : rev.getOrDefault(t, List.of())) if (indeg.merge(n, -1, Integer::sum) == 0) q.add(n); }
        if (out.size() != deps.size()) throw new IllegalStateException("cycle detected");
        return out;
    }
    List<String> runParallel(ExecutorService ex) throws Exception {
        order();                                                                  // validates acyclic
        Map<String, CompletableFuture<Void>> f = new HashMap<>(); List<String> finished = Collections.synchronizedList(new ArrayList<>());
        for (String t : order()) {
            CompletableFuture<?>[] pre = deps.get(t).stream().map(f::get).toArray(CompletableFuture[]::new);
            f.put(t, CompletableFuture.allOf(pre).thenRunAsync(() -> { T.sleep(5); finished.add(t); }, ex));
        }
        CompletableFuture.allOf(f.values().toArray(new CompletableFuture[0])).get(5, TimeUnit.SECONDS); return finished;
    }
    public static void main(String[] args) throws Exception {
        DagScheduler d = new DagScheduler(); d.task("deploy", "test", "package"); d.task("test", "compile"); d.task("package", "compile"); d.task("compile");
        List<String> o = d.order(); T.check(o.indexOf("compile") < o.indexOf("test") && o.indexOf("test") < o.indexOf("deploy"), "topo order " + o);
        ExecutorService ex = Executors.newFixedThreadPool(4); List<String> done = d.runParallel(ex); ex.shutdown();
        T.eq("compile", done.get(0), "root first"); T.eq("deploy", done.get(3), "deploy last");
        DagScheduler cyc = new DagScheduler(); cyc.task("a", "b"); cyc.task("b", "a");
        try { cyc.order(); T.check(false, "cycle"); } catch (IllegalStateException ok) { }
    }
}
