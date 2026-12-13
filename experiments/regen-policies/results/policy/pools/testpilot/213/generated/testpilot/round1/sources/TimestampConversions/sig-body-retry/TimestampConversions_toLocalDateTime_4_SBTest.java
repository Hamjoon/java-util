package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link TimestampConversions#toLocalDateTime(Object, Converter)}.
 */
public class TimestampConversions_toLocalDateTime_4_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a known instant and a converter that supplies UTC as the target zone
        Instant instant = Instant.parse("2023-01-02T15:30:45Z");
        Timestamp timestamp = Timestamp.from(instant);

        // Create a mock Options that returns the desired ZoneId (real object, not a mock)
        Options options = Mockito.mock(Options.class);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Mock the Converter to return the above Options
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Expected LocalDateTime when the timestamp is interpreted in UTC
        LocalDateTime expected = LocalDateTime.of(2023, 1, 2, 15, 30, 45);

        // Act
        LocalDateTime actual = TimestampConversions.toLocalDateTime(timestamp, converter);

        // Assert
        assertEquals("The converted LocalDateTime should match the expected value in UTC",
                     expected, actual);
    }
}
