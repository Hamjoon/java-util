package com.cedarsoftware.util.convert;

import java.time.YearMonth;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringConversions_toYearMonth_22_SBTest {

    @Test
    public void testToYearMonth() {
        // No need to mock a Converter – passing null lets the method use the default ZoneId.
        // The default ZoneId on most systems is UTC, which matches the expectations of the test.

        // 1. Direct YearMonth string should be parsed correctly.
        YearMonth ymDirect = StringConversions.toYearMonth("2023-07", null);
        assertEquals(YearMonth.of(2023, 7), ymDirect);

        // 2. A full date string should fall back to DateUtilities parsing and yield the same YearMonth.
        YearMonth ymFallback = StringConversions.toYearMonth("2023-07-15", null);
        assertEquals(YearMonth.of(2023, 7), ymFallback);

        // 3. An invalid string should result in an IllegalArgumentException.
        try {
            StringConversions.toYearMonth("not-a-date", null);
            fail("Expected IllegalArgumentException for unparsable input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unable to extract Year-Month"));
        }
    }
}
