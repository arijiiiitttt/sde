package com.sd.lld.patterns.structural;

import com.sd.common.T;

/** Decorator: add responsibilities dynamically by wrapping (java.io streams, Collections.synchronizedList). */
public class DecoratorPattern {
    interface Coffee { double cost(); String desc(); }
    static class Espresso implements Coffee { public double cost() { return 2; } public String desc() { return "Espresso"; } }
    abstract static class AddOn implements Coffee {
        protected final Coffee inner; AddOn(Coffee c) { inner = c; }
    }
    static class Milk extends AddOn { Milk(Coffee c) { super(c); } public double cost() { return inner.cost() + 0.5; } public String desc() { return inner.desc() + "+Milk"; } }
    static class Caramel extends AddOn { Caramel(Coffee c) { super(c); } public double cost() { return inner.cost() + 0.7; } public String desc() { return inner.desc() + "+Caramel"; } }
    public static void main(String[] args) {
        Coffee c = new Caramel(new Milk(new Milk(new Espresso())));
        T.eq("Espresso+Milk+Milk+Caramel", c.desc(), "desc"); T.check(Math.abs(c.cost() - 3.7) < 1e-9, "cost");
    }
}
