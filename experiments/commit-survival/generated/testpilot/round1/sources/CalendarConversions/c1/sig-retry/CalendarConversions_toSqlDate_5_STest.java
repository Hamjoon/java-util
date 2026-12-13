package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.sql.Date;

/**
 * Tests for {@link CalendarConversions#toSqlDate(Object, Converter)}.
 *
 * The original test attempted to pass a {@code java.util.Date} directly to the method,
 * which caused a {@code ClassCastException} because the implementation expects a
 * {@code Calendar} instance. This fixed version only supplies {@code Calendar}
 * objects, which is the contract of the conversion method.
 */
public class CalendarConversions_toSqlDate_5_STest {

    @Test
    public void testToSqlDateFromCalendar() {
        // Prepare a deterministic Calendar instance (UTC to avoid timezone side‑effects)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 15, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 0);
        Date expected = new Date(cal.getTimeInMillis());

        // Mock Converter – the method under test does not need any interaction with it,
        // but the signature requires a non‑null argument.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Convert from Calendar
        Date fromCalendar = CalendarConversions.toSqlDate(cal, mockConverter);
        assertEquals("Conversion from Calendar should produce the correct java.sql.Date",
                     expected, fromCalendar);
    }

    @Test
    public void testToSqlDateFromUtilDateViaCalendar() {
        // Prepare a deterministic Calendar instance (UTC)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 15, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 0);
        Date expected = new Date(cal.getTimeInMillis());

        // Create a java.util.Date representing the same instant
        java.util.Date utilDate = new java.util.Date(cal.getTimeInMillis());

        // Convert the java.util.Date to a Calendar (the method only accepts Calendar)
        Calendar calFromUtil = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calFromUtil.setTime(utilDate);

        // Mock Converter – required but not used
        Converter mockConverter = Mockito.mock(Converter.class);

        // Convert from the Calendar that was built from java.util.Date
        Date fromUtilDate = CalendarConversions.toSqlDate(calFromUtil, mockConverter);
        assertEquals("Conversion from a Calendar built from java.util.Date should produce the same java.sql.Date",
                     expected, fromUtilDate);
    }
}
