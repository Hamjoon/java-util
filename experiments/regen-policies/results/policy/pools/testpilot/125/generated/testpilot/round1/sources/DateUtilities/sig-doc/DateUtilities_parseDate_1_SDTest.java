package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link DateUtilities#parseDate(String)}.
 */
public class DateUtilities_parseDate_1_SDTest {

    @Test
    public void testParseDate() {
        // 1. Normal ISO‑8601 UTC string – should be parsed to the exact instant.
        String isoUtc = "2023-08-15T12:34:56Z";
        Date expectedUtc = Date.from(Instant.parse(isoUtc));
        Date actualUtc = DateUtilities.parseDate(isoUtc);
        assertNotNull("Parsing a valid ISO‑8601 UTC string should not return null", actualUtc);
        assertEquals("Parsed UTC date does not match expected instant", expectedUtc, actualUtc);

        // 2. Null input – API contract says null should be returned.
        assertNull("Parsing a null string should return null", DateUtilities.parseDate(null));

        // 3. Empty string – API contract says empty string should return null.
        assertNull("Parsing an empty string should return null", DateUtilities.parseDate(""));
    }
}
