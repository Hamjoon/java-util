package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests the {@code setLenient(boolean)} method of {@link SafeSimpleDateFormat}.
 * The test verifies that the leniency flag influences parsing of an invalid date.
 */
public class SafeSimpleDateFormat_setLenient_7_STest {

    @Test
    public void testSetLenient() throws Exception {
        // Arrange: a format that expects a strict year‑month‑day pattern.
        SafeSimpleDateFormat fmt = new SafeSimpleDateFormat("yyyy-MM-dd");

        // The date string is syntactically correct but semantically invalid (Feb 30).
        String invalidDate = "2023-02-30";

        // Act & Assert 1: with lenient = false parsing must fail with ParseException.
        fmt.setLenient(false);
        try {
            fmt.parse(invalidDate);
            fail("Expected ParseException when lenient is false");
        } catch (ParseException expected) {
            // expected path – nothing to do
        }

        // Act & Assert 2: with lenient = true parsing must succeed and roll over to a valid date.
        fmt.setLenient(true);
        Date parsed = fmt.parse(invalidDate);
        assertNotNull("Parsed date should not be null when lenient is true", parsed);

        // Verify that the rolled‑over date is March 2, 2023 (Feb 30 → Mar 2).
        Calendar cal = Calendar.getInstance();
        cal.setTime(parsed);
        assertEquals("Year should be 2023", 2023, cal.get(Calendar.YEAR));
        // Calendar months are zero‑based: March = 2
        assertEquals("Month should be March (2)", Calendar.MARCH, cal.get(Calendar.MONTH));
        // Day should be 2 (30 Feb rolls to 2 Mar)
        assertEquals("Day of month should be 2", 2, cal.get(Calendar.DAY_OF_MONTH));
    }
}
