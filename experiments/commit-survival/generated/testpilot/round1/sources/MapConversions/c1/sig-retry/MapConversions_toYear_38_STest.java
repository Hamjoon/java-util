package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import java.time.Year;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link MapConversions#toYear(Object, Converter)}.
 */
public class MapConversions_toYear_38_STest {

    /**
     * Creates a mock {@link Converter} that can handle the types used in this test.
     * The mock mimics the behaviour that {@link MapConversions#toYear(Object, Converter)}
     * expects when a non‑null converter is supplied.
     */
    private static Converter createMockConverter() {
        Converter mock = Mockito.mock(Converter.class);

        // General answer for any call to convert(..., Year.class)
        Answer<Year> answer = invocation -> {
            Object source = invocation.getArgument(0);
            if (source == null) {
                return null;
            }
            if (source instanceof Number) {
                return Year.of(((Number) source).intValue());
            }
            if (source instanceof String) {
                String s = ((String) source).trim();
                return Year.of(Integer.parseInt(s));
            }
            if (source instanceof Date) {
                Calendar cal = Calendar.getInstance();
                cal.setTime((Date) source);
                return Year.of(cal.get(Calendar.YEAR));
            }
            if (source instanceof LocalDate) {
                return Year.of(((LocalDate) source).getYear());
            }
            if (source instanceof YearMonth) {
                return Year.of(((YearMonth) source).getYear());
            }
            // For any other type we simply return null – the test will verify that the
            // supplied converter is actually invoked for unknown objects.
            return null;
        };

        Mockito.when(mock.convert(Mockito.any(), Mockito.eq(Year.class))).thenAnswer(answer);
        return mock;
    }

    @Test
    public void testToYear() {
        // Use a non‑null converter for every call – this prevents the NPE that occurs
        // when MapConversions receives a null converter.
        Converter mockConverter = createMockConverter();

        // null input should return null
        assertNull(MapConversions.toYear(null, mockConverter));

        // Integer (or any Number) should be interpreted as a year value
        assertEquals(Year.of(2020), MapConversions.toYear(2020, mockConverter));
        assertEquals(Year.of(1999), MapConversions.toYear(Long.valueOf(1999L), mockConverter));

        // String that parses to an int year
        assertEquals(Year.of(2021), MapConversions.toYear("2021", mockConverter));
        assertEquals(Year.of(1985), MapConversions.toYear(" 1985 ", mockConverter));

        // java.util.Date – the year component of the date is used
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        assertEquals(Year.of(2022), MapConversions.toYear(date, mockConverter));

        // java.time.LocalDate – the year part is extracted
        LocalDate localDate = LocalDate.of(2023, 5, 10);
        assertEquals(Year.of(2023), MapConversions.toYear(localDate, mockConverter));

        // java.time.YearMonth – the year part is extracted
        YearMonth yearMonth = YearMonth.of(2024, 6);
        assertEquals(Year.of(2024), MapConversions.toYear(yearMonth, mockConverter));

        // When the object type is not directly supported, the supplied Converter should be used
        Object unknown = new Object();
        Year expected = Year.of(2025);
        // Override the generic answer for this specific unknown object
        Mockito.when(mockConverter.convert(unknown, Year.class)).thenReturn(expected);

        assertEquals(expected, MapConversions.toYear(unknown, mockConverter));
        Mockito.verify(mockConverter).convert(unknown, Year.class);
    }
}
