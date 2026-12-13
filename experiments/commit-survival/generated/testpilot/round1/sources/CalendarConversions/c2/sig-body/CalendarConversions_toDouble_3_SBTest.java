package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toDouble_3_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: create a deterministic Calendar instance in UTC
        Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        // Set a known instant: 2020‑01‑02T03:04:05.600Z
        calendar.set(Calendar.YEAR, 2020);
        calendar.set(Calendar.MONTH, Calendar.JANUARY);
        calendar.set(Calendar.DAY_OF_MONTH, 2);
        calendar.set(Calendar.HOUR_OF_DAY, 3);
        calendar.set(Calendar.MINUTE, 4);
        calendar.set(Calendar.SECOND, 5);
        calendar.set(Calendar.MILLISECOND, 600);
        long epochMillis = calendar.getTimeInMillis();
        double expected = epochMillis / 1000.0;

        // Mock a Converter – CalendarConversions does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        double actual = CalendarConversions.toDouble(calendar, mockConverter);

        // Assert: the returned double matches the expected epoch seconds (allowing a tiny delta)
        assertEquals("The double value should represent epoch seconds with millisecond precision",
                     expected, actual, 1e-9);
    }
}
