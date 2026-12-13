package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;

public class SafeSimpleDateFormat_setLenient_7_STest {

    @Test
    public void testSetLenient() {
        // Pattern that expects a strict year-month-day format
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");

        // 1. Verify that lenient = false rejects an invalid date (Feb 30 does not exist)
        sdf.setLenient(false);
        try {
            sdf.parse("2023-02-30");
            fail("Expected ParseException when lenient is false and date is invalid");
        } catch (ParseException e) {
            // Expected path
        }

        // 2. Verify that lenient = true accepts the same string and rolls over to a valid date
        sdf.setLenient(true);
        Date parsedDate = null;
        try {
            parsedDate = sdf.parse("2023-02-30");
        } catch (ParseException e) {
            fail("Did not expect ParseException when lenient is true");
        }

        // The rolled‑over date should be March 2, 2023 (Feb 30 → Mar 2)
        Calendar cal = Calendar.getInstance();
        cal.setTime(parsedDate);
        assertEquals(2023, cal.get(Calendar.YEAR));
        assertEquals(Calendar.MARCH, cal.get(Calendar.MONTH)); // months are zero‑based
        assertEquals(2, cal.get(Calendar.DAY_OF_MONTH));
    }
}
