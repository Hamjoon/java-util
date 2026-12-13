package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * Tests for {@link OffsetDateTimeConversions#toZonedDateTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toZonedDateTime_13_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: an OffsetDateTime with a known instant
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,          // year, month, day
                12, 30, 45, 0,        // hour, minute, second, nano
                ZoneOffset.ofHours(-5) // offset -05:00
        );

        // Target zone that the Converter should supply
        ZoneId targetZone = ZoneId.of("Europe/Paris");

        // Mock the Converter and its Options to return the target zone
        Converter converter = Mockito.mock(Converter.class);
        Converter.Options options = Mockito.mock(Converter.Options.class);
        Mockito.when(options.getZoneId()).thenReturn(targetZone);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act: invoke the conversion method
        ZonedDateTime result = OffsetDateTimeConversions.toZonedDateTime(offsetDateTime, converter);

        // Assert: the instant must be unchanged and the zone must be the one supplied by the converter
        assertEquals("Instant should be preserved", offsetDateTime.toInstant(), result.toInstant());
        assertEquals("ZoneId should be the one from Converter.Options", targetZone, result.getZone());
    }
}
