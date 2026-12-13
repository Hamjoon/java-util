package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

public class CalendarConversions_toAtomicLong_7_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a known instant in UTC
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expectedMillis = cal.getTimeInMillis();

        // Act – invoke the method with a null converter (converter is not used)
        AtomicLong atomicFromNull = CalendarConversions.toAtomicLong(cal, null);

        // Assert – the AtomicLong holds the same epoch milliseconds as the Calendar
        assertEquals(expectedMillis, atomicFromNull.get());

        // Act – invoke the method with a mocked Converter (still not used)
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong atomicFromMock = CalendarConversions.toAtomicLong(cal, mockConverter);

        // Assert – result is identical
        assertEquals(expectedMillis, atomicFromMock.get());

        // Verify that a non‑Calendar argument causes a ClassCastException
        try {
            CalendarConversions.toAtomicLong("not a calendar", null);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
