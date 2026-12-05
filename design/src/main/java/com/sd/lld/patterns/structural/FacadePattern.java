package com.sd.lld.patterns.structural;

import com.sd.common.T;
import java.util.*;

/** Facade: one simple entry point over a complex subsystem. */
public class FacadePattern {
    static class Inventory { boolean reserve(String sku) { return true; } }
    static class Payment { boolean charge(double amt) { return amt < 1000; } }
    static class Shipping { String ship(String sku) { return "TRACK-" + sku; } }
    static class OrderFacade {
        private final Inventory inv = new Inventory(); private final Payment pay = new Payment(); private final Shipping ship = new Shipping();
        String placeOrder(String sku, double amt) {
            if (!inv.reserve(sku)) return "OUT_OF_STOCK";
            if (!pay.charge(amt)) return "PAYMENT_FAILED";
            return ship.ship(sku);
        }
    }
    public static void main(String[] args) {
        OrderFacade f = new OrderFacade();
        T.eq("TRACK-X1", f.placeOrder("X1", 10), "ok"); T.eq("PAYMENT_FAILED", f.placeOrder("X1", 5000), "pay fail");
    }
}
