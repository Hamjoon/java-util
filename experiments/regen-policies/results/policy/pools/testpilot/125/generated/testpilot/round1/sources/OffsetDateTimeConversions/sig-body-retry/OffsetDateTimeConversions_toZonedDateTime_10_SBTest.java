package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests the {@code OffsetDateTimeConversions.toZonedDateTime(Object, Converter)} method.
 */
public class OffsetDateTimeConversions_toZonedDateTime_10_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: create an OffsetDateTime instance in UTC
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,      // year, month, day
                15, 30, 45,       // hour, minute, second
                123_456_789,      // nanosecond
                java.time.ZoneOffset.UTC);

        // Mock the Converter and its options to return a specific ZoneId
        Converter converter = Mockito.mock(Converter.class);
        // In the current version of the library the options class is named ConverterOptions
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        ZoneId targetZone = ZoneId.of("America/New_York");
        Mockito.when(options.getZoneId()).thenReturn(targetZone);

        // Act: invoke the conversion method
        ZonedDateTime actual = OffsetDateTimeConversions.toZonedDateTime(offsetDateTime, converter);

        // Expected result: the same instant, but expressed in the target zone
        ZonedDateTime expected = offsetDateTime.toInstant().atZone(targetZone);

        // Assert: the conversion yields the expected ZonedDateTime
        assertEquals("The ZonedDateTime should match the expected value after conversion",
                expected, actual);
    }
}
