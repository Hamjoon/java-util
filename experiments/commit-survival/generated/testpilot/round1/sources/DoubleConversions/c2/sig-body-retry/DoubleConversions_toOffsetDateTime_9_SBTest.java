package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link DoubleConversions#toOffsetDateTime(Object, Converter)}.
 */
public class DoubleConversions_toOffsetDateTime_9_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a known instant and a mock Converter that supplies a specific ZoneId
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZoneId zoneId = ZoneId.of("America/New_York");

        // Mock the Converter with deep stubs so we can stub getOptions().getZoneId()
        Converter mockConverter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(mockConverter.getOptions().getZoneId()).thenReturn(zoneId);

        // Act: invoke the method under test
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(instant, mockConverter);

        // Assert: the result should be the instant converted to the supplied zone as an OffsetDateTime
        OffsetDateTime expected = instant.atZone(zoneId).toOffsetDateTime();
        assertEquals("OffsetDateTime should be correctly converted using the Converter's ZoneId",
                     expected, result);
    }
}
