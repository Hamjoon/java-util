package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.time.OffsetTime;

/**
 * Tests for {@link StringConversions#toOffsetTime(Object, Converter)}.
 */
public class StringConversions_toOffsetTime_37_SBTest {

    @Test
    public void testToOffsetTime_ValidOffsetTime() {
        // 1. Direct ISO‑OFFSET‑TIME parsing succeeds.
        String isoOffsetTime = "12:34:56+02:00";
        OffsetTime expected = OffsetTime.parse(isoOffsetTime);
        OffsetTime actual = StringConversions.toOffsetTime(isoOffsetTime, null);
        assertEquals("Parsed OffsetTime should match expected value", expected, actual);
    }

    @Test
    public void testToOffsetTime_InvalidInput() {
        // 2. A full ISO‑OFFSET‑DATE‑TIME string is NOT accepted – it should throw.
        String isoOffsetDateTime = "2023-08-15T12:34:56+02:00";
        try {
            StringConversions.toOffsetTime(isoOffsetDateTime, null);
            fail("Expected IllegalArgumentException for input: " + isoOffsetDateTime);
        } catch (IllegalArgumentException e) {
            assertThat("Exception message should contain the original string",
                    e.getMessage(), Matchers.containsString(isoOffsetDateTime));
        }

        // 3. Completely malformed input also throws IllegalArgumentException.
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
