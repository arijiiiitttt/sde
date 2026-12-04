import java.util.*;
import java.util.function.Consumer;

/** Logger: levels, Chain of Responsibility handlers, singleton. Run: java -ea LoggerFramework.java */
public class LoggerFramework {
    enum Level { DEBUG, INFO, WARN, ERROR }
    static abstract class Handler {
        private final Level min; private Handler next;
        Handler(Level min) { this.min = min; }
        Handler next(Handler h) { this.next = h; return h; }
        void handle(Level l, String msg) { if (l.ordinal() >= min.ordinal()) write(l, msg); if (next != null) next.handle(l, msg); }
        abstract void write(Level l, String msg);
    }
    static class SinkHandler extends Handler {
        private final Consumer<String> sink; SinkHandler(Level min, Consumer<String> sink) { super(min); this.sink = sink; }
        void write(Level l, String msg) { sink.accept("[" + l + "] " + msg); }
    }
    static final class Logger {
        private static volatile Logger inst; private final Handler head;
        private Logger(Handler h) { head = h; }
        static Logger init(Handler h) { if (inst == null) synchronized (Logger.class) { if (inst == null) inst = new Logger(h); } return inst; }
        static Logger get() { return inst; }
        void log(Level l, String m) { head.handle(l, m); }
    }
    public static void main(String[] a) {
        List<String> console = new ArrayList<>(), file = new ArrayList<>();
        Handler h = new SinkHandler(Level.DEBUG, console::add); h.next(new SinkHandler(Level.ERROR, file::add));
        Logger.init(h);
        Logger.get().log(Level.INFO, "hello"); Logger.get().log(Level.ERROR, "boom");
        assert console.size() == 2 && file.equals(List.of("[ERROR] boom"));
        System.out.println("Logger OK");
    }
}
