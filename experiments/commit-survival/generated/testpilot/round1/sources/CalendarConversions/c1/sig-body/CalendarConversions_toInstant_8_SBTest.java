package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toInstant_8_SBTest {

    @Test
    public void testToInstant() {
        // ---- Happy path: Calendar -> Instant ----
        // Create a GregorianCalendar set to a known instant (2023‑01‑01T12:34:56Z)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.JANUARY, 1, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 0); // clear millis

        // Expected Instant
        Instant expected = Instant.ofEpochSecond(
                1672578896L); // epoch seconds for 2023‑01‑01T12:34:56Z

        // The Converter argument is not used by the method, so we can pass null
        Instant result = CalendarConversions.toInstant(cal, null);

        assertEquals("Instant produced from Calendar does not match expected value",
                expected, result);

        // ---- Negative path: non‑Calendar argument should throw ClassCastException ----
        Object notACalendar = "I am not a Calendar";
        try {
            CalendarConversions.toInstant(notACalendar, null);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
