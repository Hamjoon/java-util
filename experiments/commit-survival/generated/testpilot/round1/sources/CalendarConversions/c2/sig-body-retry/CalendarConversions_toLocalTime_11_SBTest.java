package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.sql.Timestamp;

/**
 * Tests for {@link CalendarConversions#toLocalTime(Object, Converter)}.
 */
public class CalendarConversions_toLocalTime_11_SBTest {

    @Test
    public void testToLocalTime() {
        // a mock Converter – not used for the types we test, but required by the signature
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // 1. java.util.Calendar – conversion should yield the same LocalTime as the underlying ZonedDateTime
        ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789, ZoneId.of("UTC"));
        Calendar calendar = GregorianCalendar.from(zoned);
        assertEquals(zoned.toLocalTime(),
                     CalendarConversions.toLocalTime(calendar, mockConverter));

        // 2. java.util.Date – conversion uses the system default zone
        Instant instant = Instant.parse("2023-05-10T15:30:45.123Z");
        Date date = Date.from(instant);
        LocalTime expectedFromDate = instant.atZone(ZoneId.systemDefault()).toLocalTime();
        assertEquals(expectedFromDate,
                     CalendarConversions.toLocalTime(date, mockConverter));

        // 3. java.sql.Timestamp – behaves like Date
        Timestamp timestamp = Timestamp.from(instant);
        LocalTime expectedFromTimestamp = instant.atZone(ZoneId.systemDefault()).toLocalTime();
        assertEquals(expectedFromTimestamp,
                     CalendarConversions.toLocalTime(timestamp, mockConverter));
    }
}
