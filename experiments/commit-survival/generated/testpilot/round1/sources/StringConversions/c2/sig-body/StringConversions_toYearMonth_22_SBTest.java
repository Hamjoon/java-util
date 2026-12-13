package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.YearMonth;
import java.time.ZoneId;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StringConversions_toYearMonth_22_SBTest {

    @Test
    public void testToYearMonth() {
        // -------------------------------------------------
        // Arrange – a mock Converter that supplies a ZoneId
        // -------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // -------------------------------------------------
        // 1. Direct Year‑Month string – should parse cleanly
        // -------------------------------------------------
        Object direct = "2023-07";
        YearMonth resultDirect = StringConversions.toYearMonth(direct, converter);
        assertEquals(YearMonth.of(2023, 7), resultDirect);

        // -------------------------------------------------
        // 2. Full date‑time string – YearMonth.parse fails,
        //    fallback to DateUtilities.parseDate should succeed
        // -------------------------------------------------
        Object dateTime = "2023-07-15T10:20:30Z";
        YearMonth resultFromDate = StringConversions.toYearMonth(dateTime, converter);
        assertEquals(YearMonth.of(2023, 7), resultFromDate);

        // -------------------------------------------------
        // 3. Invalid string – should raise IllegalArgumentException
        // -------------------------------------------------
        Object bad = "not-a-valid-year-month";
        try {
            StringConversions.toYearMonth(bad, converter);
            fail("Expected IllegalArgumentException for an unparsable string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to extract Year-Month"));
        }
    }
}
