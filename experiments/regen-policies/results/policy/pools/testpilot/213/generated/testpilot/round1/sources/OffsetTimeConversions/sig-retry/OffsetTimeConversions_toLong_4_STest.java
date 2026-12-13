package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetTimeConversions#toLong(Object, Converter)}.
 */
public class OffsetTimeConversions_toLong_4_STest {

    @Test
    public void testToLong() {
        // Arrange: create a known OffsetTime instance
        OffsetTime offsetTime = OffsetTime.of(
                12,                     // hour
                34,                     // minute
                56,                     // second
                123_456_789,            // nanosecond
                ZoneOffset.ofHoursMinutes(2, 30) // offset +02:30
        );

        // The conversion performed by OffsetTimeConversions.toLong is expected to
        // return the number of nanoseconds since the start of the day (the same
        // value returned by OffsetTime.toLocalTime().toNanoOfDay()).
        long expected = offsetTime.toLocalTime().toNanoOfDay();

        // Act: invoke the method under test
        long actual = OffsetTimeConversions.toLong(offsetTime, null);

        // Assert: the returned value matches the expected nanosecond count
        assertEquals("OffsetTime should be converted to its nanosecond-of-day representation",
                     expected, actual);
    }
}
