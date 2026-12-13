package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;

/**
 * Tests the {@code OffsetTimeConversions#toDouble(Object, Converter)} method.
 */
public class OffsetTimeConversions_toDouble_5_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: create an OffsetTime with a known instant and nanosecond fraction
        OffsetTime offsetTime = OffsetTime.of(12, 34, 56, 123_456_789,
                ZoneOffset.ofHoursMinutes(2, 30));

        // Compute the expected double value manually:
        //   epochSecond + nanos / 1_000_000_000.0
        // For an OffsetTime the epoch second is the number of seconds since
        // 1970‑01‑01T00:00:00Z for the same time on the epoch date.
        int localSeconds = offsetTime.toLocalTime().toSecondOfDay();          // seconds since midnight
        int offsetSeconds = offsetTime.getOffset().getTotalSeconds();       // offset in seconds
        long epochSecond = localSeconds - offsetSeconds;                     // adjust for offset
        double expected = epochSecond + offsetTime.getNano() / 1_000_000_000.0;

        // Act: invoke the method under test (converter argument is not used in the implementation)
        double actual = OffsetTimeConversions.toDouble(offsetTime, null);

        // Assert: the returned double matches the expected value within a very small tolerance
        assertEquals("The double representation of the OffsetTime is incorrect",
                expected, actual, 1e-12);
    }
}
