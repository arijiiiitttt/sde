package com.sd.lld.patterns.structural;

import com.sd.common.T;
import java.util.*;

/** Flyweight: share intrinsic (immutable) state across many objects to save memory. */
public class FlyweightPattern {
    record TreeType(String name, String color, String texture) {}          // intrinsic - shared
    static class TreeFactory {
        private static final Map<String, TreeType> cache = new HashMap<>();
        static TreeType get(String n, String c, String t) { return cache.computeIfAbsent(n + c + t, k -> new TreeType(n, c, t)); }
        static int count() { return cache.size(); }
    }
    record Tree(int x, int y, TreeType type) {}                           // extrinsic: position
    public static void main(String[] args) {
        List<Tree> forest = new ArrayList<>();
        for (int i = 0; i < 10_000; i++) forest.add(new Tree(i, i * 2, TreeFactory.get(i % 2 == 0 ? "Oak" : "Pine", "green", "rough")));
        T.eq(2, TreeFactory.count(), "only 2 shared TreeType objects for 10k trees");
    }
}
