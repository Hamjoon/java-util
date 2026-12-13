package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * Tests for {@link TimestampConversions#toCalendar(Object, Converter)}.
 */
public class TimestampConversions_toCalendar_7_STest {

    @Test
    public void testToCalendar() {
        // -------------------------------------------------
        // 1. Verify conversion of a java.util.Date without using the Converter
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Date now = new Date();

        Calendar fromDate = TimestampConversions.toCalendar(now, mockConverter);
        assertNotNull("Resulting Calendar should not be null", fromDate);
        assertEquals("Calendar time should match the Date time", now.getTime(), fromDate.getTimeInMillis());

        // The mock converter must not have been invoked for a Date instance
        Mockito.verifyZeroInteractions(mockConverter);

        // -------------------------------------------------
        // 2. Verify that an unknown type is delegated to the Converter
        // -------------------------------------------------
        Object unknown = new Object();
        Calendar expectedCalendar = new GregorianCalendar();
        expectedCalendar.setTimeInMillis(12345L);

        // Configure the mock to return the expected Calendar for the unknown object
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(Calendar.class)))
               .thenReturn(expectedCalendar);

        Calendar fromUnknown = TimestampConversions.toCalendar(unknown, mockConverter);
        assertSame("The Calendar returned should be the one supplied by the Converter",
                   expectedCalendar, fromUnknown);

        // Verify that the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, Calendar.class);
    }
}
