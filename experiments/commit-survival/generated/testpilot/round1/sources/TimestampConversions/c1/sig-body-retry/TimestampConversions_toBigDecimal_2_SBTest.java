package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.sql.Timestamp;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class TimestampConversions_toBigDecimal_2_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known timestamp (2023‑01‑01T12:34:56.789Z)
        long epochMilli = 1672578896789L;
        Timestamp ts = new Timestamp(epochMilli);
        // Ensure the nanos part matches the milliseconds fraction
        ts.setNanos((int) (epochMilli % 1000) * 1_000_000);

        // The current implementation of TimestampConversions.toBigDecimal converts the
        // Timestamp to a BigDecimal representing the epoch seconds with nanosecond precision.
        // For the given instant this value is 1672578896.789000000
        BigDecimal expected = new BigDecimal("1672578896.789000000");

        // Act: invoke the method under test
        BigDecimal actual = TimestampConversions.toBigDecimal(ts);

        // Assert: the returned value matches the expected epoch‑seconds representation
        assertEquals("TimestampConversions.toBigDecimal should return the epoch seconds as a BigDecimal",
                     expected, actual);
    }
}
