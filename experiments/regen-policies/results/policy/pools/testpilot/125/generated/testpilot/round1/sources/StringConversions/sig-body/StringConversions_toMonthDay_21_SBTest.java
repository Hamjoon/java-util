package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.MonthDay;
import java.time.ZoneId;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link StringConversions#toMonthDay(Object, Converter)}.
 */
public class StringConversions_toMonthDay_21_SBTest {

    @Test
    public void testToMonthDay() {
        // ------------------------------------------------------------
        // Arrange – a mock Converter that supplies a ZoneId (required by
        // DateUtilities.parseDate when the fallback parsing path is used)
        // ------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // ------------------------------------------------------------
        // 1. Direct ISO‑8601 MonthDay parsing (“--MM-DD”)
        // ------------------------------------------------------------
        MonthDay mdIso = StringConversions.toMonthDay("--04-15", converter);
        assertEquals(MonthDay.of(4, 15), mdIso);

        // ------------------------------------------------------------
        // 2. Regex fallback – “MM/DD” format
        // ------------------------------------------------------------
        MonthDay mdRegex = StringConversions.toMonthDay("04/15", converter);
        assertEquals(MonthDay.of(4, 15), mdRegex);

        // ------------------------------------------------------------
        // 3. DateUtilities fallback – full date string (e.g. “2023-04-15”)
        // ------------------------------------------------------------
        MonthDay mdDateUtil = StringConversions.toMonthDay("2023-04-15", converter);
        assertEquals(MonthDay.of(4, 15), mdDateUtil);

        // ------------------------------------------------------------
        // 4. Invalid input – should throw IllegalArgumentException
        // ------------------------------------------------------------
        try {
            StringConversions.toMonthDay("invalid-input", converter);
            fail("Expected IllegalArgumentException for unparsable string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to extract Month-Day"));
        }
    }
}
