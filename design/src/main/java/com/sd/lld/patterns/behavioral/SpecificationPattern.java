package com.sd.lld.patterns.behavioral;

import com.sd.common.T;
import java.util.*;
import java.util.function.Predicate;

/** Specification: composable business rules (and/or/not) - great for search filters & validation. */
public class SpecificationPattern {
    record Product(String name, double price, String category) {}
    interface Spec<T> {
        boolean ok(T t);
        default Spec<T> and(Spec<T> o) { return t -> ok(t) && o.ok(t); }
        default Spec<T> or(Spec<T> o) { return t -> ok(t) || o.ok(t); }
        default Spec<T> not() { return t -> !ok(t); }
    }
    public static void main(String[] args) {
        Spec<Product> cheap = p -> p.price() < 100, books = p -> p.category().equals("book");
        List<Product> all = List.of(new Product("A", 50, "book"), new Product("B", 500, "book"), new Product("C", 20, "toy"));
        T.eq(1L, all.stream().filter(p -> cheap.and(books).ok(p)).count(), "cheap books");
        T.eq(2L, all.stream().filter(p -> cheap.ok(p)).count(), "cheap");
        T.eq(2L, all.stream().filter(p -> books.not().or(cheap.and(books)).ok(p)).count(), "composed");
    }
}
