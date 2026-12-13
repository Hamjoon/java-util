package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.time.ZonedDateTime;

/**
 * Tests for {@link CalendarConversions#toZonedDateTime(Object, Converter)}.
 */
public class CalendarConversions_toZonedDateTime_1_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – a known calendar instance in a specific time‑zone
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
        cal.set(2023, Calendar.JANUARY, 2, 3, 4, 5);
        cal.set(Calendar.MILLISECOND, 123);

        // The Converter argument is not used by the method, but we provide a mock to satisfy the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        ZonedDateTime actual = CalendarConversions.toZonedDateTime(cal, mockConverter);

        // Assert – the result must match the calendar's instant and zone
        ZonedDateTime expected = cal.toInstant().atZone(cal.getTimeZone().toZoneId());
        assertEquals("ZonedDateTime should be derived from the calendar's instant and zone", expected, actual);

        // Additional assertion – ensure that a non‑Calendar argument triggers a ClassCastException
        Object notACalendar = new Object();
        try {
            CalendarConversions.toZonedDateTime(notACalendar, mockConverter);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
