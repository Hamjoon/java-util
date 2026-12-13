package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.text.FieldPosition;
import java.text.DateFormat;

public class SafeSimpleDateFormat_format_2_STest {

    @Test
    public void testFormat() {
        // Arrange: a known pattern and a known instant (epoch)
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date epoch = new Date(0L); // 1970-01-01 00:00:00 GMT

        // Use a StringBuffer with existing content to verify that the method appends correctly
        StringBuffer buffer = new StringBuffer("prefix-");
        // Request the position of the YEAR field
        FieldPosition fp = new FieldPosition(DateFormat.YEAR_FIELD);

        // Act
        StringBuffer result = sdf.format(epoch, buffer, fp);

        // Assert: the returned buffer is the same instance we passed in
        assertSame("format should return the same StringBuffer instance", buffer, result);

        // Assert: the buffer now contains the expected formatted date after the prefix
        String expected = "prefix-1970-01-01 00:00:00";
        assertEquals("buffer content after formatting", expected, buffer.toString());

        // Assert: the FieldPosition reflects the location of the YEAR field within the buffer
        int yearStart = "prefix-".length(); // 7 characters
        int yearEnd = yearStart + 4;        // "1970" is 4 characters
        assertEquals("field position begin index should point to start of year", yearStart, fp.getBeginIndex());
        assertEquals("field position end index should point to end of year", yearEnd, fp.getEndIndex());
    }
}
