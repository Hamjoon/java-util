package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;
import java.time.Instant;
import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toDouble(Object, Converter)}.
 * The method should convert supported timestamp objects to a {@code double}
 * representing the epoch seconds (including fractional milliseconds).
 */
public class TimestampConversions_toDouble_1_STest {

    @Test
    public void testToDouble() {
        // epoch milliseconds that include a non‑zero millisecond part
        long epochMillis = 1_234_567_890_123L; // 2009‑02‑13T23:31:30.123Z

        // Expected double value: seconds with fractional part
        double expected = epochMillis / 1000.0; // 1_234_567_890.123

        // 1. java.sql.Timestamp (the type expected by TimestampConversions)
        Timestamp timestamp = new Timestamp(epochMillis);
        double fromTimestamp = TimestampConversions.toDouble(timestamp, null);
        assertEquals("Conversion from java.sql.Timestamp failed", expected, fromTimestamp, 1e-9);

        // 2. java.time.Instant
        Instant instant = Instant.ofEpochMilli(epochMillis);
        double fromInstant = TimestampConversions.toDouble(instant, null);
        assertEquals("Conversion from java.time.Instant failed", expected, fromInstant, 1e-9);
    }
}
