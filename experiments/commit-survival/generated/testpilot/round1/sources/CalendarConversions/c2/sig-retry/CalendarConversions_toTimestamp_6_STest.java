package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class CalendarConversions_toTimestamp_6_STest {

    @Test
    public void testToTimestampFromCalendar() {
        // ----- Test conversion from Calendar to Timestamp -----
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.JANUARY, 1, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long expectedMillis = cal.getTimeInMillis();

        Timestamp tsFromCal = CalendarConversions.toTimestamp(cal, (Converter) null);
        assertNotNull("Resulting Timestamp should not be null", tsFromCal);
        assertEquals("Timestamp should represent the same instant as the Calendar",
                expectedMillis, tsFromCal.getTime());
    }
}
