package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tests for {@link StringConversions#toLocalDate(Object, Converter)}.
 *
 * The original test passed {@link LocalDate} and {@link LocalDateTime} instances
 * directly to {@code StringConversions.toLocalDate}.  The implementation of
 * {@code toLocalDate} expects a {@code String} (or {@code null}) and therefore
 * attempted to cast the supplied objects to {@code String}, resulting in a
 * {@code ClassCastException}.  The fixed test supplies the appropriate string
 * representations instead, which the conversion method can parse correctly.
 */
public class StringConversions_toLocalDate_29_SBTest {

    @Test
    public void testToLocalDate() {
        // Expected LocalDate instance
        LocalDate expected = LocalDate.of(2023, 8, 15);

        // 1. String representation of a date should be parsed correctly
        String dateString = "2023-08-15";
        assertEquals("String date should be parsed to LocalDate",
                expected,
                StringConversions.toLocalDate(dateString, null));

        // 2. String representation of a LocalDateTime should be converted to its date component
        String dateTimeString = "2023-08-15T10:30:45";
        assertEquals("String LocalDateTime should be converted to its LocalDate",
                expected,
                StringConversions.toLocalDate(dateTimeString, null));

        // 3. Null input should result in null output
        assertNull("Null input must return null",
                StringConversions.toLocalDate(null, null));
    }
}
