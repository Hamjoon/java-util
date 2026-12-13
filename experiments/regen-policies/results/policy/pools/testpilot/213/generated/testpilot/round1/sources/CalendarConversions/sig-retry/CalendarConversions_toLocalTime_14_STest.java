package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import static org.junit.Assert.*;

import static org.mockito.Mockito.*;

public class CalendarConversions_toLocalTime_14_STest {

    @Test
    public void testToLocalTime() {
        // Mock Converter – not used by the current conversion logic but required by the signature
        Converter mockConverter = mock(Converter.class);

        // ---------- Calendar ----------
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2021, Calendar.JANUARY, 2, 15, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        LocalTime expectedFromCalendar = LocalTime.of(15, 30, 45, 123_000_000);
        assertEquals("Calendar should convert to the same LocalTime",
                expectedFromCalendar,
                CalendarConversions.toLocalTime(cal, mockConverter));

        // ---------- java.util.Date ----------
        // CalendarConversions.toLocalTime does not accept a Date directly (it casts to Calendar),
        // so we first wrap the Date in a Calendar instance.
        Date date = cal.getTime();
        Calendar calFromDate = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calFromDate.setTime(date);
        assertEquals("Date wrapped in Calendar should convert to the same LocalTime",
                expectedFromCalendar,
                CalendarConversions.toLocalTime(calFromDate, mockConverter));

        // ---------- java.time.LocalTime ----------
        LocalTime directLocalTime = LocalTime.of(9, 15, 30, 500_000_000);
        assertEquals("LocalTime should be returned unchanged",
                directLocalTime,
                CalendarConversions.toLocalTime(directLocalTime, mockConverter));

        // ---------- java.time.LocalDateTime ----------
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 10, 22, 45, 55, 250_000_000);
        LocalTime expectedFromLdt = LocalTime.of(22, 45, 55, 250_000_000);
        assertEquals("LocalDateTime should be reduced to its time component",
                expectedFromLdt,
                CalendarConversions.toLocalTime(ldt, mockConverter));

        // ---------- java.time.ZonedDateTime ----------
        ZonedDateTime zdt = ZonedDateTime.of(2022, 5, 10, 6, 7, 8, 900_000_000,
                                            ZoneId.of("America/New_York"));
        LocalTime expectedFromZdt = LocalTime.of(6, 7, 8, 900_000_000);
        assertEquals("ZonedDateTime should be reduced to its local time component",
                expectedFromZdt,
                CalendarConversions.toLocalTime(zdt, mockConverter));
    }
}
