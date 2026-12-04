import java.util.*;
import java.util.function.Consumer;

/** All major design patterns in Java (runnable, self-testing). Run: java -ea Patterns.java */
public class Patterns {

    // ===== CREATIONAL =====
    // Singleton (enum - safest: thread-safe, serialization/reflection proof)
    enum AppConfig { INSTANCE; final Map<String, String> props = new HashMap<>(); }
    // Singleton (lazy, double-checked locking)
    static final class Registry {
        private static volatile Registry inst; private Registry() {}
        static Registry get() { if (inst == null) synchronized (Registry.class) { if (inst == null) inst = new Registry(); } return inst; }
    }
    // Factory Method
    interface Notification { String send(String m); }
    static class Email implements Notification { public String send(String m) { return "email:" + m; } }
    static class Sms implements Notification { public String send(String m) { return "sms:" + m; } }
    static class NotificationFactory {
        static Notification create(String type) { return switch (type) { case "email" -> new Email(); case "sms" -> new Sms(); default -> throw new IllegalArgumentException(type); }; }
    }
    // Abstract Factory
    interface Button { String render(); } interface Checkbox { String render(); }
    interface GuiFactory { Button button(); Checkbox checkbox(); }
    static class WinFactory implements GuiFactory { public Button button() { return () -> "WinButton"; } public Checkbox checkbox() { return () -> "WinCheckbox"; } }
    static class MacFactory implements GuiFactory { public Button button() { return () -> "MacButton"; } public Checkbox checkbox() { return () -> "MacCheckbox"; } }
    // Builder
    static class HttpRequest {
        final String url, method; final Map<String, String> headers; final int timeoutMs;
        private HttpRequest(Builder b) { url = b.url; method = b.method; headers = b.headers; timeoutMs = b.timeoutMs; }
        static Builder builder(String url) { return new Builder(url); }
        static class Builder {
            private final String url; private String method = "GET"; private final Map<String, String> headers = new HashMap<>(); private int timeoutMs = 5000;
            Builder(String url) { this.url = url; }
            Builder method(String m) { method = m; return this; } Builder header(String k, String v) { headers.put(k, v); return this; } Builder timeout(int t) { timeoutMs = t; return this; }
            HttpRequest build() { if (url == null || url.isBlank()) throw new IllegalStateException("url required"); return new HttpRequest(this); }
        }
    }
    // Prototype
    static class Shape implements Cloneable {
        List<Integer> pts = new ArrayList<>();
        @Override public Shape clone() { try { Shape s = (Shape) super.clone(); s.pts = new ArrayList<>(pts); return s; } catch (CloneNotSupportedException e) { throw new AssertionError(e); } }
    }

    // ===== STRUCTURAL =====
    // Adapter
    static class LegacyPrinter { String printText(String t) { return "LEGACY:" + t; } }
    interface Printer { String print(String t); }
    static class PrinterAdapter implements Printer { final LegacyPrinter l; PrinterAdapter(LegacyPrinter l) { this.l = l; } public String print(String t) { return l.printText(t); } }
    // Decorator
    interface Coffee { int cost(); }
    static class Espresso implements Coffee { public int cost() { return 100; } }
    static abstract class CoffeeDecorator implements Coffee { final Coffee c; CoffeeDecorator(Coffee c) { this.c = c; } }
    static class Milk extends CoffeeDecorator { Milk(Coffee c) { super(c); } public int cost() { return c.cost() + 20; } }
    static class Sugar extends CoffeeDecorator { Sugar(Coffee c) { super(c); } public int cost() { return c.cost() + 5; } }
    // Facade
    static class Home { List<String> watchMovie() { return List.of("lights off", "projector on", "play"); } }
    // Proxy (lazy + caching)
    interface Image { String show(); }
    static class RealImage implements Image { static int loads = 0; final String f; RealImage(String f) { this.f = f; loads++; } public String show() { return "showing " + f; } }
    static class ImageProxy implements Image { final String f; Image real; ImageProxy(String f) { this.f = f; } public String show() { if (real == null) real = new RealImage(f); return real.show(); } }
    // Composite
    interface FsItem { long size(); }
    record FileItem(long bytes) implements FsItem { public long size() { return bytes; } }
    static class Folder implements FsItem { final List<FsItem> kids = new ArrayList<>(); Folder add(FsItem i) { kids.add(i); return this; } public long size() { return kids.stream().mapToLong(FsItem::size).sum(); } }
    // Flyweight
    static class CharStyleFactory { static final Map<String, String> cache = new HashMap<>(); static String get(String font) { return cache.computeIfAbsent(font, f -> new String("style-" + f)); } }
    // Bridge: abstraction (Remote) separated from implementation (Device)
    interface Device { String on(); }
    static class Tv implements Device { public String on() { return "TV on"; } }
    static class Remote { final Device d; Remote(Device d) { this.d = d; } String power() { return d.on(); } }

