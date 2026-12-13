package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.util.Calendar;

/**
 * Tests for {@link DateUtilities#parseDate(String)}.
 */
public class DateUtilities_parseDate_1_SDUTest {

    @Test
    public void testParseDate() {
        // Test MM-DD-YYYY format
        Date d1 = DateUtilities.parseDate("12-31-2023");
        assertNotNull("Parsing '12-31-2023' should not return null", d1);
        Calendar cal = Calendar.getInstance();
        cal.setTime(d1);
        assertEquals("Year should be 2023", 2023, cal.get(Calendar.YEAR));
        assertEquals("Month should be December", Calendar.DECEMBER, cal.get(Calendar.MONTH));
        assertEquals("Day should be 31", 31, cal.get(Calendar.DAY_OF_MONTH));

        // Test textual month format with ordinal suffix
        Date d2 = DateUtilities.parseDate("January 6th, 2024");
        assertNotNull("Parsing 'January 6th, 2024' should not return null", d2);
        cal.setTime(d2);
        assertEquals("Year should be 2024", 2024, cal.get(Calendar.YEAR));
        assertEquals("Month should be January", Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals("Day should be 6", 6, cal.get(Calendar.DAY_OF_MONTH));

        // Test null and empty input handling
        assertNull("Parsing null should return null", DateUtilities.parseDate(null));
        assertNull("Parsing empty string should return null", DateUtilities.parseDate(""));
    }
}
