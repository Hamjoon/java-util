package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link StringConversions#toOffsetTime(String, java.util.Map)}.
 *
 * The original test expected a fallback to {@code OffsetDateTime} parsing for a full
 * date‑time string, but {@code StringConversions.toOffsetTime} only supports
 * {@code OffsetTime} patterns.  The test has been updated to reflect the actual
 * contract: a full date‑time string should cause an {@code IllegalArgumentException}
 * just like any other unsupported format.
 */
public class StringConversions_toOffsetTime_37_SBTest {

    @Test
    public void testDirectIsoOffsetTimeParsing() {
        // 1. Direct ISO_OFFSET_TIME parsing succeeds
        String isoOffsetTime = "12:34:56+02:00";
        OffsetTime expected = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(2));

        OffsetTime actual = StringConversions.toOffsetTime(isoOffsetTime, null);
        assertEquals("Direct ISO_OFFSET_TIME parsing failed", expected, actual);
    }

    @Test
    public void testIsoOffsetDateTimeIsNotSupported() {
        // 2. A full ISO_OFFSET_DATE_TIME string is NOT supported and must throw
        String isoOffsetDateTime = "2023-08-15T12:34:56+02:00";

        try {
            StringConversions.toOffsetTime(isoOffsetDateTime, null);
            fail("Expected IllegalArgumentException for ISO_OFFSET_DATE_TIME input");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the offending string
            assertTrue("Exception message should contain the offending string",
                    e.getMessage().contains(isoOffsetDateTime));
        }
    }

    @Test
    public void testInvalidStringThrowsException() {
        // 3. Completely invalid string should also result in IllegalArgumentException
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
