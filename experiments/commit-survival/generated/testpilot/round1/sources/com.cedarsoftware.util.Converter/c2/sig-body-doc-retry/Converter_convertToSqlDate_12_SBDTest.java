package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tests for {@link Converter#convertToSqlDate(Object)}.
 */
public class Converter_convertToSqlDate_12_SBDTest {

    @Test
    public void testConvertToSqlDate() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToSqlDate(null));

        // java.util.Date conversion (epoch)
        Calendar cal = new GregorianCalendar(1970, Calendar.JANUARY, 1, 0, 0, 0);
        cal.setTimeInMillis(0L);
        java.util.Date utilDate = cal.getTime();
        Date sqlFromUtil = Converter.convertToSqlDate(utilDate);
        assertEquals("java.util.Date should convert to same epoch sql.Date",
                new Date(0L), sqlFromUtil);

        // java.time.LocalDate conversion
        LocalDate localDate = LocalDate.of(2021, 5, 20);
        Date sqlFromLocal = Converter.convertToSqlDate(localDate);
        assertEquals("LocalDate should convert to matching sql.Date",
                Date.valueOf(localDate), sqlFromLocal);

        // java.time.LocalDateTime conversion (time part ignored)
        LocalDateTime localDateTime = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
        Date sqlFromLdt = Converter.convertToSqlDate(localDateTime);
        // Compare the underlying epoch milliseconds to avoid time‑component mismatches
        assertEquals("LocalDateTime should be truncated to date part",
                Date.valueOf(localDate).getTime(),
                sqlFromLdt.getTime());

        // String conversion (ISO-8601 date)
        String dateString = "2022-12-31";
        Date sqlFromString = Converter.convertToSqlDate(dateString);
        assertEquals("String in ISO format should convert to sql.Date",
                Date.valueOf(LocalDate.parse(dateString)), sqlFromString);

        // Unsupported type should result in an exception
        try {
            Converter.convertToSqlDate(12345);
            fail("Conversion of unsupported type should throw an exception");
        } catch (Exception ignored) {
            // Expected – any exception type is acceptable for this test
        }
    }
}
