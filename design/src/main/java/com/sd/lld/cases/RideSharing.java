package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Ride hailing core. Matching Strategy (nearest driver in radius), trip state machine, surge pricing from demand/supply ratio. */
public class RideSharing {
    record Loc(double x, double y) { double dist(Loc o) { return Math.hypot(x - o.x, y - o.y); } }
    static class Driver { final String id; Loc loc; boolean available = true; Driver(String id, Loc l) { this.id = id; loc = l; } }
    enum TripState { REQUESTED, ACCEPTED, STARTED, COMPLETED, CANCELLED }
    static class Trip { final String rider; final Driver driver; final Loc from, to; TripState state = TripState.ACCEPTED; Trip(String r, Driver d, Loc f, Loc t) { rider = r; driver = d; from = f; to = t; } }
    interface Matcher { Optional<Driver> match(Loc rider, Collection<Driver> drivers); }
    static final Matcher NEAREST_IN_3KM = (rider, ds) -> ds.stream().filter(d -> d.available && d.loc.dist(rider) <= 3).min(Comparator.comparingDouble(d -> d.loc.dist(rider)));
    private final Map<String, Driver> drivers = new HashMap<>(); private final Matcher matcher; private int requests;
    RideSharing(Matcher m) { matcher = m; }
    void online(Driver d) { drivers.put(d.id, d); }
    synchronized Optional<Trip> request(String rider, Loc from, Loc to) {
        requests++;
        return matcher.match(from, drivers.values()).map(d -> { d.available = false; return new Trip(rider, d, from, to); });   // atomic claim (synchronized)
    }
    double surge() { long free = drivers.values().stream().filter(d -> d.available).count(); return free == 0 ? 3.0 : Math.min(3.0, Math.max(1.0, (double) requests / free / 2)); }
    double fare(Trip t) { return (30 + 12 * t.from.dist(t.to)) * surge(); }
    void complete(Trip t) { t.state = TripState.COMPLETED; t.driver.available = true; t.driver.loc = t.to; }
    public static void main(String[] args) {
        RideSharing app = new RideSharing(NEAREST_IN_3KM); app.online(new Driver("d1", new Loc(1, 1))); app.online(new Driver("d2", new Loc(2, 0))); app.online(new Driver("far", new Loc(50, 50)));
        Trip t1 = app.request("r1", new Loc(0, 0), new Loc(5, 0)).get(); T.eq("d1", t1.driver.id, "nearest driver");
        Trip t2 = app.request("r2", new Loc(0, 0), new Loc(3, 0)).get(); T.eq("d2", t2.driver.id, "d1 busy -> d2");
        T.check(app.request("r3", new Loc(0, 0), new Loc(1, 1)).isEmpty(), "no driver within 3km");
        T.check(app.surge() >= 1.0, "surge >= 1"); app.complete(t1); T.check(t1.driver.available, "driver free again");
    }
}
