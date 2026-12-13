package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toZonedDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toZonedDateTime_1_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known LocalDateTime and a ZoneId supplied via a mocked Converter
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        ZoneId zoneId = ZoneId.of("America/New_York");

        // Mock the Options object that the Converter returns.
        // Options is a concrete class/interface that provides getZoneId().
        Options optionsMock = Mockito.mock(Options.class);
        Mockito.when(optionsMock.getZoneId()).thenReturn(zoneId);

        // Mock the Converter and have it return the mocked Options.
        Converter converterMock = Mockito.mock(Converter.class);
        Mockito.when(converterMock.getOptions()).thenReturn(optionsMock);

        // Act: invoke the conversion method
        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(ldt, converterMock);

        // Assert: the result should be a ZonedDateTime with the same local date‑time and the supplied zone.
        ZonedDateTime expected = ZonedDateTime.of(ldt, zoneId);
        assertEquals("The ZonedDateTime should match the expected value", expected, result);
    }
}
