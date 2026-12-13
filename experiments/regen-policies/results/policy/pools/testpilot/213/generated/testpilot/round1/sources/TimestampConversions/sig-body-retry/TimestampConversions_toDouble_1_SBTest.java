package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;

/**
 * Test that {@link TimestampConversions#toDouble(Object, Object)} correctly converts a
 * {@link java.sql.Timestamp} to a {@code double} representing the number of seconds
 * (including fractional part) since the epoch.
 */
public class TimestampConversions_toDouble_1_SBTest {

    @Test
    public void testToDouble() {
        // 5.5 seconds = 5 500 milliseconds since the epoch
        Timestamp timestamp = new Timestamp(5_500L);
        // Convert the Timestamp to a double using the method under test
        double result = TimestampConversions.toDouble(timestamp, null);
        // Verify that the conversion yields the expected double value (5.5 seconds)
        assertEquals(5.5, result, 1e-9);
    }
}
