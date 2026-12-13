package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Calendar;
import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toCalendar(Object, Converter)}.
 */
public class TimestampConversions_toCalendar_7_STest {

    @Test
    public void testToCalendar() {
        // Arrange – a mock Converter that should never be invoked for the supported types
        Converter mockConverter = Mockito.mock(Converter.class);

        // ---- 1. Convert a java.sql.Timestamp ---------------------------------------
        Timestamp now = new Timestamp(System.currentTimeMillis());
        Calendar calFromTimestamp = TimestampConversions.toCalendar(now, mockConverter);
        assertNotNull("Calendar should not be null when converting a Timestamp", calFromTimestamp);
        assertEquals("Calendar time should match the Timestamp time",
                now.getTime(), calFromTimestamp.getTimeInMillis());

        // ---- 2. Convert a Long representing epoch milliseconds -----------------
        long epochMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Calendar calFromLong = TimestampConversions.toCalendar(epochMillis, mockConverter);
        assertNotNull("Calendar should not be null when converting a Long", calFromLong);
        assertEquals("Calendar time should match the supplied epoch milliseconds",
                epochMillis, calFromLong.getTimeInMillis());

        // Verify that the mock Converter was never used – the method should handle
        // Timestamp and Long directly without delegating to the Converter.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