    // ===== BEHAVIORAL =====
    // Strategy
    interface PayStrategy { String pay(int a); }
    static class Upi implements PayStrategy { public String pay(int a) { return "UPI " + a; } }
    static class Card implements PayStrategy { public String pay(int a) { return "CARD " + a; } }
    static class Checkout { PayStrategy s; Checkout(PayStrategy s) { this.s = s; } String pay(int a) { return s.pay(a); } }
    // Observer
    static class EventBus<T> { final List<Consumer<T>> subs = new ArrayList<>(); void subscribe(Consumer<T> c) { subs.add(c); } void publish(T e) { subs.forEach(s -> s.accept(e)); } }
    // Command with undo
    static class Light { boolean on; }
    interface Cmd { void exec(); void undo(); }
    static class LightOn implements Cmd { final Light l; LightOn(Light l) { this.l = l; } public void exec() { l.on = true; } public void undo() { l.on = false; } }
    // State
    enum TrafficLight { RED { TrafficLight next() { return GREEN; } }, GREEN { TrafficLight next() { return YELLOW; } }, YELLOW { TrafficLight next() { return RED; } }; abstract TrafficLight next(); }
    // Chain of Responsibility
    static abstract class Handler {
        Handler next; Handler then(Handler n) { next = n; return n; }
        String handle(Map<String, Object> req) { String r = process(req); if (r != null) return r; return next != null ? next.handle(req) : "OK"; }
        abstract String process(Map<String, Object> req);
    }
    static class AuthHandler extends Handler { String process(Map<String, Object> r) { return r.get("user") == null ? "401" : null; } }
    static class RateHandler extends Handler { String process(Map<String, Object> r) { return (int) r.getOrDefault("rate", 0) > 5 ? "429" : null; } }
    // Template Method
    static abstract class DataImport { final List<String> run() { return List.of(read(), transform(), save()); } abstract String read(); String transform() { return "default-transform"; } String save() { return "saved"; } }
    static class CsvImport extends DataImport { String read() { return "csv-read"; } }
    // Memento
    static class TextEditor { String text = ""; record Snapshot(String text) {} Snapshot save() { return new Snapshot(text); } void restore(Snapshot s) { text = s.text(); } }
    // Mediator
    static class ChatRoom { final List<String> users = new ArrayList<>(); List<String> send(String from, String msg) { List<String> r = new ArrayList<>(); users.stream().filter(u -> !u.equals(from)).forEach(u -> r.add(u + " got " + msg)); return r; } }
    // Iterator (Iterable)
    static class Range implements Iterable<Integer> {
        final int lo, hi; Range(int lo, int hi) { this.lo = lo; this.hi = hi; }
        public Iterator<Integer> iterator() { return new Iterator<>() { int i = lo; public boolean hasNext() { return i < hi; } public Integer next() { return i++; } }; }
    }
    // Visitor
    interface Visitor { int visit(Num n); int visit(Add a); }
    interface Expr { int accept(Visitor v); }
    record Num(int v) implements Expr { public int accept(Visitor vis) { return vis.visit(this); } }
    record Add(Expr l, Expr r) implements Expr { public int accept(Visitor vis) { return vis.visit(this); } }
    static class Eval implements Visitor { public int visit(Num n) { return n.v(); } public int visit(Add a) { return a.l().accept(this) + a.r().accept(this); } }

    public static void main(String[] args) {
        assert AppConfig.INSTANCE == AppConfig.INSTANCE && Registry.get() == Registry.get();
        assert NotificationFactory.create("sms").send("hi").equals("sms:hi");
        GuiFactory gf = new MacFactory(); assert gf.button().render().equals("MacButton");
        HttpRequest rq = HttpRequest.builder("http://x").method("POST").header("A", "b").timeout(100).build(); assert rq.method.equals("POST") && rq.timeoutMs == 100;
        Shape s1 = new Shape(); s1.pts.add(1); Shape s2 = s1.clone(); s2.pts.add(2); assert s1.pts.size() == 1;
        assert new PrinterAdapter(new LegacyPrinter()).print("x").equals("LEGACY:x");
        assert new Sugar(new Milk(new Espresso())).cost() == 125;
        assert new Home().watchMovie().size() == 3;
        ImageProxy ip = new ImageProxy("a.png"); ip.show(); ip.show(); assert RealImage.loads == 1;
        assert new Folder().add(new FileItem(10)).add(new Folder().add(new FileItem(5))).size() == 15;
        assert CharStyleFactory.get("Arial") == CharStyleFactory.get("Arial");
        assert new Remote(new Tv()).power().equals("TV on");
        assert new Checkout(new Upi()).pay(500).equals("UPI 500");
        EventBus<String> bus = new EventBus<>(); List<String> got = new ArrayList<>(); bus.subscribe(got::add); bus.subscribe(e -> got.add(e + "!")); bus.publish("evt"); assert got.equals(List.of("evt", "evt!"));
        Light l = new Light(); Cmd c = new LightOn(l); c.exec(); assert l.on; c.undo(); assert !l.on;
        assert TrafficLight.RED.next().next() == TrafficLight.YELLOW;
        Handler chain = new AuthHandler(); chain.then(new RateHandler());
        assert chain.handle(Map.of("user", "u", "rate", 9)).equals("429") && chain.handle(Map.of()).equals("401") && chain.handle(Map.of("user", "u")).equals("OK");
        assert new CsvImport().run().equals(List.of("csv-read", "default-transform", "saved"));
        TextEditor te = new TextEditor(); te.text = "v1"; var snap = te.save(); te.text = "v2"; te.restore(snap); assert te.text.equals("v1");
        ChatRoom room = new ChatRoom(); room.users.addAll(List.of("a", "b", "c")); assert room.send("a", "hi").size() == 2;
        int sum = 0; for (int i : new Range(0, 5)) sum += i; assert sum == 10;
        assert new Add(new Num(2), new Add(new Num(3), new Num(4))).accept(new Eval()) == 9;
        System.out.println("Patterns OK");
    }
}
