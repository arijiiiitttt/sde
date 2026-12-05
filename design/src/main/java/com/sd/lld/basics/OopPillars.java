package com.sd.lld.basics;

import com.sd.common.T;

/** The 4 pillars of OOP + composition over inheritance. */
public class OopPillars {
    // 1. ENCAPSULATION: hide state, expose behaviour, protect invariants.
    static class BankAccount {
        private double balance;
        void deposit(double a) { if (a <= 0) throw new IllegalArgumentException("amount>0"); balance += a; }
        void withdraw(double a) { if (a > balance) throw new IllegalStateException("insufficient"); balance -= a; }
        double balance() { return balance; }
    }

    // 2. ABSTRACTION: depend on "what", hide "how".
    interface Shape {
        double area();
        default String describe() { return getClass().getSimpleName() + String.format("(area=%.2f)", area()); }
    }
    record Circle(double r) implements Shape { public double area() { return Math.PI * r * r; } }
    record Rect(double w, double h) implements Shape { public double area() { return w * h; } }

    // 3. INHERITANCE: "is-a" reuse; template of behaviour.
    abstract static class Animal {
        abstract String sound();
        String speak() { return getClass().getSimpleName() + " says " + sound(); }
    }
    static class Dog extends Animal { String sound() { return "Woof"; } }
    static class Cat extends Animal { String sound() { return "Meow"; } }

    // 4. POLYMORPHISM: same call, different behaviour (runtime dispatch). Also overloading (compile-time).
    static String sum(int a, int b) { return "int:" + (a + b); }
    static String sum(double a, double b) { return "double:" + (a + b); }

    // COMPOSITION OVER INHERITANCE: "has-a", swap behaviour at runtime.
    interface Engine { int hp(); }
    static class Car {
        private Engine engine;
        Car(Engine e) { this.engine = e; }
        void swap(Engine e) { this.engine = e; }
        int power() { return engine.hp(); }
    }

    public static void main(String[] args) {
        BankAccount acc = new BankAccount(); acc.deposit(100); acc.withdraw(30);
        T.eq(70.0, acc.balance(), "encapsulation");
        try { acc.withdraw(1000); T.check(false, "must throw"); } catch (IllegalStateException expected) { }
        Shape[] shapes = {new Circle(1), new Rect(2, 3)};
        for (Shape s : shapes) System.out.println("    " + s.describe());
        Animal[] zoo = {new Dog(), new Cat()};
        T.eq("Dog says Woof", zoo[0].speak(), "polymorphism");
        T.eq("int:3", sum(1, 2), "overload int"); T.eq("double:3.0", sum(1.0, 2.0), "overload double");
        Car car = new Car(() -> 100); car.swap(() -> 300);
        T.eq(300, car.power(), "composition");
    }
}
