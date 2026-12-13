package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Date;

/**
 * Tests for {@link CalendarConversions#toSqlDate(Object, Converter)}.
 */
public class CalendarConversions_toSqlDate_5_STest {

    @Test
    public void testToSqlDate() {
        // -------------------------------------------------
        // 1. Convert a Calendar instance – the resulting
        //    java.sql.Date should carry the same epoch millis.
        // -------------------------------------------------
        Calendar cal = new GregorianCalendar(2020, Calendar.JANUARY, 15, 10, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        java.sql.Date sqlFromCal = CalendarConversions.toSqlDate(cal, null);
        assertNotNull("Conversion from Calendar returned null", sqlFromCal);
        assertEquals("SQL Date from Calendar does not match expected time",
                     cal.getTimeInMillis(), sqlFromCal.getTime());

        // -------------------------------------------------
        // 2. Convert a java.util.Date – the epoch millis must be preserved.
        // -------------------------------------------------
        Date utilDate = new Date(1_600_000_000_000L); // a fixed instant
        java.sql.Date sqlFromUtilDate = CalendarConversions.toSqlDate(utilDate, null);
        assertNotNull("Conversion from java.util.Date returned null", sqlFromUtilDate);
        assertEquals("SQL Date from java.util.Date does not match expected time",
                     utilDate.getTime(), sqlFromUtilDate.getTime());

        // -------------------------------------------------
        // 3. Convert an unsupported type (String) using a mocked Converter.
        //    The method should delegate to the Converter and return its result.
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        java.sql.Date expectedSqlDate = new java.sql.Date(1_600_000_000_000L);
        // Note: Converter's signature is <T> T convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert("2020-01-15", java.sql.Date.class))
               .thenReturn(expectedSqlDate);

        java.sql.Date sqlFromString = CalendarConversions.toSqlDate("2020-01-15", mockConverter);
        assertSame("Result should be the exact instance returned by the Converter",
                   expectedSqlDate, sqlFromString);
        Mockito.verify(mockConverter).convert("2020-01-15", java.sql.Date.class);
    }
}
