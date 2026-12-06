package com.atrium.time;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimeRangesTest {
    @Test
    void backToBackPeriodsDoNotOverlap() {
        assertFalse(TimeRanges.overlaps("08:30", "09:15", "09:15", "10:00"));
    }

    @Test
    void overlappingPeriodsAreCaught() {
        assertTrue(TimeRanges.overlaps("08:30", "09:15", "09:00", "09:40"));
    }

    @Test
    void endMustBeAfterStart() {
        assertTrue(TimeRanges.ordered("08:30", "09:15"));
        assertFalse(TimeRanges.ordered("09:15", "09:15"));
    }
}
