package com.sd.lld.patterns.creational;

import com.sd.common.T;
import java.util.*;

/** Prototype: clone existing objects (use copy-constructors; Cloneable is considered broken). */
public class PrototypePattern {
    abstract static class Shape {
        int x, y; Shape() {} Shape(Shape s) { this.x = s.x; this.y = s.y; }
        abstract Shape copy();
    }
    static class Circle extends Shape {
        int radius; List<String> tags = new ArrayList<>();
        Circle() {} Circle(Circle c) { super(c); radius = c.radius; tags = new ArrayList<>(c.tags); } // deep copy of mutable state
        Shape copy() { return new Circle(this); }
    }
    // Prototype registry: pre-configured templates cloned on demand.
    static class Registry {
        private final Map<String, Shape> protos = new HashMap<>();
        void register(String k, Shape s) { protos.put(k, s); }
        Shape create(String k) { return protos.get(k).copy(); }
    }

    public static void main(String[] args) {
        Circle c = new Circle(); c.radius = 5; c.tags.add("red");
        Registry reg = new Registry(); reg.register("big", c);
        Circle clone = (Circle) reg.create("big"); clone.tags.add("blue");
        T.eq(1, c.tags.size(), "deep copy isolates state"); T.eq(2, clone.tags.size(), "clone mutated");
        T.eq(5, clone.radius, "copied field");
    }
}
