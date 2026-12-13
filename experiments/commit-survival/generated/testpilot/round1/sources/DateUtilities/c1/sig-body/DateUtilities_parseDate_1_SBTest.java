package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link DateUtilities#parseDate(String)}.
 */
public class DateUtilities_parseDate_1_SBTest {

    @Test
    public void testParseDate() {
        // ISO‑8601 UTC instant – the format that DateUtilities is expected to handle.
        String isoDate = "2022-12-31T23:59:59Z";

        // Call the method under test.
        Date parsed = DateUtilities.parseDate(isoDate);

        // Verify that a non‑null Date is returned.
        assertNotNull("parseDate should not return null for a valid ISO string", parsed);

        // Build the expected Date from the same ISO string using the JDK.
        Instant expectedInstant = Instant.parse(isoDate);
        Date expectedDate = Date.from(expectedInstant);

        // Compare the two Dates for equality.
        assertEquals("Parsed Date does not match expected value", expectedDate, parsed);
    }
}
