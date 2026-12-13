package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toTimestamp_6_STest {

    @Test
    public void testToTimestamp() {
        // Arrange: create a Calendar set to a known instant (UTC to avoid timezone side‑effects)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.JANUARY, 1, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long expectedMillis = cal.getTimeInMillis();

        // Mock a Converter – CalendarConversions should not delegate to it for Calendar inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Calendar to a Timestamp
        Timestamp ts = CalendarConversions.toTimestamp(cal, mockConverter);

        // Assert: the result is a non‑null Timestamp with the same epoch milliseconds
        assertNotNull("Timestamp should not be null", ts);
        assertEquals("Timestamp milliseconds should match Calendar", expectedMillis, ts.getTime());

        // Verify that the mock Converter was never used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
