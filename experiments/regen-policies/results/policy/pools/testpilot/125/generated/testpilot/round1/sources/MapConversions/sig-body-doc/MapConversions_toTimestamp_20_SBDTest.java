package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.sql.Timestamp;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toTimestamp_20_SBDTest {

    /**
     * Verify that {@code MapConversions.toTimestamp(Object, Converter)} correctly builds a {@link Timestamp}
     * when the source map contains an {@code epochMillis} entry and an optional {@code nanos} entry.
     * The test supplies a simple {@link Converter} implementation that performs the minimal conversions
     * required by the method (Number → long/int and String → long).  The resulting {@link Timestamp}
     * should have the exact millisecond value from {@code epochMillis} and the nanosecond value from
     * {@code nanos}.
     */
    @Test
    public void testToTimestamp() {
        // --- arrange ---------------------------------------------------------
        // Values to be used in the test
        final long epochMillis = 1_609_459_200_123L; // 2021‑01‑01 00:00:00.123 UTC
        final int nanos = 456_789_012;              // additional nanosecond precision

        // Build the source map using the same keys that MapConversions expects.
        Map<String, Object> source = new CompactMap<>();
        source.put(MapConversions.EPOCH_MILLIS, epochMillis);
        source.put(MapConversions.NANOS, nanos);

        // Minimal Converter implementation sufficient for the code path exercised.
        Converter converter = new Converter() {
            @SuppressWarnings("unchecked")
            @Override
            public <T> T convert(Object from, Class<T> to) {
                if (from == null) {
                    return null;
                }
                // Directly handle the conversions used in MapConversions.toTimestamp
                if (to == Long.class || to == long.class) {
                    if (from instanceof Number) {
                        return (T) Long.valueOf(((Number) from).longValue());
                    }
                    return (T) Long.valueOf(Long.parseLong(from.toString()));
                }
                if (to == Integer.class || to == int.class) {
                    if (from instanceof Number) {
                        return (T) Integer.valueOf(((Number) from).intValue());
                    }
                    return (T) Integer.valueOf(Integer.parseInt(from.toString()));
                }
                // Fallback – not needed for this test but kept for completeness
                throw new IllegalArgumentException("Unsupported conversion: " + from + " -> " + to);
            }
        };

        // --- act -------------------------------------------------------------
        Timestamp result = MapConversions.toTimestamp(source, converter);

        // --- assert ----------------------------------------------------------
        assertNotNull("Resulting Timestamp should not be null", result);
        assertEquals("Timestamp milliseconds should match epochMillis",
                epochMillis, result.getTime());
        assertEquals("Timestamp nanos should match the supplied nanos value",
                nanos, result.getNanos());
    }
}
