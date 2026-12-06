package com.atrium.time;

/**
 * Compares zero-padded HH:mm strings. Back-to-back ranges do not overlap.
 */
public final class TimeRanges {
    private TimeRanges() {}

    public static boolean overlaps(String startA, String endA, String startB, String endB) {
        return startA.compareTo(endB) < 0 && startB.compareTo(endA) < 0;
    }

    public static boolean ordered(String start, String end) {
        return start.compareTo(end) < 0;
    }
}
