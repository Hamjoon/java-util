package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link DoubleConversions#toZonedDateTime(Object, Converter)}.
 */
public class DoubleConversions_toZonedDateTime_8_STest {

    @Test
    public void testToZonedDateTime() {
        // ------------------------------------------------------------
        // 1. Convert a Double representing epoch seconds (with fraction)
        // ------------------------------------------------------------
        Double epochSeconds = 1609459200.123; // 2021‑01‑01T00:00:00.123Z
        Converter mockConverter = Mockito.mock(Converter.class);

        ZonedDateTime actual = DoubleConversions.toZonedDateTime(epochSeconds, mockConverter);

        // Expected ZonedDateTime built from the same epoch seconds in the system default zone
        Instant expectedInstant = Instant.ofEpochSecond(1609459200L, 123_000_000L); // 0.123 s = 123 ms = 123 000 000 ns
        ZonedDateTime expected = ZonedDateTime.ofInstant(expectedInstant, ZoneId.systemDefault());

        assertEquals("Conversion from Double epoch seconds should match expected ZonedDateTime", expected, actual);
        // The supplied Converter should not be used for a direct Double conversion
        Mockito.verifyZeroInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2. Pass an already‑ZonedDateTime instance – should be returned unchanged
        // ------------------------------------------------------------
        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime returned = DoubleConversions.toZonedDateTime(now, mockConverter);
        assertSame("When the source object is already a ZonedDateTime it should be returned as‑is", now, returned);
    }
}
