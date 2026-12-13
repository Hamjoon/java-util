package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;

public class SafeSimpleDateFormat_setLenient_7_SBTest {

    @Test
    public void testSetLenient() throws Exception {
        // Create a SafeSimpleDateFormat with a known pattern.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");

        // -----------------------------------------------------------------
        // 1) Verify that when lenient is set to false, an invalid date causes
        //    a ParseException.
        // -----------------------------------------------------------------
        sdf.setLenient(false);
        try {
            sdf.parse("2021-02-30"); // February 30th does not exist.
            fail("Expected ParseException when lenient is false");
        } catch (ParseException expected) {
            // Expected path – the formatter is strict.
        }

        // -----------------------------------------------------------------
        // 2) Verify that when lenient is set to true, the same invalid date is
        //    parsed by rolling over to a valid date.
        // -----------------------------------------------------------------
        sdf.setLenient(true);
        Date parsed = sdf.parse("2021-02-30"); // Should roll to 2021-03-02.
        assertNotNull("Parsed date should not be null when lenient is true", parsed);

        Calendar cal = Calendar.getInstance();
        cal.setTime(parsed);
        assertEquals("Year should be 2021", 2021, cal.get(Calendar.YEAR));
        assertEquals("Month should roll to March (0‑based index)", Calendar.MARCH, cal.get(Calendar.MONTH));
        assertEquals("Day should roll to 2", 2, cal.get(Calendar.DAY_OF_MONTH));
    }
}
