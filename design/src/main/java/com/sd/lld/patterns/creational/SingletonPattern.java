package com.sd.lld.patterns.creational;

import com.sd.common.T;

/** Singleton: exactly one instance. Three safe Java variants. */
public class SingletonPattern {
    // 1. Enum singleton - simplest, serialization & reflection safe (Effective Java recommendation).
    enum EnumSingleton { INSTANCE; int counter; int next() { return ++counter; } }

    // 2. Initialization-on-demand holder - lazy + thread-safe without locks.
    static class Holder {
        private Holder() {}
        private static class Lazy { static final Holder INSTANCE = new Holder(); }
        static Holder get() { return Lazy.INSTANCE; }
    }

    // 3. Double-checked locking - needs volatile!
    static class Dcl {
        private static volatile Dcl instance;
        private Dcl() {}
        static Dcl get() {
            Dcl r = instance;
            if (r == null) { synchronized (Dcl.class) { r = instance; if (r == null) instance = r = new Dcl(); } }
            return r;
        }
    }

    public static void main(String[] args) {
        EnumSingleton.INSTANCE.next();
        T.eq(2, EnumSingleton.INSTANCE.next(), "enum singleton state shared");
        T.check(Holder.get() == Holder.get(), "holder same instance");
        T.check(Dcl.get() == Dcl.get(), "dcl same instance");
    }
}
