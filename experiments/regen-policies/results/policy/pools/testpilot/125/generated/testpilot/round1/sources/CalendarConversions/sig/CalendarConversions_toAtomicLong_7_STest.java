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
        // ----- Calendar conversion -------------------------------------------------
        // Create a Calendar set to a known epoch millisecond value.
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        long expectedMillis = 123_456_789L;
        cal.setTimeInMillis(expectedMillis);

        // Mock Converter – Calendar conversion should not need it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Perform the conversion.
        AtomicLong atomicFromCal = CalendarConversions.toAtomicLong(cal, mockConverter);

        // Verify the result.
        assertNotNull("Result should not be null for Calendar input", atomicFromCal);
        assertEquals("AtomicLong value should equal the Calendar's epoch millis",
                expectedMillis, atomicFromCal.get());

        // Ensure the mock converter was never called for the Calendar case.
        Mockito.verifyNoInteractions(mockConverter);

        // ----- Non‑Calendar conversion (Number) ------------------------------------
        // For non‑Calendar objects the method should delegate to the provided Converter.
        Long number = 555L;
        AtomicLong expectedAtomic = new AtomicLong(number);
        Mockito.when(mockConverter.convert(number, AtomicLong.class)).thenReturn(expectedAtomic);

        AtomicLong atomicFromNumber = CalendarConversions.toAtomicLong(number, mockConverter);

        // The method should return exactly what the mock Converter supplied.
        assertSame("AtomicLong should be the instance returned by the mock converter",
                expectedAtomic, atomicFromNumber);
    }
}
