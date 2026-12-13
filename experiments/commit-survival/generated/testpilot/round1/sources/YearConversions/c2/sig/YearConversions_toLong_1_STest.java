package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link YearConversions#toLong(Object, Converter)}.
 */
public class YearConversions_toLong_1_STest {

    @Test
    public void testToLong() {
        // Mock a Converter that simply returns 0L for any fallback conversion.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class))).thenReturn(0L);

        // java.time.Year
        Year year = Year.of(2021);
        assertEquals(2021L, YearConversions.toLong(year, mockConverter));

        // java.util.Date (year is stored as year‑1900)
        Date date = new Date(121, 5, 15); // 2021‑06‑15
        assertEquals(2021L, YearConversions.toLong(date, mockConverter));

        // java.time.LocalDate
        LocalDate localDate = LocalDate.of(1999, 12, 31);
        assertEquals(1999L, YearConversions.toLong(localDate, mockConverter));

        // java.time.LocalDateTime
        LocalDateTime localDateTime = LocalDateTime.of(2005, 1, 1, 12, 0);
        assertEquals(2005L, YearConversions.toLong(localDateTime, mockConverter));

        // java.time.ZonedDateTime
        ZonedDateTime zonedDateTime = ZonedDateTime.of(2010, 3, 10, 5, 0, 0, 0, ZoneId.of("UTC"));
        assertEquals(2010L, YearConversions.toLong(zonedDateTime, mockConverter));

        // String containing a year
        assertEquals(1987L, YearConversions.toLong("1987", mockConverter));

        // Unknown type – should fall back to the mocked Converter and return 0L
        Object unknown = new Object();
        assertEquals(0L, YearConversions.toLong(unknown, mockConverter));
    }
}
