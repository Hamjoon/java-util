package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.TimeZone;

/**
 * Tests for {@link BigIntegerConversions#toLocalDateTime(Object, Converter)}.
 */
public class BigIntegerConversions_toLocalDateTime_10_STest {

    @Test
    public void testToLocalDateTime() {
        // Ensure a deterministic time‑zone for the test
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 2021‑01‑01T00:00:00Z expressed as epoch milliseconds
            long epochMilli = 1609459200000L;
            BigInteger from = BigInteger.valueOf(epochMilli);

            // Call the method under test
            LocalDateTime actual = BigIntegerConversions.toLocalDateTime(from, null);

            // Expected value using the same conversion logic that the implementation should follow
            LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.of("UTC"));

            assertEquals("The converted LocalDateTime should match the expected UTC value", expected, actual);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
