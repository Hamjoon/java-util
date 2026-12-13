package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.Instant;
import java.time.ZoneOffset;

/**
 * Tests for {@link DoubleConversions#toOffsetDateTime(Object, Converter)}.
 */
public class DoubleConversions_toOffsetDateTime_9_STest {

    @Test
    public void testToOffsetDateTime() {
        // --- Test conversion of a Double representing epoch seconds with fractional part ---
        Double epochSeconds = 1622548800.123; // 2021-06-01T12:00:00.123Z
        OffsetDateTime expected = OffsetDateTime.ofInstant(
                Instant.ofEpochSecond(1622548800L, 123_000_000L), // 123 ms = 123_000_000 ns
                ZoneOffset.UTC);

        // The DoubleConversions method expects a non‑null Converter instance.
        // Using a freshly created Converter avoids the NullPointerException that
        // occurs when a null reference is supplied.
        Converter converter = new Converter();

        OffsetDateTime actual = DoubleConversions.toOffsetDateTime(epochSeconds, converter);
        assertEquals("OffsetDateTime conversion from Double failed", expected, actual);

        // --- Test that a null source returns null (no NPE) ---
        assertNull("Conversion of null should return null",
                DoubleConversions.toOffsetDateTime(null, converter));
    }
}
