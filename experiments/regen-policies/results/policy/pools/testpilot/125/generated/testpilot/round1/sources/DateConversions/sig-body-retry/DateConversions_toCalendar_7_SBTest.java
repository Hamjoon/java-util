package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;

public class DateConversions_toCalendar_7_SBTest {

    @Test
    public void testToCalendar() {
        // Scenario 1: pass a Calendar instance
        Long epochMillis = 1622548800000L; // 2021-06-01T12:00:00Z
        Calendar sourceCal = Calendar.getInstance();
        sourceCal.setTimeInMillis(epochMillis);
        Calendar calFromCalendar = DateConversions.toCalendar(sourceCal, null);
        assertNotNull("Calendar should not be null when converting from Calendar", calFromCalendar);
        assertEquals("Calendar time should match the source Calendar value",
                epochMillis.longValue(), calFromCalendar.getTimeInMillis());

        // Scenario 2: pass a java.util.Date instance
        Date date = new Date(epochMillis);
        Calendar calFromDate = DateConversions.toCalendar(date, null);
        assertNotNull("Calendar should not be null when converting from Date", calFromDate);
        assertEquals("Calendar time should match the Date value",
                date.getTime(), calFromDate.getTimeInMillis());
    }
}
