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
 */
public class CalendarConversions_toSqlDate_5_STest {

    @Test
    public void testToSqlDate() {
        // Prepare a deterministic Calendar instance (UTC to avoid timezone side‑effects)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 15, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 0);
        Date expected = new Date(cal.getTimeInMillis());

        // Mock Converter – the method under test does not need any interaction with it,
        // but the signature requires a non‑null argument.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Convert from Calendar
        Date fromCalendar = CalendarConversions.toSqlDate(cal, mockConverter);
        assertEquals("Conversion from Calendar should produce the correct java.sql.Date",
                     expected, fromCalendar);

        // 2️⃣ Convert from java.util.Date (the same instant as the Calendar)
        java.util.Date utilDate = new java.util.Date(cal.getTimeInMillis());
        Date fromUtilDate = CalendarConversions.toSqlDate(utilDate, mockConverter);
        assertEquals("Conversion from java.util.Date should produce the same java.sql.Date",
                     expected, fromUtilDate);
    }
}
