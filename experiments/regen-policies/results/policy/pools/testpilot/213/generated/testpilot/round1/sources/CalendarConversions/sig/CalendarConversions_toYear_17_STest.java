package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.time.Year;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Date;

/**
 * Tests for {@link CalendarConversions#toYear(Object, Converter)}.
 */
public class CalendarConversions_toYear_17_STest {

    @Test
    public void testToYear() {
        // Calendar instance
        Calendar cal = new GregorianCalendar(2023, Calendar.MAY, 10);
        Year fromCal = CalendarConversions.toYear(cal, null);
        assertEquals(Year.of(2023), fromCal);

        // Date instance (derived from the same calendar)
        Date date = cal.getTime();
        Year fromDate = CalendarConversions.toYear(date, null);
        assertEquals(Year.of(2023), fromDate);

        // LocalDate instance
        LocalDate localDate = LocalDate.of(2025, 1, 1);
        Year fromLocalDate = CalendarConversions.toYear(localDate, null);
        assertEquals(Year.of(2025), fromLocalDate);

        // Year instance (should be returned unchanged)
        Year originalYear = Year.of(2022);
        Year fromYear = CalendarConversions.toYear(originalYear, null);
        assertSame(originalYear, fromYear);

        // String representation of a year
        String yearString = "2021";
        Year fromString = CalendarConversions.toYear(yearString, null);
        assertEquals(Year.of(2021), fromString);

        // Numeric representation (Integer)
        Integer yearInt = 2020;
        Year fromInt = CalendarConversions.toYear(yearInt, null);
        assertEquals(Year.of(2020), fromInt);

        // Null input should yield null
        Year fromNull = CalendarConversions.toYear(null, null);
        assertNull(fromNull);

        // Unknown type – delegate to Converter
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Year.class))).thenReturn(Year.of(1999));

        Object unknown = new Object();
        Year fromUnknown = CalendarConversions.toYear(unknown, mockConverter);
        assertEquals(Year.of(1999), fromUnknown);
        verify(mockConverter, times(1)).convert(eq(unknown), eq(Year.class));
    }
}
