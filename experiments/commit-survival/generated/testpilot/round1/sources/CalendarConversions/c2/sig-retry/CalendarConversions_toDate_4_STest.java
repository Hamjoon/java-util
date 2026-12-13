package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * Tests for {@link CalendarConversions#toDate(Object, Converter)}.
 *
 * The current implementation of {@code CalendarConversions.toDate(Object, Converter)} casts the
 * supplied source directly to {@link Calendar}. Therefore, when a non‑Calendar object is
 * supplied a {@link ClassCastException} is thrown. This test verifies the successful conversion
 * from a {@link Calendar} and also confirms the expected exception for an invalid source.
 */
public class CalendarConversions_toDate_4_STest {

    @Test
    public void testToDateFromCalendar() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from a Calendar instance – the method should
        //    return the Calendar's time (a java.util.Date) unchanged.
        // -----------------------------------------------------------------
        Calendar cal = new GregorianCalendar(2022, Calendar.MARCH, 15, 10, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);               // zero‑out millis for deterministic comparison
        Date expected = cal.getTime();

        Date actual = CalendarConversions.toDate(cal, null);
        assertEquals("Conversion from Calendar should yield its time", expected, actual);
    }

    @Test
    public void testToDateWithInvalidSourceThrowsClassCastException() {
        // -----------------------------------------------------------------
        // 2. The method does not perform a type‑check before casting, so
        //    providing a non‑Calendar source results in a ClassCastException.
        //    The supplied Converter must not be invoked.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String invalidSource = "not-a-calendar";

        try {
            CalendarConversions.toDate(invalidSource, mockConverter);
            fail("Expected ClassCastException to be thrown for non‑Calendar source");
        } catch (ClassCastException e) {
            // expected – verify that the converter was never used
            Mockito.verifyNoInteractions(mockConverter);
        }
    }
}
