package com.sd.hld.lb;

import com.sd.common.T;
import com.sd.hld.algo.ConsistentHashing;
import java.util.*;
import java.util.concurrent.atomic.*;

/**
 * L4/L7 load-balancing algorithms:
 *  RoundRobin | WeightedRoundRobin (nginx "smooth") | LeastConnections | IP-hash / consistent-hash (stickiness, cache affinity) |
 *  Power-of-Two-Choices (pick 2 random, take less loaded: near-optimal with O(1) state, used by Envoy/NGINX) | health-check ejection.
 */
public class LoadBalancers {
    static class Server { final String name; final int weight; int current; final AtomicInteger active = new AtomicInteger(); volatile boolean healthy = true; Server(String n, int w) { name = n; weight = w; } }
    interface Balancer { Server pick(String clientKey); }
    static List<Server> healthy(List<Server> all) { return all.stream().filter(s -> s.healthy).toList(); }

    static class RoundRobin implements Balancer { final List<Server> s; final AtomicInteger i = new AtomicInteger(); RoundRobin(List<Server> s) { this.s = s; }
        public Server pick(String k) { List<Server> h = healthy(s); return h.get(Math.floorMod(i.getAndIncrement(), h.size())); } }
    static class SmoothWeightedRR implements Balancer {                       // each round: current += weight; pick max; picked.current -= total  => interleaved, not bursty
        final List<Server> s; SmoothWeightedRR(List<Server> s) { this.s = s; }
        public synchronized Server pick(String k) { List<Server> h = healthy(s); int total = 0; Server best = null; for (Server x : h) { x.current += x.weight; total += x.weight; if (best == null || x.current > best.current) best = x; } best.current -= total; return best; } }
    static class LeastConnections implements Balancer { final List<Server> s; LeastConnections(List<Server> s) { this.s = s; }
        public Server pick(String k) { return healthy(s).stream().min(Comparator.comparingInt(x -> x.active.get())).orElseThrow(); } }
    static class PowerOfTwo implements Balancer { final List<Server> s; final Random r = new Random(1); PowerOfTwo(List<Server> s) { this.s = s; }
        public Server pick(String k) { List<Server> h = healthy(s); Server a = h.get(r.nextInt(h.size())), b = h.get(r.nextInt(h.size())); return a.active.get() <= b.active.get() ? a : b; } }
    static class ConsistentHashBalancer implements Balancer { final ConsistentHashing ring = new ConsistentHashing(100); final Map<String, Server> byName = new HashMap<>();
        ConsistentHashBalancer(List<Server> s) { for (Server x : s) { ring.addNode(x.name); byName.put(x.name, x); } } public Server pick(String clientKey) { return byName.get(ring.nodeFor(clientKey)); } }

    public static void main(String[] args) {
        List<Server> pool = List.of(new Server("a", 5), new Server("b", 1), new Server("c", 1));
        Balancer rr = new RoundRobin(pool); Map<String, Integer> c = new TreeMap<>(); for (int i = 0; i < 300; i++) c.merge(rr.pick("").name, 1, Integer::sum); T.eq(Map.of("a", 100, "b", 100, "c", 100), c, "round robin even");
        pool.forEach(x -> x.current = 0); Balancer w = new SmoothWeightedRR(pool); StringBuilder seq = new StringBuilder(); for (int i = 0; i < 7; i++) seq.append(w.pick("").name);
        T.eq("aabacaa", seq.toString(), "smooth WRR 5:1:1 is interleaved (not aaaaabc)");
        pool.get(0).healthy = false; T.check(!w.pick("").name.equals("a"), "unhealthy server ejected"); pool.get(0).healthy = true;
        List<Server> p2 = List.of(new Server("x", 1), new Server("y", 1), new Server("z", 1)); p2.get(0).active.set(100); Balancer lc = new LeastConnections(p2); T.check(!lc.pick("").name.equals("x"), "avoids busy server");
        Balancer ch = new ConsistentHashBalancer(p2); T.eq(ch.pick("user42").name, ch.pick("user42").name, "sticky by client key");
        Balancer po2 = new PowerOfTwo(p2); int toX = 0; for (int i = 0; i < 1000; i++) if (po2.pick("").name.equals("x")) toX++; T.check(toX < 200, "P2C picks the overloaded node only when BOTH samples are it (~1/9 = 11%), got " + toX);
    }
}
