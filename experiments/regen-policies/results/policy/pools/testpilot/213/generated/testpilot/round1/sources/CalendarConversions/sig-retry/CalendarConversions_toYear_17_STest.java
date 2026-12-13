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
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link CalendarConversions#toYear(Object, Converter)}.
 */
public class CalendarConversions_toYear_17_STest {

    @Test
    public void testToYear() {
        // -----------------------------------------------------------------
        // Prepare a mock Converter that safely handles the internal calls
        // made by CalendarConversions.toYear (e.g., getOptions()).
        // -----------------------------------------------------------------
        Converter mockConverter = mock(Converter.class);
        // CalendarConversions may call getOptions(); returning an empty map is safe.
        when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        // -----------------------------------------------------------------
        // Calendar instance
        // -----------------------------------------------------------------
        Calendar cal = new GregorianCalendar(2023, Calendar.MAY, 10);
        Year fromCal = CalendarConversions.toYear(cal, mockConverter);
        assertEquals(Year.of(2023), fromCal);

        // -----------------------------------------------------------------
        // Date instance (derived from the same calendar)
        // -----------------------------------------------------------------
        Date date = cal.getTime();
        Year fromDate = CalendarConversions.toYear(date, mockConverter);
        assertEquals(Year.of(2023), fromDate);

        // -----------------------------------------------------------------
        // LocalDate instance
        // -----------------------------------------------------------------
        LocalDate localDate = LocalDate.of(2025, 1, 1);
        Year fromLocalDate = CalendarConversions.toYear(localDate, mockConverter);
        assertEquals(Year.of(2025), fromLocalDate);

        // -----------------------------------------------------------------
        // Year instance (should be returned unchanged)
        // -----------------------------------------------------------------
        Year originalYear = Year.of(2022);
        Year fromYear = CalendarConversions.toYear(originalYear, mockConverter);
        assertSame(originalYear, fromYear);

        // -----------------------------------------------------------------
        // String representation of a year
        // -----------------------------------------------------------------
        String yearString = "2021";
        Year fromString = CalendarConversions.toYear(yearString, mockConverter);
        assertEquals(Year.of(2021), fromString);

        // -----------------------------------------------------------------
        // Numeric representation (Integer)
        // -----------------------------------------------------------------
        Integer yearInt = 2020;
        Year fromInt = CalendarConversions.toYear(yearInt, mockConverter);
        assertEquals(Year.of(2020), fromInt);

        // -----------------------------------------------------------------
        // Null input should yield null
        // -----------------------------------------------------------------
        Year fromNull = CalendarConversions.toYear(null, mockConverter);
        assertNull(fromNull);

        // -----------------------------------------------------------------
        // Unknown type – delegate to Converter
        // -----------------------------------------------------------------
        // For this specific case we want the mock to return a known Year.
        when(mockConverter.convert(any(), eq(Year.class))).thenReturn(Year.of(1999));

        Object unknown = new Object();
        Year fromUnknown = CalendarConversions.toYear(unknown, mockConverter);
        assertEquals(Year.of(1999), fromUnknown);
        verify(mockConverter, times(1)).convert(eq(unknown), eq(Year.class));
    }
}
