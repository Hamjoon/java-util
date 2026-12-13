package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetTimeConversions#toInteger(Object, Converter)}.
 */
public class OffsetTimeConversions_toInteger_3_STest {

    @Test
    public void testToInteger() {
        // OffsetTime of 13:45:30 with an offset of +02:30
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHoursMinutes(2, 30));

        // Expected integer value: milliseconds since midnight UTC
        // Local seconds of day = 13*3600 + 45*60 + 30 = 49530
        // Offset seconds = 2*3600 + 30*60 = 9000
        // UTC seconds = 49530 - 9000 = 40530
        // Convert to milliseconds
        int expected = 40530 * 1000; // 40530000

        int actual = OffsetTimeConversions.toInteger(offsetTime, null);

        assertEquals("Conversion of OffsetTime to integer (milliseconds since UTC midnight) is incorrect",
                     expected, actual);
    }
}
