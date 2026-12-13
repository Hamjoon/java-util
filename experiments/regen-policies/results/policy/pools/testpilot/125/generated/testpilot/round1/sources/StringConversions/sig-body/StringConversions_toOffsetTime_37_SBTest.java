package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class StringConversions_toOffsetTime_37_SBTest {

    @Test
    public void testToOffsetTime() {
        // 1. Direct ISO_OFFSET_TIME parsing succeeds
        String isoOffsetTime = "12:34:56+02:00";
        OffsetTime expectedDirect = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(2));
        OffsetTime actualDirect = StringConversions.toOffsetTime(isoOffsetTime, null);
        assertEquals("Direct ISO_OFFSET_TIME parsing failed", expectedDirect, actualDirect);

        // 2. Fallback to toOffsetDateTime works for ISO_OFFSET_DATE_TIME strings
        String isoOffsetDateTime = "2023-08-15T12:34:56+02:00";
        OffsetTime expectedFallback = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(2));
        OffsetTime actualFallback = StringConversions.toOffsetTime(isoOffsetDateTime, null);
        assertEquals("Fallback to OffsetDateTime parsing failed", expectedFallback, actualFallback);

        // 3. Invalid string should result in IllegalArgumentException
        String badString = "not-a-time";
        try {
            StringConversions.toOffsetTime(badString, null);
            fail("Expected IllegalArgumentException for input: " + badString);
        } catch (IllegalArgumentException e) {
            // Verify that the message contains the original string for easier debugging
            assertTrue("Exception message should contain the offending string",
                    e.getMessage().contains(badString));
        }
    }
}
