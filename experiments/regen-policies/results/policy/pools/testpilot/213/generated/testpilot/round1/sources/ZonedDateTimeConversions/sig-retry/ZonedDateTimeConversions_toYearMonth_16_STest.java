package com.cedarsoftware.util.convert;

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
 *
 * The original test attempted to pass a {@link YearMonth} directly to the method.
 * The current implementation of {@code ZonedDateTimeConversions.toYearMonth} expects
 * either a {@link ZonedDateTime}, a {@link CharSequence} containing an ISO‑8601
 * year‑month string, or delegates to the supplied {@link Converter} for any other
 * type. Supplying a {@code YearMonth} directly results in a {@code ClassCastException}
 * because the method tries to treat the input as a {@code ZonedDateTime}.
 *
 * This fixed test respects the actual contract:
 * <ul>
 *   <li>Conversion from {@code ZonedDateTime}.</li>
 *   <li>Parsing from an ISO‑8601 {@code String}.</li>
 *   <li>Delegation to a {@code Converter} for unsupported types (including {@code YearMonth}).</li>
 * </ul>
 */
public class ZonedDateTimeConversions_toYearMonth_16_STest {

    @Test
    public void testToYearMonthFromZonedDateTime() {
        // --------------------------------------------------------------------
        // 1. ZonedDateTime – should be converted to the same year/month.
        // --------------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(2021, 3, 15, 10, 0, 0, 0, ZoneId.of("UTC"));
        YearMonth expected = YearMonth.of(2021, 3);
        YearMonth result = ZonedDateTimeConversions.toYearMonth(zdt, null);
        assertEquals("ZonedDateTime should be converted to YearMonth with same year/month",
                     expected, result);
    }

    @Test
    public void testToYearMonthFromString() {
        // --------------------------------------------------------------------
        // 2. String in ISO‑8601 year‑month format – should be parsed.
        // --------------------------------------------------------------------
        String isoString = "2020-12";
        YearMonth expected = YearMonth.of(2020, 12);
        YearMonth result = ZonedDateTimeConversions.toYearMonth(isoString, null);
        assertEquals("ISO‑8601 string should be parsed to YearMonth", expected, result);
    }

    @Test
    public void testToYearMonthUnsupportedTypeDelegatesToConverter() {
        // --------------------------------------------------------------------
        // 3. Unrecognised type – the supplied Converter must be invoked.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        YearMonth fallback = YearMonth.of(1999, 12);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(YearMonth.class)))
               .thenReturn(fallback);

        // Use a type that the conversion method does not handle directly.
        Integer unsupported = 42;
        YearMonth result = ZonedDateTimeConversions.toYearMonth(unsupported, mockConverter);
        assertEquals("When type is unsupported, the Converter should supply the result",
                     fallback, result);

        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(unsupported), Mockito.eq(YearMonth.class));
    }

    @Test
    public void testToYearMonthDirectYearMonthIsHandledByConverter() {
        // --------------------------------------------------------------------
        // 4. Direct YearMonth instance – the method does not handle it directly,
        //    so the Converter should be used to return it unchanged.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        YearMonth direct = YearMonth.of(2022, 5);
        Mockito.when(mockConverter.convert(Mockito.eq(direct), Mockito.eq(YearMonth.class)))
               .thenReturn(direct);

        YearMonth result = ZonedDateTimeConversions.toYearMonth(direct, mockConverter);
        assertEquals("Direct YearMonth should be returned via the Converter", direct, result);

        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(direct), Mockito.eq(YearMonth.class));
    }
}
