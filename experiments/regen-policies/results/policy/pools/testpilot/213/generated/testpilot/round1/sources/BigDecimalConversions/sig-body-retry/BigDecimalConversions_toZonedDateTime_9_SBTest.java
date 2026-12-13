package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link BigDecimalConversions#toZonedDateTime(Object, Converter)}.
 */
public class BigDecimalConversions_toZonedDateTime_9_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – an Instant that will be the source value
        Instant sourceInstant = Instant.parse("2023-01-01T12:34:56Z");

        // Mock the Options object to return a known ZoneId
        Options mockOptions = Mockito.mock(Options.class);
        ZoneId testZone = ZoneId.of("America/New_York");
        Mockito.when(mockOptions.getZoneId()).thenReturn(testZone);

        // Mock the Converter to return the mocked Options
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – invoke the method under test
        ZonedDateTime result = BigDecimalConversions.toZonedDateTime(sourceInstant, mockConverter);

        // Assert – the result should be the source instant at the mocked zone
        ZonedDateTime expected = sourceInstant.atZone(testZone);
        assertEquals("ZonedDateTime should be the source instant at the converter's zone",
                     expected, result);
    }
}
