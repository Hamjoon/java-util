package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.time.Instant;

/**
 * Unit test for {@link DateUtilities#parseDate(String)}.
 */
public class DateUtilities_parseDate_1_STest {

    @Test
    public void testParseDate() {
        // ISO‑8601 UTC format – the format that DateUtilities.parseDate is expected to handle.
        String isoDate = "2023-08-15T13:45:30Z";

        // Call the method under test.
        Date parsed = DateUtilities.parseDate(isoDate);

        // Verify that a non‑null Date is returned.
        assertNotNull("parseDate should not return null for a valid ISO‑8601 string", parsed);

        // Compute the expected epoch‑millis using java.time (which is known to be correct for ISO‑8601).
        long expectedMillis = Instant.parse(isoDate).toEpochMilli();

        // Verify that the parsed Date represents the same instant.
        assertEquals("Parsed date does not match expected instant", expectedMillis, parsed.getTime());
    }
}
