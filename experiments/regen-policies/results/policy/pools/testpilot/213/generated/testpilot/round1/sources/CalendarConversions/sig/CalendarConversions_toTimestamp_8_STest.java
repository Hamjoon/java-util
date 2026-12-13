package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.Date;

/**
 * Tests for {@link CalendarConversions#toTimestamp(Object, Converter)}.
 */
public class CalendarConversions_toTimestamp_8_STest {

    @Test
    public void testToTimestamp() {
        // Arrange – a mock Converter (the method under test does not need it for Calendar/Date)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Calendar input
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 2, 3, 4, 5); // 2020‑01‑02 03:04:05
        cal.set(Calendar.MILLISECOND, 123);          // .123
        Timestamp expected = new Timestamp(cal.getTimeInMillis());

        // Act – Calendar → Timestamp
        Timestamp fromCalendar = CalendarConversions.toTimestamp(cal, mockConverter);

        // Assert
        assertEquals("Timestamp from Calendar should match expected value", expected, fromCalendar);

        // 2) java.util.Date input (same instant as the Calendar)
        Date date = new Date(cal.getTimeInMillis());

        // Act – Date → Timestamp
        Timestamp fromDate = CalendarConversions.toTimestamp(date, mockConverter);

        // Assert
        assertEquals("Timestamp from Date should match expected value", expected, fromDate);

        // Verify that the mock Converter was never used (the conversion should be direct)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
