package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;
import java.util.function.LongSupplier;

/**
 * LLD: Parking Lot. Entities: Spot, Ticket, FeePolicy (Strategy), ParkingLot (facade).
 * Rules: bike fits any spot, car fits CAR/TRUCK spots, truck fits TRUCK only. Allocation = smallest fitting spot, nearest floor first.
 * Concurrency: park/unpark are synchronized (single lot instance); at scale use per-floor locks or a DB row lock on spot.
 */
public class ParkingLot {
    enum VehicleType { BIKE, CAR, TRUCK }
    record Ticket(String id, String plate, VehicleType type, int floor, int spotNo, long entryMs) {}
    static class Spot { final int floor, no; final VehicleType type; boolean free = true; Spot(int f, int n, VehicleType t) { floor = f; no = n; type = t; } }
    interface FeePolicy { long fee(VehicleType t, long minutes); }
    static class HourlyFee implements FeePolicy {
        private final Map<VehicleType, Long> rate = Map.of(VehicleType.BIKE, 10L, VehicleType.CAR, 20L, VehicleType.TRUCK, 50L);
        public long fee(VehicleType t, long minutes) { return Math.max(1, (minutes + 59) / 60) * rate.get(t); }   // ceil to hours, min 1 hour
    }

    private final List<Spot> spots = new ArrayList<>(); private final Map<String, Ticket> active = new HashMap<>();
    private final FeePolicy fee; private final LongSupplier clock; private int seq;
    ParkingLot(int floors, int bikes, int cars, int trucks, FeePolicy fee, LongSupplier clock) {
        this.fee = fee; this.clock = clock;
        for (int f = 0; f < floors; f++) { int n = 0;
            for (int i = 0; i < bikes; i++) spots.add(new Spot(f, n++, VehicleType.BIKE));
            for (int i = 0; i < cars; i++) spots.add(new Spot(f, n++, VehicleType.CAR));
            for (int i = 0; i < trucks; i++) spots.add(new Spot(f, n++, VehicleType.TRUCK)); }
        spots.sort(Comparator.comparingInt((Spot s) -> s.type.ordinal()).thenComparingInt(s -> s.floor).thenComparingInt(s -> s.no));
    }
    synchronized Ticket park(String plate, VehicleType t) {
        for (Spot s : spots) if (s.free && s.type.ordinal() >= t.ordinal()) {           // first fit in sorted order = smallest, nearest
            s.free = false; Ticket tk = new Ticket("T" + (++seq), plate, t, s.floor, s.no, clock.getAsLong()); active.put(tk.id(), tk); return tk; }
        throw new IllegalStateException("LOT_FULL");
    }
    synchronized long unpark(String ticketId) {
        Ticket tk = active.remove(ticketId); if (tk == null) throw new IllegalArgumentException("invalid ticket");
        spots.stream().filter(s -> s.floor == tk.floor() && s.no == tk.spotNo()).findFirst().orElseThrow().free = true;
        return fee.fee(tk.type(), (clock.getAsLong() - tk.entryMs()) / 60_000);
    }
    public static void main(String[] args) {
        long[] now = {0}; ParkingLot lot = new ParkingLot(2, 1, 1, 1, new HourlyFee(), () -> now[0]);
        Ticket bike = lot.park("B1", VehicleType.BIKE), car = lot.park("C1", VehicleType.CAR);
        T.eq(VehicleType.BIKE, lot.spots.stream().filter(s -> s.floor == bike.floor() && s.no == bike.spotNo()).findFirst().get().type, "bike gets bike spot");
        Ticket car2 = lot.park("C2", VehicleType.CAR); now[0] = 125 * 60_000L;
        T.eq(60L, lot.unpark(car.id()), "125 min => 3 hours x 20");
        lot.park("T1", VehicleType.TRUCK); lot.park("T2", VehicleType.TRUCK);
        try { lot.park("T3", VehicleType.TRUCK); T.check(false, "full"); } catch (IllegalStateException ok) { }
        T.check(car2 != null, "ok");
    }
}
