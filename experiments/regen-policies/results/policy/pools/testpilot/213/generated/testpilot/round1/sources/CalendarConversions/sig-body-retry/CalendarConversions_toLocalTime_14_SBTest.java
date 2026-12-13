package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.*;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class CalendarConversions_toLocalTime_14_SBTest {

    @Test
    public void testToLocalTime() {
        // Force a known default time‑zone for deterministic results
        TimeZone originalZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // A mock Converter – CalendarConversions does not use it for the
            // types we are testing, but it must be non‑null.
            Converter mockConverter = Mockito.mock(Converter.class);

            // 1. Input is a Calendar (derived from a ZonedDateTime) – should return its LocalTime unchanged
            ZonedDateTime zdt = ZonedDateTime.of(
                    2023, 5, 10,
                    15, 30, 45, 123_456_789,
                    ZoneId.of("UTC"));
            GregorianCalendar calendar = GregorianCalendar.from(zdt);
            assertEquals(LocalTime.of(15, 30, 45, 123_456_789),
                    CalendarConversions.toLocalTime(calendar, mockConverter));

            // 2. Input is a java.util.Date – conversion uses the default zone (UTC)
            Date date = Date.from(zdt.toInstant());
            assertEquals(LocalTime.of(15, 30, 45, 123_456_789),
                    CalendarConversions.toLocalTime(date, mockConverter));

            // 3. Input is a LocalDateTime – conversion assumes the default zone (UTC)
            LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789);
            assertEquals(LocalTime.of(15, 30, 45, 123_456_789),
                    CalendarConversions.toLocalTime(ldt, mockConverter));
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalZone);
        }
    }
}
