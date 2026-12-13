package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.Date;

import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toZonedDateTime(Object, Converter)}.
 */
public class DateConversions_toZonedDateTime_1_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known instant and a mock Converter that supplies a specific ZoneId
        long epochMilli = 1609459200000L; // 2021-01-01T00:00:00Z
        Date date = new Date(epochMilli);
        ZoneId zone = ZoneId.of("America/New_York");

        // Create a mock Converter and a mock Options (the type returned by Converter#getOptions())
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);

        // Stub the Options to return the desired ZoneId and make the Converter return this Options
        Mockito.when(options.getZoneId()).thenReturn(zone);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Expected result using the same conversion logic as the method under test
        ZonedDateTime expected = Instant.ofEpochMilli(date.getTime()).atZone(zone);

        // Act: invoke the method under test
        ZonedDateTime actual = DateConversions.toZonedDateTime(date, converter);

        // Assert: the ZonedDateTime produced matches the expected value
        assertEquals("The ZonedDateTime should be converted using the Converter's ZoneId",
                     expected, actual);
    }
}
