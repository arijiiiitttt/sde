package com.sd.lld.patterns.behavioral;

import com.sd.common.T;

/** State: behaviour changes with internal state; each state is an object (order lifecycle). */
public class StatePattern {
    interface State { State next(); State cancel(); String name(); }
    static class New implements State { public State next() { return new Paid(); } public State cancel() { return new Cancelled(); } public String name() { return "NEW"; } }
    static class Paid implements State { public State next() { return new Shipped(); } public State cancel() { return new Cancelled(); } public String name() { return "PAID"; } }
    static class Shipped implements State {
        public State next() { return new Delivered(); } public State cancel() { throw new IllegalStateException("too late"); } public String name() { return "SHIPPED"; }
    }
    static class Delivered implements State { public State next() { return this; } public State cancel() { throw new IllegalStateException(); } public String name() { return "DELIVERED"; } }
    static class Cancelled implements State { public State next() { throw new IllegalStateException(); } public State cancel() { return this; } public String name() { return "CANCELLED"; } }
    static class Order { State s = new New(); void next() { s = s.next(); } void cancel() { s = s.cancel(); } }

    public static void main(String[] args) {
        Order o = new Order(); o.next(); o.next(); T.eq("SHIPPED", o.s.name(), "state");
        try { o.cancel(); T.check(false, "cannot cancel shipped"); } catch (IllegalStateException ok) { }
        o.next(); T.eq("DELIVERED", o.s.name(), "end");
    }
}
