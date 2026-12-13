package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SafeSimpleDateFormat_getDateFormat_1_STest {

    @Test
    public void testGetDateFormat() {
        // Obtain a formatter for a known pattern
        SimpleDateFormat sdf1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertNotNull("Formatter should not be null", sdf1);

        // Verify that it formats a known date correctly
        Date epoch = new Date(0L); // 1970‑01‑01 00:00:00 UTC
        assertEquals("1970-01-01", sdf1.format(epoch));

        // Request the same pattern again – the implementation caches per thread,
        // so the same instance should be returned.
        SimpleDateFormat sdf2 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertSame("Same pattern should return the cached instance", sdf1, sdf2);

        // A different pattern must yield a different instance and format correctly
        SimpleDateFormat sdf3 = SafeSimpleDateFormat.getDateFormat("dd/MM/yyyy");
        assertNotSame("Different pattern should not share the same instance", sdf1, sdf3);
        assertEquals("01/01/1970", sdf3.format(epoch));

        // An illegal pattern should cause an IllegalArgumentException
        try {
            SafeSimpleDateFormat.getDateFormat("invalid pattern %$");
            fail("Expected IllegalArgumentException for an invalid date pattern");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
