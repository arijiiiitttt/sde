package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;

/** LLD: Logging framework (log4j-lite). Levels, Appenders (Strategy), Formatter, async appender via queue. */
public class LoggerFramework {
    enum Level { DEBUG, INFO, WARN, ERROR }
    record Event(Level level, String logger, String msg, long ts) {}
    interface Formatter { String format(Event e); }
    interface Appender { void append(Event e); Level min(); }
    static class MemoryAppender implements Appender {
        final List<String> lines = new CopyOnWriteArrayList<>(); final Level min; final Formatter f;
        MemoryAppender(Level min, Formatter f) { this.min = min; this.f = f; }
        public void append(Event e) { lines.add(f.format(e)); } public Level min() { return min; }
    }
    static class AsyncAppender implements Appender, AutoCloseable {          // decouple app threads from slow I/O
        private final Appender target; private final BlockingQueue<Event> q = new LinkedBlockingQueue<>(10_000); private final Thread t; private volatile boolean run = true;
        AsyncAppender(Appender target) {
            this.target = target;
            t = new Thread(() -> { try { while (run || !q.isEmpty()) { Event e = q.poll(20, TimeUnit.MILLISECONDS); if (e != null) target.append(e); } } catch (InterruptedException ignored) { } }); t.start();
        }
        public void append(Event e) { if (!q.offer(e)) { /* drop policy: never block business threads */ } }
        public Level min() { return target.min(); }
        public void close() throws Exception { run = false; t.join(); }
    }
    static class Logger {
        private final String name; private final List<Appender> appenders; Logger(String n, List<Appender> a) { name = n; appenders = a; }
        void log(Level l, String m) { Event e = new Event(l, name, m, System.currentTimeMillis()); for (Appender a : appenders) if (l.compareTo(a.min()) >= 0) a.append(e); }
        void info(String m) { log(Level.INFO, m); } void debug(String m) { log(Level.DEBUG, m); } void error(String m) { log(Level.ERROR, m); }
    }
    public static void main(String[] args) throws Exception {
        MemoryAppender all = new MemoryAppender(Level.DEBUG, e -> e.level() + " " + e.msg()), errs = new MemoryAppender(Level.ERROR, e -> "E:" + e.msg());
        try (AsyncAppender async = new AsyncAppender(all)) {
            Logger log = new Logger("svc", List.of(async, errs)); log.debug("d"); log.info("i"); log.error("boom");
        }
        T.eq(List.of("DEBUG d", "INFO i", "ERROR boom"), all.lines, "async preserves order"); T.eq(List.of("E:boom"), errs.lines, "level filter");
    }
}
