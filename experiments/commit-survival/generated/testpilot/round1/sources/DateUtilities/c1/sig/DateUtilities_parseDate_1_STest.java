package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.TimeZone;

public class DateUtilities_parseDate_1_STest {

    @Test
    public void testParseDate() throws Exception {
        // ISO‑8601 UTC format that DateUtilities.parseDate is expected to handle
        String input = "2023-08-15T12:34:56Z";

        // Call the method under test
        Date actual = DateUtilities.parseDate(input);
        assertNotNull("parseDate should not return null for a valid ISO‑8601 string", actual);

        // Build the expected Date using the same format and UTC time zone
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        Date expected = sdf.parse(input);

        // Verify that the parsed date matches the expected instant
        assertEquals("Parsed date does not match the expected instant", expected, actual);
    }
}
