package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toOffsetDateTime_17_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a GregorianCalendar set to a known instant in a non‑UTC zone
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        Calendar cal = new GregorianCalendar(tz);
        cal.set(2023, Calendar.JANUARY, 2, 3, 4, 5); // 2023‑01‑02T03:04:05
        cal.set(Calendar.MILLISECOND, 123);          // .123
        cal.clear(Calendar.ZONE_OFFSET);            // ensure the zone is taken from the TimeZone object
        cal.clear(Calendar.DST_OFFSET);

        // Expected OffsetDateTime – same instant, offset matching the calendar's zone (+02:00)
        Instant instant = cal.toInstant();
        OffsetDateTime expected = OffsetDateTime.ofInstant(instant, ZoneOffset.ofHours(2));

        // A mock Converter – CalendarConversions does not use it for Calendar inputs,
        // but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        OffsetDateTime actual = CalendarConversions.toOffsetDateTime(cal, mockConverter);

        // Assert – the conversion must preserve the exact instant and the correct offset
        assertNotNull("Result should not be null", actual);
        assertEquals("Instant should be identical", expected.toInstant(), actual.toInstant());
        assertEquals("Offset should match the calendar's zone", expected.getOffset(), actual.getOffset());

        // Additional sanity check: converting an already‑OffsetDateTime should return it unchanged
        OffsetDateTime already = OffsetDateTime.now();
        OffsetDateTime roundTrip = CalendarConversions.toOffsetDateTime(already, mockConverter);
        assertSame("Already an OffsetDateTime should be returned unchanged", already, roundTrip);
    }
}
