package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class NumberConversions_toZonedDateTime_35_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – mock a Converter that returns a known ZoneId
        Converter converter = Mockito.mock(Converter.class);
        Converter.Options options = Mockito.mock(Converter.Options.class);
        ZoneId testZone = ZoneId.of("Europe/Paris");
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(testZone);

        // Act – convert a known Instant
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        ZonedDateTime expected = instant.atZone(testZone);
        ZonedDateTime actual = NumberConversions.toZonedDateTime(instant, converter);

        // Assert – the ZonedDateTime matches the expected value
        assertEquals(expected, actual);

        // Also verify that a null source yields null (no NPE)
        assertNull(NumberConversions.toZonedDateTime(null, converter));
    }
}
