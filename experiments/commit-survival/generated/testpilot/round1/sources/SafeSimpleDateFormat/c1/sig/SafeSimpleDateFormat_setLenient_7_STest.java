package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;

public class SafeSimpleDateFormat_setLenient_7_STest {

    @Test
    public void testSetLenient() throws Exception {
        // Create a SafeSimpleDateFormat with a strict pattern.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");

        // 1. Lenient = false  → parsing an impossible date must fail.
        sdf.setLenient(false);
        try {
            sdf.parse("2023-02-30"); // February 30th does not exist.
            fail("Expected ParseException when lenient is false");
        } catch (ParseException expected) {
            // Expected exception – nothing to do.
        }

        // 2. Lenient = true  → the same string should be parsed by rolling over.
        sdf.setLenient(true);
        Date parsed = sdf.parse("2023-02-30");
        assertNotNull("Date should be parsed when lenient is true", parsed);

        // Verify that the date rolled over to March 2nd (2023-03-02).
        Calendar cal = Calendar.getInstance();
        cal.setTime(parsed);
        assertEquals("Month should roll over to March (3)", 3, cal.get(Calendar.MONTH) + 1);
        assertEquals("Day should roll over to 2", 2, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals("Year should remain 2023", 2023, cal.get(Calendar.YEAR));
    }
}
