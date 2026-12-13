package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toZonedDateTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toZonedDateTime_10_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – create a known OffsetDateTime instance
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.UTC);           // offset

        // Mock the Converter and its Options to supply a specific ZoneId
        Converter mockConverter = Mockito.mock(Converter.class);
        // In newer versions the options class is named ConverterOptions
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        ZoneId targetZone = ZoneId.of("America/New_York");

        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(targetZone);

        // Act – invoke the conversion method
        ZonedDateTime result = OffsetDateTimeConversions.toZonedDateTime(offsetDateTime, mockConverter);

        // Expected ZonedDateTime: same instant, but expressed in the target zone
        ZonedDateTime expected = offsetDateTime.toInstant().atZone(targetZone);

        // Assert – the conversion yields the expected ZonedDateTime
        assertEquals("Converted ZonedDateTime should match expected value", expected, result);

        // Additional sanity checks
        assertEquals("ZoneId should be the one supplied by the converter", targetZone, result.getZone());
        assertEquals("Instant should be unchanged after conversion", offsetDateTime.toInstant(), result.toInstant());

        // Verify interactions with mocks
        Mockito.verify(mockConverter).getOptions();
        Mockito.verify(mockOptions).getZoneId();
    }
}
