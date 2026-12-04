import java.util.*;
import java.util.function.*;

/** More LLD: ATM (Chain of Responsibility), Snake & Ladder, In-memory File System (Composite),
 *  Text editor undo/redo (Command), Notification service (Strategy+Factory), Task scheduler (PriorityQueue). Run: java -ea MoreLLD.java */
public class MoreLLD {

    // ---------- ATM cash dispenser: Chain of Responsibility ----------
    static abstract class NoteHandler {
        final int denom; NoteHandler next; NoteHandler(int d) { denom = d; }
        NoteHandler then(NoteHandler n) { next = n; return n; }
        void dispense(int amount, Map<Integer, Integer> out) {
            int cnt = amount / denom; if (cnt > 0) out.put(denom, cnt);
            int rem = amount % denom;
            if (rem > 0) { if (next == null) throw new IllegalStateException("cannot dispense " + rem); next.dispense(rem, out); }
        }
    }
    static class Note extends NoteHandler { Note(int d) { super(d); } }

    // ---------- Snake & Ladder ----------
    static class SnakeLadder {
        final int size; final Map<Integer, Integer> jumps = new HashMap<>(); final Map<String, Integer> pos = new LinkedHashMap<>(); final Supplier<Integer> dice;
        SnakeLadder(int size, Map<Integer, Integer> jumps, List<String> players, Supplier<Integer> dice) { this.size = size; this.jumps.putAll(jumps); players.forEach(p -> pos.put(p, 0)); this.dice = dice; }
        String play() {
            while (true) for (String p : pos.keySet()) {
                int next = pos.get(p) + dice.get();
                if (next > size) continue;
                next = jumps.getOrDefault(next, next); pos.put(p, next);
                if (next == size) return p;
            }
        }
    }

    // ---------- In-memory File System: Composite ----------
    static abstract class Node { final String name; Node(String n) { name = n; } abstract long size(); }
    static class FileNode extends Node { final long bytes; FileNode(String n, long b) { super(n); bytes = b; } long size() { return bytes; } }
    static class Dir extends Node {
        final Map<String, Node> children = new TreeMap<>(); Dir(String n) { super(n); }
        long size() { return children.values().stream().mapToLong(Node::size).sum(); }
        Dir mkdir(String n) { return (Dir) children.computeIfAbsent(n, Dir::new); }
        void addFile(String n, long b) { children.put(n, new FileNode(n, b)); }
        void find(String suffix, String path, List<String> out) {
            for (Node c : children.values()) { String p = path + "/" + c.name; if (c instanceof Dir d) d.find(suffix, p, out); else if (c.name.endsWith(suffix)) out.add(p); }
        }
    }

    // ---------- Text editor undo/redo: Command ----------
    interface Command { void exec(); void undo(); }
    static class Editor {
        final StringBuilder text = new StringBuilder(); final Deque<Command> undo = new ArrayDeque<>(), redo = new ArrayDeque<>();
        void run(Command c) { c.exec(); undo.push(c); redo.clear(); }
        void undo() { if (!undo.isEmpty()) { Command c = undo.pop(); c.undo(); redo.push(c); } }
        void redo() { if (!redo.isEmpty()) { Command c = redo.pop(); c.exec(); undo.push(c); } }
        void insert(String s) { run(new Command() { public void exec() { text.append(s); } public void undo() { text.setLength(text.length() - s.length()); } }); }
    }

    // ---------- Notification service: Strategy + Factory + user preferences ----------
    interface Channel { String send(String to, String msg); }
    static class NotificationService {
        final Map<String, Channel> channels = new HashMap<>(); final Map<String, Set<String>> prefs = new HashMap<>();
        NotificationService() { channels.put("email", (t, m) -> "EMAIL to " + t + ": " + m); channels.put("sms", (t, m) -> "SMS to " + t + ": " + m); }
        List<String> notify(String user, String msg) {
            List<String> sent = new ArrayList<>();
            for (String ch : prefs.getOrDefault(user, Set.of("email"))) sent.add(channels.get(ch).send(user, msg));
            return sent;
        }
    }

    // ---------- Task scheduler: priority queue by run time ----------
    static class Scheduler {
        record Task(long runAt, String name, Runnable r) {}
        final PriorityQueue<Task> pq = new PriorityQueue<>(Comparator.comparingLong(Task::runAt));
        void schedule(long at, String name, Runnable r) { pq.add(new Task(at, name, r)); }
        List<String> runDue(long now) { List<String> ran = new ArrayList<>(); while (!pq.isEmpty() && pq.peek().runAt() <= now) { Task t = pq.poll(); t.r().run(); ran.add(t.name()); } return ran; }
    }

    public static void main(String[] args) {
        NoteHandler h = new Note(2000); h.then(new Note(500)).then(new Note(100));
        Map<Integer, Integer> out = new LinkedHashMap<>(); h.dispense(2700, out);
        assert out.equals(Map.of(2000, 1, 500, 1, 100, 2));

        Iterator<Integer> rolls = List.of(3, 4, 6, 6, 2, 1).iterator();
        SnakeLadder g = new SnakeLadder(10, Map.of(3, 9, 7, 2), List.of("A", "B"), rolls::next);
        // A:3->9 (ladder), B:4, A:9+6>10 skip, B:4+6=10 wins
        assert g.play().equals("B");

        Dir root = new Dir("/"); root.mkdir("docs").addFile("a.txt", 10); root.mkdir("docs").mkdir("img").addFile("b.png", 100); root.addFile("c.txt", 5);
        assert root.size() == 115; List<String> found = new ArrayList<>(); root.find(".txt", "", found);
        assert found.equals(List.of("/c.txt", "/docs/a.txt")) : found;

        Editor e = new Editor(); e.insert("Hello"); e.insert(" World"); e.undo(); assert e.text.toString().equals("Hello");
        e.redo(); assert e.text.toString().equals("Hello World");

        NotificationService ns = new NotificationService(); ns.prefs.put("bob", new LinkedHashSet<>(List.of("email", "sms")));
        assert ns.notify("bob", "hi").size() == 2 && ns.notify("amy", "hi").size() == 1;

        Scheduler s = new Scheduler(); int[] counter = {0}; s.schedule(20, "b", () -> counter[0] += 10); s.schedule(10, "a", () -> counter[0]++);
        assert s.runDue(15).equals(List.of("a")) && s.runDue(25).equals(List.of("b")) && counter[0] == 11;
        System.out.println("MoreLLD OK");
    }
}
