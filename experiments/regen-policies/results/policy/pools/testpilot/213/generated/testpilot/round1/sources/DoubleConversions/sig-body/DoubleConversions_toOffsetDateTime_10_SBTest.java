package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link DoubleConversions#toOffsetDateTime(Object, Converter)}.
 */
public class DoubleConversions_toOffsetDateTime_10_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a known instant and a converter whose options specify a non‑UTC zone.
        Instant instant = Instant.parse("2023-01-01T12:00:00Z");
        ZoneId testZone = ZoneId.of("America/New_York"); // UTC‑05:00 on 2023‑01‑01

        // Mock the Options object to return the test zone.
        Options mockOptions = Mockito.mock(Options.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(testZone);

        // Mock the Converter to return the mocked Options.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: invoke the method under test.
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(instant, mockConverter);

        // Expected OffsetDateTime is the instant shifted to the test zone.
        OffsetDateTime expected = instant.atZone(testZone).toOffsetDateTime();

        // Assert: the result matches the expected value.
        assertEquals("OffsetDateTime should be converted using the Converter's zone", expected, result);
    }
}
