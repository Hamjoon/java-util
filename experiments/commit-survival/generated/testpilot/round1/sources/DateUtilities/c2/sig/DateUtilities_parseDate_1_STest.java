package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class DateUtilities_parseDate_1_STest {

    @Test
    public void testParseDate() {
        // 1. ISO‑8601 format with UTC 'Z' designator
        String iso = "2023-07-15T12:34:56.789Z";
        Date isoDate = DateUtilities.parseDate(iso);
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.clear();
        utcCal.set(2023, Calendar.JULY, 15, 12, 34, 56);
        utcCal.set(Calendar.MILLISECOND, 789);
        assertNotNull("ISO‑8601 string should be parsed", isoDate);
        assertEquals("Parsed milliseconds should match expected UTC time",
                     utcCal.getTimeInMillis(), isoDate.getTime());

        // 2. Numeric epoch‑millisecond string
        long epochMillis = 1723456789012L;
        Date epochDate = DateUtilities.parseDate(Long.toString(epochMillis));
        assertNotNull("Numeric epoch string should be parsed", epochDate);
        assertEquals("Epoch milliseconds should be parsed unchanged",
                     epochMillis, epochDate.getTime());

        // 3. Null input should safely return null
        assertNull("Null input must return null", DateUtilities.parseDate(null));
    }
}
