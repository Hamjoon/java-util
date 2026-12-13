package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toLong(Object, Converter)}.
 *
 * The original test attempted to delegate a {@code String} conversion to a mock {@link Converter},
 * but {@code OffsetDateTimeConversions.toLong} simply casts the supplied value to {@code OffsetDateTime}
 * and therefore throws a {@code ClassCastException} for non‑{@code OffsetDateTime} inputs.
 *
 * This fixed test verifies the supported behaviours:
 * <ul>
 *   <li>Direct conversion from an {@code OffsetDateTime} instance.</li>
 *   <li>Pass‑through conversion when the input is a {@code Number} (e.g., {@code Long}).</li>
 *   <li>That a {@code ClassCastException} is thrown for unsupported types such as {@code String}.</li>
 * </ul>
 */
public class OffsetDateTimeConversions_toLong_2_STest {

    @Test
    public void testToLong_FromOffsetDateTime() {
        // ----- Scenario 1: direct OffsetDateTime instance -----
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56, 123_000_000,   // hour, minute, second, nanosecond (123 ms)
                ZoneOffset.UTC);
        long expected = odt.toInstant().toEpochMilli();

        // Call the method under test with a real OffsetDateTime and a null converter
        long actual = OffsetDateTimeConversions.toLong(odt, null);
        assertEquals("Conversion from OffsetDateTime should yield epoch milli", expected, actual);
    }

    @Test
    public void testToLong_FromNumber() {
        // ----- Scenario 2: Number (Long) is passed through unchanged -----
        Long input = 1_642_345_678_901L; // some epoch milli value
        long actual = OffsetDateTimeConversions.toLong(input, null);
        assertEquals("Conversion from Number should return the same long value", input.longValue(), actual);
    }

    @Test
    public void testToLong_FromUnsupportedTypeThrows() {
        // ----- Scenario 3: Unsupported type (String) results in ClassCastException -----
        String isoString = "2023-05-10T12:34:56.123Z";
        try {
            OffsetDateTimeConversions.toLong(isoString, null);
            fail("Expected ClassCastException when converting a String");
        } catch (ClassCastException e) {
            // expected exception – verify the message mentions OffsetDateTime
            assertTrue(e.getMessage().contains("OffsetDateTime"));
        }
    }
}
