package com.sd.hld.algo;

import com.sd.common.T;
import java.util.*;

/** Quadtree: adaptive spatial index; a cell splits into 4 when it holds > CAP points (dense cities get deep, deserts stay shallow). Range query + k-NN style radius search. */
public class QuadTree {
    record Point(double x, double y, String id) {}
    record Rect(double x, double y, double w, double h) {   // centre + half extents
        boolean contains(Point p) { return Math.abs(p.x() - x) <= w && Math.abs(p.y() - y) <= h; }
        boolean intersects(Rect o) { return Math.abs(x - o.x) <= w + o.w && Math.abs(y - o.y) <= h + o.h; } }
    private static final int CAP = 4; private final Rect bounds; private final List<Point> pts = new ArrayList<>(); private QuadTree[] kids;
    QuadTree(Rect b) { bounds = b; }
    boolean insert(Point p) {
        if (!bounds.contains(p)) return false;
        if (kids == null && pts.size() < CAP) { pts.add(p); return true; }
        if (kids == null) split();
        for (QuadTree k : kids) if (k.insert(p)) return true; return false;
    }
    private void split() {
        double hw = bounds.w() / 2, hh = bounds.h() / 2; kids = new QuadTree[]{new QuadTree(new Rect(bounds.x() - hw, bounds.y() - hh, hw, hh)), new QuadTree(new Rect(bounds.x() + hw, bounds.y() - hh, hw, hh)),
            new QuadTree(new Rect(bounds.x() - hw, bounds.y() + hh, hw, hh)), new QuadTree(new Rect(bounds.x() + hw, bounds.y() + hh, hw, hh))};
        for (Point p : pts) for (QuadTree k : kids) if (k.insert(p)) break; pts.clear();
    }
    void query(Rect r, List<Point> out) {
        if (!bounds.intersects(r)) return; for (Point p : pts) if (r.contains(p)) out.add(p);
        if (kids != null) for (QuadTree k : kids) k.query(r, out);
    }
    public static void main(String[] args) {
        QuadTree qt = new QuadTree(new Rect(0, 0, 100, 100)); Random r = new Random(5); List<Point> all = new ArrayList<>();
        for (int i = 0; i < 2000; i++) { Point p = new Point(r.nextDouble() * 200 - 100, r.nextDouble() * 200 - 100, "p" + i); all.add(p); T.check(qt.insert(p), "inserted"); }
        Rect q = new Rect(10, 10, 15, 15); List<Point> got = new ArrayList<>(); qt.query(q, got);
        T.eq(all.stream().filter(q::contains).count(), (long) got.size(), "quadtree result == brute force");
        T.check(!qt.insert(new Point(500, 500, "out")), "outside bounds rejected");
    }
}
