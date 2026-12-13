package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.ParseException;
import java.util.Date;

/**
 * Tests the {@link SafeSimpleDateFormat#setLenient(boolean)} method.
 */
public class SafeSimpleDateFormat_setLenient_7_STest {

    @Test
    public void testSetLenient() {
        // Create a formatter with a simple year‑month‑day pattern.
        SafeSimpleDateFormat fmt = new SafeSimpleDateFormat("yyyy-MM-dd");

        // 1. When lenient is false, parsing an impossible date must fail.
        fmt.setLenient(false);
        try {
            fmt.parse("2023-02-30"); // February 30th does not exist.
            fail("Expected ParseException when lenient is false");
        } catch (ParseException expected) {
            // Expected outcome – the formatter is strict.
        }

        // 2. When lenient is true, the same input should be accepted and rolled over.
        fmt.setLenient(true);
        Date parsed = null;
        try {
            parsed = fmt.parse("2023-02-30");
        } catch (ParseException e) {
            fail("Did not expect ParseException when lenient is true");
        }
        assertNotNull("Parsed date should not be null when lenient is true", parsed);

        // Optional sanity check: the rolled‑over date should be 2023‑03‑02.
        // (February has 28 days in 2023, so 30‑28 = 2 → March 2nd.)
        SafeSimpleDateFormat checkFmt = new SafeSimpleDateFormat("yyyy-MM-dd");
        checkFmt.setLenient(false);
        try {
            String reformatted = checkFmt.format(parsed);
            assertEquals("2023-03-02", reformatted);
        } catch (Exception e) {
            fail("Unexpected exception during verification of rolled‑over date");
        }
    }
}
