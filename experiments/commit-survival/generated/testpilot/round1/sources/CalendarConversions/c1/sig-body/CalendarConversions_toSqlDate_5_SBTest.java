package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.sql.Date;

public class CalendarConversions_toSqlDate_5_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a known calendar instance
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 15, 10, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        long expectedMillis = cal.getTimeInMillis();

        // A mock Converter – the method under test should never touch it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        Date sqlDate = CalendarConversions.toSqlDate(cal, mockConverter);

        // Assert: the returned java.sql.Date matches the calendar's epoch millis
        assertEquals(new Date(expectedMillis), sqlDate);

        // Verify that the Converter was not used at all
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
