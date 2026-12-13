package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Year;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link MapConversions#toYear(Object, Converter)}.
 */
public class MapConversions_toYear_38_STest {

    @Test
    public void testToYear() {
        // null input should return null
        assertNull(MapConversions.toYear(null, null));

        // Integer (or any Number) should be interpreted as a year value
        assertEquals(Year.of(2020), MapConversions.toYear(2020, null));
        assertEquals(Year.of(1999), MapConversions.toYear(Long.valueOf(1999L), null));

        // String that parses to an int year
        assertEquals(Year.of(2021), MapConversions.toYear("2021", null));
        assertEquals(Year.of(1985), MapConversions.toYear(" 1985 ", null));

        // java.util.Date – the year component of the date is used
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        assertEquals(Year.of(2022), MapConversions.toYear(date, null));

        // java.time.LocalDate – the year part is extracted
        LocalDate localDate = LocalDate.of(2023, 5, 10);
        assertEquals(Year.of(2023), MapConversions.toYear(localDate, null));

        // java.time.YearMonth – the year part is extracted
        YearMonth yearMonth = YearMonth.of(2024, 6);
        assertEquals(Year.of(2024), MapConversions.toYear(yearMonth, null));

        // When the object type is not directly supported, the supplied Converter should be used
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Year expected = Year.of(2025);
        Mockito.when(mockConverter.convert(unknown, Year.class)).thenReturn(expected);

        assertEquals(expected, MapConversions.toYear(unknown, mockConverter));
        Mockito.verify(mockConverter).convert(unknown, Year.class);
    }
}
