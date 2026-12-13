package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

public class StringConversions_toYear_47_STest {

    @Test
    public void testToYear() {
        // null input should throw an IllegalArgumentException (the method does not accept null values)
        try {
            StringConversions.toYear(null, null);
            fail("Expected IllegalArgumentException for null input");
        } catch (IllegalArgumentException e) {
            // Expected path – the method correctly rejects a null value
        }

        // Passing a Year instance should return the same instance
        Year year2022 = Year.of(2022);
        assertSame(year2022, StringConversions.toYear(year2022, null));

        // String conversion
        assertEquals(Year.of(1999), StringConversions.toYear("1999", null));

        // Integer conversion
        assertEquals(Year.of(2021), StringConversions.toYear(Integer.valueOf(2021), null));

        // java.util.Date conversion
        Calendar cal = new GregorianCalendar(2015, Calendar.JUNE, 1);
        Date date = cal.getTime();
        assertEquals(Year.of(2015), StringConversions.toYear(date, null));

        // Invalid string should cause an exception (DateTimeParseException or IllegalArgumentException)
        try {
            StringConversions.toYear("invalid-year", null);
            fail("Expected an exception for an invalid year string");
        } catch (Exception e) {
            // Expected path – any exception indicates the method correctly rejected the input
        }
    }
}
