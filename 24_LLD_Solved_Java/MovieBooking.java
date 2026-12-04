import java.util.*;

/** BookMyShow seat booking: hold with TTL, confirm, expire; thread-safe. Run: java -ea MovieBooking.java */
public class MovieBooking {
    static class SeatUnavailable extends RuntimeException { SeatUnavailable(String m) { super(m); } }
    enum Status { FREE, HELD, BOOKED }
    static class Show {
        private final Map<String, Status> seats = new HashMap<>(); private final Map<String, Object[]> holds = new HashMap<>(); // seat -> [user, expiry]
        private final long ttlMs;
        Show(List<String> ids, long ttlMs) { ids.forEach(s -> seats.put(s, Status.FREE)); this.ttlMs = ttlMs; }
        private void expire(long now) {
            holds.entrySet().removeIf(e -> { boolean exp = (long) e.getValue()[1] <= now; if (exp) seats.put(e.getKey(), Status.FREE); return exp; });
        }
        synchronized void hold(String user, List<String> ids, long now) {
            expire(now);
            for (String s : ids) if (seats.get(s) != Status.FREE) throw new SeatUnavailable(s);   // all-or-nothing
            for (String s : ids) { seats.put(s, Status.HELD); holds.put(s, new Object[]{user, now + ttlMs}); }
        }
        synchronized void confirm(String user, List<String> ids, long now) {
            expire(now);
            for (String s : ids) { Object[] h = holds.get(s); if (h == null || !h[0].equals(user)) throw new SeatUnavailable("hold expired: " + s); }
            for (String s : ids) { seats.put(s, Status.BOOKED); holds.remove(s); }
        }
        synchronized Status status(String s) { return seats.get(s); }
    }
    public static void main(String[] args) throws Exception {
        Show show = new Show(List.of("A1", "A2"), 300_000);
        show.hold("u1", List.of("A1"), 0);
        boolean blocked = false;
        try { show.hold("u2", List.of("A1", "A2"), 10); } catch (SeatUnavailable e) { blocked = true; }
        assert blocked && show.status("A2") == Status.FREE;                      // all-or-nothing
        show.confirm("u1", List.of("A1"), 100); assert show.status("A1") == Status.BOOKED;
        show.hold("u3", List.of("A2"), 200);
        show.hold("u4", List.of("A2"), 200 + 300_001);                           // u3's hold expired
        // concurrency: only one of many threads can hold the same seat
        Show s2 = new Show(List.of("Z1"), 60_000); int[] wins = {0}; List<Thread> ts = new ArrayList<>();
        for (int i = 0; i < 20; i++) { final int id = i; Thread t = new Thread(() -> { try { s2.hold("u" + id, List.of("Z1"), 0); synchronized (wins) { wins[0]++; } } catch (SeatUnavailable ignored) {} }); ts.add(t); t.start(); }
        for (Thread t : ts) t.join();
        assert wins[0] == 1;
        System.out.println("MovieBooking OK");
    }
}
