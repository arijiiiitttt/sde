package com.sd.lld.patterns.creational;

import com.sd.common.T;

/** Factory Method: subclass/creator decides which concrete product to instantiate. */
public class FactoryMethodPattern {
    interface Transport { String deliver(); }
    static class Truck implements Transport { public String deliver() { return "by road"; } }
    static class Ship implements Transport { public String deliver() { return "by sea"; } }

    abstract static class Logistics {
        abstract Transport createTransport();                       // the factory method
        String plan() { return "Deliver " + createTransport().deliver(); }
    }
    static class RoadLogistics extends Logistics { Transport createTransport() { return new Truck(); } }
    static class SeaLogistics extends Logistics { Transport createTransport() { return new Ship(); } }

    // Simple static factory (not GoF but ubiquitous):
    static Transport of(String type) {
        return switch (type) { case "road" -> new Truck(); case "sea" -> new Ship(); default -> throw new IllegalArgumentException(type); };
    }

    public static void main(String[] args) {
        T.eq("Deliver by road", new RoadLogistics().plan(), "road");
        T.eq("Deliver by sea", new SeaLogistics().plan(), "sea");
        T.eq("by sea", of("sea").deliver(), "static factory");
    }
}
