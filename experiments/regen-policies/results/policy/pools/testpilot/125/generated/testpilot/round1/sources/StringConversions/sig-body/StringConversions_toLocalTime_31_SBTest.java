package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalTime;

/**
 * Tests for {@link StringConversions#toLocalTime(Object, Converter)}.
 */
public class StringConversions_toLocalTime_31_SBTest {

    @Test
    public void testToLocalTime() {
        // 1. Direct LocalTime string – should be parsed without delegating to toZonedDateTime
        LocalTime expected = LocalTime.of(13, 45, 30);
        assertEquals("Direct LocalTime string should be parsed correctly",
                expected,
                StringConversions.toLocalTime("13:45:30", null));

        // 2. ISO‑ZonedDateTime string – parsing as LocalTime fails, fallback to toZonedDateTime
        String zonedStr = "2022-03-15T08:20:15+02:00[Europe/Paris]";
        LocalTime expectedFromZoned = LocalTime.of(8, 20, 15);
        assertEquals("ZonedDateTime string should yield its local time component",
                expectedFromZoned,
                StringConversions.toLocalTime(zonedStr, null));

        // 3. Completely unparsable string – both attempts should fail and return null
        assertNull("Unparsable string should result in null",
                StringConversions.toLocalTime("not a time", null));
    }
}
