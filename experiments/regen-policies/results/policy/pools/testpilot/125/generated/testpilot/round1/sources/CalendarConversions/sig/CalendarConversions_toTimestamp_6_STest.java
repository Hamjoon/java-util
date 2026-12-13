package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class CalendarConversions_toTimestamp_6_STest {

    @Test
    public void testToTimestamp() {
        // Arrange – a known Calendar instance (UTC to avoid DST issues)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.MARCH, 15, 12, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        long expectedMillis = cal.getTimeInMillis();

        // Mock Converter – should not be used for Calendar or Timestamp inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert Calendar to Timestamp
        Timestamp tsFromCal = CalendarConversions.toTimestamp(cal, mockConverter);

        // Assert – Timestamp reflects the Calendar's instant and no conversion delegation occurred
        assertNotNull("Timestamp should not be null", tsFromCal);
        assertEquals("Timestamp milliseconds must match Calendar", expectedMillis, tsFromCal.getTime());
        Mockito.verifyZeroInteractions(mockConverter);

        // Act – convert an existing Timestamp (should be returned unchanged)
        Timestamp originalTs = new Timestamp(expectedMillis);
        Timestamp tsFromTs = CalendarConversions.toTimestamp(originalTs, mockConverter);

        // Assert – same instance is returned and still no interaction with the mock
        assertSame("When a Timestamp is supplied, the same instance should be returned", originalTs, tsFromTs);
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
