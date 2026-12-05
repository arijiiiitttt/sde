package com.sd.hld.microservices;

import com.sd.common.T;
import java.util.*;
import java.util.function.LongSupplier;

/** Service discovery (Eureka/Consul-style): instances register + heartbeat; entries expire after TTL; clients discover healthy instances and load-balance client-side. */
public class ServiceRegistry {
    private final Map<String, Map<String, Long>> services = new HashMap<>(); private final long ttlMs; private final LongSupplier clock; private final Map<String, Integer> rr = new HashMap<>();
    ServiceRegistry(long ttlMs, LongSupplier clock) { this.ttlMs = ttlMs; this.clock = clock; }
    synchronized void heartbeat(String service, String addr) { services.computeIfAbsent(service, k -> new HashMap<>()).put(addr, clock.getAsLong()); }       // register == first heartbeat
    synchronized void deregister(String service, String addr) { services.getOrDefault(service, new HashMap<>()).remove(addr); }
    synchronized List<String> instances(String service) { long now = clock.getAsLong(); var m = services.getOrDefault(service, new HashMap<>()); m.values().removeIf(t -> now - t > ttlMs); return new ArrayList<>(new TreeSet<>(m.keySet())); }
    synchronized String pick(String service) { List<String> l = instances(service); if (l.isEmpty()) throw new NoSuchElementException(service); int i = rr.merge(service, 1, Integer::sum) - 1; return l.get(i % l.size()); }
    public static void main(String[] args) {
        long[] now = {0}; ServiceRegistry reg = new ServiceRegistry(3000, () -> now[0]); reg.heartbeat("pay", "10.0.0.1:80"); reg.heartbeat("pay", "10.0.0.2:80");
        T.eq(List.of("10.0.0.1:80", "10.0.0.2:80"), reg.instances("pay"), "both healthy"); T.check(!reg.pick("pay").equals(reg.pick("pay")), "client-side round robin");
        now[0] = 2000; reg.heartbeat("pay", "10.0.0.1:80"); now[0] = 4000; T.eq(List.of("10.0.0.1:80"), reg.instances("pay"), "instance 2 missed heartbeats => evicted");
        now[0] = 9000; try { reg.pick("pay"); T.check(false, "none left"); } catch (NoSuchElementException ok) { }
    }
}
