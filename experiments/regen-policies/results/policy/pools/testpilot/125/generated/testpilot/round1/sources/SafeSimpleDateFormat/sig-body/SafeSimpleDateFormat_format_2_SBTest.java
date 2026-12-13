package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.text.FieldPosition;

public class SafeSimpleDateFormat_format_2_SBTest {

    @Test
    public void testFormat() {
        // Arrange: a known epoch date and a simple pattern
        Date epoch = new Date(0L); // 1970-01-01 00:00:00 GMT
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        StringBuffer buffer = new StringBuffer("prefix-");
        FieldPosition fp = new FieldPosition(0);

        // Act: format the date into the buffer
        StringBuffer result = sdf.format(epoch, buffer, fp);

        // Assert: the returned buffer is the same instance we passed in
        assertSame("The format method should return the same StringBuffer instance", buffer, result);

        // The buffer should now contain the prefix followed by the formatted date
        String expected = "prefix-1970-01-01";
        assertEquals("The formatted date should be appended to the existing buffer", expected, buffer.toString());

        // FieldPosition should have been updated – for a full‑date pattern the begin index is 0
        // (the start of the formatted field) and the end index equals the length of the formatted part.
        assertEquals("FieldPosition begin index should be at the start of the formatted field", 7, fp.getBeginIndex());
        assertEquals("FieldPosition end index should be after the formatted field", 17, fp.getEndIndex());
    }
}
