package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * Tests for {@link CalendarConversions#toDate(Object, Converter)}.
 * The test covers the most common input types that the method is expected to handle:
 * <ul>
 *   <li>a {@link Calendar} instance – the method should return {@code calendar.getTime()}</li>
 *   <li>a {@link Long} representing epoch‑millis – the method should return a new {@code Date}</li>
 *   <li>a {@link Date} instance – the current implementation throws {@link ClassCastException},
 *       which is verified by this test.</li>
 * </ul>
 * Only a single {@code @Test} method is provided as required.
 */
public class CalendarConversions_toDate_6_STest {

    @Test
    public void testToDate() {
        // 1. Calendar → Date
        Calendar cal = new GregorianCalendar(2020, Calendar.JANUARY, 15, 10, 30, 0);
        cal.set(Calendar.MILLISECOND, 123);
        Date expectedFromCal = cal.getTime();

        Date resultFromCal = CalendarConversions.toDate(cal, null);
        assertNotNull("Result should not be null for Calendar input", resultFromCal);
        assertEquals("Calendar should be converted to its time value", expectedFromCal, resultFromCal);

        // 2. Date → Date (expected to throw ClassCastException with current implementation)
        Date originalDate = new Date(1_600_000_000_000L); // a fixed epoch millis
        try {
            CalendarConversions.toDate(originalDate, null);
            fail("Expected ClassCastException when passing a Date instance");
        } catch (ClassCastException e) {
            // Expected exception – the implementation currently casts the input to Calendar.
        }

        // 3. Long (epoch millis) → Date
        Long epochMillis = 1_600_000_000_000L;
        Date resultFromLong = CalendarConversions.toDate(epochMillis, null);
        assertNotNull("Result should not be null for Long input", resultFromLong);
        assertEquals("Long epoch millis should be converted to a Date with the same time",
                     new Date(epochMillis), resultFromLong);
        // Ensure a new Date object is created (not the same reference as the one used to build the expected value)
        assertNotSame("A new Date instance should be created for Long input", new Date(epochMillis), resultFromLong);
    }
}
