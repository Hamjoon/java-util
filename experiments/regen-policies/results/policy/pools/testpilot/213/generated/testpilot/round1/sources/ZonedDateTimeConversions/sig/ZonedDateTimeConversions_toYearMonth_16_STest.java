package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link ZonedDateTimeConversions#toYearMonth(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toYearMonth_16_STest {

    @Test
    public void testToYearMonth() {
        // --------------------------------------------------------------------
        // 1. Direct YearMonth instance – should be returned unchanged.
        // --------------------------------------------------------------------
        YearMonth direct = YearMonth.of(2022, 5);
        YearMonth resultDirect = ZonedDateTimeConversions.toYearMonth(direct, null);
        assertEquals("Direct YearMonth should be returned unchanged", direct, resultDirect);

        // --------------------------------------------------------------------
        // 2. ZonedDateTime – should be converted to the same year/month.
        // --------------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(2021, 3, 15, 10, 0, 0, 0, ZoneId.of("UTC"));
        YearMonth expectedFromZdt = YearMonth.of(2021, 3);
        YearMonth resultFromZdt = ZonedDateTimeConversions.toYearMonth(zdt, null);
        assertEquals("ZonedDateTime should be converted to YearMonth with same year/month", expectedFromZdt, resultFromZdt);

        // --------------------------------------------------------------------
        // 3. String in ISO‑8601 year‑month format – should be parsed.
        // --------------------------------------------------------------------
        String isoString = "2020-12";
        YearMonth expectedFromString = YearMonth.of(2020, 12);
        YearMonth resultFromString = ZonedDateTimeConversions.toYearMonth(isoString, null);
        assertEquals("ISO‑8601 string should be parsed to YearMonth", expectedFromString, resultFromString);

        // --------------------------------------------------------------------
        // 4. Unrecognised type – the supplied Converter must be invoked.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        YearMonth fallback = YearMonth.of(1999, 12);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(YearMonth.class))).thenReturn(fallback);

        Integer unsupported = 42;
        YearMonth resultFromUnsupported = ZonedDateTimeConversions.toYearMonth(unsupported, mockConverter);
        assertEquals("When type is unsupported, the Converter should supply the result", fallback, resultFromUnsupported);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(unsupported), Mockito.eq(YearMonth.class));
    }
}
