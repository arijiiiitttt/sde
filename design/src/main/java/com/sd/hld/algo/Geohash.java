package com.sd.hld.algo;

import com.sd.common.T;
import java.util.*;

/** Geohash: interleave lat/lon bisection bits -> base32 string. Shared prefix = nearby (proximity search = prefix match on 9 cells: self + 8 neighbours). */
public class Geohash {
    private static final String B32 = "0123456789bcdefghjkmnpqrstuvwxyz";
    public static String encode(double lat, double lon, int precision) {
        double[] latR = {-90, 90}, lonR = {-180, 180}; StringBuilder sb = new StringBuilder(); boolean even = true; int bit = 0, ch = 0;
        while (sb.length() < precision) {
            double[] r = even ? lonR : latR; double v = even ? lon : lat, mid = (r[0] + r[1]) / 2;
            ch <<= 1; if (v >= mid) { ch |= 1; r[0] = mid; } else r[1] = mid; even = !even;
            if (++bit == 5) { sb.append(B32.charAt(ch)); bit = 0; ch = 0; }
        }
        return sb.toString();
    }
    public static double[] decode(String hash) {                                   // returns {lat, lon} of cell centre
        double[] latR = {-90, 90}, lonR = {-180, 180}; boolean even = true;
        for (char c : hash.toCharArray()) { int v = B32.indexOf(c); for (int b = 4; b >= 0; b--) { double[] r = even ? lonR : latR, mid = new double[]{(r[0] + r[1]) / 2}; if (((v >> b) & 1) == 1) r[0] = mid[0]; else r[1] = mid[0]; even = !even; } }
        return new double[]{(latR[0] + latR[1]) / 2, (lonR[0] + lonR[1]) / 2};
    }
    public static void main(String[] args) {
        T.eq("u4pruydqqvj", encode(57.64911, 10.40744, 11), "reference value from the geohash spec/wikipedia");
        double[] c = decode("u4pruydqqvj"); T.check(Math.abs(c[0] - 57.64911) < 1e-4 && Math.abs(c[1] - 10.40744) < 1e-4, "decode round-trip");
        String a = encode(37.7749, -122.4194, 7), b = encode(37.7750, -122.4190, 7), far = encode(40.7128, -74.0060, 7);
        T.check(a.substring(0, 5).equals(b.substring(0, 5)), "nearby points share prefix"); T.check(!a.substring(0, 2).equals(far.substring(0, 2)), "far points differ");
    }
}
