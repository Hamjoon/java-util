package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.YearMonth;
import java.time.LocalDate;

/**
 * Tests for {@link LocalDateConversions#toYearMonth(Object, Converter)}.
 */
public class LocalDateConversions_toYearMonth_15_STest {

    @Test
    public void testToYearMonth() {
        // Arrange – a mock Converter (not used for the cases we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Converting a LocalDate should yield a YearMonth with the same year and month.
        LocalDate localDate = LocalDate.of(2021, 12, 15);
        YearMonth expectedFromLocalDate = YearMonth.of(2021, 12);
        YearMonth actualFromLocalDate = LocalDateConversions.toYearMonth(localDate, mockConverter);
        assertEquals("LocalDate should be converted to YearMonth with same year/month",
                expectedFromLocalDate, actualFromLocalDate);

        // 2. Converting an existing YearMonth should return the same instance (or an equal one).
        YearMonth originalYearMonth = YearMonth.of(1999, 5);
        YearMonth actualFromYearMonth = LocalDateConversions.toYearMonth(originalYearMonth, mockConverter);
        assertEquals("YearMonth input should be returned unchanged", originalYearMonth, actualFromYearMonth);

        // 3. Converting a String in ISO‑8601 format (yyyy‑MM) should be parsed correctly.
        String isoString = "2023-07";
        YearMonth expectedFromString = YearMonth.of(2023, 7);
        YearMonth actualFromString = LocalDateConversions.toYearMonth(isoString, mockConverter);
        assertEquals("String in ISO‑8601 format should be parsed to YearMonth",
                expectedFromString, actualFromString);

        // 4. Null input should result in null (the method is expected to be null‑safe).
        YearMonth actualFromNull = LocalDateConversions.toYearMonth(null, mockConverter);
        assertNull("Null input should produce null output", actualFromNull);
    }
}
