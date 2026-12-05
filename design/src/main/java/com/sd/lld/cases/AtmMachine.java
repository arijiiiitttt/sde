package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: ATM. Chain of Responsibility for note dispensing, PIN auth with lockout, account ledger, daily limit. */
public class AtmMachine {
    static class Account { long balance; final String pin; int failed; boolean locked; long withdrawnToday; Account(long b, String p) { balance = b; pin = p; } }
    abstract static class Dispenser {
        final int note; int count; Dispenser next; Dispenser(int note, int count) { this.note = note; this.count = count; }
        void dispense(int amt, Map<Integer, Integer> out) {
            int use = Math.min(amt / note, count); if (use > 0) { out.put(note, use); amt -= use * note; }
            if (amt > 0) { if (next == null) throw new IllegalStateException("cannot dispense exact amount"); next.dispense(amt, out); }
        }
    }
    static class Note2000 extends Dispenser { Note2000(int c) { super(2000, c); } }
    static class Note500 extends Dispenser { Note500(int c) { super(500, c); } }
    static class Note100 extends Dispenser { Note100(int c) { super(100, c); } }
    private final Dispenser head; private final Map<String, Account> cards = new HashMap<>(); private static final long DAILY_LIMIT = 20_000;
    AtmMachine(int n2000, int n500, int n100) { head = new Note2000(n2000); head.next = new Note500(n500); head.next.next = new Note100(n100); }
    void register(String card, Account a) { cards.put(card, a); }
    Map<Integer, Integer> withdraw(String card, String pin, int amt) {
        Account a = cards.get(card); if (a == null || a.locked) throw new SecurityException("card blocked");
        if (!a.pin.equals(pin)) { if (++a.failed >= 3) a.locked = true; throw new SecurityException("wrong pin"); }
        a.failed = 0;
        if (amt % 100 != 0) throw new IllegalArgumentException("multiples of 100");
        if (a.balance < amt) throw new IllegalStateException("insufficient balance");
        if (a.withdrawnToday + amt > DAILY_LIMIT) throw new IllegalStateException("daily limit");
        Map<Integer, Integer> out = new LinkedHashMap<>(); head.dispense(amt, out);           // throws before debiting if impossible
        for (var e : out.entrySet()) { Dispenser d = head; while (d.note != e.getKey()) d = d.next; d.count -= e.getValue(); }
        a.balance -= amt; a.withdrawnToday += amt; return out;
    }
    public static void main(String[] args) {
        AtmMachine atm = new AtmMachine(5, 5, 5); atm.register("c1", new Account(10_000, "1234"));
        T.eq(Map.of(2000, 1, 500, 1, 100, 2), atm.withdraw("c1", "1234", 2700), "notes");
        for (int i = 0; i < 3; i++) try { atm.withdraw("c1", "0000", 100); } catch (SecurityException ignored) { }
        try { atm.withdraw("c1", "1234", 100); T.check(false, "locked after 3 failures"); } catch (SecurityException ok) { }
    }
}
