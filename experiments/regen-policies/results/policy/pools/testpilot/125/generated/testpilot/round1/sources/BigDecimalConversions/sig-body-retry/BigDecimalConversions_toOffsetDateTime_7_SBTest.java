package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link BigDecimalConversions#toOffsetDateTime(Object, Converter)}.
 */
public class BigDecimalConversions_toOffsetDateTime_7_SBTest {

    /**
     * Minimal stub implementation of {@link Converter} that satisfies the
     * requirements of {@link BigDecimalConversions#toOffsetDateTime(Object, Converter)}.
     * The conversion logic itself is not needed for these tests – we only need a
     * non‑null instance that returns a non‑null options map.
     */
    private static class DummyConverter implements Converter {
        @Override
        public <T> T convert(Object source, Class<T> targetClass) {
            // Not used in the tests – return null.
            return null;
        }

        @Override
        public Map<String, Object> getOptions() {
            // Return an empty, immutable map to avoid NPEs.
            return Collections.emptyMap();
        }

        @Override
        public void setOptions(Map<String, Object> options) {
            // No‑op – not required for the test.
        }
    }

    @Test
    public void testToOffsetDateTime() {
        Converter dummy = new DummyConverter();

        // Simple epoch zero – should map to 1970‑01‑01T00:00:00Z
        BigDecimal zero = BigDecimal.ZERO;
        OffsetDateTime resultZero = BigDecimalConversions.toOffsetDateTime(zero, dummy);
        OffsetDateTime expectedZero = OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
        assertEquals("Conversion of 0 should yield the epoch start in UTC", expectedZero, resultZero);

        // A more realistic timestamp with fractional seconds.
        // 1622548800 seconds = 2021‑06‑01T12:00:00Z
        // Adding .123456789 seconds = 123 456 789 nanoseconds.
        BigDecimal withFraction = new BigDecimal("1622548800.123456789");
        OffsetDateTime resultFraction = BigDecimalConversions.toOffsetDateTime(withFraction, dummy);
        OffsetDateTime expectedFraction = OffsetDateTime.ofInstant(
                Instant.ofEpochSecond(1622548800L, 123_456_789L),
                ZoneOffset.UTC);
        assertEquals("Conversion with fractional seconds should preserve nanoseconds",
                     expectedFraction, resultFraction);
    }
}
