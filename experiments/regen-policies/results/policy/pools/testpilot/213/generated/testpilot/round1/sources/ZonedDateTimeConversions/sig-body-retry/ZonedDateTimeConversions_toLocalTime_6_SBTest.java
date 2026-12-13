package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.ZonedDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 * Tests for {@link ZonedDateTimeConversions#toLocalTime(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLocalTime_6_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 1, 1,
                15, 30, 45, 0,
                ZoneId.of("Europe/Paris")
        );

        // Mock Converter – needed for the String‑to‑ZonedDateTime conversion
        Converter converter = Mockito.mock(Converter.class);
        // Mock ConverterOptions so that getZoneId() does not return null
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("Europe/Paris"));
        Mockito.when(converter.getOptions()).thenReturn(options);

        // When the converter is asked to turn the ISO‑8601 string into a ZonedDateTime,
        // return the prepared instance.
        String isoString = "2023-01-01T15:30:45+01:00[Europe/Paris]";
        Mockito.when(converter.convert(isoString, ZonedDateTime.class)).thenReturn(zdt);

        // Act & Assert – direct ZonedDateTime input (converter not used)
        LocalTime resultFromZdt = ZonedDateTimeConversions.toLocalTime(zdt, converter);
        assertEquals("LocalTime should be extracted from the supplied ZonedDateTime",
                zdt.toLocalTime(), resultFromZdt);

        // Act & Assert – String input that requires the converter
        LocalTime resultFromString = ZonedDateTimeConversions.toLocalTime(isoString, converter);
        assertEquals("LocalTime should be extracted after the converter creates a ZonedDateTime",
                zdt.toLocalTime(), resultFromString);
    }
}
