package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Library. Book (title) vs BookCopy (physical item), Member limits, due dates, fines, reservation queue. */
public class LibraryManagement {
    static final int MAX_BOOKS = 2, LOAN_DAYS = 14, FINE_PER_DAY = 2;
    static class Copy { final String id, isbn; String borrower; int due; Copy(String id, String isbn) { this.id = id; this.isbn = isbn; } }
    private final Map<String, List<Copy>> byIsbn = new HashMap<>(); private final Map<String, List<Copy>> loans = new HashMap<>(); private final Map<String, Deque<String>> reservations = new HashMap<>();
    void addCopy(String isbn, String copyId) { byIsbn.computeIfAbsent(isbn, k -> new ArrayList<>()).add(new Copy(copyId, isbn)); }
    String checkout(String member, String isbn, int today) {
        List<Copy> mine = loans.computeIfAbsent(member, k -> new ArrayList<>());
        if (mine.size() >= MAX_BOOKS) throw new IllegalStateException("limit reached");
        Deque<String> q = reservations.getOrDefault(isbn, new ArrayDeque<>());
        if (!q.isEmpty() && !q.peek().equals(member)) throw new IllegalStateException("reserved for " + q.peek());
        Copy c = byIsbn.getOrDefault(isbn, List.of()).stream().filter(x -> x.borrower == null).findFirst().orElseThrow(() -> new IllegalStateException("no copy available"));
        if (!q.isEmpty()) q.poll();
        c.borrower = member; c.due = today + LOAN_DAYS; mine.add(c); return c.id;
    }
    int checkin(String member, String copyId, int today) {
        Copy c = loans.get(member).stream().filter(x -> x.id.equals(copyId)).findFirst().orElseThrow();
        loans.get(member).remove(c); c.borrower = null; return Math.max(0, today - c.due) * FINE_PER_DAY;
    }
    void reserve(String member, String isbn) { reservations.computeIfAbsent(isbn, k -> new ArrayDeque<>()).add(member); }
    public static void main(String[] args) {
        LibraryManagement lib = new LibraryManagement(); lib.addCopy("978-1", "c1"); lib.addCopy("978-2", "c2"); lib.addCopy("978-3", "c3");
        String c1 = lib.checkout("ann", "978-1", 0); lib.checkout("ann", "978-2", 0);
        try { lib.checkout("ann", "978-3", 0); T.check(false, "limit"); } catch (IllegalStateException ok) { }
        lib.reserve("bob", "978-1"); T.eq(20, lib.checkin("ann", c1, 24), "10 days late x 2");
        try { lib.checkout("cat", "978-1", 25); T.check(false, "reserved for bob"); } catch (IllegalStateException ok) { }
        T.eq("c1", lib.checkout("bob", "978-1", 25), "bob gets it");
    }
}
