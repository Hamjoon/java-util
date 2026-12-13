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
        // Arrange: a deterministic formatter (UTC) and a known instant (epoch)
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));

        Date epoch = new Date(0L);                     // 1970-01-01 00:00:00 UTC
        StringBuffer buffer = new StringBuffer();
        FieldPosition fp = new FieldPosition(DateFormat.DATE_FIELD); // date field (year‑month‑day)

        // Act: format the date into the buffer
        StringBuffer result = sdf.format(epoch, buffer, fp);

        // Assert: the returned buffer is the same instance we passed in
        assertSame("Returned StringBuffer should be the same instance supplied", buffer, result);

        // Assert: the formatted string matches the expected pattern
        assertEquals("1970-01-01 00:00:00", buffer.toString());

        // Assert: the FieldPosition for the DATE_FIELD spans the date part (first 10 characters)
        assertEquals("FieldPosition begin index should be 0 for DATE_FIELD", 0, fp.getBeginIndex());
        assertEquals("FieldPosition end index should be 10 for DATE_FIELD", 10, fp.getEndIndex());
    }
}
