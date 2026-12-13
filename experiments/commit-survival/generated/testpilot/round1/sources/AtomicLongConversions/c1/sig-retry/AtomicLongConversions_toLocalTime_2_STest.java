package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.LocalTime;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class AtomicLongConversions_toLocalTime_2_STest {

    @Test
    public void testToLocalTime() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 0 milliseconds since the epoch should map to midnight (00:00) in UTC
            LocalTime midnight = AtomicLongConversions.toLocalTime(new AtomicLong(0L), null);
            assertEquals(LocalTime.MIDNIGHT, midnight);

            // 3,600,000 milliseconds (1 hour) since the epoch should map to 01:00 in UTC
            LocalTime oneHour = AtomicLongConversions.toLocalTime(new AtomicLong(3_600_000L), null);
            assertEquals(LocalTime.of(1, 0), oneHour);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
