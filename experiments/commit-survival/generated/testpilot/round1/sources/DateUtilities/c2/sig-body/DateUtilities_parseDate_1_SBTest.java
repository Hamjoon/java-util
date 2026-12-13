package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.time.OffsetDateTime;
import java.time.Instant;

public class DateUtilities_parseDate_1_SBTest {

    @Test
    public void testParseDate() {
        // Test normal ISO‑8601 string with explicit offset
        String isoWithOffset = "2023-03-10T15:30:00+02:00";
        Instant expectedInstant = OffsetDateTime.parse(isoWithOffset).toInstant();
        Date expectedDate = Date.from(expectedInstant);

        Date actualDate = DateUtilities.parseDate(isoWithOffset);
        assertNotNull("Parsed date should not be null for a valid ISO string", actualDate);
        assertEquals("Parsed date does not match expected instant", expectedDate, actualDate);

        // Test empty string handling – should return null
        assertNull("Empty string should result in null", DateUtilities.parseDate(""));
        // Test null handling – should also return null
        assertNull("Null input should result in null", DateUtilities.parseDate(null));
    }
}
