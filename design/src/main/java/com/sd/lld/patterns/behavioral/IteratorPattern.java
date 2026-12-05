package com.sd.lld.patterns.behavioral;

import com.sd.common.T;
import java.util.*;

/** Iterator: traverse a collection without exposing internals. Here: a binary tree in-order + Iterable. */
public class IteratorPattern {
    static class Tree implements Iterable<Integer> {
        private static class N { int v; N l, r; N(int v) { this.v = v; } }
        private N root;
        void add(int v) { root = add(root, v); }
        private N add(N n, int v) { if (n == null) return new N(v); if (v < n.v) n.l = add(n.l, v); else n.r = add(n.r, v); return n; }
        public Iterator<Integer> iterator() {
            Deque<N> st = new ArrayDeque<>(); for (N c = root; c != null; c = c.l) st.push(c);
            return new Iterator<>() {
                public boolean hasNext() { return !st.isEmpty(); }
                public Integer next() { N n = st.pop(); for (N c = n.r; c != null; c = c.l) st.push(c); return n.v; }
            };
        }
    }
    public static void main(String[] args) {
        Tree t = new Tree(); for (int v : new int[]{5, 2, 8, 1, 9, 3}) t.add(v);
        List<Integer> out = new ArrayList<>(); for (int v : t) out.add(v);
        T.eq(List.of(1, 2, 3, 5, 8, 9), out, "in-order");
    }
}
