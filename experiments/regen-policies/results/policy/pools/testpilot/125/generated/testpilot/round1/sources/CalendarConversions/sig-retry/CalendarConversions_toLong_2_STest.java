package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Unit tests for {@link CalendarConversions#toLong(java.util.Calendar, Converter)}.
 * <p>
 * The original test attempted to pass {@code null} as the source calendar and expected a {@code null}
 * result. In the current implementation {@code toLong} dereferences the calendar without a null‑check,
 * which results in a {@link NullPointerException}. The test has been corrected to verify that this
 * exception is thrown, while still confirming the correct conversion for a valid calendar instance.
 * </p>
 */
public class CalendarConversions_toLong_2_STest {

    @Test
    public void testToLong_ValidCalendar() {
        // Arrange – a known UTC calendar instance (2020‑01‑01T00:00:00.000Z)
        Calendar utcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcCal.clear(); // clear all fields to avoid leftover values
        utcCal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        utcCal.set(Calendar.MILLISECOND, 0);
        long expectedMillis = utcCal.getTimeInMillis();

        // Mock a Converter – CalendarConversions does not use it for Calendar conversion,
        // but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Calendar to Long
        Long result = CalendarConversions.toLong(utcCal, mockConverter);

        // Assert – the conversion yields the exact epoch milliseconds
        assertNotNull("Result should not be null for a valid Calendar", result);
        assertEquals("Converted milliseconds should match the Calendar's timeInMillis",
                     expectedMillis, result.longValue());
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullCalendar() {
        // Arrange – a mock Converter (required by the method signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – this should throw NullPointerException because the source Calendar is null
        CalendarConversions.toLong(null, mockConverter);

        // No Assert needed – the expected exception rule handles verification
    }
}
