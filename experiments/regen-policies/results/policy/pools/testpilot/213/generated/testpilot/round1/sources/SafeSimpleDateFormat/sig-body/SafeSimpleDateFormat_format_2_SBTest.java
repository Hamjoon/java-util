package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;

import java.util.Date;
import java.text.FieldPosition;
import java.text.SimpleDateFormat;
import java.text.DateFormat;

import static org.junit.Assert.*;

public class SafeSimpleDateFormat_format_2_SBTest {

    @Test
    public void testFormat() {
        // Arrange: a known pattern and a fixed instant (epoch)
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(pattern);
        Date epoch = new Date(0L);                     // 1970-01-01 00:00:00.000 UTC
        StringBuffer buffer = new StringBuffer();
        FieldPosition fp = new FieldPosition(DateFormat.YEAR_FIELD);

        // Act: format using SafeSimpleDateFormat
        StringBuffer returned = safeSdf.format(epoch, buffer, fp);

        // Assert: the returned buffer is the same instance we passed in
        assertSame("format should return the supplied StringBuffer", buffer, returned);

        // Expected result using the JDK SimpleDateFormat (which SafeSimpleDateFormat delegates to)
        SimpleDateFormat jdkSdf = new SimpleDateFormat(pattern);
        String expected = jdkSdf.format(epoch);
        assertEquals("Formatted output should match SimpleDateFormat", expected, buffer.toString());

        // Verify that the FieldPosition was populated for the YEAR field
        int yearStart = expected.indexOf("1970");
        assertEquals("FieldPosition begin index should point to the start of the year", yearStart, fp.getBeginIndex());
        assertEquals("FieldPosition end index should point to the end of the year", yearStart + 4, fp.getEndIndex());
    }
}
