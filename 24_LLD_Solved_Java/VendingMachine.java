import java.util.*;

/** Vending machine - State pattern. Run: java -ea VendingMachine.java */
public class VendingMachine {
    interface State {
        default void insert(VendingMachine m, int amt) { throw new IllegalStateException("invalid in " + getClass().getSimpleName()); }
        default String select(VendingMachine m, String code) { throw new IllegalStateException("invalid in " + getClass().getSimpleName()); }
        default int cancel(VendingMachine m) { throw new IllegalStateException("invalid in " + getClass().getSimpleName()); }
    }
    static class Idle implements State { public void insert(VendingMachine m, int amt) { m.balance += amt; m.state = new HasMoney(); } }
    static class HasMoney implements State {
        public void insert(VendingMachine m, int amt) { m.balance += amt; }
        public String select(VendingMachine m, String code) {
            Item it = m.inventory.get(code);
            if (it == null || it.qty == 0) throw new IllegalStateException("sold out");
            if (m.balance < it.price) throw new IllegalStateException("insufficient funds");
            it.qty--; int change = m.balance - it.price; m.balance = 0; m.state = new Idle(); return code + " change=" + change;
        }
        public int cancel(VendingMachine m) { int r = m.balance; m.balance = 0; m.state = new Idle(); return r; }
    }
    static class Item { int price, qty; Item(int p, int q) { price = p; qty = q; } }
    final Map<String, Item> inventory = new HashMap<>(); int balance; State state = new Idle();
    void insert(int amt) { state.insert(this, amt); }
    String select(String code) { return state.select(this, code); }
    int cancel() { return state.cancel(this); }
    public static void main(String[] a) {
        VendingMachine vm = new VendingMachine(); vm.inventory.put("A1", new Item(30, 1));
        vm.insert(20); vm.insert(20);
        assert vm.select("A1").equals("A1 change=10");
        vm.insert(50); boolean soldOut = false;
        try { vm.select("A1"); } catch (IllegalStateException e) { soldOut = true; }
        assert soldOut && vm.cancel() == 50;
        System.out.println("VendingMachine OK");
    }
}
