package com.sd.hld.algo;

import com.sd.common.T;
import java.util.*;

/** Typeahead: trie where every node caches its top-K completions (read O(prefix length), write O(len*K)). Real systems rebuild offline from logs + refresh hot prefixes in cache. */
public class TrieAutocomplete {
    private record Suggestion(String word, long freq) {}
    private static class Node { final Map<Character, Node> kids = new HashMap<>(); final List<Suggestion> top = new ArrayList<>(); }
    private final Node root = new Node(); private final int k; private final Map<String, Long> freq = new HashMap<>();
    public TrieAutocomplete(int k) { this.k = k; }
    public void record(String word, long count) {
        long f = freq.merge(word, count, Long::sum); Node n = root; update(n, word, f);
        for (char c : word.toCharArray()) { n = n.kids.computeIfAbsent(c, x -> new Node()); update(n, word, f); }
    }
    private void update(Node n, String w, long f) {
        n.top.removeIf(s -> s.word().equals(w)); n.top.add(new Suggestion(w, f));
        n.top.sort(Comparator.comparingLong(Suggestion::freq).reversed().thenComparing(Suggestion::word)); if (n.top.size() > k) n.top.remove(n.top.size() - 1);
    }
    public List<String> suggest(String prefix) { Node n = root; for (char c : prefix.toCharArray()) { n = n.kids.get(c); if (n == null) return List.of(); } return n.top.stream().map(Suggestion::word).toList(); }
    public static void main(String[] args) {
        TrieAutocomplete t = new TrieAutocomplete(3); t.record("system design", 100); t.record("system calls", 50); t.record("sys admin", 30); t.record("system", 70); t.record("syslog", 5);
        T.eq(List.of("system design", "system", "system calls"), t.suggest("sys"), "top-3 by frequency"); t.record("sys admin", 200);
        T.eq("sys admin", t.suggest("sys").get(0), "trending update"); T.eq(List.of(), t.suggest("zzz"), "no match");
    }
}
