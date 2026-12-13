package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toCalendar(Object, Converter)}.
 */
public class InstantConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar() {
        // --- Test conversion from java.util.Date ---
        Date nowDate = new Date();
        Calendar calFromDate = InstantConversions.toCalendar(nowDate, null);
        assertNotNull("Calendar should not be null for Date input", calFromDate);
        assertEquals("Calendar time should match Date.getTime()", nowDate.getTime(), calFromDate.getTimeInMillis());

        // --- Test conversion from java.time.Instant ---
        Instant nowInstant = Instant.now();
        Calendar calFromInstant = InstantConversions.toCalendar(nowInstant, null);
        assertNotNull("Calendar should not be null for Instant input", calFromInstant);
        assertEquals("Calendar time should match Instant epoch milli", nowInstant.toEpochMilli(), calFromInstant.getTimeInMillis());

        // --- Test conversion from a Long representing epoch milliseconds ---
        long epochMillis = System.currentTimeMillis();
        Calendar calFromLong = InstantConversions.toCalendar(Long.valueOf(epochMillis), null);
        assertNotNull("Calendar should not be null for Long input", calFromLong);
        assertEquals("Calendar time should match the supplied epoch milliseconds", epochMillis, calFromLong.getTimeInMillis());
    }
}
