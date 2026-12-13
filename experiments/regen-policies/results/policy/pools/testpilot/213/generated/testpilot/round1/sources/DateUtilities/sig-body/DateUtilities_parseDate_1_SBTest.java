package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.util.Date;

public class DateUtilities_parseDate_1_SBTest {

    @Test
    public void testParseDate() {
        // Test a valid ISO‑8601 date‑time string with an offset.
        String iso = "2023-03-01T10:15:30+02:00";
        Date expected = Date.from(ZonedDateTime.parse(iso).toInstant());
        Date actual = DateUtilities.parseDate(iso);
        assertEquals("Parsed date should match the expected instant", expected, actual);

        // Test that an empty string returns null.
        assertNull("Empty string should return null", DateUtilities.parseDate(""));

        // Test that a null argument returns null (StringUtilities.isEmpty treats null as empty).
        assertNull("Null input should return null", DateUtilities.parseDate(null));
    }
}
