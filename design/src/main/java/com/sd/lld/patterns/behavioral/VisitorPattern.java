package com.sd.lld.patterns.behavioral;

import com.sd.common.T;
import java.util.*;

/** Visitor: add operations to a class hierarchy without modifying it (double dispatch). Java 21 sealed+switch is the modern alternative. */
public class VisitorPattern {
    interface Visitor<R> { R visit(Circle c); R visit(Square s); }
    interface Shape { <R> R accept(Visitor<R> v); }
    record Circle(double r) implements Shape { public <R> R accept(Visitor<R> v) { return v.visit(this); } }
    record Square(double a) implements Shape { public <R> R accept(Visitor<R> v) { return v.visit(this); } }
    static class Area implements Visitor<Double> {
        public Double visit(Circle c) { return Math.PI * c.r() * c.r(); } public Double visit(Square s) { return s.a() * s.a(); }
    }
    static class Perimeter implements Visitor<Double> {
        public Double visit(Circle c) { return 2 * Math.PI * c.r(); } public Double visit(Square s) { return 4 * s.a(); }
    }
    // Modern Java alternative: sealed interface + pattern-matching switch (compiler checks exhaustiveness)
    sealed interface Sh permits Ci, Sq {}
    record Ci(double r) implements Sh {} record Sq(double a) implements Sh {}
    static double area(Sh s) { return switch (s) { case Ci c -> Math.PI * c.r() * c.r(); case Sq q -> q.a() * q.a(); }; }

    public static void main(String[] args) {
        List<Shape> shapes = List.of(new Circle(1), new Square(2));
        double total = shapes.stream().mapToDouble(s -> s.accept(new Area())).sum();
        T.check(Math.abs(total - (Math.PI + 4)) < 1e-9, "visitor area"); T.eq(8.0, shapes.get(1).accept(new Perimeter()), "perimeter");
        T.eq(9.0, area(new Sq(3)), "sealed switch");
    }
}
