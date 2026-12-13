package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.time.OffsetTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link StringConversions#toOffsetTime(Object, Converter)}.
 */
public class StringConversions_toOffsetTime_37_SBTest {

    @Test
    public void testToOffsetTime() {
        // 1. Direct ISO‑OFFSET‑TIME parsing succeeds.
        String isoOffsetTime = "12:34:56+02:00";
        OffsetTime expectedTime = OffsetTime.parse(isoOffsetTime);
        OffsetTime actualTime = StringConversions.toOffsetTime(isoOffsetTime, null);
        assertEquals("Parsed OffsetTime should match expected value", expectedTime, actualTime);

        // 2. Fallback to OffsetDateTime parsing works – the string is a full ISO‑OFFSET‑DATE‑TIME.
        String isoOffsetDateTime = "2023-08-15T12:34:56+02:00";
        OffsetTime expectedFromDateTime = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(2));
        OffsetTime actualFromDateTime = StringConversions.toOffsetTime(isoOffsetDateTime, null);
        assertEquals("Fallback conversion should produce the same OffsetTime", expectedFromDateTime, actualFromDateTime);

        // 3. Invalid input results in IllegalArgumentException with a helpful message.
        String badInput = "not-a-time";
        try {
            StringConversions.toOffsetTime(badInput, null);
            fail("Expected IllegalArgumentException for input: " + badInput);
        } catch (IllegalArgumentException e) {
            assertThat("Exception message should contain the original string",
                    e.getMessage(), Matchers.containsString(badInput));
        }
    }
}
