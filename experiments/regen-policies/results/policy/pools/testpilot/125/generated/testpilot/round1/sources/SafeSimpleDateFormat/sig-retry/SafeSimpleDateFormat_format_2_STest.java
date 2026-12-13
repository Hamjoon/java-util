package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.util.TimeZone;
import java.text.FieldPosition;
import java.text.DateFormat;

/**
 * Tests the {@code format(Date, StringBuffer, FieldPosition)} method of {@link SafeSimpleDateFormat}.
 */
public class SafeSimpleDateFormat_format_2_STest {

    @Test
    public void testFormat() {
        // Preserve the original default time‑zone so we can restore it after the test.
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            // Use UTC to make the expected output deterministic.
            TimeZone utc = TimeZone.getTimeZone("UTC");
            TimeZone.setDefault(utc);

            // Create a SafeSimpleDateFormat with a known pattern.
            // SafeSimpleDateFormat only provides a constructor that accepts the pattern string.
            SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            // The epoch (1970‑01‑01 00:00:00 UTC) is a convenient, well‑known instant.
            Date epoch = new Date(0L);

            StringBuffer buffer = new StringBuffer();
            FieldPosition fp = new FieldPosition(DateFormat.YEAR_FIELD); // we are interested in the year field

            // Call the method under test.
            StringBuffer returned = sdf.format(epoch, buffer, fp);

            // Verify that the returned buffer is the same instance we passed in.
            assertSame("The format method should return the same StringBuffer instance it receives",
                       buffer, returned);

            // Verify the formatted string.
            assertEquals("1970-01-01 00:00:00", buffer.toString());

            // Verify that the FieldPosition was updated to point to the year field (1970).
            // The year occupies the first four characters of the formatted string.
            assertEquals("FieldPosition begin index should point to the start of the year",
                         0, fp.getBeginIndex());
            assertEquals("FieldPosition end index should point to the end of the year",
                         4, fp.getEndIndex());

        } finally {
            // Restore the original default time‑zone to avoid side effects on other tests.
            TimeZone.setDefault(originalTZ);
        }
    }
}
