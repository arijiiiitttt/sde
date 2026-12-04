"""Library management - entities, loan rules, fines (extend with Observer for notifications)."""
from datetime import date, timedelta
class Book:
    def __init__(s, isbn, title): s.isbn, s.title, s.available = isbn, title, True
class Member:
    MAX_LOANS = 3
    def __init__(s, mid, name): s.id, s.name, s.loans = mid, name, {}
class Library:
    LOAN_DAYS, FINE_PER_DAY = 14, 2
    def __init__(s): s.books, s.members = {}, {}
    def add_book(s, b): s.books[b.isbn] = b
    def add_member(s, m): s.members[m.id] = m
    def checkout(s, mid, isbn, today=None):
        m, b = s.members[mid], s.books[isbn]; today = today or date.today()
        if not b.available: raise RuntimeError("book unavailable")
        if len(m.loans) >= Member.MAX_LOANS: raise RuntimeError("loan limit")
        b.available = False; m.loans[isbn] = today + timedelta(days=s.LOAN_DAYS)
    def return_book(s, mid, isbn, today=None):
        m, b = s.members[mid], s.books[isbn]; today = today or date.today()
        due = m.loans.pop(isbn); b.available = True
        return max(0, (today - due).days) * s.FINE_PER_DAY
if __name__ == "__main__":
    L = Library(); L.add_book(Book("1", "DDIA")); L.add_member(Member("m1", "Asha"))
    L.checkout("m1", "1", date(2026, 1, 1)); print("fine:", L.return_book("m1", "1", date(2026, 1, 20)))  # 5 days late -> 10
