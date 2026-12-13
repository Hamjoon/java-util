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
        // --------------------------------------------------------------------
        // Prepare a mock Converter that supplies a ZoneId (used by the
        // DateUtilities.parseDate fallback branch).
        // --------------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        Converter.Options options = Mockito.mock(Converter.Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // --------------------------------------------------------------------
        // 1. ISO‑8601 MonthDay string – the fast path (MonthDay.parse).
        // --------------------------------------------------------------------
        MonthDay iso = StringConversions.toMonthDay("--12-25", converter);
        assertEquals(MonthDay.of(12, 25), iso);

        // --------------------------------------------------------------------
        // 2. Regex fallback (MM_DD pattern). The string does NOT start with "--",
        //    so MonthDay.parse throws; the regex extracts month and day.
        // --------------------------------------------------------------------
        MonthDay regex = StringConversions.toMonthDay("12-31", converter);
        assertEquals(MonthDay.of(12, 31), regex);

        // --------------------------------------------------------------------
        // 3. ZonedDateTime fallback – a full date‑time string that cannot be
        //    parsed by MonthDay.parse nor the regex. DateUtilities parses it
        //    to a ZonedDateTime, from which the month‑day is extracted.
        // --------------------------------------------------------------------
        MonthDay zdt = StringConversions.toMonthDay("2023-08-15T10:15:30Z", converter);
        assertEquals(MonthDay.of(8, 15), zdt);

        // --------------------------------------------------------------------
        // 4. Failure case – a string that matches none of the above branches.
        //    The method should throw IllegalArgumentException with a clear
        //    message.
        // --------------------------------------------------------------------
        try {
            StringConversions.toMonthDay("not-a-date", converter);
            fail("Expected IllegalArgumentException for an unparsable string");
        } catch (IllegalArgumentException ex) {
            assertThat(ex.getMessage(), containsString("Unable to extract Month-Day"));
        }
    }
}
