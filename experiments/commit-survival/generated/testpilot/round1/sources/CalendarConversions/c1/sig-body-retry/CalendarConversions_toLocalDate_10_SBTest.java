package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class CalendarConversions_toLocalDate_10_SBTest {

    @Test
    public void testToLocalDate() {
        // -------------------------------------------------
        // 1. Direct ZonedDateTime input – should be returned unchanged as a LocalDate
        // -------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 45, 0, 0, ZoneId.of("UTC"));
        LocalDate expectedFromZdt = LocalDate.of(2022, 12, 31);
        LocalDate actualFromZdt = CalendarConversions.toLocalDate(zdt, new Converter(new ConverterOptions()));
        assertEquals("LocalDate derived from ZonedDateTime is incorrect", expectedFromZdt, actualFromZdt);

        // -------------------------------------------------
        // 2. java.util.Calendar input – conversion should respect the Calendar's time‑zone
        // -------------------------------------------------
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        cal.clear(); // reset all fields
        cal.set(2021, Calendar.JUNE, 15, 10, 30, 0); // 2021‑06‑15 10:30:00 in New York
        // The expected LocalDate is the calendar's date component (2021‑06‑15)
        LocalDate expectedFromCal = LocalDate.of(2021, 6, 15);
        LocalDate actualFromCal = CalendarConversions.toLocalDate(cal, new Converter(new ConverterOptions()));
        assertEquals("LocalDate derived from Calendar is incorrect", expectedFromCal, actualFromCal);
    }
}
