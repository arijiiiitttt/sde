package com.sd.lld.patterns.behavioral;

import com.sd.common.T;
import java.util.*;

/** Strategy: interchangeable algorithms behind one interface (pricing, routing, sorting, payment). */
public class StrategyPattern {
    interface RouteStrategy { int cost(int km, int minutes); }
    static final RouteStrategy FASTEST = (km, min) -> min;
    static final RouteStrategy SHORTEST = (km, min) -> km;
    static final RouteStrategy BALANCED = (km, min) -> km + min;
    record Route(String name, int km, int minutes) {}
    static Route pick(List<Route> routes, RouteStrategy s) { return routes.stream().min(Comparator.comparingInt(r -> s.cost(r.km(), r.minutes()))).orElseThrow(); }
    public static void main(String[] args) {
        List<Route> rs = List.of(new Route("highway", 50, 30), new Route("city", 20, 60), new Route("mixed", 30, 35));
        T.eq("highway", pick(rs, FASTEST).name(), "fastest"); T.eq("city", pick(rs, SHORTEST).name(), "shortest"); T.eq("mixed", pick(rs, BALANCED).name(), "balanced");
    }
}
