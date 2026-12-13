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
        // Arrange: a known pattern and a known epoch date
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date epoch = new Date(0L); // 1970-01-01 00:00:00 GMT

        // Use a StringBuffer with existing content to verify appending behavior
        StringBuffer buffer = new StringBuffer("prefix-");
        // Track the YEAR field position
        FieldPosition fp = new FieldPosition(DateFormat.YEAR_FIELD);

        // Act: format the date into the buffer
        StringBuffer returned = sdf.format(epoch, buffer, fp);

        // Assert: the returned buffer is the same instance
        assertSame("The returned StringBuffer should be the same instance passed in", buffer, returned);

        // Assert: the buffer now contains the prefix followed by the formatted date
        String expected = "prefix-1970-01-01 00:00:00";
        assertEquals("The buffer should contain the correctly formatted date appended to the prefix",
                     expected, buffer.toString());

        // Assert: the FieldPosition for YEAR is correctly set (starts right after the prefix)
        int prefixLength = "prefix-".length();
        assertEquals("Begin index of YEAR field should be right after the prefix",
                     prefixLength, fp.getBeginIndex());
        assertEquals("End index of YEAR field should be begin index + 4 (year length)",
                     prefixLength + 4, fp.getEndIndex());
    }
}
