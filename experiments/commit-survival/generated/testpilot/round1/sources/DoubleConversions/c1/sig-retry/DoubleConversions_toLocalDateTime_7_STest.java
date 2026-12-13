package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;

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

        // Create a non‑null Converter with UTC time‑zone options to avoid NPE inside the method under test
        Converter converter = new Converter();
        Options options = new Options();
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        converter.setOptions(options);

        // Act: convert using the method under test
        LocalDateTime actual = DoubleConversions.toLocalDateTime(epochSeconds, converter);

        // Assert: the conversion yields the expected LocalDateTime
        assertEquals("The converted LocalDateTime should match the expected UTC value", expected, actual);
    }
}
