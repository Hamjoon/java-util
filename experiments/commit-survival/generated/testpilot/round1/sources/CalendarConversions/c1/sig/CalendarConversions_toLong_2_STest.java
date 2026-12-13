package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.Date;

/**
 * Tests for {@link CalendarConversions#toLong(Object, Converter)}.
 */
public class CalendarConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // ------------------------------------------------------------
        // 1. Calendar → Long (epoch milliseconds)
        // ------------------------------------------------------------
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.JANUARY, 15, 12, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        long expectedMillis = cal.getTimeInMillis();

        Converter mockConverter = Mockito.mock(Converter.class);

        Long fromCalendar = CalendarConversions.toLong(cal, mockConverter);
        assertEquals("Calendar should be converted to its epoch milliseconds", Long.valueOf(expectedMillis), fromCalendar);

        // ------------------------------------------------------------
        // 2. java.util.Date → Long
        // ------------------------------------------------------------
        Date date = new Date(expectedMillis);
        Long fromDate = CalendarConversions.toLong(date, mockConverter);
        assertEquals("Date should be converted to its epoch milliseconds", Long.valueOf(expectedMillis), fromDate);

        // ------------------------------------------------------------
        // 3. Long (already a Long) → Long (identity)
        // ------------------------------------------------------------
        Long originalLong = Long.valueOf(expectedMillis);
        Long fromLong = CalendarConversions.toLong(originalLong, mockConverter);
        assertEquals("A Long input should be returned unchanged", originalLong, fromLong);

        // ------------------------------------------------------------
        // Verify that the mock Converter was never consulted – the
        // conversion logic for these types does not need a Converter.
        // ------------------------------------------------------------
        Mockito.verifyNoInteractions(mockConverter);
    }
}
