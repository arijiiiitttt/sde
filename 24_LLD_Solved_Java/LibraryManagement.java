import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Library management: loans, limits, fines. Extend with Observer for notifications. Run: java -ea LibraryManagement.java */
public class LibraryManagement {
    static class Book { final String isbn, title; boolean available = true; Book(String i, String t) { isbn = i; title = t; } }
    static class Member { final String id, name; final Map<String, LocalDate> loans = new HashMap<>(); Member(String i, String n) { id = i; name = n; } }
    static class Library {
        static final int LOAN_DAYS = 14, FINE_PER_DAY = 2, MAX_LOANS = 3;
        final Map<String, Book> books = new HashMap<>(); final Map<String, Member> members = new HashMap<>();
        void checkout(String mid, String isbn, LocalDate today) {
            Member m = members.get(mid); Book b = books.get(isbn);
            if (!b.available) throw new IllegalStateException("book unavailable");
            if (m.loans.size() >= MAX_LOANS) throw new IllegalStateException("loan limit");
            b.available = false; m.loans.put(isbn, today.plusDays(LOAN_DAYS));
        }
        int returnBook(String mid, String isbn, LocalDate today) {
            Member m = members.get(mid); LocalDate due = m.loans.remove(isbn); books.get(isbn).available = true;
            return (int) Math.max(0, ChronoUnit.DAYS.between(due, today)) * FINE_PER_DAY;
        }
    }
    public static void main(String[] a) {
        Library lib = new Library(); lib.books.put("1", new Book("1", "DDIA")); lib.members.put("m1", new Member("m1", "Asha"));
        lib.checkout("m1", "1", LocalDate.of(2026, 1, 1));
        assert lib.returnBook("m1", "1", LocalDate.of(2026, 1, 20)) == 10;     // 5 days late * 2
        System.out.println("Library OK");
    }
}
