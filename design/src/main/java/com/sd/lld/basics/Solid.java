package com.sd.lld.basics;

import com.sd.common.T;
import java.util.*;

/** SOLID principles - each with the violating idea in the comment and the fixed design in code. */
public class Solid {
    // S - Single Responsibility: one reason to change. (Bad: Invoice that also prints & saves.)
    record Invoice(String id, double amount) {}
    static class InvoicePrinter { String print(Invoice i) { return "Invoice#" + i.id() + " $" + i.amount(); } }
    static class InvoiceRepository { final Map<String, Invoice> db = new HashMap<>(); void save(Invoice i) { db.put(i.id(), i); } }

    // O - Open/Closed: extend by adding classes, not editing if/else chains.
    interface DiscountPolicy { double apply(double price); }
    static class NoDiscount implements DiscountPolicy { public double apply(double p) { return p; } }
    static class Percent implements DiscountPolicy {
        final double pct; Percent(double pct) { this.pct = pct; }
        public double apply(double p) { return p * (1 - pct / 100); }
    }
    static class Festival implements DiscountPolicy { public double apply(double p) { return Math.max(0, p - 50); } } // new rule, zero edits elsewhere
    static double checkout(double price, DiscountPolicy d) { return d.apply(price); }

    // L - Liskov: subtypes must be usable wherever the base type is. (Bad: Penguin extends Bird{fly()}.)
    interface Bird { String name(); }
    interface FlyingBird extends Bird { String fly(); }
    static class Sparrow implements FlyingBird { public String name() { return "Sparrow"; } public String fly() { return "flap"; } }
    static class Penguin implements Bird { public String name() { return "Penguin"; } }

    // I - Interface Segregation: small client-specific interfaces.
    interface Workable { void work(); }
    interface Eatable { void eat(); }
    static class Human implements Workable, Eatable { public void work() {} public void eat() {} }
    static class Robot implements Workable { public void work() {} } // not forced to eat()

    // D - Dependency Inversion: high-level policy depends on abstraction; inject details.
    interface MessageSender { String send(String to, String msg); }
    static class EmailSender implements MessageSender { public String send(String to, String m) { return "email:" + to + ":" + m; } }
    static class SmsSender implements MessageSender { public String send(String to, String m) { return "sms:" + to + ":" + m; } }
    static class AlertService {
        private final MessageSender sender;
        AlertService(MessageSender s) { this.sender = s; } // constructor injection
        String alert(String to) { return sender.send(to, "ALERT"); }
    }

    public static void main(String[] args) {
        InvoiceRepository repo = new InvoiceRepository(); Invoice inv = new Invoice("1", 99.5); repo.save(inv);
        T.eq("Invoice#1 $99.5", new InvoicePrinter().print(inv), "SRP");
        T.eq(90.0, checkout(100, new Percent(10)), "OCP percent");
        T.eq(50.0, checkout(100, new Festival()), "OCP new policy");
        T.eq(100.0, checkout(100, new NoDiscount()), "OCP none");
        List<Bird> birds = List.of(new Sparrow(), new Penguin());
        for (Bird b : birds) if (b instanceof FlyingBird f) T.eq("flap", f.fly(), "LSP");
        T.eq("sms:bob:ALERT", new AlertService(new SmsSender()).alert("bob"), "DIP");
        T.eq("email:bob:ALERT", new AlertService(new EmailSender()).alert("bob"), "DIP2");
    }
}
