package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.LocalDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toLocalDateTime(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLocalDateTime_4_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a ZonedDateTime in a non‑UTC zone
        ZonedDateTime source = ZonedDateTime.of(
                2023, 1, 1,               // 2023‑01‑01
                12, 0, 0, 0,              // 12:00:00.000
                ZoneId.of("Europe/Paris") // +01:00 (standard time)
        );

        // Mock a Converter whose options specify UTC as the target zone.
        // The library exposes the options via the {@code ConverterOptions} class.
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act: perform the conversion
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, converter);

        // Assert: the time should be shifted to UTC (12:00 CET -> 11:00 UTC in winter)
        LocalDateTime expected = LocalDateTime.of(2023, 1, 1, 11, 0);
        assertEquals("The converted LocalDateTime should reflect the UTC offset", expected, result);

        // Verify interactions
        Mockito.verify(converter).getOptions();
        Mockito.verify(options).getZoneId();
    }
}
