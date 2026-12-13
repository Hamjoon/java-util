package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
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

        // Use a deep‑stubbed Converter so we can stub getOptions().getZoneId()
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Expected LocalDateTime when the timestamp is interpreted in UTC
        LocalDateTime expected = LocalDateTime.of(2023, 1, 2, 15, 30, 45);

        // Act
        LocalDateTime actual = TimestampConversions.toLocalDateTime(timestamp, converter);

        // Assert
        assertEquals("The converted LocalDateTime should match the expected value in UTC", expected, actual);
    }
}
