package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.Instant;
import java.time.ZoneOffset;

/**
 * Tests for {@link DoubleConversions#toOffsetDateTime(Object, Converter)}.
 * This test verifies that a {@link Double} representing epoch seconds is correctly
 * converted to an {@link OffsetDateTime}. The original test attempted to pass an
 * {@code OffsetDateTime} directly, which caused a {@code ClassCastException}
 * because the conversion logic expects a numeric value (or a {@code String})
 * that can be interpreted as epoch seconds.
 */
public class DoubleConversions_toOffsetDateTime_9_STest {

    @Test
    public void testToOffsetDateTimeFromDouble() {
        // Arrange: a known epoch second value as Double (2021‑01‑01T00:00:00Z)
        Double epochSeconds = 1609459200.0;
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochSecond(1609459200L), ZoneOffset.UTC);

        // Act: invoke the method under test
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(epochSeconds, null);

        // Assert: the conversion result should match the expected OffsetDateTime
        assertEquals("The converted OffsetDateTime does not match the expected value.",
                     expected, result);
    }
}
