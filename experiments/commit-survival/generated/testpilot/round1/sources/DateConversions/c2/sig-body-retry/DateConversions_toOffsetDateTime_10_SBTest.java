package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Date;

import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toOffsetDateTime(Object, Converter)}.
 */
public class DateConversions_toOffsetDateTime_10_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a known instant (2021‑01‑01T00:00:00Z)
        long epochMilli = 1609459200000L; // 2021-01-01 00:00:00 UTC
        Date date = new Date(epochMilli);

        // Mock a Converter that returns a specific ZoneId via its options.
        Converter converter = Mockito.mock(Converter.class);
        // The concrete type that holds conversion options – it only needs to expose getZoneId().
        ConversionOptions options = Mockito.mock(ConversionOptions.class);
        ZoneId zoneId = ZoneId.of("America/New_York"); // EST (UTC‑05:00) on 2021‑01‑01

        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);

        // Act: invoke the method under test
        OffsetDateTime result = DateConversions.toOffsetDateTime(date, converter);

        // Expected OffsetDateTime using the same logic as the implementation
        OffsetDateTime expected = date.toInstant()
                                      .atZone(zoneId)
                                      .toOffsetDateTime();

        // Assert: the result matches the expected value
        assertEquals("OffsetDateTime should be calculated using the converter's ZoneId",
                     expected, result);

        // Verify that the converter's options were consulted
        Mockito.verify(converter).getOptions();
        Mockito.verify(options).getZoneId();
    }
}
