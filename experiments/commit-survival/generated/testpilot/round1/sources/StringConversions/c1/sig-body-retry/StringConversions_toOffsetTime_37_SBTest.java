package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;

public class StringConversions_toOffsetTime_37_SBTest {

    @Test
    public void testToOffsetTime() {
        // 1. Direct ISO_OFFSET_TIME parsing
        String isoTime = "12:34:56+02:00";
        OffsetTime expectedTime = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(2));
        OffsetTime resultTime = StringConversions.toOffsetTime(isoTime, null);
        assertEquals("Direct ISO_OFFSET_TIME parsing failed", expectedTime, resultTime);

        // 2. Parsing a full ISO_OFFSET_DATE_TIME string should fail (no fallback)
        String isoDateTime = "2023-08-15T12:34:56+02:00";
        try {
            StringConversions.toOffsetTime(isoDateTime, null);
            fail("Expected IllegalArgumentException for ISO_OFFSET_DATE_TIME input");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the original string",
                    e.getMessage().contains(isoDateTime));
        }

        // 3. Invalid string should also throw IllegalArgumentException
        String badString = "not-a-time";
        try {
            StringConversions.toOffsetTime(badString, null);
            fail("Expected IllegalArgumentException for invalid input");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the original string",
                    e.getMessage().contains(badString));
        }
    }
}
