package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link TimestampConversions#toCalendar(Object, Converter)}.
 */
public class TimestampConversions_toCalendar_7_STest {

    @Test
    public void testToCalendar() {
        // Arrange – a concrete Date instance and a mock Converter (which should not be used for Date/Long)
        Date now = new Date();
        Long epoch = now.getTime();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert a Date
        Calendar fromDate = TimestampConversions.toCalendar(now, mockConverter);
        // Act – convert a Long (epoch milliseconds)
        Calendar fromLong = TimestampConversions.toCalendar(epoch, mockConverter);

        // Assert – both calendars must represent the same instant as the source values
        assertNotNull("Calendar from Date should not be null", fromDate);
        assertEquals("Calendar time from Date should match Date time",
                now.getTime(), fromDate.getTimeInMillis());

        assertNotNull("Calendar from Long should not be null", fromLong);
        assertEquals("Calendar time from Long should match epoch millis",
                epoch.longValue(), fromLong.getTimeInMillis());

        // Verify that the mock Converter was never invoked – the conversion should be handled internally
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
