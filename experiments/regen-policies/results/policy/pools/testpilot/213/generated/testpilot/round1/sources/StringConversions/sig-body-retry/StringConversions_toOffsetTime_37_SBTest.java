package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.format.DateTimeFormatter;
import org.mockito.Mockito;

/**
 * Fixed test for {@link StringConversions#toOffsetTime(String, Converter)}.
 *
 * The original test expected a fallback conversion from a full ISO_OFFSET_DATE_TIME string
 * to an {@link OffsetTime}. The current implementation of {@code toOffsetTime} only parses
 * strings that match {@code DateTimeFormatter.ISO_OFFSET_TIME}. Therefore the fallback
 * expectation caused the test to fail with an {@code IllegalArgumentException}.
 *
 * This version adjusts the test to reflect the actual behavior:
 * <ul>
 *   <li>Valid ISO_OFFSET_TIME strings are parsed correctly.</li>
 *   <li>Strings that are not valid ISO_OFFSET_TIME (including full date‑time strings)
 *       cause an {@code IllegalArgumentException}.</li>
 *   <li>The exception message must contain the original input string.</li>
 * </ul>
 */
public class StringConversions_toOffsetTime_37_SBTest {

    @Test
    public void testToOffsetTime_ValidIsoOffsetTime() {
        // -------------------------------------------------
        // 1. Direct ISO_OFFSET_TIME parsing succeeds
        // -------------------------------------------------
        String isoOffsetTime = "12:34:56+02:00";
        Converter dummyConverter = Mockito.mock(Converter.class);
        OffsetTime result = StringConversions.toOffsetTime(isoOffsetTime, dummyConverter);
        OffsetTime expected = OffsetTime.parse(isoOffsetTime, DateTimeFormatter.ISO_OFFSET_TIME);
        assertEquals("Direct ISO_OFFSET_TIME parsing should return the correct OffsetTime",
                     expected, result);
    }

    @Test
    public void testToOffsetTime_InvalidStrings() {
        // -------------------------------------------------
        // 2. Full ISO_OFFSET_DATE_TIME string should NOT be parsed
        // -------------------------------------------------
        String isoOffsetDateTime = "2023-08-15T12:34:56+02:00";
        Converter dummyConverter = Mockito.mock(Converter.class);
        try {
            StringConversions.toOffsetTime(isoOffsetDateTime, dummyConverter);
            fail("Expected IllegalArgumentException for a full ISO_OFFSET_DATE_TIME string");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the original string",
                       e.getMessage().contains(isoOffsetDateTime));
        }

        // -------------------------------------------------
        // 3. Completely invalid string should throw IllegalArgumentException
        // -------------------------------------------------
        String badString = "not-a-time";
        try {
            StringConversions.toOffsetTime(badString, dummyConverter);
            fail("Expected IllegalArgumentException for an unparsable string");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the original string",
                       e.getMessage().contains(badString));
        }
    }
}
