package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link DateUtilities#parseDate(String)}.
 */
public class DateUtilities_parseDate_1_STest {

    @Test
    public void testParseDate() throws ParseException {
        // ISO‑8601 format with UTC designator
        String isoDate = "2020-01-02T03:04:05Z";

        // Build the expected Date using the same pattern and UTC timezone
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssX");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        Date expected = sdf.parse(isoDate);

        // Call the method under test
        Date actual = DateUtilities.parseDate(isoDate);

        // Verify that the parsed date matches the expected value
        assertEquals("Parsed date should match the expected UTC date", expected, actual);
    }
}
