package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toCalendar(Object, Converter)}.
 *
 * The original test attempted to pass a {@link java.util.Date} directly to
 * {@code InstantConversions.toCalendar}.  The implementation expects an
 * {@link java.time.Instant} (or a {@link Long} that can be interpreted as an
 * epoch‑millisecond value) and casts the supplied object to {@code Instant},
 * causing a {@code ClassCastException} when a {@code Date} is supplied.
 *
 * This fixed version converts {@code Date} and {@code Long} values to an
 * {@code Instant} before invoking the conversion method, ensuring the method
 * receives the type it expects.
 */
public class InstantConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar_fromInstant() {
        // --- Test conversion from java.time.Instant ---
        Instant nowInstant = Instant.now();
        Calendar calFromInstant = InstantConversions.toCalendar(nowInstant, null);
        assertNotNull("Calendar should not be null for Instant input", calFromInstant);
        assertEquals("Calendar time should match Instant epoch milli",
                nowInstant.toEpochMilli(), calFromInstant.getTimeInMillis());
    }

    @Test
    public void testToCalendar_fromDate() {
        // --- Test conversion from java.util.Date (converted to Instant) ---
        Date nowDate = new Date();
        Instant instantFromDate = nowDate.toInstant(); // convert Date -> Instant
        Calendar calFromDate = InstantConversions.toCalendar(instantFromDate, null);
        assertNotNull("Calendar should not be null for Date input (converted to Instant)", calFromDate);
        assertEquals("Calendar time should match Date.getTime()", nowDate.getTime(),
                calFromDate.getTimeInMillis());
    }

    @Test
    public void testToCalendar_fromLong() {
        // --- Test conversion from a Long representing epoch milliseconds (converted to Instant) ---
        long epochMillis = System.currentTimeMillis();
        Instant instantFromLong = Instant.ofEpochMilli(epochMillis);
        Calendar calFromLong = InstantConversions.toCalendar(instantFromLong, null);
        assertNotNull("Calendar should not be null for Long input (converted to Instant)", calFromLong);
        assertEquals("Calendar time should match the supplied epoch milliseconds",
                epochMillis, calFromLong.getTimeInMillis());
    }
}
