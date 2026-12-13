package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.Instant;

/**
 * Tests for {@link DoubleConversions#toLocalDateTime(Object, Converter)}.
 */
public class DoubleConversions_toLocalDateTime_7_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a double representing epoch seconds (2021‑06‑01T00:00:00Z)
        Double epochSeconds = 1622548800.0;

        // Expected LocalDateTime in UTC
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochSecond(1622548800L), ZoneOffset.UTC);

        // Act: convert using the method under test (converter argument is not needed for this conversion)
        LocalDateTime actual = DoubleConversions.toLocalDateTime(epochSeconds, null);

        // Assert: the conversion yields the expected LocalDateTime
        assertEquals("The converted LocalDateTime should match the expected UTC value", expected, actual);
    }
}
