package com.sd.lld.patterns.behavioral;

import com.sd.common.T;
import java.util.*;

/** Null Object: a do-nothing implementation instead of null checks everywhere. */
public class NullObjectPattern {
    interface Logger { void log(String m); }
    static class ConsoleLogger implements Logger { final List<String> out = new ArrayList<>(); public void log(String m) { out.add(m); } }
    static final Logger NOOP = m -> {};
    static class Service { private final Logger l; Service(Logger l) { this.l = l == null ? NOOP : l; } void run() { l.log("running"); } }
    public static void main(String[] args) {
        new Service(null).run();                                  // no NPE
        ConsoleLogger cl = new ConsoleLogger(); new Service(cl).run(); T.eq(1, cl.out.size(), "real logger");
    }
}
