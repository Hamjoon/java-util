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

/**
 * Tests for {@link CalendarConversions#toAtomicLong(Object, Converter)}.
 */
public class CalendarConversions_toAtomicLong_7_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange: a deterministic Calendar instance (UTC to avoid DST issues)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.JANUARY, 15, 12, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        long expectedMillis = cal.getTimeInMillis();

        // A mock Converter – CalendarConversions should not need to call it for Calendar inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Calendar to an AtomicLong
        AtomicLong atomicLong = CalendarConversions.toAtomicLong(cal, mockConverter);

        // Assert: result is non‑null and contains the correct millisecond value
        assertNotNull("AtomicLong result should not be null", atomicLong);
        assertEquals("AtomicLong value should match Calendar time in millis",
                     expectedMillis, atomicLong.get());

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
