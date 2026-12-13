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
     * The test uses the standard {@link Converter} instance provided by the library, which already
     * supports the required numeric conversions. The resulting {@link Timestamp} should have the
     * exact millisecond value from {@code epochMillis} and the nanosecond value from {@code nanos}.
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

        // Use the library's default Converter instance.
        Converter converter = Converter.getInstance();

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
