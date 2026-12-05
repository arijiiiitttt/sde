package com.sd.lld.patterns.behavioral;

import com.sd.common.T;

/** Chain of Responsibility: pass a request along handlers until one handles it (servlet filters, ATM cash dispenser). */
public class ChainOfResponsibilityPattern {
    abstract static class Handler {
        private Handler next;
        Handler then(Handler n) { this.next = n; return n; }
        String handle(int amount) { return canHandle(amount) ? process(amount) : (next != null ? next.handle(amount) : "UNHANDLED"); }
        abstract boolean canHandle(int a); abstract String process(int a);
    }
    static class Clerk extends Handler { boolean canHandle(int a) { return a <= 100; } String process(int a) { return "Clerk"; } }
    static class Manager extends Handler { boolean canHandle(int a) { return a <= 1000; } String process(int a) { return "Manager"; } }
    static class Director extends Handler { boolean canHandle(int a) { return a <= 10000; } String process(int a) { return "Director"; } }
    public static void main(String[] args) {
        Handler h = new Clerk(); h.then(new Manager()).then(new Director());
        T.eq("Clerk", h.handle(50), "c"); T.eq("Manager", h.handle(500), "m"); T.eq("Director", h.handle(5000), "d"); T.eq("UNHANDLED", h.handle(99999), "u");
    }
}
