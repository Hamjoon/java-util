package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link StringConversions#toZonedDateTime(Object, Converter)}.
 */
public class StringConversions_toZonedDateTime_33_SBTest {

    /**
     * Verifies that a plain ISO‑8601 date‑time string is correctly converted to a {@link ZonedDateTime}
     * using the {@link ZoneId} supplied by the {@link Converter}'s options.
     */
    @Test
    public void testToZonedDateTime() {
        // Arrange – a simple ISO‑8601 date‑time string without an explicit zone.
        String isoDateTime = "2023-01-01T10:00:00";

        // Mock a ConverterOptions that supplies the desired ZoneId.
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Mock a Converter and make it return the mocked options.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act – invoke the method under test.
        ZonedDateTime actual = StringConversions.toZonedDateTime(isoDateTime, converter);

        // Assert – the result should be the same instant interpreted in UTC.
        ZonedDateTime expected = ZonedDateTime.of(2023, 1, 1, 10, 0, 0, 0, ZoneId.of("UTC"));
        assertEquals("The converted ZonedDateTime does not match the expected value.", expected, actual);
        assertEquals("The zone of the converted ZonedDateTime should be UTC.", ZoneId.of("UTC"), actual.getZone());
    }
}
