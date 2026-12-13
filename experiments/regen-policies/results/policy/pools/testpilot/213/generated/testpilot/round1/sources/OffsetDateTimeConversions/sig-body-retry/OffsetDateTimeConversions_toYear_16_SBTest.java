package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.Year;

/**
 * Tests for {@link OffsetDateTimeConversions#toYear(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toYear_16_SBTest {

    @Test
    public void testToYear() {
        // Arrange: an OffsetDateTime and a Converter whose options return a specific ZoneId
        ZoneId zone = ZoneId.of("America/New_York");
        OffsetDateTime offsetDateTime = OffsetDateTime.parse("2023-05-15T12:34:56+02:00");

        // Create a mock Options object that returns the desired ZoneId
        Options mockOptions = org.mockito.Mockito.mock(Options.class);
        org.mockito.Mockito.when(mockOptions.getZoneId()).thenReturn(zone);

        // Create a mock Converter that returns the mock Options
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
        org.mockito.Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: invoke the conversion method
        Year actual = OffsetDateTimeConversions.toYear(offsetDateTime, mockConverter);

        // Expected Year derived by the same logic the method uses
        Year expected = Year.from(offsetDateTime.atZoneSameInstant(zone).toLocalDate());

        // Assert: the conversion yields the correct Year
        assertEquals("The Year produced by toYear should match the expected value", expected, actual);
    }
}
