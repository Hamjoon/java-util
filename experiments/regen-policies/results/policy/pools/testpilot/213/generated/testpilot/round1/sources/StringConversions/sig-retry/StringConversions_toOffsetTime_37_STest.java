package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link StringConversions#toOffsetTime(Object, Converter)}.
 */
public class StringConversions_toOffsetTime_37_STest {

    @Test
    public void testToOffsetTime() {
        // a Converter instance is required – the implementation expects a non‑null Converter
        Converter converter = new Converter();

        // ----- 1. Null input should return null -----
        assertNull("Null source must produce null",
                StringConversions.toOffsetTime(null, converter));

        // ----- 2. Passing an OffsetTime should return the same instance (or an equal one) -----
        OffsetTime original = OffsetTime.of(9, 30, 15, 0, ZoneOffset.ofHours(-5));
        OffsetTime fromOffsetTime = StringConversions.toOffsetTime(original, converter);
        assertNotNull("Conversion of an OffsetTime must not be null", fromOffsetTime);
        assertEquals("Converted OffsetTime must be equal to the original", original, fromOffsetTime);

        // ----- 3. String representation with offset should be parsed correctly -----
        String timeString = "13:45:30+02:00";
        OffsetTime expected = OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHours(2));
        OffsetTime fromString = StringConversions.toOffsetTime(timeString, converter);
        assertNotNull("Conversion of a valid time string must not be null", fromString);
        assertEquals("Parsed OffsetTime does not match expected value", expected, fromString);

        // ----- 4. String without explicit offset should be treated as UTC -----
        String utcString = "07:15:00";
        OffsetTime utcExpected = OffsetTime.of(7, 15, 0, 0, ZoneOffset.UTC);
        OffsetTime utcResult = StringConversions.toOffsetTime(utcString, converter);
        assertNotNull("Conversion of a time‑only string must not be null", utcResult);
        assertEquals("Time‑only string should be interpreted as UTC", utcExpected, utcResult);
    }
}
