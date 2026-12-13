package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

public class SafeSimpleDateFormat_getDateFormat_1_SBTest {

    @Test
    public void testGetDateFormat() {
        // Same pattern should yield the same SimpleDateFormat instance (cached)
        String pattern = "yyyy-MM-dd";
        SimpleDateFormat sdf1 = SafeSimpleDateFormat.getDateFormat(pattern);
        SimpleDateFormat sdf2 = SafeSimpleDateFormat.getDateFormat(pattern);
        assertSame("Calling getDateFormat with the same pattern must return the same instance",
                sdf1, sdf2);

        // Different pattern must produce a different instance
        SimpleDateFormat sdfOther = SafeSimpleDateFormat.getDateFormat("MM/dd/yyyy");
        assertNotSame("Different patterns must not share the same SimpleDateFormat instance",
                sdf1, sdfOther);

        // Verify that the formatter really uses the supplied pattern
        assertEquals("Formatter must retain the supplied pattern", pattern, sdf1.toPattern());

        // Verify formatting works as expected
        Calendar cal = new GregorianCalendar(2020, Calendar.JANUARY, 15);
        Date date = cal.getTime();
        assertEquals("2020-01-15", sdf1.format(date));
    }
}
