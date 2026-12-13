package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class CalendarConversions_toLocalDate_10_SBTest {

    @Test
    public void testToLocalDate() {
        // ---- Test 1: java.util.Date (UTC) ----
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.clear();
        utcCal.set(2023, Calendar.MAY, 15, 10, 30, 45); // 2023-05-15 10:30:45 UTC
        Date date = utcCal.getTime();

        LocalDate resultFromDate = CalendarConversions.toLocalDate(date, null);
        assertEquals("LocalDate from java.util.Date should match the calendar date",
                LocalDate.of(2023, 5, 15), resultFromDate);

        // ---- Test 2: java.time.LocalDateTime (no zone) ----
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        LocalDate resultFromLDT = CalendarConversions.toLocalDate(ldt, null);
        assertEquals("LocalDate from LocalDateTime should be the date part only",
                LocalDate.of(2022, 12, 31), resultFromLDT);
    }
}
