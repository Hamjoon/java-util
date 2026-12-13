package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

public class CalendarConversions_toAtomicLong_2_STest {

    @Test
    public void testToAtomicLong() {
        // ----- Test conversion from java.util.Calendar -----
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        AtomicLong fromCalendar = CalendarConversions.toAtomicLong(cal, (Converter) null);
        assertNotNull("AtomicLong from Calendar should not be null", fromCalendar);
        assertEquals("AtomicLong value should match Calendar time in millis",
                cal.getTimeInMillis(), fromCalendar.get());

        // ----- Test conversion from java.util.Date -----
        // CalendarConversions does not accept a Date directly, so convert the Date to a long epoch value first.
        Date date = new Date(1609459200123L); // 2021‑01‑01T00:00:00.123Z
        AtomicLong fromDate = CalendarConversions.toAtomicLong(date.getTime(), (Converter) null);
        assertNotNull("AtomicLong from Date should not be null", fromDate);
        assertEquals("AtomicLong value should match Date time in millis",
                date.getTime(), fromDate.get());

        // ----- Test conversion from a plain Long (numeric epoch) -----
        Long epoch = 123456789L;
        AtomicLong fromLong = CalendarConversions.toAtomicLong(epoch, (Converter) null);
        assertNotNull("AtomicLong from Long should not be null", fromLong);
        assertEquals("AtomicLong value should match the Long epoch value",
                epoch.longValue(), fromLong.get());

        // ----- Test null input returns null -----
        assertNull("Conversion of null should return null",
                CalendarConversions.toAtomicLong(null, (Converter) null));
    }
}
