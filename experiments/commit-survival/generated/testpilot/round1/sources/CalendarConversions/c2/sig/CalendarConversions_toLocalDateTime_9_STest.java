package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.TimeZone;

public class CalendarConversions_toLocalDateTime_9_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a known instant in UTC
        long epochMilli = 1_609_459_200_123L; // 2021‑01‑01T00:00:00.123Z
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(epochMilli);

        // A mock Converter – it must not be invoked for Calendar inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        LocalDateTime actual = CalendarConversions.toLocalDateTime(calendar, mockConverter);

        // Assert – conversion should match the system default zone handling of the same instant
        LocalDateTime expected = Instant.ofEpochMilli(epochMilli)
                                         .atZone(ZoneId.systemDefault())
                                         .toLocalDateTime();
        assertEquals("Converted LocalDateTime does not match expected value", expected, actual);

        // Verify that the Converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
