package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.YearMonth;
import java.time.ZoneId;
import org.mockito.Mockito;

public class StringConversions_toYearMonth_22_SBTest {

    @Test
    public void testToYearMonth() {
        // Mock a Converter and its Options to provide a ZoneId (required by DateUtilities.parseDate)
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(ZoneId.of("UTC"));

        // 1. Direct YearMonth parsing – should succeed without invoking DateUtilities
        YearMonth direct = StringConversions.toYearMonth("2022-12", converter);
        assertEquals(YearMonth.of(2022, 12), direct);

        // 2. Fallback parsing – a full ISO‑8601 date string that YearMonth.parse cannot handle
        //    DateUtilities.parseDate will turn it into a ZonedDateTime, from which we extract YearMonth.
        YearMonth fallback = StringConversions.toYearMonth("2023-05-15T10:30:00Z", converter);
        assertEquals(YearMonth.of(2023, 5), fallback);
    }
}
