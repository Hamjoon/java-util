package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toOffsetTime(Object, Converter)}.
 *
 * The {@code DoubleConversions} implementation interprets a {@code Double}
 * value as a *fraction of a day* (0.0 – 1.0).  Therefore the test must supply
 * the number of seconds since midnight divided by the number of seconds in a
 * day (86 400).  The original test used the raw seconds value (e.g. 3661.5)
 * which caused an {@code IllegalArgumentException} because the value was
 * outside the expected range.
 */
public class DoubleConversions_toOffsetTime_9_STest {

    @Test
    public void testToOffsetTime() {
        // Arrange: a Double that represents 1 hour, 1 minute, 1.5 seconds since midnight.
        // DoubleConversions expects a fraction of a day, so we convert seconds to that fraction.
        double secondsSinceMidnight = 1 * 3600 + 1 * 60 + 1.5; // 3661.5 seconds
        double source = secondsSinceMidnight / 86_400.0;    // fraction of a day

        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method

        // Act: convert the Double to an OffsetTime
        OffsetTime result = DoubleConversions.toOffsetTime(source, mockConverter);

        // Assert: the result should be 01:01:01.500000000Z (UTC offset)
        OffsetTime expected = OffsetTime.of(1, 1, 1, 500_000_000, ZoneOffset.UTC);
        assertEquals("OffsetTime conversion from Double is incorrect", expected, result);
    }
}
