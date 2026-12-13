package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class CalendarConversions_toAtomicLong_7_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a mock Converter that should never be invoked for the supported types
        Converter mockConverter = mock(Converter.class);

        // 1) Convert a Calendar (UTC) to AtomicLong
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expectedMillis = cal.getTimeInMillis();

        AtomicLong fromCalendar = CalendarConversions.toAtomicLong(cal, mockConverter);
        assertNotNull("Result should not be null for Calendar input", fromCalendar);
        assertEquals("AtomicLong value should match Calendar time in millis", expectedMillis, fromCalendar.get());

        // 2) Convert a plain Long to AtomicLong
        Long longValue = 123456789L;
        AtomicLong fromLong = CalendarConversions.toAtomicLong(longValue, mockConverter);
        assertNotNull("Result should not be null for Long input", fromLong);
        assertEquals("AtomicLong value should match the Long value", longValue.longValue(), fromLong.get());

        // Verify that the mock Converter was never used – the conversion should be handled internally
        verifyNoInteractions(mockConverter);
    }
}
