package com.kits;

public final class TimeUtil {
    private TimeUtil() { }

    public static String format(long ms) {
        long s = Math.max(0, ms / 1000);
        long d = s / 86400; s %= 86400;
        long h = s / 3600;  s %= 3600;
        long m = s / 60;    s %= 60;
        return d + "d " + String.format("%02dh %02dm %02ds", h, m, s);
    }
}
