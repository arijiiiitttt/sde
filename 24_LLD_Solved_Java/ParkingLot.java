import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

/** Parking Lot - Strategy (pricing + allocation), thread-safe allocation. Run: java -ea ParkingLot.java */
public class ParkingLot {
    enum VehicleType { BIKE, CAR, TRUCK }
    record Vehicle(String plate, VehicleType type) {}
    static class Spot {
        final int id; final VehicleType type; Vehicle vehicle;
        Spot(int id, VehicleType type) { this.id = id; this.type = type; }
        boolean isFree() { return vehicle == null; }
    }
    static class Ticket {
        final String id = UUID.randomUUID().toString().substring(0, 8); final Vehicle vehicle; final Spot spot; final long entryMillis;
        Ticket(Vehicle v, Spot s, long t) { vehicle = v; spot = s; entryMillis = t; }
    }
    interface PricingStrategy { double fee(long durationMillis, VehicleType t); }
    static class HourlyPricing implements PricingStrategy {
        private static final Map<VehicleType, Integer> RATE = Map.of(VehicleType.BIKE, 10, VehicleType.CAR, 20, VehicleType.TRUCK, 50);
        public double fee(long ms, VehicleType t) { long hours = Math.max(1, (long) Math.ceil(ms / 3_600_000.0)); return hours * RATE.get(t); }
    }
    interface AllocationStrategy { Optional<Spot> pick(List<Spot> spots, VehicleType t); }
    static class FirstFree implements AllocationStrategy {
        public Optional<Spot> pick(List<Spot> spots, VehicleType t) { return spots.stream().filter(s -> s.isFree() && s.type == t).findFirst(); }
    }

    private final List<Spot> spots; private final PricingStrategy pricing; private final AllocationStrategy alloc;
    private final Map<String, Ticket> active = new HashMap<>(); private final ReentrantLock lock = new ReentrantLock();
    ParkingLot(List<Spot> spots, PricingStrategy p, AllocationStrategy a) { this.spots = spots; pricing = p; alloc = a; }

    Ticket park(Vehicle v, long nowMillis) {
        lock.lock();                                     // prevents two vehicles getting the same spot
        try {
            Spot s = alloc.pick(spots, v.type()).orElseThrow(() -> new IllegalStateException("Lot full for " + v.type()));
            s.vehicle = v; Ticket t = new Ticket(v, s, nowMillis); active.put(t.id, t); return t;
        } finally { lock.unlock(); }
    }
    double unpark(String ticketId, long nowMillis) {
        lock.lock();
        try {
            Ticket t = active.remove(ticketId); if (t == null) throw new IllegalArgumentException("Invalid ticket");
            t.spot.vehicle = null; return pricing.fee(nowMillis - t.entryMillis, t.vehicle.type());
        } finally { lock.unlock(); }
    }

    public static void main(String[] args) {
        ParkingLot lot = new ParkingLot(List.of(new Spot(1, VehicleType.CAR), new Spot(2, VehicleType.BIKE)), new HourlyPricing(), new FirstFree());
        Ticket t = lot.park(new Vehicle("KA01", VehicleType.CAR), 0);
        boolean full = false;
        try { lot.park(new Vehicle("KA02", VehicleType.CAR), 0); } catch (IllegalStateException e) { full = true; }
        assert full;
        assert lot.unpark(t.id, (long) (2.5 * 3_600_000)) == 60.0;          // 3 hrs * 20
        System.out.println("ParkingLot OK");
    }
}
