package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toOffsetDateTime_17_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: create a Calendar in a known time‑zone with a fixed instant
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
        cal.set(2020, Calendar.JANUARY, 1, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 0);

        // Mock the Converter – the method under test does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(cal, mockConverter);

        // Assert: the result should have the same local date‑time and the correct offset for the zone at that instant
        OffsetDateTime expected = OffsetDateTime.of(2020, 1, 1, 12, 34, 56, 0, ZoneOffset.ofHours(-5));
        assertEquals("OffsetDateTime conversion did not match expected value", expected, result);
    }
}
