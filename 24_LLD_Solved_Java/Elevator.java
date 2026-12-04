import java.util.*;

/** Elevator system: nearest-car dispatch + LOOK-style stop ordering. Run: java -ea Elevator.java */
public class Elevator {
    enum Dir { UP, DOWN, IDLE }
    static class Car {
        final int id; int floor = 0; Dir dir = Dir.IDLE; final TreeSet<Integer> stops = new TreeSet<>();
        Car(int id) { this.id = id; }
        void addStop(int f) { stops.add(f); }
        int cost(int f) { return Math.abs(floor - f) + stops.size(); }
        void step() {
            if (stops.isEmpty()) { dir = Dir.IDLE; return; }
            Integer up = stops.ceiling(floor), down = stops.floor(floor); Integer target;
            if (dir == Dir.DOWN && down != null) target = down;
            else if (dir == Dir.UP && up != null) target = up;
            else target = up != null ? up : down;
            dir = target > floor ? Dir.UP : target < floor ? Dir.DOWN : dir;
            floor += Integer.compare(target, floor);
            stops.remove(floor);
        }
    }
    static class Controller {
        final List<Car> cars = new ArrayList<>();
        Controller(int n) { for (int i = 0; i < n; i++) cars.add(new Car(i)); }
        int request(int floor) { Car best = Collections.min(cars, Comparator.comparingInt(c -> c.cost(floor))); best.addStop(floor); return best.id; }
        void tick() { cars.forEach(Car::step); }
    }
    public static void main(String[] a) {
        Controller c = new Controller(2);
        int c1 = c.request(5), c2 = c.request(2);
        assert c1 != c2;                                  // second request goes to the idle car
        for (int i = 0; i < 6; i++) c.tick();
        assert c.cars.get(c1).floor == 5 && c.cars.get(c2).floor == 2;
        System.out.println("Elevator OK");
    }
}
