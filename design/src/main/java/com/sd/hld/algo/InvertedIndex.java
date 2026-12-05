package com.sd.hld.algo;

import com.sd.common.T;
import java.util.*;
import java.util.stream.*;

/** Search engine core (Lucene/Elasticsearch idea): analyzer -> inverted index (term -> postings) -> TF-IDF ranking; boolean AND via posting-list intersection. */
public class InvertedIndex {
    private static final Set<String> STOP = Set.of("the", "a", "an", "of", "and", "to", "in", "is");
    private final Map<String, Map<Integer, Integer>> postings = new HashMap<>();        // term -> (docId -> term frequency)
    private final Map<Integer, String> docs = new HashMap<>(); private final Map<Integer, Integer> len = new HashMap<>();
    static List<String> analyze(String text) { return Arrays.stream(text.toLowerCase().split("[^a-z0-9]+")).filter(w -> !w.isEmpty() && !STOP.contains(w)).map(w -> w.endsWith("s") && w.length() > 3 ? w.substring(0, w.length() - 1) : w).toList(); }
    void index(int id, String text) { docs.put(id, text); List<String> toks = analyze(text); len.put(id, toks.size()); for (String t : toks) postings.computeIfAbsent(t, k -> new HashMap<>()).merge(id, 1, Integer::sum); }
    List<Integer> search(String query, int k) {
        Map<Integer, Double> score = new HashMap<>(); int n = docs.size();
        for (String t : analyze(query)) { var p = postings.get(t); if (p == null) continue; double idf = Math.log(1 + (double) n / p.size()); p.forEach((d, tf) -> score.merge(d, ((double) tf / len.get(d)) * idf, Double::sum)); }
        return score.entrySet().stream().sorted(Map.Entry.<Integer, Double>comparingByValue().reversed()).limit(k).map(Map.Entry::getKey).toList();
    }
    List<Integer> and(String... terms) { List<Integer> res = null; for (String t : terms) { var p = postings.get(analyze(t).get(0)); List<Integer> ids = p == null ? List.of() : p.keySet().stream().sorted().toList(); if (res == null) res = new ArrayList<>(ids); else res.retainAll(ids); } return res; }
    public static void main(String[] args) {
        InvertedIndex ix = new InvertedIndex(); ix.index(1, "Consistent hashing distributes keys across servers"); ix.index(2, "Bloom filters and hashing: probabilistic membership tests");
        ix.index(3, "The CAP theorem and consistency models"); ix.index(4, "Hashing hashing hashing in hash tables");
        T.eq(4, ix.search("hashing", 3).get(0), "highest term frequency ranks first"); T.eq(List.of(3), ix.search("CAP theorem", 3), "stopwords removed, exact doc");
        T.eq(List.of(2), ix.and("hashing", "bloom"), "AND = posting intersection");
    }
}
