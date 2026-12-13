package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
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

        // Mock a Converter whose options specify UTC as the target zone
        Converter converter = Mockito.mock(Converter.class);
        Converter.Options options = Mockito.mock(Converter.Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act: perform the conversion
        LocalDateTime result = ZonedDateTimeConversions.toLocalDateTime(source, converter);

        // Assert: the time should be shifted to UTC (12:00 CET -> 11:00 UTC in winter,
        // but Europe/Paris is UTC+1 in standard time, so the expected LocalDateTime is 11:00)
        // However, the source zone is Europe/Paris (UTC+1) and we convert to UTC,
        // so the instant moves back one hour.
        LocalDateTime expected = LocalDateTime.of(2023, 1, 1, 11, 0);
        assertEquals("The converted LocalDateTime should reflect the UTC offset", expected, result);

        // Verify interactions
        Mockito.verify(converter).getOptions();
        Mockito.verify(options).getZoneId();
    }
}
