package com.sd.lld.patterns.structural;

import com.sd.common.T;
import java.util.*;

/** Composite: treat individual objects and trees of objects uniformly (file system, UI, org chart). */
public class CompositePattern {
    interface Node { long size(); String name(); }
    record FileNode(String name, long size) implements Node {}
    static class Dir implements Node {
        private final String name; private final List<Node> children = new ArrayList<>();
        Dir(String name) { this.name = name; }
        Dir add(Node n) { children.add(n); return this; }
        public String name() { return name; }
        public long size() { return children.stream().mapToLong(Node::size).sum(); }
    }
    public static void main(String[] args) {
        Dir root = new Dir("/").add(new FileNode("a.txt", 10)).add(new Dir("src").add(new FileNode("B.java", 90)).add(new Dir("empty")));
        T.eq(100L, root.size(), "recursive size");
    }
}
