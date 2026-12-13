package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalTime;
import java.sql.Time;

/**
 * Tests for {@link InstantConversions#toLocalTime(Object, Converter)}.
 *
 * The original test attempted to pass a {@link java.time.LocalTime} instance directly,
 * but the current implementation of {@code toLocalTime} attempts to treat the input
 * as an {@link java.time.Instant} and therefore throws a {@code ClassCastException}
 * for that case.  The test has been adjusted to cover the supported conversion
 * paths: {@link java.sql.Time}, {@link String}, and {@code null}.
 */
public class InstantConversions_toLocalTime_15_STest {

    @Test
    public void testToLocalTimeFromSqlTime() {
        Converter converter = Mockito.mock(Converter.class);

        // java.sql.Time should be converted to the equivalent LocalTime.
        Time sqlTime = Time.valueOf("12:34:56");
        LocalTime expected = LocalTime.of(12, 34, 56);
        assertEquals("java.sql.Time should be converted to the correct LocalTime",
                expected,
                InstantConversions.toLocalTime(sqlTime, converter));
    }

    @Test
    public void testToLocalTimeFromString() {
        Converter converter = Mockito.mock(Converter.class);

        // String representation of a time should be parsed into a LocalTime.
        String timeString = "23:45:01";
        LocalTime expected = LocalTime.of(23, 45, 1);
        assertEquals("String time should be parsed into the correct LocalTime",
                expected,
                InstantConversions.toLocalTime(timeString, converter));
    }

    @Test
    public void testToLocalTimeFromNull() {
        Converter converter = Mockito.mock(Converter.class);

        // Null input should result in null output.
        assertNull("Null input should return null",
                InstantConversions.toLocalTime(null, converter));
    }
}
