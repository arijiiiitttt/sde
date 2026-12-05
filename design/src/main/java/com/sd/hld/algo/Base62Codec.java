package com.sd.hld.algo;

import com.sd.common.T;

/** Base62 encode/decode of a numeric id -> short code. 62^7 = 3.5 trillion combinations (enough for URL shorteners). */
public class Base62Codec {
    private static final String ALPHA = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    public static String encode(long n) { if (n == 0) return "0"; StringBuilder sb = new StringBuilder(); while (n > 0) { sb.append(ALPHA.charAt((int) (n % 62))); n /= 62; } return sb.reverse().toString(); }
    public static long decode(String s) { long n = 0; for (char c : s.toCharArray()) n = n * 62 + ALPHA.indexOf(c); return n; }
    public static void main(String[] args) {
        T.eq("0", encode(0), "zero"); T.eq("1C", encode(100), "100 = 1*62 + 38"); T.eq(123456789L, decode(encode(123456789L)), "round trip"); T.eq(7, encode((long) Math.pow(62, 6)).length(), "62^6 needs 7 chars");
    }
}
