package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link CalendarConversions#toLocalDateTime(Object, Converter)}.
 */
public class CalendarConversions_toLocalDateTime_11_STest {

    @Test
    public void testToLocalDateTime() {
        // Prepare a known LocalDateTime and the corresponding Date/Calendar/Long values
        LocalDateTime expected = LocalDateTime.of(2021, 5, 15, 10, 30, 45);
        ZoneId zone = ZoneId.systemDefault();

        // 1. Convert from java.util.Date
        Date date = Date.from(expected.atZone(zone).toInstant());
        LocalDateTime fromDate = CalendarConversions.toLocalDateTime(date, null);
        assertEquals("Conversion from Date failed", expected, fromDate);

        // 2. Convert from java.util.Calendar
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        LocalDateTime fromCalendar = CalendarConversions.toLocalDateTime(calendar, null);
        assertEquals("Conversion from Calendar failed", expected, fromCalendar);

        // 3. Convert from epoch milliseconds (Long)
        Long epochMillis = expected.atZone(zone).toInstant().toEpochMilli();
        LocalDateTime fromLong = CalendarConversions.toLocalDateTime(epochMillis, null);
        assertEquals("Conversion from Long (epoch millis) failed", expected, fromLong);
    }
}
