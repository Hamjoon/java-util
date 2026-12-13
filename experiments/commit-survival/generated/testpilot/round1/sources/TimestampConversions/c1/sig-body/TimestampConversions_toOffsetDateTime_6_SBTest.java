package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Tests for {@link TimestampConversions#toOffsetDateTime(Object, Converter)}.
 */
public class TimestampConversions_toOffsetDateTime_6_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a known instant and a mock Converter that supplies a specific ZoneId
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        Timestamp timestamp = new Timestamp(instant.toEpochMilli());

        // Mock the Converter and its options
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        ZoneId zoneId = ZoneId.of("+02:00");               // UTC+2
        Mockito.when(mockOptions.getZoneId()).thenReturn(zoneId);

        // Act: invoke the method under test
        OffsetDateTime result = TimestampConversions.toOffsetDateTime(timestamp, mockConverter);

        // Assert: the result should have the same instant and the offset derived from the supplied ZoneId
        OffsetDateTime expected = OffsetDateTime.ofInstant(instant, zoneId);
        assertEquals("OffsetDateTime should match expected value", expected, result);
        assertEquals("Offset should be +02:00", ZoneOffset.ofHours(2), result.getOffset());
        assertEquals("Instant should be unchanged", instant, result.toInstant());
    }
}
