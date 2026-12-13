package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;

public class CalendarConversions_toLocalDateTime_9_SBTest {

    @Test
    public void testToLocalDateTime() {
        // A mock Converter is supplied – CalendarConversions does not need it for the
        // types we are testing, but the signature requires it.
        Converter converter = Mockito.mock(Converter.class);

        // 1️⃣ Calendar → LocalDateTime (UTC zone)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.MAY, 15, 13, 45, 30); // year, month (0‑based), day, hour, minute, second
        cal.set(Calendar.MILLISECOND, 123);          // milliseconds
        LocalDateTime expectedFromCal = LocalDateTime.of(2023, 5, 15, 13, 45, 30, 123_000_000);
        LocalDateTime actualFromCal = CalendarConversions.toLocalDateTime(cal, converter);
        assertEquals("Calendar conversion failed", expectedFromCal, actualFromCal);

        // 2️⃣ ZonedDateTime → LocalDateTime (preserves the local fields)
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York"));
        LocalDateTime expectedFromZdt = zdt.toLocalDateTime();
        LocalDateTime actualFromZdt = CalendarConversions.toLocalDateTime(zdt, converter);
        assertEquals("ZonedDateTime conversion failed", expectedFromZdt, actualFromZdt);

        // 3️⃣ LocalDateTime → LocalDateTime (should be a no‑op)
        LocalDateTime ldt = LocalDateTime.of(2021, 1, 2, 3, 4, 5, 600_000_000);
        LocalDateTime actualFromLdt = CalendarConversions.toLocalDateTime(ldt, converter);
        assertEquals("LocalDateTime conversion failed", ldt, actualFromLdt);
    }
}
