package com.sd.hld.cases;

import com.sd.common.T;
import java.util.*;

/**
 * HLD case: Web crawler. Components: URL frontier (per-host queues => POLITENESS), dedupe (normalised URL set / Bloom filter), robots.txt rules, depth limit, priority.
 * Simulated web + virtual clock so we can PROVE no host is hit more often than its crawl-delay.
 */
public class WebCrawler {
    static String normalize(String u) { u = u.toLowerCase(); int h = u.indexOf('#'); if (h >= 0) u = u.substring(0, h); return u.endsWith("/") && u.length() > 8 ? u.substring(0, u.length() - 1) : u; }
    static String host(String u) { String r = u.substring(u.indexOf("//") + 2); int s = r.indexOf('/'); return s < 0 ? r : r.substring(0, s); }
    record Fetch(String url, long at) {}
    static List<Fetch> crawl(String seed, Map<String, List<String>> web, Set<String> robotsDisallowed, long delayMs, int maxDepth) {
        Map<String, Deque<String[]>> frontier = new TreeMap<>(); Map<String, Long> nextOk = new HashMap<>(); Set<String> seen = new HashSet<>(); List<Fetch> log = new ArrayList<>(); long now = 0;
        seen.add(normalize(seed)); frontier.computeIfAbsent(host(seed), k -> new ArrayDeque<>()).add(new String[]{normalize(seed), "0"});
        while (frontier.values().stream().anyMatch(q -> !q.isEmpty())) {
            String ready = null; long soonest = Long.MAX_VALUE;
            for (var e : frontier.entrySet()) if (!e.getValue().isEmpty()) { long t = nextOk.getOrDefault(e.getKey(), 0L); if (t <= now) { ready = e.getKey(); break; } soonest = Math.min(soonest, t); }
            if (ready == null) { now = soonest; continue; }                                         // every host is cooling down: advance time
            String[] item = frontier.get(ready).poll(); String url = item[0]; int depth = Integer.parseInt(item[1]);
            if (robotsDisallowed.contains(url)) continue;
            log.add(new Fetch(url, now)); nextOk.put(ready, now + delayMs);
            if (depth < maxDepth) for (String link : web.getOrDefault(url, List.of())) { String n = normalize(link); if (seen.add(n)) frontier.computeIfAbsent(host(n), k -> new ArrayDeque<>()).add(new String[]{n, String.valueOf(depth + 1)}); }
        }
        return log;
    }
    public static void main(String[] args) {
        Map<String, List<String>> web = new HashMap<>(); web.put("http://a.com", List.of("http://a.com/x", "http://b.com", "http://a.com/x#frag", "http://a.com/"));
        web.put("http://a.com/x", List.of("http://a.com/y", "http://b.com/p")); web.put("http://b.com", List.of("http://a.com", "http://b.com/p", "http://b.com/secret")); web.put("http://a.com/y", List.of("http://c.com/deep"));
        List<Fetch> log = crawl("http://a.com/", web, Set.of("http://b.com/secret"), 1000, 3);
        List<String> urls = log.stream().map(Fetch::url).toList(); T.eq(urls.size(), new HashSet<>(urls).size(), "every URL fetched at most once (dedupe/normalisation)");
        T.check(urls.containsAll(List.of("http://a.com", "http://a.com/x", "http://a.com/y", "http://b.com", "http://b.com/p", "http://c.com/deep")), "reachable pages crawled: " + urls); T.check(!urls.contains("http://b.com/secret"), "robots.txt respected");
        Map<String, Long> last = new HashMap<>(); for (Fetch f : log) { Long prev = last.put(host(f.url()), f.at()); T.check(prev == null || f.at() - prev >= 1000, "politeness violated for " + host(f.url())); }
    }
}
