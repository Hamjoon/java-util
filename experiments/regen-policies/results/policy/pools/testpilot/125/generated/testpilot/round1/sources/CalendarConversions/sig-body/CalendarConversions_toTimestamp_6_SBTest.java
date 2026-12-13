package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.sql.Timestamp;

public class CalendarConversions_toTimestamp_6_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: create a Calendar set to a known instant
        Calendar cal = new GregorianCalendar();
        cal.setTimeInMillis(1_640_995_200_000L); // 2022-01-01T00:00:00Z

        // Act: invoke the method under test (converter argument is unused, pass null)
        Timestamp ts = CalendarConversions.toTimestamp(cal, null);

        // Assert: the returned Timestamp should represent the same instant as the Calendar
        assertNotNull("Timestamp should not be null", ts);
        assertEquals("Timestamp milliseconds should match Calendar milliseconds",
                     cal.getTimeInMillis(), ts.getTime());
        // Additionally, verify the concrete type
        assertTrue("Result should be a java.sql.Timestamp", ts instanceof Timestamp);
    }
}
