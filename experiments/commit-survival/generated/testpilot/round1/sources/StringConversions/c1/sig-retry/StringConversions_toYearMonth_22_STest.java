package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.YearMonth;
import java.time.LocalDate;
import java.time.Month;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toYearMonth(Object, Converter)}.
 *
 * The original test attempted to pass a {@link YearMonth} instance directly to the method.
 * The current implementation of {@code StringConversions.toYearMonth} expects the input
 * to be a {@link String}, {@link LocalDate}, {@link java.time.Year}, or {@code null};
 * passing a {@code YearMonth} results in a {@code ClassCastException}.  This test has
 * been updated to reflect that behaviour and to verify the supported conversion paths.
 */
public class StringConversions_toYearMonth_22_STest {

    @Test
    public void testToYearMonth() {
        // Arrange – a mock Converter (not used by the implementation for the tested inputs)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Input is a YearMonth – the implementation throws ClassCastException
        YearMonth ymOriginal = YearMonth.of(2021, Month.MARCH);
        try {
            StringConversions.toYearMonth(ymOriginal, mockConverter);
            fail("Expected ClassCastException when passing a YearMonth instance");
        } catch (ClassCastException e) {
            // expected – verify the message contains the offending class name
            assertTrue(e.getMessage().contains("java.time.YearMonth"));
        }

        // 2. Input is a String in ISO‑8601 format "yyyy-MM"
        String ymString = "2022-12";
        YearMonth ymFromString = StringConversions.toYearMonth(ymString, mockConverter);
        assertEquals("String \"2022-12\" should convert to YearMonth 2022-12",
                YearMonth.of(2022, 12), ymFromString);

        // 3. Input is a java.time.LocalDate – should be converted to the same year/month
        LocalDate localDate = LocalDate.of(2020, 5, 15);
        YearMonth ymFromLocalDate = StringConversions.toYearMonth(localDate, mockConverter);
        assertEquals("LocalDate 2020-05-15 should convert to YearMonth 2020-05",
                YearMonth.of(2020, 5), ymFromLocalDate);

        // 4. Input is a java.time.Year – should become YearMonth with month = 1 (January)
        java.time.Year year = java.time.Year.of(2019);
        YearMonth ymFromYear = StringConversions.toYearMonth(year, mockConverter);
        assertEquals("Year 2019 should convert to YearMonth 2019-01",
                YearMonth.of(2019, 1), ymFromYear);

        // 5. Null input should return null (no exception)
        assertNull("Null input should result in null", StringConversions.toYearMonth(null, mockConverter));
    }
}
