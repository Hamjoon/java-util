package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests the {@code setLenient(boolean)} method of {@link SafeSimpleDateFormat}.
 * The test verifies that the leniency flag is correctly propagated to the underlying
 * {@link java.text.SimpleDateFormat} instance.
 */
public class SafeSimpleDateFormat_setLenient_7_SBTest {

    @Test
    public void testSetLenient() throws Exception {
        // Arrange: a format that will reject an impossible date when lenient is false.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");

        // Act & Assert 1: with lenient = false parsing an invalid date must fail.
        sdf.setLenient(false);
        try {
            sdf.parse("2023-02-30"); // February 30th does not exist.
            fail("Expected ParseException when lenient is false");
        } catch (ParseException expected) {
            // expected path
        }

        // Act & Assert 2: with lenient = true the same string should be parsed
        // (SimpleDateFormat rolls the date forward, e.g., 2023‑02‑30 → 2023‑03‑02).
        sdf.setLenient(true);
        Date parsed = sdf.parse("2023-02-30");
        assertNotNull("Date should be parsed when lenient is true", parsed);

        // Verify that the rolled‑over date is what SimpleDateFormat would produce.
        Calendar cal = Calendar.getInstance();
        cal.setTime(parsed);
        assertEquals("Year should be 2023", 2023, cal.get(Calendar.YEAR));
        assertEquals("Month should be March (2, zero‑based)", Calendar.MARCH, cal.get(Calendar.MONTH));
        assertEquals("Day should be 2", 2, cal.get(Calendar.DAY_OF_MONTH));
    }
}
