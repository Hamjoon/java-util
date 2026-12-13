package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toZonedDateTime(Object, Converter)}.
 */
public class DateConversions_toZonedDateTime_1_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known instant and a mock Converter that supplies a specific ZoneId
        long epochMilli = 1622548800000L; // 2021-06-01T12:00:00Z
        Date date = new Date(epochMilli);

        // Create a mock Converter and a mock ConverterOptions (no deep stubs)
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);

        ZoneId zoneId = ZoneId.of("America/New_York");
        // Stub the options to return the desired ZoneId
        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        // Stub the converter to return the mocked options
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act: invoke the method under test
        ZonedDateTime actual = DateConversions.toZonedDateTime(date, converter);

        // Assert: the result must match the expected ZonedDateTime built manually
        ZonedDateTime expected = Instant.ofEpochMilli(epochMilli).atZone(zoneId);
        assertEquals("ZonedDateTime should be converted using the supplied ZoneId", expected, actual);
        assertEquals("ZoneId of the result must be the mocked one", zoneId, actual.getZone());
    }
}
