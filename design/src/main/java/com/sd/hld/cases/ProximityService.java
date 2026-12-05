package com.sd.hld.cases;

import com.sd.common.T;
import com.sd.hld.algo.Geohash;
import java.util.*;

/** HLD case: "Nearby places" (Yelp/Uber). Index = geohash cell -> places. Query = candidate cells (own + 8 neighbours, fixes the boundary problem) -> exact haversine filter -> sort by distance. */
public class ProximityService {
    record Place(String id, double lat, double lon) {}
    static final int P = 5; private final Map<String, List<Place>> cells = new HashMap<>();
    static double[] cellSize() { int bits = 5 * P, lonBits = (bits + 1) / 2, latBits = bits / 2; return new double[]{180.0 / (1L << latBits), 360.0 / (1L << lonBits)}; }
    void add(Place p) { cells.computeIfAbsent(Geohash.encode(p.lat(), p.lon(), P), k -> new ArrayList<>()).add(p); }
    static double km(double la1, double lo1, double la2, double lo2) { double dLa = Math.toRadians(la2 - la1), dLo = Math.toRadians(lo2 - lo1), a = Math.pow(Math.sin(dLa / 2), 2) + Math.cos(Math.toRadians(la1)) * Math.cos(Math.toRadians(la2)) * Math.pow(Math.sin(dLo / 2), 2); return 6371 * 2 * Math.asin(Math.sqrt(a)); }
    List<Place> nearby(double lat, double lon, double radiusKm) {
        double[] sz = cellSize(); Set<String> keys = new LinkedHashSet<>();
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) keys.add(Geohash.encode(Math.max(-89.99, Math.min(89.99, lat + i * sz[0])), ((lon + j * sz[1] + 540) % 360) - 180, P));
        List<Place> out = new ArrayList<>(); for (String k : keys) for (Place p : cells.getOrDefault(k, List.of())) if (km(lat, lon, p.lat(), p.lon()) <= radiusKm) out.add(p);
        out.sort(Comparator.comparingDouble(p -> km(lat, lon, p.lat(), p.lon()))); return out;
    }
    public static void main(String[] args) {
        ProximityService ps = new ProximityService(); Random r = new Random(11); List<Place> all = new ArrayList<>(); double cLat = 37.7749, cLon = -122.4194;
        for (int i = 0; i < 5000; i++) { Place p = new Place("p" + i, cLat + (r.nextDouble() - .5) * 0.4, cLon + (r.nextDouble() - .5) * 0.4); all.add(p); ps.add(p); }
        for (double[] q : new double[][]{{cLat, cLon}, {cLat + 0.07, cLon - 0.09}, {cLat - 0.1, cLon + 0.05}}) {
            List<String> exact = all.stream().filter(p -> km(q[0], q[1], p.lat(), p.lon()) <= 3).sorted(Comparator.comparingDouble(p -> km(q[0], q[1], p.lat(), p.lon()))).map(Place::id).toList();
            T.eq(exact, ps.nearby(q[0], q[1], 3).stream().map(Place::id).toList(), "geohash 9-cell search == brute force (" + exact.size() + " results)");
        }
    }
}
