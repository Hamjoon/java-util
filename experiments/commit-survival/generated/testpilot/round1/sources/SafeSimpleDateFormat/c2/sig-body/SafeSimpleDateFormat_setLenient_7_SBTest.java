package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.ParseException;
import java.util.Date;

/**
 * Tests the {@code setLenient(boolean)} method of {@link SafeSimpleDateFormat}.
 * The test verifies that the leniency flag is correctly propagated to the underlying
 * {@link java.text.SimpleDateFormat} instance.
 */
public class SafeSimpleDateFormat_setLenient_7_SBTest {

    @Test
    public void testSetLenient() throws Exception {
        // Arrange: a format that will reject an impossible date when lenient is false
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");

        // Act & Assert: lenient = true should allow parsing of an out‑of‑range date
        sdf.setLenient(true);
        Date lenientDate = sdf.parse("2023-02-30"); // February 30 rolls over to March 2
        assertNotNull("Date should be parsed when lenient is true", lenientDate);

        // Act & Assert: lenient = false should reject the same out‑of‑range date
        sdf.setLenient(false);
        try {
            sdf.parse("2023-02-30");
            fail("ParseException expected when lenient is false for an invalid date");
        } catch (ParseException expected) {
            // Expected exception – test passes
            assertEquals("Unparseable date: \"2023-02-30\"", expected.getMessage());
        }
    }
}
