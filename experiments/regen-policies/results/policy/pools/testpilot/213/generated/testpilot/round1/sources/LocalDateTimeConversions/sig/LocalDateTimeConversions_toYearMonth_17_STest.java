package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.YearMonth;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toYearMonth(Object, Converter)}.
 */
public class LocalDateTimeConversions_toYearMonth_17_STest {

    @Test
    public void testToYearMonth() {
        // direct YearMonth instance – should be returned unchanged
        YearMonth ym1 = YearMonth.of(2022, 3);
        assertEquals(ym1, LocalDateTimeConversions.toYearMonth(ym1, null));

        // LocalDate – should be converted to its YearMonth
        LocalDate date = LocalDate.of(2021, 12, 15);
        YearMonth expectedFromDate = YearMonth.of(2021, 12);
        assertEquals(expectedFromDate, LocalDateTimeConversions.toYearMonth(date, null));

        // LocalDateTime – should be converted to its YearMonth
        LocalDateTime dateTime = LocalDateTime.of(2020, 1, 5, 10, 30);
        YearMonth expectedFromDateTime = YearMonth.of(2020, 1);
        assertEquals(expectedFromDateTime, LocalDateTimeConversions.toYearMonth(dateTime, null));

        // String in ISO‑8601 YearMonth format – should be parsed correctly
        String ymString = "2023-07";
        YearMonth expectedFromString = YearMonth.of(2023, 7);
        assertEquals(expectedFromString, LocalDateTimeConversions.toYearMonth(ymString, null));

        // Null input – should return null rather than throwing an exception
        assertNull(LocalDateTimeConversions.toYearMonth(null, null));
    }
}
