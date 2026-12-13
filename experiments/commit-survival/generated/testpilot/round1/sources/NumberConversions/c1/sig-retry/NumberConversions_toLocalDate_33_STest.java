package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link NumberConversions#toLocalDate(Object, Converter)}.
 */
public class NumberConversions_toLocalDate_33_STest {

    @Test
    public void testToLocalDateFromNumber() {
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected LocalDate
        LocalDate expected = LocalDate.of(2021, 12, 31);
        // Number representing the epoch day (days since 1970‑01‑01)
        long epochDay = expected.toEpochDay();

        LocalDate result = NumberConversions.toLocalDate(epochDay, mockConverter);
        assertEquals("Number representing epoch day should be converted to the correct LocalDate",
                     expected, result);
    }

    @Test
    public void testToLocalDateFromDate() {
        Converter mockConverter = Mockito.mock(Converter.class);

        // Build a java.util.Date representing 2020‑01‑15 in UTC
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.clear(); // reset all fields
        utcCal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        utcCal.set(Calendar.MILLISECOND, 0);
        Date utilDate = utcCal.getTime();

        LocalDate expected = LocalDate.of(2020, 1, 15);
        LocalDate result = NumberConversions.toLocalDate(utilDate, mockConverter);
        assertEquals("java.util.Date should be converted to the correct LocalDate (UTC)",
                     expected, result);
    }

    @Test
    public void testToLocalDateFromCalendar() {
        Converter mockConverter = Mockito.mock(Converter.class);

        // Build a Calendar representing 2019‑03‑10 in UTC
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2019, Calendar.MARCH, 10, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);

        LocalDate expected = LocalDate.of(2019, 3, 10);
        LocalDate result = NumberConversions.toLocalDate(cal, mockConverter);
        assertEquals("Calendar should be converted to the correct LocalDate (UTC)",
                     expected, result);
    }
}
