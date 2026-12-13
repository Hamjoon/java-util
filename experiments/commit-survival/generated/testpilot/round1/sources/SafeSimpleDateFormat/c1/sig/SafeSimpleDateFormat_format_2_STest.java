package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.util.TimeZone;
import java.text.FieldPosition;

public class SafeSimpleDateFormat_format_2_STest {

    @Test
    public void testFormat() {
        // Arrange: create a thread‑safe formatter with a known pattern and UTC timezone
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));

        // Use the epoch start (1970‑01‑01 00:00:00 UTC) as a deterministic date
        Date epoch = new Date(0L);
        StringBuffer buffer = new StringBuffer();
        FieldPosition fp = new FieldPosition(0);

        // Act: format the date into the supplied StringBuffer
        StringBuffer returned = sdf.format(epoch, buffer, fp);

        // Assert: the returned buffer is the same instance we passed in
        assertSame("Returned StringBuffer should be the same instance as the one supplied",
                   buffer, returned);

        // Assert: the content of the buffer matches the expected formatted string
        assertEquals("1970-01-01 00:00:00", buffer.toString());

        // (Optional) Verify that the FieldPosition was not altered in an unexpected way
        // For this pattern, the first field (year) starts at index 0 and has length 4
        assertEquals(0, fp.getBeginIndex());
        assertEquals(4, fp.getEndIndex());
    }
}
