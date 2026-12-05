package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Elevator. SCAN/LOOK scheduling per car + controller dispatch with a cost function. State machine: IDLE/UP/DOWN. */
public class ElevatorSystem {
    enum Dir { IDLE, UP, DOWN }
    static class Elevator {
        final int id; int floor; Dir dir = Dir.IDLE; final TreeSet<Integer> up = new TreeSet<>(), down = new TreeSet<>(); final List<Integer> stops = new ArrayList<>();
        Elevator(int id) { this.id = id; }
        void addStop(int f) {
            if (f > floor) up.add(f); else if (f < floor) down.add(f); else { stops.add(f); return; }
            if (dir == Dir.IDLE) dir = f > floor ? Dir.UP : Dir.DOWN;
        }
        void step() {                                                                  // one tick = one floor
            if (dir == Dir.UP) { floor++; if (up.remove(floor)) stops.add(floor); if (up.isEmpty()) dir = down.isEmpty() ? Dir.IDLE : Dir.DOWN; }
            else if (dir == Dir.DOWN) { floor--; if (down.remove(floor)) stops.add(floor); if (down.isEmpty()) dir = up.isEmpty() ? Dir.IDLE : Dir.UP; }
        }
        boolean idle() { return dir == Dir.IDLE; }
        int cost(int req, Dir want) {
            int d = Math.abs(floor - req);
            if (dir == Dir.IDLE) return d;
            boolean onTheWay = dir == want && ((dir == Dir.UP && req >= floor) || (dir == Dir.DOWN && req <= floor));
            return onTheWay ? d : d + 100;                                             // penalty: would have to finish current sweep first
        }
    }
    static class Controller {
        final List<Elevator> cars = new ArrayList<>();
        Controller(int n) { for (int i = 0; i < n; i++) cars.add(new Elevator(i)); }
        Elevator hallCall(int floor, Dir want) { Elevator best = cars.stream().min(Comparator.comparingInt(e -> e.cost(floor, want))).orElseThrow(); best.addStop(floor); return best; }
        void tick() { cars.forEach(Elevator::step); }
        boolean allIdle() { return cars.stream().allMatch(Elevator::idle); }
    }
    public static void main(String[] args) {
        Controller c = new Controller(2); c.cars.get(1).floor = 10;
        Elevator e = c.hallCall(3, Dir.UP); T.eq(0, e.id, "nearest car chosen");
        e.addStop(7); e.addStop(5); c.hallCall(1, Dir.UP);
        for (int i = 0; i < 50 && !c.allIdle(); i++) c.tick();
        T.eq(List.of(1, 3, 5, 7), e.stops, "hall call on the way (floor 1) is merged into the upward sweep");
        T.check(c.allIdle(), "all idle after serving");
    }
}
