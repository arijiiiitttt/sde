package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Vending machine. State pattern (IDLE -> HAS_MONEY -> DISPENSE), inventory, greedy change-making. */
public class VendingMachine {
    enum State { IDLE, HAS_MONEY }
    record Item(String name, int price) {}
    private State state = State.IDLE; private int balance; private final Map<String, Integer> stock = new HashMap<>(); private final Map<String, Item> catalog = new HashMap<>();
    private static final int[] COINS = {100, 50, 25, 10, 5, 1};
    void load(Item i, int qty) { catalog.put(i.name(), i); stock.merge(i.name(), qty, Integer::sum); }
    void insert(int cents) { balance += cents; state = State.HAS_MONEY; }
    List<Integer> cancel() { List<Integer> c = change(balance); balance = 0; state = State.IDLE; return c; }
    Map.Entry<Item, List<Integer>> select(String name) {
        if (state != State.HAS_MONEY) throw new IllegalStateException("insert money first");
        Item it = catalog.get(name); if (it == null || stock.getOrDefault(name, 0) == 0) throw new IllegalStateException("sold out");
        if (balance < it.price()) throw new IllegalStateException("insufficient funds, need " + (it.price() - balance));
        stock.merge(name, -1, Integer::sum); List<Integer> ch = change(balance - it.price()); balance = 0; state = State.IDLE;
        return Map.entry(it, ch);
    }
    static List<Integer> change(int amt) { List<Integer> out = new ArrayList<>(); for (int c : COINS) while (amt >= c) { out.add(c); amt -= c; } return out; }
    public static void main(String[] args) {
        VendingMachine vm = new VendingMachine(); vm.load(new Item("cola", 125), 1);
        try { vm.select("cola"); T.check(false, "needs money"); } catch (IllegalStateException ok) { }
        vm.insert(100); try { vm.select("cola"); T.check(false, "insufficient"); } catch (IllegalStateException ok) { }
        vm.insert(100); var r = vm.select("cola"); T.eq("cola", r.getKey().name(), "dispensed"); T.eq(List.of(50, 25), r.getValue(), "change 75");
        vm.insert(5); try { vm.select("cola"); T.check(false, "sold out"); } catch (IllegalStateException ok) { }
        T.eq(List.of(5), vm.cancel(), "refund");
    }
}
