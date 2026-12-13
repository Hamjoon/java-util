package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToZonedDateTime(Object)}.
 */
public class Converter_convertToZonedDateTime_17_SDTest {

    @Test
    public void testConvertToZonedDateTime() {
        // 1. Null input should return null
        assertNull("Null input must produce null", Converter.convertToZonedDateTime(null));

        // 2. Passing a ZonedDateTime should return the same instance (or an equal one)
        ZonedDateTime now = ZonedDateTime.now();
        assertEquals("ZonedDateTime input should be returned unchanged", now, Converter.convertToZonedDateTime(now));

        // 3. Converting a java.util.Date should yield a ZonedDateTime with the same instant in the system default zone
        Date date = new Date(1_678_889_730_000L); // Fixed epoch millisecond value
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        assertEquals("Date should be converted to ZonedDateTime with same instant", expectedFromDate,
                Converter.convertToZonedDateTime(date));

        // 4. Converting an ISO‑8601 string that includes a zone should produce the correct ZonedDateTime.
        //    The string does not contain an explicit offset; the offset is derived from the zone (Europe/Paris)
        //    which on 2023‑03‑15 is +01:00 (standard time). This matches the behavior of Converter.
        String isoString = "2023-03-15T10:15:30[Europe/Paris]";
        ZonedDateTime expectedFromString = ZonedDateTime.parse(isoString);
        assertEquals("ISO‑8601 string with zone should be parsed correctly", expectedFromString,
                Converter.convertToZonedDateTime(isoString));

        // 5. An unsupported type should result in an IllegalArgumentException
        try {
            Converter.convertToZonedDateTime(12345);
            fail("Expected IllegalArgumentException for unsupported input type");
        } catch (Exception e) {
            assertThat("Exception type should be IllegalArgumentException",
                    e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
