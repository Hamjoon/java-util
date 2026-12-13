package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toOffsetTime(Object, Converter)}.
 */
public class DoubleConversions_toOffsetTime_9_STest {

    @Test
    public void testToOffsetTime() {
        // Arrange: a Double that represents 1 hour, 1 minute, 1.5 seconds since midnight.
        Double source = 3661.5; // 1*3600 + 1*60 + 1.5 = 3661.5 seconds
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method

        // Act: convert the Double to an OffsetTime
        OffsetTime result = DoubleConversions.toOffsetTime(source, mockConverter);

        // Assert: the result should be 01:01:01.500000000Z (UTC offset)
        OffsetTime expected = OffsetTime.of(1, 1, 1, 500_000_000, ZoneOffset.UTC);
        assertEquals("OffsetTime conversion from Double is incorrect", expected, result);
    }
}
