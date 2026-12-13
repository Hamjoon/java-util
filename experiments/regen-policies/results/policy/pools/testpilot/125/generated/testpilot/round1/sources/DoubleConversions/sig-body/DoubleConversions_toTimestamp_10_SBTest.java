package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;

/**
 * Tests for {@link DoubleConversions#toTimestamp(Object, Converter)}.
 */
public class DoubleConversions_toTimestamp_10_SBTest {

    @Test
    public void testToTimestamp() {
        // 1. Convert a Double representing epoch milliseconds to a Timestamp
        Double epochMillis = 1_234_567_890.0; // 1,234,567,890 ms after 1970‑01‑01T00:00:00Z
        Timestamp tsFromDouble = DoubleConversions.toTimestamp(epochMillis, null);
        assertNotNull("Resulting Timestamp should not be null", tsFromDouble);
        assertEquals("Timestamp time should match the supplied milliseconds",
                epochMillis.longValue(), tsFromDouble.getTime());

        // 2. Pass an existing Timestamp – the method should return an equivalent Timestamp
        Timestamp original = new Timestamp(9_876_543_210L);
        Timestamp tsFromTimestamp = DoubleConversions.toTimestamp(original, null);
        assertNotNull("Resulting Timestamp should not be null when input is a Timestamp", tsFromTimestamp);
        assertEquals("Timestamp created from an existing Timestamp should have the same time",
                original.getTime(), tsFromTimestamp.getTime());
    }
}
