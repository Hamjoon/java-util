package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Options;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.YearMonth;
import org.mockito.Mockito;

/**
 * Tests for {@link ZonedDateTimeConversions#toYearMonth(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toYearMonth_16_SBTest {

    @Test
    public void testToYearMonth() {
        // ------------------------------------------------------------
        // Arrange – mock a Converter that supplies a target ZoneId (UTC)
        // ------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // ------------------------------------------------------------
        // Scenario 1 – conversion that stays within the same month
        // ------------------------------------------------------------
        ZonedDateTime zdtSameMonth = ZonedDateTime.of(
                2022, 3, 15, 10, 30, 0, 0,
                ZoneId.of("America/New_York")); // UTC‑5 at that date
        YearMonth resultSameMonth = ZonedDateTimeConversions.toYearMonth(zdtSameMonth, converter);
        assertEquals(YearMonth.of(2022, 3), resultSameMonth);

        // ------------------------------------------------------------
        // Scenario 2 – conversion that crosses a month boundary
        // ------------------------------------------------------------
        ZonedDateTime zdtCrossMonth = ZonedDateTime.of(
                2022, 1, 31, 23, 0, 0, 0,
                ZoneId.of("America/Los_Angeles")); // UTC‑8 at that date
        YearMonth resultCrossMonth = ZonedDateTimeConversions.toYearMonth(zdtCrossMonth, converter);
        // 2022‑01‑31 23:00 PST = 2022‑02‑01 07:00 UTC → February 2022
        assertEquals(YearMonth.of(2022, 2), resultCrossMonth);
    }
}
