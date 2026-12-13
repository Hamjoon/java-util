package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.GregorianCalendar;
import java.util.Calendar;

/**
 * Tests for {@link CalendarConversions#toZonedDateTime(Object, Converter)}.
 */
public class CalendarConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: create a GregorianCalendar set to a known instant and zone (UTC)
        Calendar cal = new GregorianCalendar();
        cal.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.JANUARY, 2, 3, 4, 5);
        cal.set(Calendar.MILLISECOND, 0); // clear millis for exact match

        // Expected ZonedDateTime (same instant, same zone)
        ZonedDateTime expected = ZonedDateTime.of(
                2023, 1, 2,
                3, 4, 5, 0,
                ZoneId.of("UTC")
        );

        // Act: invoke the conversion method (converter not needed for Calendar)
        ZonedDateTime actual = CalendarConversions.toZonedDateTime(cal, (Converter) null);

        // Assert: the result matches the expected ZonedDateTime
        assertNotNull("Conversion returned null", actual);
        assertEquals("ZoneId should be UTC", expected.getZone(), actual.getZone());
        assertEquals("Year should match", expected.getYear(), actual.getYear());
        assertEquals("Month should match", expected.getMonth(), actual.getMonth());
        assertEquals("Day should match", expected.getDayOfMonth(), actual.getDayOfMonth());
        assertEquals("Hour should match", expected.getHour(), actual.getHour());
        assertEquals("Minute should match", expected.getMinute(), actual.getMinute());
        assertEquals("Second should match", expected.getSecond(), actual.getSecond());
        assertEquals("Nanosecond should match", expected.getNano(), actual.getNano());
        // Also verify the instant (epoch second) is identical
        assertEquals("Instant epoch seconds should be equal",
                expected.toInstant().getEpochSecond(),
                actual.toInstant().getEpochSecond());
    }
}
