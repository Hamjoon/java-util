package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link BigIntegerConversions#toLocalDateTime(Object, Converter)}.
 */
public class BigIntegerConversions_toLocalDateTime_10_STest {

    /**
     * Minimal stub implementation of {@link Converter} that satisfies the
     * requirements of {@link BigIntegerConversions#toLocalDateTime(Object, Converter)}.
     */
    private static final Converter STUB_CONVERTER = new Converter() {
        @Override
        public Map<String, Object> getOptions() {
            // The conversion logic only needs a non‑null options map; an empty map is sufficient.
            return Collections.emptyMap();
        }

        // The remaining methods are not used by the method under test, but they must be present
        // to satisfy the interface contract.
        @Override
        public void setOptions(Map<String, Object> options) {
            // no‑op
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            // no‑op – not required for this test
            return null;
        }
    };

    @Test
    public void testToLocalDateTime() {
        // Ensure a deterministic time‑zone for the test
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 2021‑01‑01T00:00:00Z expressed as epoch milliseconds
            long epochMilli = 1609459200000L;
            BigInteger from = BigInteger.valueOf(epochMilli);

            // Call the method under test with a non‑null Converter stub
            LocalDateTime actual = BigIntegerConversions.toLocalDateTime(from, STUB_CONVERTER);

            // Expected value using the same conversion logic that the implementation should follow
            LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.of("UTC"));

            assertEquals("The converted LocalDateTime should match the expected UTC value", expected, actual);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
