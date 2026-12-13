package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;

/**
 * Tests for {@link DoubleConversions#toTimestamp(Object, Converter)}.
 */
public class DoubleConversions_toTimestamp_10_SBTest {

    @Test
    public void testToTimestamp() {
        // 1. Convert a Double representing epoch seconds to a Timestamp
        Double epochSeconds = 1_234_567_890.0; // seconds after 1970‑01‑01T00:00:00Z
        Timestamp tsFromDouble = DoubleConversions.toTimestamp(epochSeconds, null);
        assertNotNull("Resulting Timestamp should not be null", tsFromDouble);
        // The conversion treats the double as seconds, so the Timestamp time is seconds * 1000
        long expectedMillis = epochSeconds.longValue() * 1000L;
        assertEquals("Timestamp time should match the supplied seconds converted to milliseconds",
                expectedMillis, tsFromDouble.getTime());

        // 2. Pass an existing Timestamp – the method should return an equivalent Timestamp
        Timestamp original = new Timestamp(9_876_543_210L);
        Timestamp tsFromTimestamp = DoubleConversions.toTimestamp(original, null);
        assertNotNull("Resulting Timestamp should not be null when input is a Timestamp", tsFromTimestamp);
        assertEquals("Timestamp created from an existing Timestamp should have the same time",
                original.getTime(), tsFromTimestamp.getTime());
    }
}
