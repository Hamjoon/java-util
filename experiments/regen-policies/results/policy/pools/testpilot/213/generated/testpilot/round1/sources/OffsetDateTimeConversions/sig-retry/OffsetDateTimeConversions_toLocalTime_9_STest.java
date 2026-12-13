package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Fixed unit tests for {@link OffsetDateTimeConversions#toLocalTime(Object, String)}.
 *
 * The original test attempted to pass a {@code String} directly to the conversion method,
 * which caused a {@code ClassCastException} because the implementation expects an
 * {@code OffsetDateTime} (or a {@code LocalTime}) instance.  The test has been corrected
 * to only supply supported input types and to verify the expected behaviour for each.
 */
public class OffsetDateTimeConversions_toLocalTime_9_STest {

    @Test
    public void testToLocalTime_WithLocalTime() {
        // 1. Pass an existing LocalTime – the method should return an equal LocalTime
        LocalTime originalLocalTime = LocalTime.of(23, 45, 12);
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(originalLocalTime, null);
        assertEquals("Existing LocalTime should be returned unchanged", originalLocalTime, actual);
    }

    @Test
    public void testToLocalTime_WithOffsetDateTime() {
        // 2. Convert from an OffsetDateTime – the local time component should be extracted
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2023, 5, 10, 14, 30, 45, 0, ZoneOffset.UTC);
        LocalTime expected = offsetDateTime.toLocalTime();
        LocalTime actual = OffsetDateTimeConversions.toLocalTime(offsetDateTime, null);
        assertEquals("OffsetDateTime should be converted to its LocalTime part", expected, actual);
    }

    @Test
    public void testToLocalTime_WithNull() {
        // 3. Passing null should safely return null (no conversion performed)
        assertNull("Null input should result in null output", OffsetDateTimeConversions.toLocalTime(null, null));
    }
}
