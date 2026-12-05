package com.sd.common;

/** Tiny zero-dependency test helper so every demo is self-verifying. */
public final class T {
    private T() {}
    public static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError("CHECK FAILED: " + msg);
    }
    public static void eq(Object expected, Object actual, String msg) {
        if (!java.util.Objects.equals(expected, actual))
            throw new AssertionError("CHECK FAILED: " + msg + " expected=" + expected + " actual=" + actual);
    }
    public static void section(String s) { System.out.println("  - " + s); }
    public static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
