package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.MonthDay;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toMonthDay(Object, Converter)}.
 */
public class StringConversions_toMonthDay_21_STest {

    @Test
    public void testToMonthDay() {
        // Arrange – a mock Converter (the implementation under test does not use it for the cases below)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert a simple ISO‑like string "MM-dd"
        MonthDay fromString = StringConversions.toMonthDay("12-25", converter);
        assertEquals(MonthDay.of(12, 25), fromString);

        // 2. Convert a LocalDate – the year part must be ignored
        MonthDay fromLocalDate = StringConversions.toMonthDay(LocalDate.of(2020, 2, 29), converter);
        assertEquals(MonthDay.of(2, 29), fromLocalDate);

        // 3. Convert a java.util.Date – the month is 0‑based in Calendar, so we set it accordingly
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.APRIL, 5, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        MonthDay fromDate = StringConversions.toMonthDay(date, converter);
        assertEquals(MonthDay.of(4, 5), fromDate);

        // 4. Convert a null reference – the method should return null rather than throwing
        MonthDay fromNull = StringConversions.toMonthDay(null, converter);
        assertNull(fromNull);
    }
}
