package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.LocalDateTime;

/**
 * Tests for {@link TimestampConversions#toLocalDateTime(Object, Converter)}.
 */
public class TimestampConversions_toLocalDateTime_4_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a known instant and a mock Converter that supplies a specific ZoneId
        long epochMilli = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Timestamp timestamp = new Timestamp(epochMilli);

        // Mock the Converter and its Options to return the desired ZoneId
        Converter mockConverter = Mockito.mock(Converter.class);
        Converter.Options mockOptions = Mockito.mock(Converter.Options.class);
        ZoneId zoneId = ZoneId.of("America/New_York");

        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(zoneId);

        // Expected result using the same conversion logic as the method under test
        LocalDateTime expected = timestamp.toInstant().atZone(zoneId).toLocalDateTime();

        // Act: invoke the method under test
        LocalDateTime actual = TimestampConversions.toLocalDateTime(timestamp, mockConverter);

        // Assert: the conversion result matches the expected LocalDateTime
        assertEquals("The converted LocalDateTime should match the expected value", expected, actual);
    }
}
