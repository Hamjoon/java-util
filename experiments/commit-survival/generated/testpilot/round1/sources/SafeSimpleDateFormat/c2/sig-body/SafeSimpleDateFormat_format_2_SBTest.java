package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.text.FieldPosition;
import java.text.DateFormat;

/**
 * Tests the {@code SafeSimpleDateFormat#format(Date, StringBuffer, FieldPosition)} method.
 */
public class SafeSimpleDateFormat_format_2_SBTest {

    @Test
    public void testFormat() {
        // Arrange: a known epoch date and a simple numeric pattern
        Date epoch = new Date(0L); // 1970-01-01 00:00:00 GMT
        String pattern = "yyyy-MM-dd HH:mm:ss";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);

        // Use a non‑empty StringBuffer to verify proper appending
        StringBuffer buffer = new StringBuffer("START-");
        // Request the position of the YEAR field
        FieldPosition fp = new FieldPosition(DateFormat.YEAR_FIELD);

        // Act: format the date into the buffer
        StringBuffer result = sdf.format(epoch, buffer, fp);

        // Assert: the returned buffer is the same instance we passed in
        assertSame("Returned StringBuffer should be the same instance", buffer, result);

        // Expected formatted string (the pattern is locale‑independent for numeric fields)
        String expected = "START-1970-01-01 00:00:00";

        // Verify the buffer now contains the expected text
        assertEquals("Formatted output does not match expected", expected, result.toString());

        // The YEAR field occupies characters 6‑10 in the formatted part ("1970")
        // Since we prefixed "START-", the year begins at index 6 (0‑based) and ends at 10
        int expectedBegin = "START-".length();          // 6
        int expectedEnd   = expectedBegin + 4;          // 10

        assertEquals("FieldPosition begin index is incorrect", expectedBegin, fp.getBeginIndex());
        assertEquals("FieldPosition end index is incorrect",   expectedEnd,   fp.getEndIndex());
    }
}
