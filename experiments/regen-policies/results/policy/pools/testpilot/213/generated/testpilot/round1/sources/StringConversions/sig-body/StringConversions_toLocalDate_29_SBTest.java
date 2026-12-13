package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tests for {@link StringConversions#toLocalDate(Object, Converter)}.
 */
public class StringConversions_toLocalDate_29_SBTest {

    @Test
    public void testToLocalDate() {
        // Prepare a known LocalDate instance
        LocalDate expected = LocalDate.of(2023, 8, 15);

        // 1. Direct LocalDate input should be returned unchanged
        assertEquals("LocalDate input should be returned as‑is",
                expected,
                StringConversions.toLocalDate(expected, null));

        // 2. LocalDateTime input should be converted to its date component
        LocalDateTime dateTime = LocalDateTime.of(2023, 8, 15, 10, 30, 45);
        assertEquals("LocalDateTime should be converted to its LocalDate",
                expected,
                StringConversions.toLocalDate(dateTime, null));

        // 3. String representation of a date should be parsed correctly
        String dateString = "2023-08-15";
        assertEquals("String date should be parsed to LocalDate",
                expected,
                StringConversions.toLocalDate(dateString, null));

        // 4. Null input should result in null output
        assertNull("Null input must return null",
                StringConversions.toLocalDate(null, null));
    }
}
