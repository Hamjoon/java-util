package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.sql.Timestamp;

import static org.junit.Assert.*;

public class TimestampConversions_toCalendar_7_STest {

    @Test
    public void testToCalendar() {
        // ------------------------------------------------------------
        // 1. Verify conversion of a java.sql.Timestamp (no Converter usage)
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // Use java.sql.Timestamp because TimestampConversions expects this type
        Timestamp timestamp = new Timestamp(123_456_789L); // a fixed epoch millisecond value

        Calendar calFromTimestamp = TimestampConversions.toCalendar(timestamp, mockConverter);
        assertNotNull("Calendar should not be null for a Timestamp input", calFromTimestamp);
        assertEquals("Calendar time must match the Timestamp time",
                timestamp.getTime(), calFromTimestamp.getTimeInMillis());

        // The mock Converter must not have been invoked for a Timestamp input
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.any());

        // ------------------------------------------------------------
        // 2. Verify delegation to Converter for an unsupported type
        // ------------------------------------------------------------
        Object unknown = new Object(); // a type that TimestampConversions does not handle directly
        Calendar expectedCalendar = new GregorianCalendar();
        expectedCalendar.setTimeInMillis(987_654_321L);

        // Configure the mock to return the expected Calendar when asked to convert the unknown object
        Mockito.when(mockConverter.convert(unknown, Calendar.class)).thenReturn(expectedCalendar);

        Calendar calFromUnknown = TimestampConversions.toCalendar(unknown, mockConverter);
        assertSame("Returned Calendar must be the one supplied by the Converter", expectedCalendar, calFromUnknown);

        // Verify that the Converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(unknown, Calendar.class);
    }
}
