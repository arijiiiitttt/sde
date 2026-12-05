package com.sd.lld.patterns.structural;

import com.sd.common.T;
import java.lang.reflect.*;
import java.util.*;

/** Proxy: stand-in controlling access (virtual/lazy, protection, caching, logging). Includes JDK dynamic proxy. */
public class ProxyPattern {
    interface Image { String display(); }
    static class RealImage implements Image {
        static int loads; RealImage() { loads++; /* expensive disk load */ } public String display() { return "pixels"; }
    }
    static class LazyImageProxy implements Image {                         // virtual proxy
        private RealImage real;
        public String display() { if (real == null) real = new RealImage(); return real.display(); }
    }
    interface Doc { String read(); void write(String s); }
    static class ProtectionProxy implements Doc {                           // protection proxy
        private final Doc d; private final boolean admin;
        ProtectionProxy(Doc d, boolean admin) { this.d = d; this.admin = admin; }
        public String read() { return d.read(); }
        public void write(String s) { if (!admin) throw new SecurityException("read-only"); d.write(s); }
    }
    static class SimpleDoc implements Doc { String s = ""; public String read() { return s; } public void write(String x) { s = x; } }

    @SuppressWarnings("unchecked")
    static <T> T logging(T target, Class<T> iface, List<String> log) {      // dynamic proxy = AOP-style
        return (T) Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[]{iface},
            (p, m, a) -> { log.add("call " + m.getName()); return m.invoke(target, a); });
    }
    public static void main(String[] args) {
        Image img = new LazyImageProxy(); T.eq(0, RealImage.loads, "lazy: not loaded yet");
        img.display(); img.display(); T.eq(1, RealImage.loads, "loaded once");
        Doc guarded = new ProtectionProxy(new SimpleDoc(), false);
        try { guarded.write("x"); T.check(false, "must be denied"); } catch (SecurityException ok) { }
        List<String> log = new ArrayList<>(); Doc d = logging(new SimpleDoc(), Doc.class, log); d.write("hi"); d.read();
        T.eq(List.of("call write", "call read"), log, "dynamic proxy");
    }
}
