package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class CalendarConversions_toLocalDate_10_STest {

    @Test
    public void testToLocalDate() {
        // Prepare a known LocalDate
        LocalDate expected = LocalDate.of(2021, 12, 31);

        // Convert the LocalDate directly – should return the same value
        LocalDate fromLocalDate = CalendarConversions.toLocalDate(expected, null);
        assertEquals("Conversion from LocalDate should return the same date", expected, fromLocalDate);

        // Convert a java.util.Date that represents the same day in the default zone
        Date date = Date.from(expected.atStartOfDay(ZoneId.systemDefault()).toInstant());
        LocalDate fromDate = CalendarConversions.toLocalDate(date, null);
        assertEquals("Conversion from java.util.Date should match the expected LocalDate", expected, fromDate);
    }
}
